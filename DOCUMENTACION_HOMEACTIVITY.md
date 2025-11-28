# CODIGO FUENTE - HomeActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.content.Intent  // Navegacion entre actividades
import android.content.SharedPreferences  // Almacenamiento persistente de preferencias
import android.nfc.NfcAdapter  // Adaptador para gestionar funcionalidad NFC
import android.nfc.Tag  // Representa una etiqueta NFC detectada
import android.nfc.TagLostException  // Excepcion cuando se pierde conexion con tag NFC
import android.nfc.tech.IsoDep  // Tecnologia ISO-DEP para comunicacion con tarjetas inteligentes
import android.os.Bundle  // Pasar datos entre actividades
import android.util.Log  // Registro de mensajes de depuracion
import androidx.activity.ComponentActivity  // Actividad base que soporta Compose
import androidx.activity.compose.setContent  // Establecer contenido usando Compose
import androidx.compose.foundation.*  // Componentes base para layouts e interacciones
import androidx.compose.material3.*  // Componentes de Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas de Compose
import androidx.compose.ui.*  // Componentes de UI y utilidades
import com.google.firebase.auth.FirebaseAuth  // Autenticacion de usuarios
import com.google.firebase.firestore.*  // Base de datos Firestore
import kotlinx.coroutines.*  // Operaciones asincronas y manejo de concurrencia
import com.example.safepayment.data.FirebaseRepository  // Repositorio para acceso a datos
import com.example.safepayment.ui.*  // Componentes de UI y actividades
import com.example.safepayment.util.*  // Utilidades como CurrentUserHolder y NetworkMonitor
```

## Constantes de clase

```kotlin
companion object {
    private const val MONTO_COBRO = 1.0  // Monto fijo para cobrar
    private const val COOLDOWN_MS = 3000L  // Tiempo de espera entre transacciones del mismo usuario (3 segundos)
    private const val TIMEOUT_TRANSACCION_MS = 15000L  // Tiempo maximo para completar transaccion (15 segundos)
}
```

## Variables de instancia

```kotlin
private var nfcAdapter: NfcAdapter? = null  // Adaptador NFC del dispositivo
private val repository = FirebaseRepository()  // Repositorio para operaciones de Firestore
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion de Firebase
private val db = FirebaseFirestore.getInstance()  // Instancia de Firestore para acceso directo
private lateinit var prefs: SharedPreferences  // Almacenamiento persistente del estado de la app
private var listenerRegistration: ListenerRegistration? = null  // Listener de Firestore para datos en tiempo real
private var isReading = false  // Indica si el dispositivo esta en modo LECTOR (leyendo otras tarjetas NFC)
private var isProcessingPayment = false  // Previene procesar multiples transacciones simultaneas
private var autoCobroEnabled = false  // Indica si el modo autocobro esta activo
private var modoPago = false  // true = pagar (modo LECTOR), false = cobrar (modo TARJETA con HCE)
private var lastChargedUid: String? = null  // UID del ultimo usuario al que se le cobro
private var lastChargedTime: Long = 0L  // Timestamp del ultimo cobro para implementar cooldown
private var viewModel: HomeViewModel? = null  // ViewModel que gestiona el estado de la UI
private var networkMonitor: NetworkMonitor? = null  // Monitor de conexion a Internet
private var timeoutHandler: android.os.Handler? = null  // Handler para programar timeout en modo pago
private var timeoutRunnable: Runnable? = null  // Runnable que se ejecuta cuando se cumple el timeout
```

## Funciones principales

### Funcion que inicializa la actividad cuando se crea por primera vez

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Inicializar SharedPreferences para almacenar el estado de la aplicacion
    prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
    
    // Verificar si hay un usuario autenticado
    val currentUser = auth.currentUser
    if (currentUser == null) {
        // Si no hay usuario, redirigir a la pantalla de login
        startActivity(Intent(this, com.example.safepayment.ui.login.LoginFormActivity::class.java))
        finish()
        return
    }
    
    // Guardar el UID del usuario en CurrentUserHolder y SharedPreferences
    if (CurrentUserHolder.uid == null) {
        CurrentUserHolder.uid = currentUser.uid
        prefs.edit().putString("uid", currentUser.uid).apply()
    }
    
    // HCE desactivado por defecto (por seguridad)
    // Solo se activa cuando el usuario explícitamente presiona "Cobrar"
    prefs.edit().putBoolean("hce_active", false).apply()
    viewModel?.updateHceActive(false)
    
    // Inicializar handler para gestionar timeouts en modo pago
    timeoutHandler = android.os.Handler(android.os.Looper.getMainLooper())
    
    // Asegurar que el lector NFC también esté desactivado al iniciar
    if (isReading) {
        stopNfcReaderMode()
    }
    
    // Configurar NFC y monitor de red
    setupNFC()
    networkMonitor = NetworkMonitor(this)
    
    // Configurar la UI usando Jetpack Compose
    setContent {
        SafePaymentTheme {
            val vm: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(repository, auth, prefs)
            )
            viewModel = vm
            
            // Verificar conexion de red
            val networkState by networkMonitor?.isConnected?.observeAsState(initial = networkMonitor?.hasInternetConnection() ?: true) 
                ?: remember { mutableStateOf(true) }
            val hasConnection = networkState ?: true
            
            // Mostrar pantalla sin internet o pantalla principal segun corresponda
            if (!hasConnection) {
                NoInternetScreen(
                    onRetry = {
                        // Verificar nuevamente la conexion
                        if (networkMonitor?.hasInternetConnection() == true) {
                            // La conexion se restauro, el observer actualizara el estado
                        }
                    }
                )
            } else {
                HomeScreen(
                    viewModel = vm,
                    onCobrarClick = { /* ... */ },
                    onPagarClick = { /* ... */ },
                    // ... otros callbacks
                )
            }
        }
    }
    
    // Cargar datos iniciales y datos en tiempo real
    mostrarDatosIniciales()
    cargarDatosUsuario()
}
```

### Funcion que carga los datos del usuario desde cache local para mostrarlos inmediatamente

```kotlin
private fun mostrarDatosIniciales() {
    val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
    // Obtener nombre y saldo desde SharedPreferences usando la clave con el UID
    val nombreCacheado = prefs.getString("user_name_$uid", null)
    val saldoCacheado = prefs.getFloat("user_balance_$uid", -1f)
    
    // Actualizar ViewModel con los datos cacheados
    viewModel?.updateNombre(nombreCacheado ?: "")
    if (saldoCacheado >= 0) {
        viewModel?.updateSaldo(saldoCacheado.toDouble())
    }
}
```

### Funcion que inicializa el adaptador NFC del dispositivo

```kotlin
private fun setupNFC() {
    // Obtener el adaptador NFC por defecto del dispositivo
    nfcAdapter = NfcAdapter.getDefaultAdapter(this)
    if (nfcAdapter == null) {
        // Si el dispositivo no tiene NFC, mostrar error
        Log.e("NFC_DEBUG", "NFC no disponible en este dispositivo")
        viewModel?.showMessage(getString(com.example.safepayment.R.string.nfc_no_disponible))
    } else {
        // Si el adaptador se inicializa correctamente, registrar en log
        Log.d("NFC_DEBUG", "NFC adapter inicializado correctamente. Habilitado: ${nfcAdapter?.isEnabled}")
    }
}
```

### Funcion que activa el modo LECTOR del dispositivo para leer otros dispositivos NFC

```kotlin
private fun startNfcReaderMode() {
    // Verificar si el lector ya esta activo para evitar activaciones duplicadas
    if (isReading) {
        Log.w("NFC_DEBUG", "El lector NFC ya está activo, ignorando nueva activación")
        return
    }
    
    val adapter = nfcAdapter
    if (adapter == null) {
        // Si no hay adaptador NFC, mostrar error
        Log.e("NFC_DEBUG", "NFC adapter es null")
        viewModel?.showMessage("Este dispositivo no tiene NFC")
        return
    }
    
    // Verificar que NFC este habilitado en el dispositivo
    if (!adapter.isEnabled) {
        Log.e("NFC_DEBUG", "NFC no está habilitado")
        viewModel?.showMessage("Activa NFC en la configuración")
        return
    }
    
    Log.d("NFC_DEBUG", "Activando modo lector NFC... modoPago=$modoPago")
    // Actualizar mensaje segun el modo (pago o cobro)
    val mensaje = if (modoPago) {
        val montoStr = viewModel?.uiState?.value?.montoPago ?: ""
        "Modo LECTOR activo. Acerca el teléfono para pagar S/ $montoStr"
    } else {
        "Modo LECTOR activo. Acerca el teléfono del pasajero para cobrar"
    }
    viewModel?.updateStatus(mensaje)
    
    // Activar el modo lector con callback que se ejecuta cuando se detecta una tag
    adapter.enableReaderMode(
        this,
        { tag ->
            Log.d("NFC_DEBUG", "Tag detectada: $tag, modoPago=$modoPago, autoCobro=$autoCobroEnabled")
            // Cancelar timeout si se detecta una tag
            cancelTimeout()
            // En modo autocobro, verificar rápidamente si el otro dispositivo tiene HCE activo
            // antes de procesar para minimizar vibraciones innecesarias
            handleTagDiscovered(tag)
        },
        NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
        null
    )
    
    isReading = true
    viewModel?.updateIsReading(true)
    Log.d("NFC_DEBUG", "Modo lector activado. Esperando tag... modoPago=$modoPago")
    
    // Iniciar timeout de 9 segundos solo para modo pago
    if (modoPago) {
        startTimeout()
    }
}
```

### Funcion que programa un timeout de 9 segundos para mostrar mensaje cuando el otro dispositivo no tiene HCE activo

```kotlin
private fun startTimeout() {
    // Cancelar cualquier timeout previo
    cancelTimeout()
    timeoutRunnable = Runnable {
        // Verificar que aun se este en modo lectura y modo pago
        if (isReading && modoPago && !isProcessingPayment && !isFinishing && !isDestroyed) {
            viewModel?.showMessage("El dispositivo receptor debe activar el modo 'Cobrar' para recibir el pago")
            viewModel?.updateStatus("Esperando que el otro dispositivo active el modo Cobrar...")
        }
    }
    // Programar el timeout para ejecutarse despues de 9000 milisegundos
    timeoutHandler?.postDelayed(timeoutRunnable!!, 9000L)
}
```

### Funcion que cancela el timeout programado si existe

```kotlin
private fun cancelTimeout() {
    timeoutRunnable?.let {
        timeoutHandler?.removeCallbacks(it)
        timeoutRunnable = null
    }
}
```

### Funcion que desactiva el modo LECTOR del dispositivo

```kotlin
private fun stopNfcReaderMode() {
    Log.d("NFC_DEBUG", "Desactivando modo lector NFC")
    cancelTimeout()
    nfcAdapter?.disableReaderMode(this)
    isReading = false
    viewModel?.updateIsReading(false)
    viewModel?.updateShowCancelPagar(false)  // Resetear el estado de cancelar
}
```

### Funcion que se ejecuta cuando se detecta una tag NFC mientras el dispositivo esta en modo LECTOR

```kotlin
private fun handleTagDiscovered(tag: Tag) {
    Log.d("NFC_DEBUG", "handleTagDiscovered llamado")
    
    // Verificar si ya hay una transaccion en proceso para evitar procesar multiples simultaneas
    if (isProcessingPayment) {
        Log.w("NFC_DEBUG", "Se ignoró esta Tag porque ya hay un cobro en proceso")
        return
    }
    
    var isoDep: IsoDep? = null
    
    try {
        // Obtener instancia de IsoDep desde la tag (necesario para comunicarse con HCE)
        isoDep = IsoDep.get(tag)
        if (isoDep == null) {
            Log.e("NFC_DEBUG", "La Tag no soporta IsoDep")
            // En modo autocobro, ignorar silenciosamente
            if (!autoCobroEnabled) {
                viewModel?.showMessage("La tarjeta no es compatible")
            }
            return
        }
        
        Log.d("NFC_DEBUG", "Conectando con IsoDep...")
        isoDep.connect()
        // Reducir timeout para verificar más rápido si tiene HCE activo en modo autocobro
        isoDep.timeout = if (autoCobroEnabled) 2000 else 5000
        
        // Construir y enviar comando SELECT APDU para solicitar el UID
        val selectApdu = buildSelectApdu()
        Log.d("NFC_DEBUG", "SELECT APDU: ${selectApdu.toHexString()}, modoPago=$modoPago")
        
        val response = isoDep.transceive(selectApdu)
        Log.d("NFC_DEBUG", "Respuesta recibida: ${response.toHexString()}, tamaño=${response.size}, modoPago=$modoPago")
        
        // Verificar que la respuesta tenga al menos 2 bytes (Status Words)
        if (response.size < 2) {
            Log.e("NFC_DEBUG", "Respuesta APDU demasiado corta")
            viewModel?.showMessage("Error NFC: respuesta inválida")
            return
        }
        
        // Extraer Status Words de los ultimos 2 bytes
        val sw1 = response[response.size - 2]
        val sw2 = response[response.size - 1]
        val sw1Int = sw1.toInt() and 0xFF
        val sw2Int = sw2.toInt() and 0xFF
        
        // Si SW1 = 0x90 y SW2 = 0x00, la operacion fue exitosa
        if (sw1Int == 0x90 && sw2Int == 0x00) {
            // Extraer el UID del resto de los bytes de la respuesta
            val uidBytes = response.copyOfRange(0, response.size - 2)
            val uid = String(uidBytes, Charsets.UTF_8)
            Log.d("NFC_DEBUG", "UID extraído: $uid")
            
            // Verificar cooldown para evitar cobros duplicados accidentales
            val now = System.currentTimeMillis()
            if (uid == lastChargedUid && (now - lastChargedTime) < COOLDOWN_MS) {
                Log.w("NFC_DEBUG", "Se ignoró este UID porque fue usado hace muy poco")
                viewModel?.showMessage("Ya se procesó a este usuario hace un momento")
                return
            }
            
            // Actualizar UID y tiempo del ultimo cobro
            lastChargedUid = uid
            lastChargedTime = now
            
            stopNfcReaderMode()
            isProcessingPayment = true
            
            // Procesar pago o cobro segun el modo actual
            if (modoPago) {
                // Validar que hay un monto válido antes de procesar el pago
                val montoStr = viewModel?.uiState?.value?.montoPago
                if (montoStr.isNullOrBlank()) {
                    Log.e("NFC_DEBUG", "Intento de pago sin monto válido")
                    viewModel?.showMessage("Error: No se ha ingresado un monto válido. Por favor, ingresa el monto primero.")
                    isProcessingPayment = false
                    viewModel?.updateIsLoading(false)
                    stopNfcReaderMode()
                    return
                }
                
                val monto = montoStr.toDoubleOrNull()
                if (monto == null || monto <= 0 || monto > 10000.0 || monto.isNaN() || monto.isInfinite()) {
                    Log.e("NFC_DEBUG", "Monto inválido: $montoStr")
                    viewModel?.showMessage("Error: El monto ingresado no es válido. Por favor, ingresa un monto válido.")
                    isProcessingPayment = false
                    viewModel?.updateIsLoading(false)
                    stopNfcReaderMode()
                    return
                }
                
                viewModel?.updateStatus("Procesando pago...")
                viewModel?.updateIsLoading(true)
                procesarPago(uid, monto)
            } else {
                viewModel?.updateStatus("Procesando cobro...")
                viewModel?.updateIsLoading(true)
                procesarCobro(uid)
            }
        } else {
            Log.e("NFC_DEBUG", "Status Word indica error: SW1=$sw1Int, SW2=$sw2Int")
            // Error 6A 82 = File not found / HCE no activo
            if (sw1Int == 0x6A && sw2Int == 0x82) {
                if (modoPago) {
                    // Si estamos en modo pago y el otro dispositivo no tiene HCE activo
                    cancelTimeout()
                    stopNfcReaderMode()
                    viewModel?.showMessage("El dispositivo receptor debe activar el modo 'Cobrar' para recibir el pago")
                    viewModel?.updateStatus("Esperando que el otro dispositivo active el modo Cobrar...")
                } else {
                    // Si estamos en modo cobro y el otro dispositivo no tiene HCE activo, simplemente ignorar sin mostrar error
                    // En modo autocobro, esto es normal y no debe mostrar ningún mensaje ni hacer vibrar
                    // Cerrar la conexión inmediatamente
                    try {
                        isoDep?.close()
                    } catch (closeEx: Exception) {
                        Log.d("NFC_DEBUG", "Error cerrando IsoDep (ignorado): ${closeEx.message}")
                    }
                    
                    if (autoCobroEnabled) {
                        Log.d("NFC_DEBUG", "Modo autocobro: El otro dispositivo no tiene HCE activo. Ignorando silenciosamente.")
                        // En autocobro, simplemente continuar esperando el siguiente dispositivo
                        // No mostrar mensaje, no hacer vibrar, solo ignorar
                        // Asegurarse de que el lector siga activo
                        if (!isReading && !isFinishing && !isDestroyed) {
                            startNfcReaderMode()
                        }
                    } else {
                        Log.d("NFC_DEBUG", "El otro dispositivo no tiene HCE activo. Ignorando lectura silenciosamente.")
                        // No mostrar mensaje de error al usuario - esto es normal cuando el otro dispositivo no tiene HCE activo
                    }
                    return  // Salir inmediatamente sin procesar nada más
                }
            } else {
                // Solo mostrar error si no es el caso de HCE no activo
                // En modo autocobro, también ignorar otros errores silenciosamente
                // Cerrar la conexión inmediatamente
                try {
                    isoDep?.close()
                } catch (closeEx: Exception) {
                    Log.d("NFC_DEBUG", "Error cerrando IsoDep (ignorado): ${closeEx.message}")
                }
                
                if (autoCobroEnabled) {
                    Log.d("NFC_DEBUG", "Modo autocobro: Error NFC ignorado silenciosamente. Reactivando lector...")
                    // Asegurarse de que el lector siga activo para el siguiente dispositivo
                    if (!isReading && !isFinishing && !isDestroyed) {
                        startNfcReaderMode()
                    }
                } else {
                    viewModel?.showMessage("Error NFC: la tarjeta no respondió correctamente")
                }
            }
        }
    } catch (e: TagLostException) {
        Log.e("NFC_DEBUG", "Tag perdida durante la transacción", e)
        if (!isProcessingPayment) {
            if (autoCobroEnabled) {
                // En modo autocobro, ignorar silenciosamente y reactivar lector
                Log.d("NFC_DEBUG", "Modo autocobro: Tag perdida. Reactivando lector...")
                if (!isReading && !isFinishing && !isDestroyed) {
                    startNfcReaderMode()
                }
            } else {
                viewModel?.showMessage("Se perdió la conexión NFC. Vuelve a intentar.")
            }
        }
    } catch (e: SecurityException) {
        Log.e("NFC_DEBUG", "Tag out of date / sin permiso", e)
        if (!isProcessingPayment) {
            if (autoCobroEnabled) {
                // En modo autocobro, ignorar silenciosamente y reactivar lector
                Log.d("NFC_DEBUG", "Modo autocobro: Tag caducada. Reactivando lector...")
                if (!isReading && !isFinishing && !isDestroyed) {
                    startNfcReaderMode()
                }
            } else {
                viewModel?.showMessage("Tag caducada. Acerca de nuevo el teléfono")
            }
        }
    } catch (e: IOException) {
        Log.e("NFC_DEBUG", "Error de IO en NFC", e)
        if (!isProcessingPayment) {
            // Si es modo pago y hay error de IO, podría ser que el HCE no esté activo
            if (modoPago) {
                cancelTimeout()
                stopNfcReaderMode()
                viewModel?.showMessage("El dispositivo receptor debe activar el modo 'Cobrar' para recibir el pago")
                viewModel?.updateStatus("Esperando que el otro dispositivo active el modo Cobrar...")
            } else if (autoCobroEnabled) {
                // En modo autocobro, ignorar errores de IO silenciosamente
                // Pero asegurarse de que el lector siga activo para el siguiente dispositivo
                Log.d("NFC_DEBUG", "Modo autocobro: Error de IO ignorado silenciosamente. Reactivando lector...")
                // Cerrar la conexión si existe
                try {
                    isoDep?.close()
                } catch (closeEx: Exception) {
                    Log.d("NFC_DEBUG", "Error cerrando IsoDep (ignorado): ${closeEx.message}")
                }
                // Asegurarse de que el lector siga activo
                if (!isReading && !isFinishing && !isDestroyed) {
                    startNfcReaderMode()
                }
            } else {
                viewModel?.showMessage("Error de comunicación NFC. Intenta de nuevo")
            }
        }
    } catch (e: Exception) {
        Log.e("NFC_DEBUG", "Excepción en handleTagDiscovered", e)
        if (!isProcessingPayment) {
            viewModel?.showMessage("Error inesperado en la lectura NFC.")
        }
    } finally {
        // Siempre cerrar la conexion IsoDep para liberar recursos
        try {
            isoDep?.close()
        } catch (e: Exception) {
            Log.e("NFC_DEBUG", "Error cerrando IsoDep", e)
        }
    }
}
```

### Funcion que construye el comando SELECT APDU para solicitar el UID al otro dispositivo

```kotlin
private fun buildSelectApdu(): ByteArray {
    // SELECT APDU: CLA=00, INS=A4, P1=04, P2=00, Lc=06, Data=F0BABECAFE01
    // Formato correcto sin byte extra al final
    return byteArrayOf(
        0x00, 0xA4.toByte(), 0x04, 0x00, 0x06,
        0xF0.toByte(), 0xBA.toByte(), 0xBE.toByte(), 0xCA.toByte(), 0xFE.toByte(), 0x01.toByte()
    )
}
```

### Funcion de extension que convierte un ByteArray a representacion hexadecimal

```kotlin
private fun ByteArray.toHexString(): String {
    return this.joinToString(" ") { String.format("%02X", it) }
}
```

### Funcion que procesa un cobro desde el usuario destino hacia el usuario actual (cobrador)

```kotlin
private fun procesarCobro(uidDestino: String) {
    // Validar que el UID no este vacio
    if (uidDestino.isBlank()) {
        viewModel?.showMessage("Error: UID inválido")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    val uidOrigen = auth.currentUser?.uid
    if (uidOrigen == null) {
        viewModel?.showMessage("Error: usuario no autenticado")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    // Verificar que no se este cobrando a uno mismo
    if (uidDestino == uidOrigen) {
        viewModel?.showMessage("No puedes cobrarte a ti mismo")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    // Validar conexion a internet
    if (networkMonitor?.hasInternetConnection() != true) {
        viewModel?.showMessage("No hay conexión a Internet. Verifica tu conexión e intenta nuevamente.")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    viewModel?.updateIsLoading(true)
    viewModel?.updateStatus("Procesando cobro...")
    
    // Obtener referencias a los documentos de Firestore
    val destinoRef = db.collection("usuarios").document(uidDestino)
    val origenRef = db.collection("usuarios").document(uidOrigen)
    val transaccionesRef = db.collection("transacciones")
    
    lifecycleScope.launch {
        try {
            // Ejecutar transaccion atomica con timeout
            withTimeout(TIMEOUT_TRANSACCION_MS) {
                withContext(Dispatchers.IO) {
                    db.runTransaction { tx ->
                        // Leer documento del usuario destino
                        val destinoSnap = tx.get(destinoRef)
                        if (!destinoSnap.exists()) {
                            throw Exception("Usuario destino no encontrado")
                        }
                        
                        // Leer documento del usuario origen
                        val origenSnap = tx.get(origenRef)
                        if (!origenSnap.exists()) {
                            throw Exception("Usuario origen no encontrado")
                        }
                        
                        // Obtener saldos actuales
                        val saldoDestino = destinoSnap.getDouble("balance_simulado") ?: 0.0
                        val saldoOrigen = origenSnap.getDouble("balance_simulado") ?: 0.0
                        
                        // Verificar que el usuario destino tenga saldo suficiente
                        if (saldoDestino < MONTO_COBRO) {
                            throw SaldoInsuficienteException()
                        }
                        
                        // Restar monto del saldo del usuario destino
                        tx.update(destinoRef, "balance_simulado", saldoDestino - MONTO_COBRO)
                        // Sumar monto al saldo del usuario origen
                        tx.update(origenRef, "balance_simulado", saldoOrigen + MONTO_COBRO)
                        
                        // Crear nuevo documento de transaccion
                        val nuevaTransaccionRef = transaccionesRef.document()
                        val dataTransaccion = hashMapOf(
                            "id" to nuevaTransaccionRef.id,
                            "pasajero_uid" to uidDestino,
                            "cobrador_uid" to uidOrigen,
                            "monto" to MONTO_COBRO,
                            "timestamp" to FieldValue.serverTimestamp(),
                            "estado" to "aprobada"
                        )
                        
                        tx.set(nuevaTransaccionRef, dataTransaccion)
                        null
                    }.await()
                }
            }
            
            if (isFinishing || isDestroyed) return@launch
            
            Log.d("FIRESTORE_DEBUG", "Cobro procesado correctamente")
            val mensajeExito = "Cobro exitoso: S/ %.2f".format(MONTO_COBRO)
            viewModel?.updateStatus(mensajeExito)
            viewModel?.showMessage(mensajeExito)
            
            // Si NO está en modo autocobro, detener el lector después de un cobro
            if (!autoCobroEnabled) {
                modoPago = false  // Asegurar que el modo esté en cobro
                // Mantener HCE desactivado (por defecto)
                prefs.edit().putBoolean("hce_active", false).apply()
                viewModel?.updateHceActive(false)
                viewModel?.updateShowCancelCobrar(false)
                stopNfcReaderMode()
                viewModel?.updateStatus("Cobro completado")
            }
            
        } catch (e: TimeoutCancellationException) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Timeout en transacción", e)
            viewModel?.updateStatus("La transacción tardó demasiado")
            viewModel?.showMessage("La transacción tardó demasiado. Intenta de nuevo.")
        } catch (e: SaldoInsuficienteException) {
            if (isFinishing || isDestroyed) return@launch
            Log.w("FIRESTORE_DEBUG", "Cobro rechazado: saldo insuficiente")
            viewModel?.updateStatus("Cobro rechazado: saldo insuficiente")
            viewModel?.showMessage("Saldo insuficiente del usuario")
        } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Error de Firestore en procesarCobro", e)
            when (e.code) {
                com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE,
                com.google.firebase.firestore.FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> {
                    viewModel?.updateStatus("Error de conexión")
                    viewModel?.showMessage("No hay conexión a Internet. Verifica tu conexión e intenta nuevamente.")
                }
                else -> {
                    viewModel?.updateStatus("Error procesando el cobro")
                    viewModel?.showMessage("Error: ${e.message ?: "Error procesando el cobro"}")
                }
            }
        } catch (e: Exception) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Error en procesarCobro", e)
            val errorMessage = when {
                e.message?.contains("network", ignoreCase = true) == true ||
                e.message?.contains("connection", ignoreCase = true) == true ||
                e.message?.contains("unavailable", ignoreCase = true) == true -> {
                    "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
                }
                else -> "Error: ${e.message ?: "Error procesando el cobro"}"
            }
            viewModel?.updateStatus("Error procesando el cobro")
            viewModel?.showMessage(errorMessage)
        } finally {
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            
            // Si está en autocobro, reactivar el lector (HCE sigue desactivado porque estamos leyendo)
            if (autoCobroEnabled && !isFinishing && !isDestroyed) {
                viewModel?.updateStatus("Listo para el siguiente usuario")
                startNfcReaderMode()
            } else if (!autoCobroEnabled) {
                // Si no está en autocobro, mantener HCE desactivado (por defecto)
                prefs.edit().putBoolean("hce_active", false).apply()
                viewModel?.updateHceActive(false)
            }
        }
    }
}
```

### Funcion que procesa un pago desde el usuario actual hacia el usuario destino

```kotlin
private fun procesarPago(uidDestino: String, monto: Double) {
    // Validar que el UID no este vacio
    if (uidDestino.isBlank()) {
        viewModel?.showMessage("Error: UID inválido")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        // Desactivar HCE en caso de error
        prefs.edit().putBoolean("hce_active", false).apply()
        return
    }
    
    // Validar que el monto sea valido
    if (monto <= 0 || monto.isNaN() || monto.isInfinite()) {
        viewModel?.showMessage("Error: el monto debe ser un valor válido mayor a 0")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        // Desactivar HCE en caso de error
        prefs.edit().putBoolean("hce_active", false).apply()
        return
    }
    
    // Validar monto maximo (10000 soles)
    if (monto > 10000.0) {
        viewModel?.showMessage("Error: el monto máximo permitido es S/ 10,000.00")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        // Desactivar HCE en caso de error
        prefs.edit().putBoolean("hce_active", false).apply()
        return
    }
    
    val uidOrigen = auth.currentUser?.uid
    if (uidOrigen == null) {
        viewModel?.showMessage("Error: usuario no autenticado")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        // Desactivar HCE en caso de error
        prefs.edit().putBoolean("hce_active", false).apply()
        return
    }
    
    // Verificar que no se este pagando a uno mismo
    if (uidDestino == uidOrigen) {
        viewModel?.showMessage("No puedes pagarte a ti mismo")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        // Desactivar HCE en caso de error
        prefs.edit().putBoolean("hce_active", false).apply()
        return
    }
    
    // Validar conexion a internet
    if (networkMonitor?.hasInternetConnection() != true) {
        viewModel?.showMessage("No hay conexión a Internet. Verifica tu conexión e intenta nuevamente.")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        // Desactivar HCE en caso de error
        prefs.edit().putBoolean("hce_active", false).apply()
        return
    }
    
    viewModel?.updateIsLoading(true)
    viewModel?.updateStatus("Procesando pago...")
    
    // Obtener referencias a los documentos de Firestore
    val destinoRef = db.collection("usuarios").document(uidDestino)
    val origenRef = db.collection("usuarios").document(uidOrigen)
    val transaccionesRef = db.collection("transacciones")
    
    lifecycleScope.launch {
        try {
            // Ejecutar transaccion atomica con timeout
            withTimeout(TIMEOUT_TRANSACCION_MS) {
                withContext(Dispatchers.IO) {
                    db.runTransaction { tx ->
                        // Leer documento del usuario destino
                        val destinoSnap = tx.get(destinoRef)
                        if (!destinoSnap.exists()) {
                            throw Exception("Usuario destino no encontrado")
                        }
                        
                        // Leer documento del usuario origen
                        val origenSnap = tx.get(origenRef)
                        if (!origenSnap.exists()) {
                            throw Exception("Usuario origen no encontrado")
                        }
                        
                        // Obtener saldos actuales
                        val saldoOrigen = origenSnap.getDouble("balance_simulado") ?: 0.0
                        val saldoDestino = destinoSnap.getDouble("balance_simulado") ?: 0.0
                        
                        // Verificar que el usuario origen tenga saldo suficiente
                        if (saldoOrigen < monto) {
                            throw SaldoInsuficienteException()
                        }
                        
                        // Restar monto del saldo del usuario origen (quien paga)
                        tx.update(origenRef, "balance_simulado", saldoOrigen - monto)
                        // Sumar monto al saldo del usuario destino (quien recibe)
                        tx.update(destinoRef, "balance_simulado", saldoDestino + monto)
                        
                        // Crear nuevo documento de transaccion
                        val nuevaTransaccionRef = transaccionesRef.document()
                        val dataTransaccion = hashMapOf(
                            "id" to nuevaTransaccionRef.id,
                            "pasajero_uid" to uidOrigen,
                            "cobrador_uid" to uidDestino,
                            "monto" to monto,
                            "timestamp" to FieldValue.serverTimestamp(),
                            "estado" to "aprobada"
                        )
                        
                        tx.set(nuevaTransaccionRef, dataTransaccion)
                        null
                    }.await()
                }
            }
            
            if (isFinishing || isDestroyed) return@launch
            
            Log.d("FIRESTORE_DEBUG", "Pago procesado correctamente")
            val mensajeExito = "Pago exitoso: S/ %.2f".format(monto)
            viewModel?.updateStatus(mensajeExito)
            viewModel?.showMessage(mensajeExito)
            
            // Resetear el modo y el monto después de completar el pago
            modoPago = false
            viewModel?.updateMontoPago("")
            // Mantener HCE desactivado (por defecto)
            prefs.edit().putBoolean("hce_active", false).apply()
            viewModel?.updateHceActive(false)
            viewModel?.updateShowCancelPagar(false)
            stopNfcReaderMode()
            viewModel?.updateStatus("Pago completado")
            
        } catch (e: TimeoutCancellationException) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Timeout en transacción", e)
            viewModel?.updateStatus("La transacción tardó demasiado")
            viewModel?.showMessage("La transacción tardó demasiado. Intenta de nuevo.")
        } catch (e: SaldoInsuficienteException) {
            if (isFinishing || isDestroyed) return@launch
            Log.w("FIRESTORE_DEBUG", "Pago rechazado: saldo insuficiente")
            viewModel?.updateStatus("Pago rechazado: saldo insuficiente")
            viewModel?.showMessage("Saldo insuficiente")
        } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Error de Firestore en procesarPago", e)
            when (e.code) {
                com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE,
                com.google.firebase.firestore.FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> {
                    viewModel?.updateStatus("Error de conexión")
                    viewModel?.showMessage("No hay conexión a Internet. Verifica tu conexión e intenta nuevamente.")
                }
                else -> {
                    viewModel?.updateStatus("Error procesando el pago")
                    viewModel?.showMessage("Error: ${e.message ?: "Error procesando el pago"}")
                }
            }
        } catch (e: Exception) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Error en procesarPago", e)
            val errorMessage = when {
                e.message?.contains("network", ignoreCase = true) == true ||
                e.message?.contains("connection", ignoreCase = true) == true ||
                e.message?.contains("unavailable", ignoreCase = true) == true -> {
                    "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
                }
                else -> "Error: ${e.message ?: "Error procesando el pago"}"
            }
            viewModel?.updateStatus("Error procesando el pago")
            viewModel?.showMessage(errorMessage)
        } finally {
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            // Mantener HCE desactivado (por defecto)
            prefs.edit().putBoolean("hce_active", false).apply()
            viewModel?.updateHceActive(false)
        }
    }
}
```

### Funcion auxiliar que reactiva el lector NFC si el modo autocobro esta activo

```kotlin
private fun reactivarLectorSiAutoCobro() {
    if (autoCobroEnabled && !isFinishing && !isDestroyed) {
        // En autocobro, mantener HCE desactivado porque estamos en modo LECTOR
        prefs.edit().putBoolean("hce_active", false).apply()
        viewModel?.updateHceActive(false)
        viewModel?.updateStatus("Error. Listo para el siguiente usuario")
        startNfcReaderMode()
    } else {
        // Si no está en autocobro, mantener HCE desactivado (por defecto)
        prefs.edit().putBoolean("hce_active", false).apply()
        viewModel?.updateHceActive(false)
    }
}
```

### Funcion que configura un listener de Firestore para obtener los datos del usuario en tiempo real

```kotlin
private fun cargarDatosUsuario() {
    val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
    // Remover listener previo para evitar memory leaks
    listenerRegistration?.remove()
    // Crear nuevo listener que se ejecuta cada vez que los datos del usuario cambian
    listenerRegistration = repository.obtenerUsuarioEnTiempoReal(uid) { usuario ->
        if (usuario != null) {
            // Actualizar ViewModel con los nuevos datos
            viewModel?.updateNombre(usuario.nombre)
            viewModel?.updateSaldo(usuario.balance_simulado)
            
            // Guardar datos en SharedPreferences para cache local
            val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return@obtenerUsuarioEnTiempoReal
            prefs.edit()
                .putString("user_name_$uid", usuario.nombre)
                .putFloat("user_balance_$uid", usuario.balance_simulado.toFloat())
                .apply()
        }
    }
}
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se reanuda

```kotlin
override fun onResume() {
    super.onResume()
    // Asegurar que HCE y lector estén desactivados al reanudar la actividad
    // Solo se activan cuando el usuario presiona explícitamente "Cobrar" o "Pagar"
    val hceActive = prefs.getBoolean("hce_active", false)
    if (!hceActive && isReading) {
        // Si HCE no está activo pero el lector está activo, desactivar el lector
        stopNfcReaderMode()
    }
    if (hceActive && !isReading) {
        // Si HCE está activo pero no debería estarlo (porque no se presionó "Cobrar"), desactivarlo
        prefs.edit().putBoolean("hce_active", false).apply()
        viewModel?.updateHceActive(false)
    }
}
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se pausa

```kotlin
override fun onPause() {
    super.onPause()
    cancelTimeout()
    if (isReading) {
        stopNfcReaderMode()
    }
    // NO desactivar HCE en onPause si está activo, solo en onDestroy
    // Esto permite que HCE siga funcionando cuando la app está en segundo plano
}
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se destruye

```kotlin
override fun onDestroy() {
    super.onDestroy()
    cancelTimeout()
    timeoutHandler = null
    // Remover listener de Firestore para evitar memory leaks
    listenerRegistration?.remove()
    listenerRegistration = null
    // Desregistrar monitor de red
    networkMonitor?.unregister()
    networkMonitor = null
    if (isReading) {
        stopNfcReaderMode()
    }
    // Desactivar HCE al destruir la actividad (por seguridad)
    prefs.edit().putBoolean("hce_active", false).apply()
    viewModel?.updateHceActive(false)
    isProcessingPayment = false
}
```

## INTERFAZ GRAFICA - HomeScreen

HomeScreen es una funcion Composable que define la interfaz de usuario de la pantalla principal. Recibe el ViewModel y varias funciones callback para manejar las acciones del usuario.

La UI observa el estado del ViewModel usando viewModel.uiState.collectAsState() y reacciona a cambios usando LaunchedEffect. Incluye componentes como tarjeta de saldo, botones de accion, indicador de modo, y un dialogo para ingresar el monto a pagar.

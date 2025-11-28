# CODIGO FUENTE - CobradorHomeActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.content.Intent  // Navegacion entre actividades
import android.content.SharedPreferences  // Almacenamiento persistente
import android.nfc.NfcAdapter  // Adaptador NFC
import android.nfc.Tag  // Etiqueta NFC detectada
import android.nfc.TagLostException  // Excepcion cuando se pierde conexion NFC
import android.nfc.tech.IsoDep  // Tecnologia ISO-DEP
import android.os.Bundle  // Pasar datos entre actividades
import android.util.Log  // Registro de mensajes de depuracion
import androidx.activity.ComponentActivity  // Actividad base con Compose
import androidx.activity.compose.setContent  // Establecer contenido con Compose
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.foundation.shape.RoundedCornerShape  // Formas redondeadas
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas
import androidx.compose.ui.*  // Componentes de UI
import androidx.lifecycle.lifecycleScope  // Scope de coroutines para actividades
import androidx.lifecycle.viewmodel.compose.viewModel  // Crear ViewModels
import com.example.safepayment.data.FirebaseRepository  // Repositorio de datos
import com.example.safepayment.ui.*  // Componentes de UI
import com.example.safepayment.util.CurrentUserHolder  // Holder del UID del usuario
import com.example.safepayment.util.SaldoInsuficienteException  // Excepcion de saldo insuficiente
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import com.google.firebase.firestore.*  // Base de datos Firestore
import kotlinx.coroutines.*  // Operaciones asincronas
import java.io.IOException  // Excepciones de IO
```

## Constantes de clase

```kotlin
companion object {
    private const val MONTO_COBRO = 1.0  // Monto fijo para cobrar
    private const val COOLDOWN_COBRO_MS = 3000L  // Tiempo de espera entre cobros del mismo usuario (3 segundos)
    private const val TIMEOUT_TRANSACCION_MS = 15000L  // Tiempo maximo para completar transaccion (15 segundos)
}
```

## Variables de instancia

```kotlin
private var nfcAdapter: NfcAdapter? = null  // Adaptador NFC del dispositivo
private val repository = FirebaseRepository()  // Repositorio para operaciones de Firestore
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion
private val db = FirebaseFirestore.getInstance()  // Instancia de Firestore
private lateinit var prefs: SharedPreferences  // Almacenamiento persistente
private var listenerRegistration: ListenerRegistration? = null  // Listener de Firestore
private var isReading = false  // Indica si el dispositivo esta en modo LECTOR
private var isProcessingPayment = false  // Previene procesar multiples transacciones simultaneas
private var autoCobroEnabled = false  // Indica si el modo autocobro esta activo
private var lastChargedUid: String? = null  // UID del ultimo usuario al que se le cobro
private var lastChargedTime: Long = 0L  // Timestamp del ultimo cobro para cooldown
private var viewModel: CobradorHomeViewModel? = null  // ViewModel que gestiona el estado de la UI
```

## Funciones principales

### Funcion que inicializa la actividad cuando se crea por primera vez

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Inicializar SharedPreferences
    prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
    
    // Verificar si hay un usuario autenticado
    val currentUser = auth.currentUser
    if (currentUser == null) {
        // Si no hay usuario, redirigir a login
        startActivity(Intent(this, com.example.safepayment.ui.login.LoginFormActivity::class.java))
        finish()
        return
    }
    
    // Guardar el UID del usuario
    if (CurrentUserHolder.uid == null) {
        CurrentUserHolder.uid = currentUser.uid
        prefs.edit().putString("uid", currentUser.uid).apply()
    }
    
    // Verificar tipo de usuario y configurar NFC
    verificarTipoUsuario(currentUser.uid)
    setupNFC()
    
    // Configurar la UI usando Jetpack Compose
    setContent {
        SafePaymentTheme {
            val vm: CobradorHomeViewModel = viewModel(
                factory = CobradorHomeViewModelFactory(repository, auth, prefs)
            )
            viewModel = vm
            
            CobradorHomeScreen(
                viewModel = vm,
                onCobrarClick = { /* ... */ },
                // ... otros callbacks
            )
        }
    }
    
    // Cargar datos iniciales y datos en tiempo real
    mostrarDatosIniciales()
    cargarDatosUsuario()
}
```

### Funcion que verifica el tipo de usuario (deprecada, se mantiene solo para compatibilidad)

```kotlin
private fun verificarTipoUsuario(uid: String) {
    // Ya no hay verificacion de tipo, todos los usuarios pueden usar esta funcionalidad
    // Esta Activity esta deprecada, se usa HomeActivity en su lugar
    // Se mantiene solo para compatibilidad
}
```

### Funcion que carga los datos del usuario desde cache local

```kotlin
private fun mostrarDatosIniciales() {
    val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
    val nombreCacheado = prefs.getString("user_name_$uid", null)
    val saldoCacheado = prefs.getFloat("user_balance_$uid", -1f)
    
    viewModel?.updateNombre(nombreCacheado ?: "")
    if (saldoCacheado >= 0) {
        viewModel?.updateSaldo(saldoCacheado.toDouble())
    }
}
```

### Funcion que inicializa el adaptador NFC del dispositivo

```kotlin
private fun setupNFC() {
    nfcAdapter = NfcAdapter.getDefaultAdapter(this)
    if (nfcAdapter == null) {
        Log.e("NFC_DEBUG", "NFC no disponible en este dispositivo")
        viewModel?.showMessage(getString(com.example.safepayment.R.string.nfc_no_disponible))
    } else {
        Log.d("NFC_DEBUG", "NFC adapter inicializado correctamente. Habilitado: ${nfcAdapter?.isEnabled}")
    }
}
```

### Funcion que activa el modo LECTOR del dispositivo para leer otros dispositivos NFC

```kotlin
private fun startNfcReaderMode() {
    // Verificar si el lector ya esta activo
    if (isReading) {
        Log.w("NFC_DEBUG", "El lector NFC ya está activo, ignorando nueva activación")
        return
    }
    
    val adapter = nfcAdapter
    if (adapter == null) {
        Log.e("NFC_DEBUG", "NFC adapter es null")
        viewModel?.showMessage("Este dispositivo no tiene NFC")
        return
    }
    
    // Verificar que NFC este habilitado
    if (!adapter.isEnabled) {
        Log.e("NFC_DEBUG", "NFC no está habilitado")
        viewModel?.showMessage("Activa NFC en la configuración")
        return
    }
    
    Log.d("NFC_DEBUG", "Activando modo lector NFC...")
    viewModel?.updateStatus("Acerca el teléfono del pasajero")
    
    // Activar el modo lector con callback
    adapter.enableReaderMode(
        this,
        { tag ->
            Log.d("NFC_DEBUG", "Tag detectada: $tag")
            handleTagDiscovered(tag)
        },
        NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
        null
    )
    
    isReading = true
    viewModel?.updateIsReading(true)
    Log.d("NFC_DEBUG", "Modo lector activado. Esperando tag...")
}
```

### Funcion que desactiva el modo LECTOR del dispositivo

```kotlin
private fun stopNfcReaderMode() {
    Log.d("NFC_DEBUG", "Desactivando modo lector NFC")
    nfcAdapter?.disableReaderMode(this)
    isReading = false
    viewModel?.updateIsReading(false)
}
```

### Funcion que se ejecuta cuando se detecta una tag NFC

```kotlin
private fun handleTagDiscovered(tag: Tag) {
    Log.d("NFC_DEBUG", "handleTagDiscovered llamado")
    
    // Verificar si ya hay una transaccion en proceso
    if (isProcessingPayment) {
        Log.w("NFC_DEBUG", "Se ignoró esta Tag porque ya hay un cobro en proceso")
        return
    }
    
    var isoDep: IsoDep? = null
    
    try {
        // Obtener instancia de IsoDep
        isoDep = IsoDep.get(tag)
        if (isoDep == null) {
            Log.e("NFC_DEBUG", "La Tag no soporta IsoDep")
            viewModel?.showMessage("La tarjeta no es compatible")
            return
        }
        
        Log.d("NFC_DEBUG", "Conectando con IsoDep...")
        isoDep.connect()
        isoDep.timeout = 5000
        
        // Construir y enviar comando SELECT APDU
        val selectApdu = buildSelectApdu()
        Log.d("NFC_DEBUG", "SELECT APDU: ${selectApdu.toHexString()}")
        
        val response = isoDep.transceive(selectApdu)
        Log.d("NFC_DEBUG", "Respuesta recibida: ${response.toHexString()}")
        
        // Verificar que la respuesta tenga al menos 2 bytes
        if (response.size < 2) {
            Log.e("NFC_DEBUG", "Respuesta APDU demasiado corta")
            viewModel?.showMessage("Error NFC: respuesta inválida")
            return
        }
        
        // Extraer Status Words
        val sw1 = response[response.size - 2]
        val sw2 = response[response.size - 1]
        val sw1Int = sw1.toInt() and 0xFF
        val sw2Int = sw2.toInt() and 0xFF
        
        // Si SW1 = 0x90 y SW2 = 0x00, la operacion fue exitosa
        if (sw1Int == 0x90 && sw2Int == 0x00) {
            // Extraer el UID del resto de los bytes
            val uidBytes = response.copyOfRange(0, response.size - 2)
            val uid = String(uidBytes, Charsets.UTF_8)
            Log.d("NFC_DEBUG", "UID del pasajero extraído: $uid")
            
            // Verificar cooldown
            val now = System.currentTimeMillis()
            if (uid == lastChargedUid && (now - lastChargedTime) < COOLDOWN_COBRO_MS) {
                Log.w("NFC_DEBUG", "Se ignoró este UID porque fue cobrado hace muy poco")
                viewModel?.showMessage("Ya se cobró a este pasajero hace un momento")
                return
            }
            
            // Actualizar UID y tiempo del ultimo cobro
            lastChargedUid = uid
            lastChargedTime = now
            
            stopNfcReaderMode()
            isProcessingPayment = true
            viewModel?.updateStatus("Procesando cobro...")
            viewModel?.updateIsLoading(true)
            
            Log.d("NFC_DEBUG", "Iniciando procesarCobro para UID: $uid")
            procesarCobro(uid)
        } else {
            Log.e("NFC_DEBUG", "Status Word indica error")
            viewModel?.showMessage("Error NFC: la tarjeta no respondió correctamente")
        }
    } catch (e: TagLostException) {
        Log.e("NFC_DEBUG", "Tag perdida durante la transacción", e)
        viewModel?.showMessage("Se perdió la conexión NFC. Vuelve a intentar.")
    } catch (e: SecurityException) {
        Log.e("NFC_DEBUG", "Tag out of date / sin permiso", e)
        viewModel?.showMessage("Tag caducada. Acerca de nuevo el teléfono")
    } catch (e: IOException) {
        Log.e("NFC_DEBUG", "Error de IO en NFC", e)
        viewModel?.showMessage("Error de comunicación NFC. Intenta de nuevo")
    } catch (e: Exception) {
        Log.e("NFC_DEBUG", "Excepción en handleTagDiscovered", e)
        viewModel?.showMessage("Error inesperado en la lectura NFC.")
    } finally {
        // Siempre cerrar la conexion IsoDep
        try {
            isoDep?.close()
        } catch (e: Exception) {
            Log.e("NFC_DEBUG", "Error cerrando IsoDep", e)
        }
    }
}
```

### Funcion que construye el comando SELECT APDU

```kotlin
private fun buildSelectApdu(): ByteArray {
    return byteArrayOf(
        0x00, 0xA4.toByte(), 0x04, 0x00, 0x06,
        0xF0.toByte(), 0xBA.toByte(), 0xBE.toByte(), 0xCA.toByte(), 0xFE.toByte(), 0x01.toByte(),
        0x00
    )
}
```

### Funcion de extension que convierte un ByteArray a representacion hexadecimal

```kotlin
private fun ByteArray.toHexString(): String {
    return this.joinToString(" ") { String.format("%02X", it) }
}
```

### Funcion que procesa un cobro desde el pasajero hacia el cobrador

```kotlin
private fun procesarCobro(uidPasajero: String) {
    // Validar que el UID no este vacio
    if (uidPasajero.isBlank()) {
        viewModel?.showMessage("Error: UID del pasajero inválido")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    val uidCobrador = auth.currentUser?.uid
    if (uidCobrador == null) {
        viewModel?.showMessage("Error: cobrador no autenticado")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    // Verificar que no se este cobrando a uno mismo
    if (uidPasajero == uidCobrador) {
        viewModel?.showMessage("No puedes cobrarte a ti mismo")
        isProcessingPayment = false
        viewModel?.updateIsLoading(false)
        reactivarLectorSiAutoCobro()
        return
    }
    
    viewModel?.updateIsLoading(true)
    viewModel?.updateStatus("Procesando cobro...")
    
    // Obtener referencias a los documentos de Firestore
    val pasajeroRef = db.collection("usuarios").document(uidPasajero)
    val cobradorRef = db.collection("usuarios").document(uidCobrador)
    val transaccionesRef = db.collection("transacciones")
    
    lifecycleScope.launch {
        try {
            // Ejecutar transaccion atomica con timeout
            withTimeout(TIMEOUT_TRANSACCION_MS) {
                withContext(Dispatchers.IO) {
                    db.runTransaction { tx ->
                        // Leer documento del pasajero
                        val pasajeroSnap = tx.get(pasajeroRef)
                        if (!pasajeroSnap.exists()) {
                            throw Exception("Usuario destino no encontrado")
                        }
                        
                        // Leer documento del cobrador
                        val cobradorSnap = tx.get(cobradorRef)
                        if (!cobradorSnap.exists()) {
                            throw Exception("Usuario origen no encontrado")
                        }
                        
                        // Obtener saldos actuales
                        val saldoPasajero = pasajeroSnap.getDouble("balance_simulado") ?: 0.0
                        val saldoCobrador = cobradorSnap.getDouble("balance_simulado") ?: 0.0
                        
                        // Verificar que el pasajero tenga saldo suficiente
                        if (saldoPasajero < MONTO_COBRO) {
                            throw SaldoInsuficienteException()
                        }
                        
                        // Restar monto del saldo del pasajero
                        tx.update(pasajeroRef, "balance_simulado", saldoPasajero - MONTO_COBRO)
                        // Sumar monto al saldo del cobrador
                        tx.update(cobradorRef, "balance_simulado", saldoCobrador + MONTO_COBRO)
                        
                        // Crear nuevo documento de transaccion
                        val nuevaTransaccionRef = transaccionesRef.document()
                        val dataTransaccion = hashMapOf(
                            "id" to nuevaTransaccionRef.id,
                            "pasajero_uid" to uidPasajero,
                            "cobrador_uid" to uidCobrador,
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
            
            // Si NO está en modo autocobro, detener el lector
            if (!autoCobroEnabled) {
                stopNfcReaderMode()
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
            viewModel?.showMessage("Saldo insuficiente del pasajero")
        } catch (e: Exception) {
            if (isFinishing || isDestroyed) return@launch
            Log.e("FIRESTORE_DEBUG", "Error en procesarCobro", e)
            viewModel?.updateStatus("Error procesando el cobro")
            viewModel?.showMessage("Error: ${e.message ?: "Error procesando el cobro"}")
        } finally {
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            
            // Si está en autocobro, reactivar el lector
            if (autoCobroEnabled && !isFinishing && !isDestroyed) {
                viewModel?.updateStatus("Listo para el siguiente pasajero")
                startNfcReaderMode()
            }
        }
    }
}
```

### Funcion auxiliar que reactiva el lector NFC si el modo autocobro esta activo

```kotlin
private fun reactivarLectorSiAutoCobro() {
    if (autoCobroEnabled && !isFinishing && !isDestroyed) {
        viewModel?.updateStatus("Error. Listo para el siguiente pasajero")
        startNfcReaderMode()
    }
}
```

### Funcion que configura un listener de Firestore para obtener los datos del usuario en tiempo real

```kotlin
private fun cargarDatosUsuario() {
    val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
    listenerRegistration?.remove()
    listenerRegistration = repository.obtenerUsuarioEnTiempoReal(uid) { usuario ->
        if (usuario != null) {
            viewModel?.updateNombre(usuario.nombre)
            viewModel?.updateSaldo(usuario.balance_simulado)
            
            val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return@obtenerUsuarioEnTiempoReal
            prefs.edit()
                .putString("user_name_$uid", usuario.nombre)
                .putFloat("user_balance_$uid", usuario.balance_simulado.toFloat())
                .apply()
        }
    }
}
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se pausa

```kotlin
override fun onPause() {
    super.onPause()
    if (isReading) {
        stopNfcReaderMode()
    }
}
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se destruye

```kotlin
override fun onDestroy() {
    super.onDestroy()
    // Remover listener de Firestore para evitar memory leaks
    listenerRegistration?.remove()
    listenerRegistration = null
    if (isReading) {
        stopNfcReaderMode()
    }
    isProcessingPayment = false
}
```

## INTERFAZ GRAFICA - CobradorHomeScreen

CobradorHomeScreen es una funcion Composable que define la interfaz de usuario para cobradores. Incluye botones para cobrar, ver saldo, ver historial, activar/desactivar autocobro, y cerrar sesion. Muestra el saldo disponible y el estado actual de las operaciones.


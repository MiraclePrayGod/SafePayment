package com.example.safepayment.ui.home

import android.content.Intent
import android.content.SharedPreferences
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.TagLostException
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.ui.components.NoInternetScreen
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity
import com.example.safepayment.ui.login.WelcomeActivity
import com.example.safepayment.ui.saldo.UsuarioSaldoActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.ui.utils.*
import com.example.safepayment.util.CurrentUserHolder
import com.example.safepayment.util.NetworkMonitor
import com.example.safepayment.util.SaldoInsuficienteException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import java.io.IOException

class HomeActivity : ComponentActivity() {
    companion object {
        private const val MONTO_COBRO = 1.0  // Monto fijo para cobrar
        private const val COOLDOWN_MS = 3000L
        private const val TIMEOUT_TRANSACCION_MS = 15000L
    }
    
    private var nfcAdapter: NfcAdapter? = null
    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private lateinit var prefs: SharedPreferences
    private var listenerRegistration: ListenerRegistration? = null
    private var isReading = false
    private var isProcessingPayment = false
    private var autoCobroEnabled = false
    private var modoPago = false  // true = pagar, false = cobrar
    private var lastChargedUid: String? = null
    private var lastChargedTime: Long = 0L
    private var viewModel: HomeViewModel? = null
    private var networkMonitor: NetworkMonitor? = null
    private var timeoutHandler: android.os.Handler? = null
    private var timeoutRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, com.example.safepayment.ui.login.LoginFormActivity::class.java))
            finish()
            return
        }
        
        if (CurrentUserHolder.uid == null) {
            CurrentUserHolder.uid = currentUser.uid
            prefs.edit().putString("uid", currentUser.uid).apply()
        }
        
        // HCE desactivado por defecto (por seguridad)
        // Solo se activa cuando el usuario explícitamente presiona "Cobrar"
        prefs.edit().putBoolean("hce_active", false).apply()
        viewModel?.updateHceActive(false)
        timeoutHandler = android.os.Handler(android.os.Looper.getMainLooper())
        
        // Asegurar que el lector NFC también esté desactivado al iniciar
        if (isReading) {
            stopNfcReaderMode()
        }
        
        setupNFC()
        networkMonitor = NetworkMonitor(this)
        
        setContent {
            SafePaymentTheme {
                val vm: HomeViewModel = viewModel(
                    factory = HomeViewModelFactory(repository, auth, prefs)
                )
                viewModel = vm
                
                val networkState by networkMonitor?.isConnected?.observeAsState(initial = networkMonitor?.hasInternetConnection() ?: true) 
                    ?: remember { mutableStateOf(true) }
                val hasConnection = networkState ?: true
                
                if (!hasConnection) {
                    NoInternetScreen(
                        onRetry = {
                            // Verificar nuevamente la conexión
                            if (networkMonitor?.hasInternetConnection() == true) {
                                // La conexión se restauró, el observer actualizará el estado
                            }
                        }
                    )
                } else {
                    HomeScreen(
                    viewModel = vm,
                    onCobrarClick = {
                        modoPago = false
                        // Limpiar el monto del modo pago anterior
                        vm.updateMontoPago("")
                        // Asegurar que autocobro esté desactivado para un cobro único
                        if (autoCobroEnabled) {
                            autoCobroEnabled = false
                            vm.updateAutoCobroEnabled(false)
                        }
                        val currentHceState = prefs.getBoolean("hce_active", false)
                        if (currentHceState || vm.uiState.value.showCancelCobrar) {
                            // Cancelar: desactivar HCE (modo TARJETA)
                            prefs.edit().putBoolean("hce_active", false).apply()
                            vm.updateHceActive(false)
                            vm.updateShowCancelCobrar(false)
                            if (isReading) {
                                stopNfcReaderMode()
                            }
                            vm.updateStatus("Modo TARJETA cancelado")
                        } else {
                            // Activar modo TARJETA (HCE): desactivar lector si está activo
                            if (isReading) {
                                stopNfcReaderMode()
                            }
                            prefs.edit().putBoolean("hce_active", true).apply()
                            vm.updateHceActive(true)
                            vm.updateShowCancelCobrar(false)  // Resetear el contador
                            isProcessingPayment = false
                            vm.updateStatus("Modo TARJETA activo. Listo para ser leído y recibir cobro")
                        }
                    },
                    onPagarClick = {
                        // Solo activar el lector si hay un monto válido
                        val montoStr = vm.uiState.value.montoPago
                        val monto = montoStr.toDoubleOrNull()
                        
                        Log.d("NFC_DEBUG", "onPagarClick llamado. montoStr=$montoStr, monto=$monto")
                        
                        if (monto != null && monto > 0 && monto <= 10000.0 && !monto.isNaN() && !monto.isInfinite()) {
                            modoPago = true
                            Log.d("NFC_DEBUG", "Modo pago activado. Monto: $monto")
                            // Activar modo LECTOR: desactivar HCE porque estamos leyendo, no respondiendo
                            prefs.edit().putBoolean("hce_active", false).apply()
                            vm.updateHceActive(false)
                            if (isReading) {
                                Log.d("NFC_DEBUG", "Lector ya está activo")
                                // Ya está en modo LECTOR, solo actualizar el estado
                                isProcessingPayment = false
                                val montoStr = vm.uiState.value.montoPago
                                vm.updateStatus("Modo LECTOR activo. Acerca el teléfono para pagar S/ $montoStr")
                                vm.updateShowCancelPagar(true)  // Mostrar botón CANCELAR
                            } else {
                                isProcessingPayment = false
                                startNfcReaderMode()
                            }
                        } else {
                            Log.e("NFC_DEBUG", "Monto inválido: $montoStr")
                            vm.showMessage("Debes ingresar un monto válido antes de pagar")
                        }
                    },
                    onCancelarPagarClick = {
                        vm.updateShowCancelPagar(false)
                        if (isReading) {
                            stopNfcReaderMode()
                        }
                        vm.updateMontoPago("")
                        modoPago = false
                        vm.updateStatus("Pago cancelado")
                    },
                    onVerSaldoClick = {
                        startActivity(Intent(this, UsuarioSaldoActivity::class.java))
                    },
                    onVerHistorialClick = {
                        startActivity(Intent(this, HistorialTransaccionesActivity::class.java))
                    },
                    onToggleAutoCobro = {
                        autoCobroEnabled = !autoCobroEnabled
                        vm.updateAutoCobroEnabled(autoCobroEnabled)
                        if (autoCobroEnabled) {
                            modoPago = false
                            // Activar modo LECTOR para autocobro (desactivar HCE porque estamos leyendo)
                            prefs.edit().putBoolean("hce_active", false).apply()
                            vm.updateHceActive(false)
                            vm.updateStatus("Modo autocobro activo. Acerquen sus teléfonos uno por uno.")
                            vm.showMessage("Modo autocobro activado")
                            startNfcReaderMode()
                        } else {
                            // Desactivar lector y mantener HCE desactivado (por defecto)
                            prefs.edit().putBoolean("hce_active", false).apply()
                            vm.updateHceActive(false)
                            vm.updateShowCancelCobrar(false)
                            vm.updateShowCancelPagar(false)
                            vm.updateStatus("Modo autocobro desactivado")
                            vm.showMessage("Modo autocobro desactivado")
                            stopNfcReaderMode()
                            lastChargedUid = null
                            lastChargedTime = 0L
                        }
                    },
                    onCerrarSesionClick = {
                        if (isReading) {
                            stopNfcReaderMode()
                        }
                        // Desactivar HCE al cerrar sesión
                        prefs.edit().putBoolean("hce_active", false).apply()
                        vm.updateHceActive(false)
                        auth.signOut()
                        CurrentUserHolder.uid = null
                        prefs.edit().clear().apply()
                        startActivity(Intent(this, WelcomeActivity::class.java))
                        finish()
                    }
                    )
                }
            }
        }
        
        mostrarDatosIniciales()
        cargarDatosUsuario()
    }
    
    private fun mostrarDatosIniciales() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        val nombreCacheado = prefs.getString("user_name_$uid", null)
        val saldoCacheado = prefs.getFloat("user_balance_$uid", -1f)
        
        viewModel?.updateNombre(nombreCacheado ?: "")
        if (saldoCacheado >= 0) {
            viewModel?.updateSaldo(saldoCacheado.toDouble())
        }
    }
    
    private fun setupNFC() {
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            Log.e("NFC_DEBUG", "NFC no disponible en este dispositivo")
            viewModel?.showMessage(getString(com.example.safepayment.R.string.nfc_no_disponible))
        } else {
            Log.d("NFC_DEBUG", "NFC adapter inicializado correctamente. Habilitado: ${nfcAdapter?.isEnabled}")
        }
    }
    
    private fun startNfcReaderMode() {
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
        
        if (!adapter.isEnabled) {
            Log.e("NFC_DEBUG", "NFC no está habilitado")
            viewModel?.showMessage("Activa NFC en la configuración")
            return
        }
        
        Log.d("NFC_DEBUG", "Activando modo lector NFC... modoPago=$modoPago")
        val mensaje = if (modoPago) {
            val montoStr = viewModel?.uiState?.value?.montoPago ?: ""
            "Modo LECTOR activo. Acerca el teléfono para pagar S/ $montoStr"
        } else {
            "Modo LECTOR activo. Acerca el teléfono del pasajero para cobrar"
        }
        viewModel?.updateStatus(mensaje)
        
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
            viewModel?.updateShowCancelPagar(true)  // Mostrar botón CANCELAR cuando se activa modo pago
            startTimeout()
        }
    }
    
    private fun startTimeout() {
        cancelTimeout()
        timeoutRunnable = Runnable {
            if (isReading && modoPago && !isProcessingPayment && !isFinishing && !isDestroyed) {
                viewModel?.showMessage("El dispositivo receptor debe activar el modo 'Cobrar' para recibir el pago")
                viewModel?.updateStatus("Esperando que el otro dispositivo active el modo Cobrar...")
            }
        }
        timeoutHandler?.postDelayed(timeoutRunnable!!, 9000L)
    }
    
    private fun cancelTimeout() {
        timeoutRunnable?.let {
            timeoutHandler?.removeCallbacks(it)
            timeoutRunnable = null
        }
    }
    
    private fun stopNfcReaderMode() {
        Log.d("NFC_DEBUG", "Desactivando modo lector NFC")
        cancelTimeout()
        nfcAdapter?.disableReaderMode(this)
        isReading = false
        viewModel?.updateIsReading(false)
        viewModel?.updateShowCancelPagar(false)  // Resetear el estado de cancelar
    }
    
    private fun handleTagDiscovered(tag: Tag) {
        Log.d("NFC_DEBUG", "handleTagDiscovered llamado")
        
        if (isProcessingPayment) {
            Log.w("NFC_DEBUG", "Se ignoró esta Tag porque ya hay un cobro en proceso")
            return
        }
        
        var isoDep: IsoDep? = null
        
        try {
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
            // Reducir timeout para verificar más rápido si tiene HCE activo
            isoDep.timeout = if (autoCobroEnabled) 2000 else 5000
            
            val selectApdu = buildSelectApdu()
            Log.d("NFC_DEBUG", "SELECT APDU: ${selectApdu.toHexString()}, modoPago=$modoPago")
            
            val response = isoDep.transceive(selectApdu)
            Log.d("NFC_DEBUG", "Respuesta recibida: ${response.toHexString()}, tamaño=${response.size}, modoPago=$modoPago")
            
            if (response.size < 2) {
                Log.e("NFC_DEBUG", "Respuesta APDU demasiado corta")
                viewModel?.showMessage("Error NFC: respuesta inválida")
                return
            }
            
            val sw1 = response[response.size - 2]
            val sw2 = response[response.size - 1]
            val sw1Int = sw1.toInt() and 0xFF
            val sw2Int = sw2.toInt() and 0xFF
            
            if (sw1Int == 0x90 && sw2Int == 0x00) {
                val uidBytes = response.copyOfRange(0, response.size - 2)
                val uid = String(uidBytes, Charsets.UTF_8)
                Log.d("NFC_DEBUG", "UID extraído: $uid")
                
                val now = System.currentTimeMillis()
                if (uid == lastChargedUid && (now - lastChargedTime) < COOLDOWN_MS) {
                    Log.w("NFC_DEBUG", "Se ignoró este UID porque fue usado hace muy poco")
                    viewModel?.showMessage("Ya se procesó a este usuario hace un momento")
                    return
                }
                
                lastChargedUid = uid
                lastChargedTime = now
                
                stopNfcReaderMode()
                isProcessingPayment = true
                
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
                if (sw1Int == 0x6A && sw2Int == 0x82) {
                    // Error 6A 82 = File not found / HCE no activo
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
            try {
                isoDep?.close()
            } catch (e: Exception) {
                Log.e("NFC_DEBUG", "Error cerrando IsoDep", e)
            }
        }
    }
    
    private fun buildSelectApdu(): ByteArray {
        // SELECT APDU: CLA=00, INS=A4, P1=04, P2=00, Lc=06, Data=F0BABECAFE01
        // Formato correcto sin byte extra al final
        return byteArrayOf(
            0x00, 0xA4.toByte(), 0x04, 0x00, 0x06,
            0xF0.toByte(), 0xBA.toByte(), 0xBE.toByte(), 0xCA.toByte(), 0xFE.toByte(), 0x01.toByte()
        )
    }
    
    private fun ByteArray.toHexString(): String {
        return this.joinToString(" ") { String.format("%02X", it) }
    }
    
    private fun procesarCobro(uidDestino: String) {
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
        
        if (uidDestino == uidOrigen) {
            viewModel?.showMessage("No puedes cobrarte a ti mismo")
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            reactivarLectorSiAutoCobro()
            return
        }
        
        // Validar conexión a internet
        if (networkMonitor?.hasInternetConnection() != true) {
            viewModel?.showMessage("No hay conexión a Internet. Verifica tu conexión e intenta nuevamente.")
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            reactivarLectorSiAutoCobro()
            return
        }
        
        viewModel?.updateIsLoading(true)
        viewModel?.updateStatus("Procesando cobro...")
        
        val destinoRef = db.collection("usuarios").document(uidDestino)
        val origenRef = db.collection("usuarios").document(uidOrigen)
        val transaccionesRef = db.collection("transacciones")
        
        lifecycleScope.launch {
            try {
                withTimeout(TIMEOUT_TRANSACCION_MS) {
                    withContext(Dispatchers.IO) {
                        db.runTransaction { tx ->
                            val destinoSnap = tx.get(destinoRef)
                            if (!destinoSnap.exists()) {
                                throw Exception("Usuario destino no encontrado")
                            }
                            
                            val origenSnap = tx.get(origenRef)
                            if (!origenSnap.exists()) {
                                throw Exception("Usuario origen no encontrado")
                            }
                            
                            val saldoDestino = destinoSnap.getDouble("balance_simulado") ?: 0.0
                            val saldoOrigen = origenSnap.getDouble("balance_simulado") ?: 0.0
                            
                            if (saldoDestino < MONTO_COBRO) {
                                throw SaldoInsuficienteException()
                            }
                            
                            tx.update(destinoRef, "balance_simulado", saldoDestino - MONTO_COBRO)
                            tx.update(origenRef, "balance_simulado", saldoOrigen + MONTO_COBRO)
                            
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
    
    private fun procesarPago(uidDestino: String, monto: Double) {
        if (uidDestino.isBlank()) {
            viewModel?.showMessage("Error: UID inválido")
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            // Desactivar HCE en caso de error
            prefs.edit().putBoolean("hce_active", false).apply()
            return
        }
        
        if (monto <= 0 || monto.isNaN() || monto.isInfinite()) {
            viewModel?.showMessage("Error: el monto debe ser un valor válido mayor a 0")
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            // Desactivar HCE en caso de error
            prefs.edit().putBoolean("hce_active", false).apply()
            return
        }
        
        // Validar monto máximo (por ejemplo, 10000 soles)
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
        
        if (uidDestino == uidOrigen) {
            viewModel?.showMessage("No puedes pagarte a ti mismo")
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            // Desactivar HCE en caso de error
            prefs.edit().putBoolean("hce_active", false).apply()
            return
        }
        
        // Validar conexión a internet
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
        
        val destinoRef = db.collection("usuarios").document(uidDestino)
        val origenRef = db.collection("usuarios").document(uidOrigen)
        val transaccionesRef = db.collection("transacciones")
        
        lifecycleScope.launch {
            try {
                withTimeout(TIMEOUT_TRANSACCION_MS) {
                    withContext(Dispatchers.IO) {
                        db.runTransaction { tx ->
                            val destinoSnap = tx.get(destinoRef)
                            if (!destinoSnap.exists()) {
                                throw Exception("Usuario destino no encontrado")
                            }
                            
                            val origenSnap = tx.get(origenRef)
                            if (!origenSnap.exists()) {
                                throw Exception("Usuario origen no encontrado")
                            }
                            
                            val saldoOrigen = origenSnap.getDouble("balance_simulado") ?: 0.0
                            val saldoDestino = destinoSnap.getDouble("balance_simulado") ?: 0.0
                            
                            if (saldoOrigen < monto) {
                                throw SaldoInsuficienteException()
                            }
                            
                            tx.update(origenRef, "balance_simulado", saldoOrigen - monto)
                            tx.update(destinoRef, "balance_simulado", saldoDestino + monto)
                            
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
    
    override fun onPause() {
        super.onPause()
        cancelTimeout()
        if (isReading) {
            stopNfcReaderMode()
        }
        // NO desactivar HCE en onPause si está activo, solo en onDestroy
        // Esto permite que HCE siga funcionando cuando la app está en segundo plano
    }
    
    override fun onDestroy() {
        super.onDestroy()
        cancelTimeout()
        timeoutHandler = null
        listenerRegistration?.remove()
        listenerRegistration = null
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
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onCobrarClick: () -> Unit,
    onPagarClick: () -> Unit,
    onCancelarPagarClick: () -> Unit,
    onVerSaldoClick: () -> Unit,
    onVerHistorialClick: () -> Unit,
    onToggleAutoCobro: () -> Unit,
    onCerrarSesionClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showMontoDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }
    
    // Cambiar texto a "CANCELAR" después de 3 segundos si está activo
    LaunchedEffect(uiState.isHceActive) {
        if (uiState.isHceActive) {
            kotlinx.coroutines.delay(3000)
            if (uiState.isHceActive) {
                viewModel.updateShowCancelCobrar(true)
            }
        } else {
            viewModel.updateShowCancelCobrar(false)
        }
    }
    
    LaunchedEffect(uiState.isReading, uiState.autoCobroEnabled) {
        if (uiState.isReading && !uiState.autoCobroEnabled) {
            kotlinx.coroutines.delay(3000)
            if (uiState.isReading && !uiState.autoCobroEnabled) {
                viewModel.updateShowCancelPagar(true)
            }
        } else {
            viewModel.updateShowCancelPagar(false)
        }
    }
    
    val screenSize = getScreenSize()
    val padding = responsivePadding(24.dp)
    val scrollState = rememberScrollState()
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(padding)
        ) {
            Text(
                text = "Bienvenido",
                color = TextPrimary,
                fontSize = responsiveFontSize(24.sp),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    top = responsiveSpacing(16.dp),
                    bottom = responsiveSpacing(8.dp)
                )
            )
            
            Text(
                text = uiState.nombre,
                color = TextSecondary,
                fontSize = responsiveFontSize(16.sp),
                modifier = Modifier.padding(bottom = responsiveSpacing(32.dp))
            )
            
            // Tarjeta de saldo mejorada
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(32.dp)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(responsivePadding(24.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Etiqueta "Saldo Disponible" con icono ORBIT
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = responsiveSpacing(8.dp))
                        ) {
                            Text(
                                text = "🌐",
                                fontSize = responsiveFontSize(16.sp),
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(
                                text = "Saldo Disponible",
                                color = TextSecondary,
                                fontSize = responsiveFontSize(13.sp),
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }
                        
                        // Monto principal - más destacado
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "S/",
                                fontSize = responsiveFontSize(28.sp),
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(
                                text = String.format("%.2f", uiState.saldo),
                                fontSize = responsiveFontSize(48.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = SuccessGreen,
                                letterSpacing = (-1).sp
                            )
                        }
                        
                        // Línea decorativa
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .padding(vertical = responsiveSpacing(12.dp)),
                            color = Divider,
                            thickness = 1.dp
                        )
                        
                        // Información adicional (opcional)
                        Text(
                            text = "Listo para realizar transacciones",
                            color = TextTertiary,
                            fontSize = responsiveFontSize(11.sp),
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
            
            // Botones de acción principales
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(16.dp)),
                horizontalArrangement = Arrangement.spacedBy(responsiveSpacing(12.dp))
            ) {
                Button(
                    onClick = onCobrarClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(responsiveSpacing(64.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isHceActive) SuccessGreenLight else ButtonPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isLoading
                ) {
                    if (uiState.isLoading && !uiState.autoCobroEnabled) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(responsiveSpacing(24.dp)),
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (uiState.showCancelCobrar) "CANCELAR" else "COBRAR",
                            fontSize = responsiveFontSize(17.sp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Button(
                    onClick = {
                        if (uiState.showCancelPagar) {
                            onCancelarPagarClick()
                        } else {
                            showMontoDialog = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(responsiveSpacing(64.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isReading && !uiState.autoCobroEnabled) PrimaryBlueLight else 
                                       if (uiState.isHceActive) TextTertiary else PrimaryBlue,
                        contentColor = Color.White,
                        disabledContainerColor = TextTertiary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isLoading && !uiState.isHceActive
                ) {
                    Text(
                        text = if (uiState.showCancelPagar) "CANCELAR" else "PAGAR",
                        fontSize = responsiveFontSize(17.sp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Indicador de modo actual (LECTOR o TARJETA)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(16.dp)),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (uiState.isHceActive) SuccessGreen else 
                                    if (uiState.isReading) PrimaryBlue else BackgroundWhite
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(responsivePadding(16.dp)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.isHceActive) "Modo TARJETA (HCE)" else 
                                  if (uiState.isReading) "Modo LECTOR" else "Inactivo",
                            color = if (uiState.isHceActive || uiState.isReading) Color.White else TextPrimary,
                            fontSize = responsiveFontSize(16.sp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.estado,
                            color = if (uiState.isHceActive || uiState.isReading) Color.White.copy(alpha = 0.9f) else TextSecondary,
                            fontSize = responsiveFontSize(12.sp),
                            modifier = Modifier.padding(top = responsiveSpacing(4.dp))
                        )
                    }
                }
            }
            
            // Botón Mis Datos - estilo moderno y ligero (sin efecto)
            val misDatosInteractionSource = remember { MutableInteractionSource() }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(12.dp))
                    .clickable(
                        interactionSource = misDatosInteractionSource,
                        indication = null
                    ) { onVerSaldoClick() },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 2.dp  // Sin cambio de elevación al presionar
                ),
                border = BorderStroke(width = 1.dp, color = Divider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(responsiveSpacing(56.dp))
                        .padding(horizontal = responsivePadding(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Mis Datos",
                        fontSize = responsiveFontSize(16.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }
            }
            
            // Botón Ver Historial - estilo moderno y ligero (sin efecto)
            val historialInteractionSource = remember { MutableInteractionSource() }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(12.dp))
                    .clickable(
                        interactionSource = historialInteractionSource,
                        indication = null
                    ) { onVerHistorialClick() },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 2.dp  // Sin cambio de elevación al presionar
                ),
                border = BorderStroke(width = 1.dp, color = Divider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(responsiveSpacing(56.dp))
                        .padding(horizontal = responsivePadding(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Ver Historial",
                        fontSize = responsiveFontSize(16.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }
            }
            
            // Botón Autocobro - estilo moderno y ligero (SIN EFECTOS)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(12.dp))
                    .height(responsiveSpacing(56.dp))
                    .border(
                        width = 1.dp,
                        color = if (uiState.autoCobroEnabled) PrimaryBlueLight.copy(alpha = 0.5f) else Divider,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(
                        color = if (uiState.autoCobroEnabled) PrimaryBlueLight.copy(alpha = 0.15f) else BackgroundWhite,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggleAutoCobro() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.autoCobroEnabled) "Desactivar autocobro" else "Activar modo autocobro",
                    fontSize = responsiveFontSize(16.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = if (uiState.autoCobroEnabled) PrimaryBlueLight else PrimaryBlue
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            TextButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar Sesión", color = ErrorRed, fontSize = responsiveFontSize(14.sp))
            }
        }
    }
    
    // Diálogo para ingresar monto de pago
    if (showMontoDialog) {
        Dialog(onDismissRequest = { showMontoDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(responsivePadding(16.dp)),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier.padding(responsivePadding(28.dp))
                ) {
                    // Título mejorado
                    Text(
                        text = "Ingresar monto a pagar",
                        fontSize = responsiveFontSize(22.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryBlue,
                        letterSpacing = 0.3.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = responsiveSpacing(20.dp)),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    
                    var montoText by remember { mutableStateOf("") }
                    
                    // Campo de monto mejorado
                    OutlinedTextField(
                        value = montoText,
                        onValueChange = { newValue ->
                            // Filtrar solo dígitos y punto decimal
                            val filtered = newValue.filter { it.isDigit() || it == '.' }
                            
                            // Validar que solo haya un punto decimal
                            val dotCount = filtered.count { it == '.' }
                            if (dotCount <= 1) {
                                montoText = filtered
                            }
                        },
                        placeholder = {
                            Text(
                                "0.00",
                                fontSize = responsiveFontSize(20.sp),
                                color = TextTertiary,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                            )
                        },
                        label = { 
                            Text(
                                "Monto (S/)", 
                                fontSize = responsiveFontSize(15.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryBlue,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                            ) 
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = responsiveSpacing(8.dp)),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = responsiveFontSize(20.sp),
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = TextTertiary,
                            focusedLabelColor = PrimaryBlue,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        supportingText = {
                            val monto = montoText.toDoubleOrNull()
                            if (monto != null && montoText.isNotBlank()) {
                                when {
                                    monto <= 0 -> Text(
                                        "El monto debe ser mayor a 0", 
                                        color = ErrorRed, 
                                        fontSize = responsiveFontSize(13.sp),
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                                    )
                                    monto > 10000.0 -> Text(
                                        "Monto máximo: S/ 10,000.00", 
                                        color = ErrorRed, 
                                        fontSize = responsiveFontSize(13.sp),
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                                    )
                                    else -> Text(
                                        "Monto válido", 
                                        color = SuccessGreen, 
                                        fontSize = responsiveFontSize(13.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                                    )
                                }
                            }
                        }
                    )
                    
                    // Información de límite mejorada
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = responsiveSpacing(20.dp)),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = BackgroundGray)
                    ) {
                        Text(
                            text = "Monto máximo permitido: S/ 10,000.00",
                            color = TextSecondary,
                            fontSize = responsiveFontSize(13.sp),
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                            modifier = Modifier.padding(responsivePadding(12.dp)),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    
                    // Botones mejorados y responsive
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(responsiveSpacing(12.dp))
                    ) {
                        OutlinedButton(
                            onClick = { showMontoDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(responsiveSpacing(56.dp))
                                .defaultMinSize(minWidth = responsiveSpacing(100.dp)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TextSecondary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 2.dp,
                                color = TextTertiary
                            )
                        ) {
                            Text(
                                "Cancelar", 
                                fontSize = responsiveFontSize(14.sp),
                                fontWeight = FontWeight.Bold,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                        
                        Button(
                            onClick = {
                                val monto = montoText.toDoubleOrNull()
                                if (monto != null && monto > 0 && monto <= 10000.0 && !monto.isNaN() && !monto.isInfinite()) {
                                    // Guardar el monto en el ViewModel primero
                                    viewModel.updateMontoPago(montoText)
                                    showMontoDialog = false
                                    // Luego activar el modo pago y el lector NFC
                                    onPagarClick()
                                } else {
                                    // Mostrar mensaje de error si el monto no es válido
                                    android.widget.Toast.makeText(
                                        context,
                                        "Por favor, ingresa un monto válido (mayor a 0 y menor o igual a S/ 10,000.00)",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(responsiveSpacing(56.dp))
                                .defaultMinSize(minWidth = responsiveSpacing(100.dp)),
                            enabled = montoText.toDoubleOrNull()?.let { 
                                it > 0 && it <= 10000.0 && !it.isNaN() && !it.isInfinite() 
                            } ?: false,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryBlue,
                                contentColor = Color.White,
                                disabledContainerColor = TextTertiary,
                                disabledContentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 4.dp,
                                pressedElevation = 8.dp
                            )
                        ) {
                            Text(
                                "Pagar", 
                                fontSize = responsiveFontSize(14.sp),
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}


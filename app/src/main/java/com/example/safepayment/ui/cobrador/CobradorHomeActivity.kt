package com.example.safepayment.ui.cobrador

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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.data.models.Usuario
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity
import com.example.safepayment.ui.login.WelcomeActivity
import com.example.safepayment.ui.saldo.UsuarioSaldoActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.CurrentUserHolder
import com.example.safepayment.util.SaldoInsuficienteException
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

class CobradorHomeActivity : ComponentActivity() {
    companion object {
        private const val MONTO_COBRO = 1.0
        private const val COOLDOWN_COBRO_MS = 3000L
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
    private var lastChargedUid: String? = null
    private var lastChargedTime: Long = 0L
    private var viewModel: CobradorHomeViewModel? = null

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
        
        verificarTipoUsuario(currentUser.uid)
        setupNFC()
        
        setContent {
            SafePaymentTheme {
                val vm: CobradorHomeViewModel = viewModel(
                    factory = CobradorHomeViewModelFactory(repository, auth, prefs)
                )
                viewModel = vm
                
                CobradorHomeScreen(
                    viewModel = vm,
                    onCobrarClick = {
                        if (isReading) {
                            stopNfcReaderMode()
                        } else {
                            isProcessingPayment = false
                            startNfcReaderMode()
                        }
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
                            vm.updateStatus("Modo autocobro activo. Acerquen sus teléfonos uno por uno.")
                            vm.showMessage("Modo autocobro activado")
                            startNfcReaderMode()
                        } else {
                            vm.updateStatus("Modo autocobro desactivado.")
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
                        auth.signOut()
                        CurrentUserHolder.uid = null
                        prefs.edit().clear().apply()
                        startActivity(Intent(this, WelcomeActivity::class.java))
                        finish()
                    }
                )
            }
        }
        
        mostrarDatosIniciales()
        cargarDatosUsuario()
    }
    
    private fun verificarTipoUsuario(uid: String) {
        // Ya no hay verificación de tipo, todos los usuarios pueden usar esta funcionalidad
        // Esta Activity está deprecada, se usa HomeActivity en su lugar
        // Se mantiene solo para compatibilidad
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
        
        Log.d("NFC_DEBUG", "Activando modo lector NFC...")
        viewModel?.updateStatus("Acerca el teléfono del pasajero")
        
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
    
    private fun stopNfcReaderMode() {
        Log.d("NFC_DEBUG", "Desactivando modo lector NFC")
        nfcAdapter?.disableReaderMode(this)
        isReading = false
        viewModel?.updateIsReading(false)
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
                viewModel?.showMessage("La tarjeta no es compatible")
                return
            }
            
            Log.d("NFC_DEBUG", "Conectando con IsoDep...")
            isoDep.connect()
            isoDep.timeout = 5000
            
            val selectApdu = buildSelectApdu()
            Log.d("NFC_DEBUG", "SELECT APDU: ${selectApdu.toHexString()}")
            
            val response = isoDep.transceive(selectApdu)
            Log.d("NFC_DEBUG", "Respuesta recibida: ${response.toHexString()}")
            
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
                Log.d("NFC_DEBUG", "UID del pasajero extraído: $uid")
                
                val now = System.currentTimeMillis()
                if (uid == lastChargedUid && (now - lastChargedTime) < COOLDOWN_COBRO_MS) {
                    Log.w("NFC_DEBUG", "Se ignoró este UID porque fue cobrado hace muy poco")
                    viewModel?.showMessage("Ya se cobró a este pasajero hace un momento")
                    return
                }
                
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
            try {
                isoDep?.close()
            } catch (e: Exception) {
                Log.e("NFC_DEBUG", "Error cerrando IsoDep", e)
            }
        }
    }
    
    private fun buildSelectApdu(): ByteArray {
        return byteArrayOf(
            0x00, 0xA4.toByte(), 0x04, 0x00, 0x06,
            0xF0.toByte(), 0xBA.toByte(), 0xBE.toByte(), 0xCA.toByte(), 0xFE.toByte(), 0x01.toByte(),
            0x00
        )
    }
    
    private fun ByteArray.toHexString(): String {
        return this.joinToString(" ") { String.format("%02X", it) }
    }
    
    private fun procesarCobro(uidPasajero: String) {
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
        
        if (uidPasajero == uidCobrador) {
            viewModel?.showMessage("No puedes cobrarte a ti mismo")
            isProcessingPayment = false
            viewModel?.updateIsLoading(false)
            reactivarLectorSiAutoCobro()
            return
        }
        
        viewModel?.updateIsLoading(true)
        viewModel?.updateStatus("Procesando cobro...")
        
        val pasajeroRef = db.collection("usuarios").document(uidPasajero)
        val cobradorRef = db.collection("usuarios").document(uidCobrador)
        val transaccionesRef = db.collection("transacciones")
        
        lifecycleScope.launch {
            try {
                withTimeout(TIMEOUT_TRANSACCION_MS) {
                    withContext(Dispatchers.IO) {
                        db.runTransaction { tx ->
                            val pasajeroSnap = tx.get(pasajeroRef)
                            if (!pasajeroSnap.exists()) {
                                throw Exception("Usuario destino no encontrado")
                            }
                            
                            val cobradorSnap = tx.get(cobradorRef)
                            if (!cobradorSnap.exists()) {
                                throw Exception("Usuario origen no encontrado")
                            }
                            
                            val saldoPasajero = pasajeroSnap.getDouble("balance_simulado") ?: 0.0
                            val saldoCobrador = cobradorSnap.getDouble("balance_simulado") ?: 0.0
                            
                            if (saldoPasajero < MONTO_COBRO) {
                                throw SaldoInsuficienteException()
                            }
                            
                            tx.update(pasajeroRef, "balance_simulado", saldoPasajero - MONTO_COBRO)
                            tx.update(cobradorRef, "balance_simulado", saldoCobrador + MONTO_COBRO)
                            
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
                
                if (autoCobroEnabled && !isFinishing && !isDestroyed) {
                    viewModel?.updateStatus("Listo para el siguiente pasajero")
                    startNfcReaderMode()
                }
            }
        }
    }
    
    private fun reactivarLectorSiAutoCobro() {
        if (autoCobroEnabled && !isFinishing && !isDestroyed) {
            viewModel?.updateStatus("Error. Listo para el siguiente pasajero")
            startNfcReaderMode()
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
    
    override fun onPause() {
        super.onPause()
        if (isReading) {
            stopNfcReaderMode()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        listenerRegistration?.remove()
        listenerRegistration = null
        if (isReading) {
            stopNfcReaderMode()
        }
        isProcessingPayment = false
    }
}

@Composable
fun CobradorHomeScreen(
    viewModel: CobradorHomeViewModel,
    onCobrarClick: () -> Unit,
    onVerSaldoClick: () -> Unit,
    onVerHistorialClick: () -> Unit,
    onToggleAutoCobro: () -> Unit,
    onCerrarSesionClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                text = "Bienvenido",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            
            Text(
                text = uiState.nombre,
                color = TextSecondary,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Saldo Disponible",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "Saldo: S/ ${String.format("%.2f", uiState.saldo)}",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
            }
            
            Button(
                onClick = onCobrarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isReading) ErrorRed else ButtonPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Text(
                        text = if (uiState.isReading) "CANCELAR" else "COBRAR",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Text(
                    text = uiState.estado,
                    modifier = Modifier.padding(16.dp),
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            
            OutlinedButton(
                onClick = onVerSaldoClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Ver Saldo", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
            
            OutlinedButton(
                onClick = onVerHistorialClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Ver Historial", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
            
            OutlinedButton(
                onClick = onToggleAutoCobro,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (uiState.autoCobroEnabled) ErrorRed else PrimaryBlue
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (uiState.autoCobroEnabled) "Desactivar autocobro" else "Activar modo autocobro",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            TextButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar Sesión", color = ErrorRed, fontSize = 14.sp)
            }
        }
    }
}

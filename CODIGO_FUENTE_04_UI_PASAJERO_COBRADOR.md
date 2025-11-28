# CÓDIGO FUENTE - UI PASAJERO Y COBRADOR

## PasajeroHomeActivity.kt

Actividad para usuarios pasajeros que permite activar/desactivar el modo pago (HCE).

```kotlin
package com.example.safepayment.ui.pasajero

import android.content.Intent
import android.content.SharedPreferences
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity
import com.example.safepayment.ui.login.WelcomeActivity
import com.example.safepayment.ui.saldo.UsuarioSaldoActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth

class PasajeroHomeActivity : ComponentActivity() {
    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        
        // Verificar si el usuario está autenticado
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, com.example.safepayment.ui.login.LoginFormActivity::class.java))
            finish()
            return
        }
        
        // Actualizar CurrentUserHolder si no está seteado
        if (CurrentUserHolder.uid == null) {
            CurrentUserHolder.uid = currentUser.uid
            prefs.edit().putString("uid", currentUser.uid).apply()
        }
        
        setContent {
            SafePaymentTheme {
                val viewModel: PasajeroHomeViewModel = viewModel(
                    factory = PasajeroHomeViewModelFactory(repository, auth, prefs)
                )
                
                PasajeroHomeScreen(
                    viewModel = viewModel,
                    onVerSaldoClick = {
                        startActivity(Intent(this, UsuarioSaldoActivity::class.java))
                    },
                    onVerHistorialClick = {
                        startActivity(Intent(this, HistorialTransaccionesActivity::class.java))
                    },
                    onCerrarSesionClick = {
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
}

@Composable
fun PasajeroHomeScreen(
    viewModel: PasajeroHomeViewModel,
    onVerSaldoClick: () -> Unit,
    onVerHistorialClick: () -> Unit,
    onCerrarSesionClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Mostrar mensajes
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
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
            // Header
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
            
            // Card de Saldo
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
                        letterSpacing = 0.05.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "Saldo: S/ ${String.format("%.2f", uiState.saldo)}",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen,
                        letterSpacing = 0.02.sp
                    )
                }
            }
            
            // Botón Principal: Activar/Desactivar Pago
            Button(
                onClick = { viewModel.togglePago() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isPagoActivo) ErrorRed else SuccessGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = if (uiState.isPagoActivo) "DESACTIVAR PAGO" else "ACTIVAR PAGO",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Botones secundarios
            OutlinedButton(
                onClick = onVerSaldoClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Ver Saldo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            OutlinedButton(
                onClick = onVerHistorialClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Ver Historial",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Botón cerrar sesión
            TextButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Cerrar Sesión",
                    color = ErrorRed,
                    fontSize = 14.sp
                )
            }
        }
    }
}
```

## PasajeroHomeViewModel.kt

```kotlin
package com.example.safepayment.ui.pasajero

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.data.models.Usuario
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasajeroHomeUiState(
    val nombre: String = "",
    val saldo: Double = 0.0,
    val isPagoActivo: Boolean = false,
    val message: String? = null
)

class PasajeroHomeViewModel(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(
        PasajeroHomeUiState(
            isPagoActivo = prefs.getBoolean("hce_active", false)
        )
    )
    val uiState: StateFlow<PasajeroHomeUiState> = _uiState.asStateFlow()
    
    private var listenerRegistration: ListenerRegistration? = null
    
    init {
        cargarDatosIniciales()
        cargarDatosUsuario()
    }
    
    private fun cargarDatosIniciales() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        val nombreCacheado = prefs.getString("user_name_$uid", null)
        val saldoCacheado = prefs.getFloat("user_balance_$uid", -1f)
        
        _uiState.update { state ->
            state.copy(
                nombre = nombreCacheado ?: "",
                saldo = if (saldoCacheado >= 0) saldoCacheado.toDouble() else 0.0
            )
        }
    }
    
    private fun cargarDatosUsuario() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        
        // Remover listener anterior si existe
        listenerRegistration?.remove()
        
        // Crear nuevo listener
        listenerRegistration = repository.obtenerUsuarioEnTiempoReal(uid) { usuario ->
            if (usuario != null) {
                viewModelScope.launch {
                    actualizarUI(usuario)
                }
            }
        }
    }
    
    private fun actualizarUI(usuario: Usuario) {
        _uiState.update { state ->
            state.copy(
                nombre = usuario.nombre,
                saldo = usuario.balance_simulado
            )
        }
        
        // Guardar en caché
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        prefs.edit()
            .putString("user_name_$uid", usuario.nombre)
            .putFloat("user_balance_$uid", usuario.balance_simulado.toFloat())
            .apply()
    }
    
    fun togglePago() {
        val nuevoEstado = !_uiState.value.isPagoActivo
        prefs.edit().putBoolean("hce_active", nuevoEstado).apply()
        
        _uiState.update { it.copy(isPagoActivo = nuevoEstado) }
        
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid
        Log.d("HCE_DEBUG", "Botón HCE ${if (nuevoEstado) "ACTIVADO" else "DESACTIVADO"}. UID: $uid")
        
        val mensaje = if (nuevoEstado) {
            "Pago activado. Asegúrate de que SafePayment sea la app de pago predeterminada"
        } else {
            "Pago desactivado"
        }
        
        _uiState.update { it.copy(message = mensaje) }
    }
    
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}

class PasajeroHomeViewModelFactory(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PasajeroHomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PasajeroHomeViewModel(repository, auth, prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```

## CobradorHomeActivity.kt y CobradorHomeViewModel.kt

**Nota:** Estas actividades están deprecadas en favor de HomeActivity, pero se mantienen para compatibilidad. La funcionalidad principal de cobro se maneja ahora en HomeActivity.

El código es similar a PasajeroHomeActivity pero enfocado en cobrar a pasajeros usando el lector NFC.


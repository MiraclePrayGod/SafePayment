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

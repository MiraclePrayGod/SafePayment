package com.example.safepayment.ui.saldo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.ui.components.NoInternetScreen
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.NetworkMonitor
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import androidx.compose.runtime.livedata.observeAsState

class UsuarioSaldoActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var listenerRegistration: ListenerRegistration? = null
    private var networkMonitor: NetworkMonitor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val currentUser = auth.currentUser
        if (currentUser == null) {
            finish()
            return
        }
        
        networkMonitor = NetworkMonitor(this)
        
        setContent {
            SafePaymentTheme {
                val networkState by networkMonitor?.isConnected?.observeAsState(initial = networkMonitor?.hasInternetConnection() ?: true) 
                    ?: remember { mutableStateOf(true) }
                val hasConnection = networkState ?: true
                
                if (!hasConnection) {
                    NoInternetScreen()
                } else {
                    val viewModel: UsuarioSaldoViewModel = viewModel(
                        factory = UsuarioSaldoViewModelFactory(auth, db)
                    )
                    
                    UsuarioSaldoScreen(
                        viewModel = viewModel,
                        onVerHistorialClick = {
                            startActivity(Intent(this, HistorialTransaccionesActivity::class.java))
                        }
                    )
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        listenerRegistration?.remove()
        listenerRegistration = null
        networkMonitor?.unregister()
        networkMonitor = null
    }
}

@Composable
fun UsuarioSaldoScreen(
    viewModel: UsuarioSaldoViewModel,
    onVerHistorialClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        viewModel.cargarDatosUsuario()
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Título
            Text(
                text = "Mi Saldo",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.02.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
            )
            
            // Card Principal de Saldo
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Saldo disponible",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        letterSpacing = 0.05.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "S/ ${String.format("%.2f", uiState.saldo)}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
            
            // Card de Información del Usuario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Información de cuenta",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.05.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Text(
                        text = "Nombre: ${uiState.nombre}",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "Email: ${uiState.email}",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
            
            // Loading
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp)
                )
            }
            
            // Estado
            Text(
                text = uiState.estado,
                color = TextTertiary,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            // Divider
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 24.dp),
                color = Divider,
                thickness = 1.dp
            )
            
            // Botón Ver Historial
            Button(
                onClick = onVerHistorialClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = "Ver historial de transacciones",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

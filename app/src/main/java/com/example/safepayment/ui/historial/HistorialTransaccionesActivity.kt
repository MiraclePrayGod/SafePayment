package com.example.safepayment.ui.historial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.data.models.Transaccion
import com.example.safepayment.ui.components.NoInternetScreen
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.NetworkMonitor
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.livedata.observeAsState
import java.text.SimpleDateFormat
import java.util.*

class HistorialTransaccionesActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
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
                    val viewModel: HistorialTransaccionesViewModel = viewModel(
                        factory = HistorialTransaccionesViewModelFactory(auth, db)
                    )
                    
                    HistorialTransaccionesScreen(viewModel = viewModel)
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        networkMonitor?.unregister()
        networkMonitor = null
    }
}

@Composable
fun HistorialTransaccionesScreen(
    viewModel: HistorialTransaccionesViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        viewModel.cargarHistorial()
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
            // Título
            Text(
                text = "Historial de Transacciones",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.02.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )
            
            // Loading
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Lista de transacciones
                if (uiState.transacciones.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay transacciones aún",
                            color = TextTertiary,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.transacciones) { transaccion ->
                            TransaccionItem(
                                transaccion = transaccion,
                                currentUid = uiState.currentUid,
                                nombresUsuarios = uiState.nombresUsuarios
                            )
                        }
                    }
                }
            }
            
            // Estado
            Text(
                text = uiState.estado,
                color = TextTertiary,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun TransaccionItem(
    transaccion: Transaccion,
    currentUid: String,
    nombresUsuarios: Map<String, String>
) {
    val esCobrador = transaccion.cobrador_uid == currentUid
    val rol = if (esCobrador) "Cobraste a" else "Pagaste a"
    val otroUid = if (esCobrador) transaccion.pasajero_uid else transaccion.cobrador_uid
    
    val nombreUsuario = nombresUsuarios[otroUid] ?: otroUid.take(8) + "..."
    
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val fechaTexto = transaccion.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "-"
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$rol $nombreUsuario",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Text(
                        text = fechaTexto,
                        color = TextTertiary,
                        fontSize = 12.sp,
                        letterSpacing = 0.02.sp
                    )
                }
                
                Text(
                    text = String.format("S/ %.2f", transaccion.monto),
                    color = SuccessGreen,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.02.sp
                )
            }
            
            HorizontalDivider(
                color = Divider,
                thickness = 1.dp
            )
        }
    }
}

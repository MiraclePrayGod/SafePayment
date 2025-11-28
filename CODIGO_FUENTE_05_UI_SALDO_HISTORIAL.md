# CÓDIGO FUENTE - UI SALDO E HISTORIAL

## UsuarioSaldoActivity.kt

Actividad que muestra el saldo y la información del usuario.

```kotlin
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
```

## UsuarioSaldoViewModel.kt

```kotlin
package com.example.safepayment.ui.saldo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuarioSaldoUiState(
    val nombre: String = "-",
    val email: String = "-",
    val tipo: String = "-",
    val saldo: Double = 0.0,
    val estado: String = "",
    val isLoading: Boolean = false
)

class UsuarioSaldoViewModel(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UsuarioSaldoUiState())
    val uiState: StateFlow<UsuarioSaldoUiState> = _uiState.asStateFlow()
    
    private var listenerRegistration: ListenerRegistration? = null
    
    fun cargarDatosUsuario() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _uiState.update { it.copy(estado = "Usuario no autenticado") }
            return
        }
        
        _uiState.update { 
            it.copy(
                isLoading = true,
                estado = "Cargando datos..."
            )
        }
        
        val uid = currentUser.uid
        val docRef = db.collection("usuarios").document(uid)
        
        listenerRegistration = docRef.addSnapshotListener { snapshot, e ->
            _uiState.update { it.copy(isLoading = false) }
            
            if (e != null) {
                _uiState.update { it.copy(estado = "Error al cargar datos") }
                return@addSnapshotListener
            }
            
            if (snapshot != null && snapshot.exists()) {
                val nombre = snapshot.getString("nombre") ?: "-"
                val email = snapshot.getString("email") ?: currentUser.email ?: "-"
                val saldo = snapshot.getDouble("balance_simulado") ?: 0.0
                
                _uiState.update {
                    it.copy(
                        nombre = nombre,
                        email = email,
                        tipo = "Usuario", // Ya no hay tipos, solo mostramos "Usuario"
                        saldo = saldo,
                        estado = "Datos actualizados"
                    )
                }
            } else {
                _uiState.update { it.copy(estado = "Usuario no encontrado") }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}

class UsuarioSaldoViewModelFactory(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioSaldoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuarioSaldoViewModel(auth, db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```

## HistorialTransaccionesActivity.kt

Actividad que muestra el historial de transacciones del usuario.

```kotlin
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
```

## HistorialTransaccionesViewModel.kt

```kotlin
package com.example.safepayment.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.models.Transaccion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class HistorialTransaccionesUiState(
    val transacciones: List<Transaccion> = emptyList(),
    val nombresUsuarios: Map<String, String> = emptyMap(),
    val currentUid: String = "",
    val estado: String = "",
    val isLoading: Boolean = false
)

class HistorialTransaccionesViewModel(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HistorialTransaccionesUiState())
    val uiState: StateFlow<HistorialTransaccionesUiState> = _uiState.asStateFlow()
    
    fun cargarHistorial() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _uiState.update { it.copy(estado = "Usuario no autenticado") }
            return
        }
        
        _uiState.update { 
            it.copy(
                isLoading = true,
                estado = "Cargando historial...",
                currentUid = currentUser.uid
            )
        }
        
        viewModelScope.launch {
            try {
                val coleccion = db.collection("transacciones")
                
                val qPasajero = coleccion.whereEqualTo("pasajero_uid", currentUser.uid)
                val qCobrador = coleccion.whereEqualTo("cobrador_uid", currentUser.uid)
                
                val snapPasajero = qPasajero.get().await()
                val snapCobrador = qCobrador.get().await()
                
                val lista = mutableListOf<Transaccion>()
                
                for (doc in snapPasajero.documents) {
                    lista.add(
                        Transaccion(
                            id = doc.getString("id") ?: doc.id,
                            pasajero_uid = doc.getString("pasajero_uid") ?: "",
                            cobrador_uid = doc.getString("cobrador_uid") ?: "",
                            monto = doc.getDouble("monto") ?: 0.0,
                            timestamp = doc.getTimestamp("timestamp"),
                            estado = doc.getString("estado") ?: ""
                        )
                    )
                }
                
                for (doc in snapCobrador.documents) {
                    lista.add(
                        Transaccion(
                            id = doc.getString("id") ?: doc.id,
                            pasajero_uid = doc.getString("pasajero_uid") ?: "",
                            cobrador_uid = doc.getString("cobrador_uid") ?: "",
                            monto = doc.getDouble("monto") ?: 0.0,
                            timestamp = doc.getTimestamp("timestamp"),
                            estado = doc.getString("estado") ?: ""
                        )
                    )
                }
                
                val listaSinDuplicados = lista.distinctBy { it.id }
                val listaOrdenada = listaSinDuplicados.sortedByDescending { 
                    it.timestamp?.toDate()?.time ?: 0L 
                }
                
                val uidsUnicos = listaOrdenada.flatMap { 
                    listOf(it.pasajero_uid, it.cobrador_uid) 
                }.distinct()
                
                _uiState.update { 
                    it.copy(
                        transacciones = listaOrdenada,
                        isLoading = false
                    )
                }
                
                cargarNombresUsuarios(uidsUnicos)
                
                _uiState.update {
                    it.copy(
                        estado = if (listaOrdenada.isEmpty()) {
                            "No hay transacciones aún"
                        } else {
                            "Total transacciones: ${listaOrdenada.size}"
                        }
                    )
                }
                
            } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
                val errorMessage = when (e.code) {
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE,
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> {
                        "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
                    }
                    else -> "Error al cargar historial: ${e.message}"
                }
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        estado = errorMessage
                    )
                }
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("connection", ignoreCase = true) == true ||
                    e.message?.contains("unavailable", ignoreCase = true) == true -> {
                        "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
                    }
                    else -> "Error al cargar historial: ${e.message}"
                }
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        estado = errorMessage
                    )
                }
            }
        }
    }
    
    private fun cargarNombresUsuarios(uids: List<String>) {
        if (uids.isEmpty()) {
            return
        }
        
        viewModelScope.launch {
            val nombresMap = mutableMapOf<String, String>()
            var completados = 0
            val total = uids.size
            
            uids.forEach { uid ->
                try {
                    val doc = db.collection("usuarios").document(uid).get().await()
                    val nombre = doc.getString("nombre") ?: "Usuario"
                    nombresMap[uid] = nombre
                } catch (e: Exception) {
                    nombresMap[uid] = uid.take(8) + "..."
                } finally {
                    completados++
                    if (completados == total) {
                        _uiState.update { it.copy(nombresUsuarios = nombresMap) }
                    }
                }
            }
        }
    }
}

class HistorialTransaccionesViewModelFactory(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistorialTransaccionesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistorialTransaccionesViewModel(auth, db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```


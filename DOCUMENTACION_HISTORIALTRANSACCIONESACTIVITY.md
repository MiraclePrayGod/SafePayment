# CODIGO FUENTE - HistorialTransaccionesActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.os.Bundle  // Pasar datos entre actividades
import androidx.activity.ComponentActivity  // Actividad base con Compose
import androidx.activity.compose.setContent  // Establecer contenido con Compose
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.foundation.lazy.LazyColumn  // Lista perezosa
import androidx.compose.foundation.lazy.items  // Items de lista
import androidx.compose.foundation.shape.RoundedCornerShape  // Formas redondeadas
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas
import androidx.compose.ui.*  // Componentes de UI
import androidx.lifecycle.viewmodel.compose.viewModel  // Crear ViewModels
import com.example.safepayment.data.models.Transaccion  // Modelo de transaccion
import com.example.safepayment.ui.components.NoInternetScreen  // Pantalla sin internet
import com.example.safepayment.ui.theme.*  // Tema de la aplicacion
import com.example.safepayment.util.NetworkMonitor  // Monitor de red
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import com.google.firebase.firestore.FirebaseFirestore  // Base de datos Firestore
import androidx.compose.runtime.livedata.observeAsState  // Observar LiveData
import java.text.SimpleDateFormat  // Formateo de fechas
import java.util.*  // Utilidades de fecha
```

## Variables de instancia

```kotlin
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion
private val db = FirebaseFirestore.getInstance()  // Instancia de Firestore
private var networkMonitor: NetworkMonitor? = null  // Monitor de conexion a Internet
```

## Funciones principales

### Funcion que inicializa la actividad cuando se crea por primera vez

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Verificar si hay un usuario autenticado
    val currentUser = auth.currentUser
    if (currentUser == null) {
        finish()
        return
    }
    
    networkMonitor = NetworkMonitor(this)
    
    setContent {
        SafePaymentTheme {
            // Verificar conexion de red
            val networkState by networkMonitor?.isConnected?.observeAsState(initial = networkMonitor?.hasInternetConnection() ?: true) 
                ?: remember { mutableStateOf(true) }
            val hasConnection = networkState ?: true
            
            // Mostrar pantalla sin internet o historial segun corresponda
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
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se destruye

```kotlin
override fun onDestroy() {
    super.onDestroy()
    networkMonitor?.unregister()
    networkMonitor = null
}
```

## INTERFAZ GRAFICA - HistorialTransaccionesScreen

HistorialTransaccionesScreen es una funcion Composable que muestra el historial de transacciones del usuario. Carga las transacciones desde Firestore y las muestra en una lista. Cada transaccion muestra el rol del usuario (cobrador o pasajero), el nombre del otro usuario, el monto, y la fecha.

### Funcion que carga el historial al iniciar

```kotlin
LaunchedEffect(Unit) {
    viewModel.cargarHistorial()
}
```

### Funcion que muestra un item de transaccion

```kotlin
@Composable
fun TransaccionItem(
    transaccion: Transaccion,
    currentUid: String,
    nombresUsuarios: Map<String, String>
) {
    // Determinar si el usuario actual es el cobrador o el pasajero
    val esCobrador = transaccion.cobrador_uid == currentUid
    val rol = if (esCobrador) "Cobraste a" else "Pagaste a"
    val otroUid = if (esCobrador) transaccion.pasajero_uid else transaccion.cobrador_uid
    
    // Obtener el nombre del otro usuario o usar el UID truncado
    val nombreUsuario = nombresUsuarios[otroUid] ?: otroUid.take(8) + "..."
    
    // Formatear la fecha
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val fechaTexto = transaccion.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "-"
    
    // Mostrar la transaccion en una Card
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$rol $nombreUsuario",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = fechaTexto,
                        color = TextTertiary,
                        fontSize = 12.sp
                    )
                }
                
                Text(
                    text = String.format("S/ %.2f", transaccion.monto),
                    color = SuccessGreen,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            HorizontalDivider(color = Divider, thickness = 1.dp)
        }
    }
}
```


# CODIGO FUENTE - UsuarioSaldoActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.content.Intent  // Navegacion entre actividades
import android.os.Bundle  // Pasar datos entre actividades
import androidx.activity.ComponentActivity  // Actividad base con Compose
import androidx.activity.compose.setContent  // Establecer contenido con Compose
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.foundation.rememberScrollState  // Estado de scroll
import androidx.compose.foundation.shape.RoundedCornerShape  // Formas redondeadas
import androidx.compose.foundation.verticalScroll  // Scroll vertical
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas
import androidx.compose.ui.*  // Componentes de UI
import androidx.lifecycle.viewmodel.compose.viewModel  // Crear ViewModels
import com.example.safepayment.ui.components.NoInternetScreen  // Pantalla sin internet
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity  // Actividad de historial
import com.example.safepayment.ui.theme.*  // Tema de la aplicacion
import com.example.safepayment.util.NetworkMonitor  // Monitor de red
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import com.google.firebase.firestore.FirebaseFirestore  // Base de datos Firestore
import com.google.firebase.firestore.ListenerRegistration  // Registro de listener
import androidx.compose.runtime.livedata.observeAsState  // Observar LiveData
```

## Variables de instancia

```kotlin
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion
private val db = FirebaseFirestore.getInstance()  // Instancia de Firestore
private var listenerRegistration: ListenerRegistration? = null  // Listener de Firestore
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
            
            // Mostrar pantalla sin internet o saldo segun corresponda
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
```

### Funcion del ciclo de vida que se ejecuta cuando la actividad se destruye

```kotlin
override fun onDestroy() {
    super.onDestroy()
    listenerRegistration?.remove()
    listenerRegistration = null
    networkMonitor?.unregister()
    networkMonitor = null
}
```

## INTERFAZ GRAFICA - UsuarioSaldoScreen

UsuarioSaldoScreen es una funcion Composable que muestra la informacion del usuario y su saldo. Incluye una card principal con el saldo disponible, una card con la informacion de la cuenta (nombre y email), y un boton para ver el historial de transacciones.

### Funcion que carga los datos del usuario al iniciar

```kotlin
LaunchedEffect(Unit) {
    viewModel.cargarDatosUsuario()
}
```

La pantalla muestra:
- Card principal con el saldo disponible en formato destacado
- Card de informacion de cuenta con nombre y email del usuario
- Indicador de carga mientras se obtienen los datos
- Mensaje de estado
- Boton para ver el historial de transacciones


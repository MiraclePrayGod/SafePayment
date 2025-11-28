# CODIGO FUENTE - PasajeroHomeActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.content.Intent  // Navegacion entre actividades
import android.content.SharedPreferences  // Almacenamiento persistente
import android.os.Bundle  // Pasar datos entre actividades
import android.util.Log  // Registro de mensajes de depuracion
import androidx.activity.ComponentActivity  // Actividad base con Compose
import androidx.activity.compose.setContent  // Establecer contenido con Compose
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.foundation.shape.RoundedCornerShape  // Formas redondeadas
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas
import androidx.compose.ui.*  // Componentes de UI
import androidx.lifecycle.viewmodel.compose.viewModel  // Crear ViewModels
import com.example.safepayment.data.FirebaseRepository  // Repositorio de datos
import com.example.safepayment.ui.*  // Componentes de UI
import com.example.safepayment.util.CurrentUserHolder  // Holder del UID del usuario
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
```

## Variables de instancia

```kotlin
private val repository = FirebaseRepository()  // Repositorio para operaciones de Firestore
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion
private lateinit var prefs: SharedPreferences  // Almacenamiento persistente
```

## Funciones principales

### Funcion que inicializa la actividad cuando se crea por primera vez

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Inicializar SharedPreferences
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
    
    // Configurar la UI usando Jetpack Compose
    setContent {
        SafePaymentTheme {
            val viewModel: PasajeroHomeViewModel = viewModel(
                factory = PasajeroHomeViewModelFactory(repository, auth, prefs)
            )
            
            PasajeroHomeScreen(
                viewModel = viewModel,
                onVerSaldoClick = { /* ... */ },
                onVerHistorialClick = { /* ... */ },
                onCerrarSesionClick = { /* ... */ }
            )
        }
    }
}
```

## INTERFAZ GRAFICA - PasajeroHomeScreen

PasajeroHomeScreen es una funcion Composable que define la interfaz de usuario para pasajeros. Incluye un boton para activar/desactivar el modo pago (HCE), botones para ver saldo y ver historial, y un boton para cerrar sesion. Muestra el saldo disponible del usuario.


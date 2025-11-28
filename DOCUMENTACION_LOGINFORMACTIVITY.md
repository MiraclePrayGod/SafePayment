# CODIGO FUENTE - LoginFormActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.content.Intent  // Navegacion entre actividades
import android.content.SharedPreferences  // Almacenamiento persistente
import android.os.Bundle  // Pasar datos entre actividades
import android.util.Patterns  // Validacion de formato de email
import androidx.activity.ComponentActivity  // Actividad base con Compose
import androidx.activity.compose.setContent  // Establecer contenido con Compose
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.foundation.rememberScrollState  // Estado de scroll
import androidx.compose.foundation.shape.RoundedCornerShape  // Formas redondeadas
import androidx.compose.foundation.text.KeyboardOptions  // Opciones de teclado
import androidx.compose.foundation.verticalScroll  // Scroll vertical
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas
import androidx.compose.ui.*  // Componentes de UI
import androidx.compose.ui.text.input.KeyboardType  // Tipos de teclado
import androidx.compose.ui.text.input.PasswordVisualTransformation  // Ocultar texto de password
import androidx.lifecycle.viewmodel.compose.viewModel  // Crear ViewModels
import androidx.lifecycle.lifecycleScope  // Scope de coroutines
import kotlinx.coroutines.*  // Operaciones asincronas
import com.example.safepayment.data.FirebaseRepository  // Repositorio de datos
import com.example.safepayment.ui.components.NoInternetScreen  // Pantalla sin internet
import com.example.safepayment.ui.home.HomeActivity  // Actividad principal
import com.example.safepayment.ui.theme.*  // Tema de la aplicacion
import com.example.safepayment.ui.utils.*  // Utilidades de UI
import com.example.safepayment.util.CurrentUserHolder  // Holder del UID del usuario
import com.example.safepayment.util.NetworkMonitor  // Monitor de red
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
```

## Variables de instancia

```kotlin
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion
private val repository = FirebaseRepository()  // Repositorio para operaciones de Firestore
private lateinit var prefs: SharedPreferences  // Almacenamiento persistente
private var networkMonitor: NetworkMonitor? = null  // Monitor de conexion a Internet
```

## Funciones principales

### Funcion que inicializa la actividad cuando se crea por primera vez

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
    
    // Verificar si ya hay sesion activa
    val currentUser = auth.currentUser
    if (currentUser != null) {
        CurrentUserHolder.uid = currentUser.uid
        prefs.edit().putString("uid", currentUser.uid).apply()
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
        return
    }
    
    networkMonitor = NetworkMonitor(this)
    
    // Determinar modo (login o registro)
    val mode = intent.getStringExtra("mode") ?: "login"
    val isLoginMode = mode == "login"
    
    setContent {
        SafePaymentTheme {
            // Verificar conexion de red
            val networkState by networkMonitor?.isConnected?.observeAsState(initial = networkMonitor?.hasInternetConnection() ?: true) 
                ?: remember { mutableStateOf(true) }
            val hasConnection = networkState ?: true
            
            // Mostrar pantalla sin internet o formulario segun corresponda
            if (!hasConnection) {
                NoInternetScreen()
            } else {
                val viewModel: LoginFormViewModel = viewModel(
                    factory = LoginFormViewModelFactory(
                        auth, repository, prefs, isLoginMode
                    )
                )
                
                LoginFormScreen(
                    viewModel = viewModel,
                    onNavigateToHome = {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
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
    networkMonitor?.unregister()
    networkMonitor = null
}
```

## INTERFAZ GRAFICA - LoginFormScreen

LoginFormScreen es una funcion Composable que muestra el formulario de login o registro segun el modo. Incluye campos para email, PIN, y nombre (solo en registro). Valida los datos ingresados y llama al ViewModel para procesar el login o registro.

### Funcion que muestra el formulario de login

```kotlin
@Composable
fun LoginForm(
    email: String,
    pin: String,
    showEmailField: Boolean,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPinChange: (String) -> Unit,
    onLoginClick: () -> Unit
) {
    Column {
        // Campo de email (opcional, solo si showEmailField es true)
        if (showEmailField) {
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )
        }
        
        // Campo de PIN (siempre visible)
        OutlinedTextField(
            value = pin,
            onValueChange = { newValue ->
                // Solo permitir numeros y maximo 6 digitos
                val filtered = newValue.filter { it.isDigit() }.take(6)
                onPinChange(filtered)
            },
            label = { Text("PIN") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )
        
        // Boton de login
        Button(
            onClick = onLoginClick,
            enabled = !isLoading && pin.length == 6 && (!showEmailField || email.isNotBlank())
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text("Ingresar")
            }
        }
    }
}
```

### Funcion que muestra el formulario de registro

```kotlin
@Composable
fun RegisterForm(
    nombre: String,
    email: String,
    pin: String,
    isLoading: Boolean,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPinChange: (String) -> Unit,
    onRegisterClick: () -> Unit
) {
    Column {
        // Campo de nombre
        OutlinedTextField(
            value = nombre,
            onValueChange = onNombreChange,
            label = { Text("Nombre completo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true
        )
        
        // Campo de email
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        
        // Campo de PIN
        OutlinedTextField(
            value = pin,
            onValueChange = { newValue ->
                // Solo permitir numeros y maximo 6 digitos
                val filtered = newValue.filter { it.isDigit() }.take(6)
                onPinChange(filtered)
            },
            label = { Text("PIN de 6 dígitos") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )
        
        // Mensaje informativo sobre el PIN
        Text(
            text = "El PIN debe tener exactamente 6 dígitos",
            color = TextTertiary,
            fontSize = 12.sp
        )
        
        // Boton de registro
        Button(
            onClick = onRegisterClick,
            enabled = !isLoading && nombre.isNotBlank() && email.isNotBlank() && 
                     Patterns.EMAIL_ADDRESS.matcher(email).matches() && 
                     pin.length == 6
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text("Registrarse")
            }
        }
    }
}
```


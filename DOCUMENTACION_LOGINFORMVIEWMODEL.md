# CODIGO FUENTE - LoginFormViewModel.kt

## Importacion de modulos necesarios

```kotlin
import android.content.SharedPreferences  // Almacenamiento persistente
import android.util.Patterns  // Validacion de formato de email
import androidx.lifecycle.ViewModel  // Clase base para ViewModels
import androidx.lifecycle.viewModelScope  // Scope de coroutines para ViewModel
import com.example.safepayment.data.FirebaseRepository  // Repositorio para acceso a datos
import com.example.safepayment.util.CurrentUserHolder  // Holder del UID del usuario
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import kotlinx.coroutines.flow.*  // Flujos de estado
import kotlinx.coroutines.*  // Operaciones asincronas
import java.security.MessageDigest  // Generacion de hash SHA-256
```

## Funcion auxiliar que genera un password deterministico basado en email y PIN

```kotlin
private fun generarPassword(email: String, pin: String): String {
    // IMPORTANTE: Este password es SOLO para uso interno de Firebase Auth.
    // El usuario NUNCA lo ve ni lo ingresa. El usuario solo usa correo + PIN.
    // Firebase Authentication requiere email + password para autenticar usuarios,
    // por lo que generamos este password automaticamente en segundo plano.
    // Esto permite recrear el mismo password al iniciar sesion sin que el usuario
    // tenga que saberlo o recordarlo.
    val input = "${email.lowercase().trim()}:$pin"
    val digest = MessageDigest.getInstance("SHA-256")
    val hash = digest.digest(input.toByteArray())
    return hash.joinToString("") { "%02x".format(it) }.take(32) + pin
}
```

## Clase de datos para el estado de la UI

```kotlin
data class LoginFormUiState(
    val isLoginMode: Boolean = true,  // true = login, false = registro
    val isLoading: Boolean = false,  // Si hay una operacion en proceso
    val emailLogin: String = "",  // Email ingresado en login
    val pinLogin: String = "",  // PIN ingresado en login
    val nombre: String = "",  // Nombre ingresado en registro
    val emailRegister: String = "",  // Email ingresado en registro
    val pinRegister: String = "",  // PIN ingresado en registro
    val showEmailField: Boolean = true,  // Si se debe mostrar el campo de email en login
    val subtitle: String = "Ingresa tus datos",  // Subtitulo de la pantalla
    val message: String? = null,  // Mensaje temporal para mostrar al usuario
    val navigateToHome: Boolean = false  // Si se debe navegar a Home
)
```

## Variables de instancia

```kotlin
private val auth: FirebaseAuth  // Instancia de autenticacion
private val repository: FirebaseRepository  // Repositorio para acceso a datos
private val prefs: SharedPreferences  // Almacenamiento persistente
private val _uiState = MutableStateFlow(LoginFormUiState(...))  // Estado mutable interno
val uiState: StateFlow<LoginFormUiState> = _uiState.asStateFlow()  // Estado publico de solo lectura
```

## Funciones principales

### Funcion que actualiza el email en el formulario de login

```kotlin
fun updateEmailLogin(email: String) {
    _uiState.update { it.copy(emailLogin = email) }
}
```

### Funcion que actualiza el PIN en el formulario de login

```kotlin
fun updatePinLogin(pin: String) {
    _uiState.update { it.copy(pinLogin = pin) }
}
```

### Funcion que actualiza el nombre en el formulario de registro

```kotlin
fun updateNombre(nombre: String) {
    _uiState.update { it.copy(nombre = nombre) }
}
```

### Funcion que actualiza el email en el formulario de registro

```kotlin
fun updateEmailRegister(email: String) {
    _uiState.update { it.copy(emailRegister = email) }
}
```

### Funcion que actualiza el PIN en el formulario de registro

```kotlin
fun updatePinRegister(pin: String) {
    _uiState.update { it.copy(pinRegister = pin) }
}
```

### Funcion que limpia el mensaje temporal

```kotlin
fun clearMessage() {
    _uiState.update { it.copy(message = null) }
}
```

### Funcion que limpia la bandera de navegacion

```kotlin
fun clearNavigation() {
    _uiState.update { it.copy(navigateToHome = false) }
}
```

### Funcion que procesa el inicio de sesion del usuario

```kotlin
fun iniciarSesion() {
    val state = _uiState.value
    val pin = state.pinLogin.trim()
    val emailGuardado = prefs.getString("user_email", null)
    
    // Validaciones
    val email = if (emailGuardado != null) {
        // Si hay un email guardado, usarlo
        emailGuardado
    } else {
        // Si no hay email guardado, validar el email ingresado
        val emailInput = state.emailLogin.trim()
        if (emailInput.isEmpty()) {
            _uiState.update { it.copy(message = "Ingresa tu correo electrónico") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailInput).matches()) {
            _uiState.update { it.copy(message = "Ingresa un correo electrónico válido") }
            return
        }
        emailInput
    }
    
    // Validar PIN
    if (pin.length != 6) {
        _uiState.update { it.copy(message = "Ingresa un PIN de 6 dígitos") }
        return
    }
    
    if (!pin.all { it.isDigit() }) {
        _uiState.update { it.copy(message = "El PIN solo puede contener números") }
        return
    }
    
    _uiState.update { it.copy(isLoading = true) }
    
    viewModelScope.launch {
        try {
            // Buscar usuario por email y PIN
            val usuarioResult = withContext(Dispatchers.IO) {
                repository.buscarUsuarioPorEmailYPin(email, pin)
            }
            
            usuarioResult.fold(
                onSuccess = { (usuario, uid) ->
                    if (usuario == null || uid == null) {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                message = "Correo o PIN incorrectos"
                            )
                        }
                        return@launch
                    }
                    
                    // Generar el password deterministico automaticamente (el usuario nunca lo ve)
                    // Este password es solo para Firebase Auth interno, el usuario solo usa correo + PIN
                    val password = generarPassword(email, pin)
                    
                    // Autenticar con Firebase Auth usando el password generado automaticamente
                    try {
                        val authResult = withContext(Dispatchers.IO) {
                            auth.signInWithEmailAndPassword(email, password).await()
                        }
                        
                        CurrentUserHolder.uid = uid
                        prefs.edit().putString("uid", uid).apply()
                        
                        // Guardar email en cache si es la primera vez
                        if (emailGuardado == null) {
                            prefs.edit().putString("user_email", email).apply()
                        }
                        
                        // Navegar a Home
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                navigateToHome = true
                            )
                        }
                    } catch (e: Exception) {
                        // Si falla la autenticacion, puede ser un usuario antiguo que necesita migracion
                        val errorMessage = e.message?.lowercase() ?: ""
                        if (errorMessage.contains("password") || 
                            errorMessage.contains("invalid") || 
                            errorMessage.contains("wrong") ||
                            errorMessage.contains("invalid-credential")) {
                            
                            // Intentar migracion: verificar si el usuario esta autenticado
                            val usuarioActual = auth.currentUser
                            if (usuarioActual != null && usuarioActual.email?.lowercase()?.trim() == email.lowercase().trim()) {
                                // El usuario esta autenticado, podemos actualizar el password
                                try {
                                    usuarioActual.updatePassword(password).await()
                                    
                                    // Cerrar sesion y autenticar con el nuevo password
                                    auth.signOut()
                                    
                                    val authResult2 = withContext(Dispatchers.IO) {
                                        auth.signInWithEmailAndPassword(email, password).await()
                                    }
                                    
                                    CurrentUserHolder.uid = uid
                                    prefs.edit().putString("uid", uid).apply()
                                    
                                    if (emailGuardado == null) {
                                        prefs.edit().putString("user_email", email).apply()
                                    }
                                    
                                    _uiState.update { 
                                        it.copy(
                                            isLoading = false,
                                            navigateToHome = true
                                        )
                                    }
                                    return@launch
                                } catch (e3: Exception) {
                                    // No se pudo actualizar el password
                                }
                            }
                            
                            // Si llegamos aqui, el usuario necesita migracion
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    message = "Tu cuenta necesita actualizarse. Por favor, cierra la app completamente, vuelve a abrirla e intenta iniciar sesión nuevamente. Si el problema persiste, crea una nueva cuenta."
                                )
                            }
                        } else {
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    message = "Error al autenticar: ${e.message}"
                                )
                            }
                        }
                    }
                },
                onFailure = { e ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            message = "Error al iniciar sesión. Verifica tus datos e intenta nuevamente."
                        )
                    }
                }
            )
        } catch (e: Exception) {
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    message = "Error al iniciar sesión: ${e.message}"
                )
            }
        }
    }
}
```

### Funcion que procesa el registro de un nuevo usuario

```kotlin
fun registrarUsuario() {
    val state = _uiState.value
    val nombre = state.nombre.trim()
    val email = state.emailRegister.trim()
    val pin = state.pinRegister.trim()
    
    // Validaciones
    if (nombre.isEmpty()) {
        _uiState.update { it.copy(message = "Ingresa tu nombre") }
        return
    }
    
    if (email.isEmpty()) {
        _uiState.update { it.copy(message = "Ingresa tu correo electrónico") }
        return
    }
    
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        _uiState.update { it.copy(message = "Ingresa un correo electrónico válido") }
        return
    }
    
    if (pin.length != 6) {
        _uiState.update { it.copy(message = "El PIN debe tener exactamente 6 dígitos") }
        return
    }
    
    if (!pin.all { it.isDigit() }) {
        _uiState.update { it.copy(message = "El PIN solo puede contener números") }
        return
    }
    
    _uiState.update { it.copy(isLoading = true) }
    
    viewModelScope.launch {
        try {
            // Verificar si el email ya esta en uso
            val emailDisponibleResult = withContext(Dispatchers.IO) {
                repository.verificarEmailDisponible(email)
            }
            
            emailDisponibleResult.fold(
                onSuccess = { disponible ->
                    if (!disponible) {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                message = "Este correo ya está registrado"
                            )
                        }
                        return@launch
                    }
                },
                onFailure = { e ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            message = "Error al verificar email: ${e.message}"
                        )
                    }
                    return@launch
                }
            )
            
            // Verificar si el PIN ya esta en uso
            val pinDisponibleResult = withContext(Dispatchers.IO) {
                repository.verificarPinDisponible(pin)
            }
            
            pinDisponibleResult.fold(
                onSuccess = { disponible ->
                    if (!disponible) {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                message = "Este PIN ya está en uso. Elige otro."
                            )
                        }
                        return@launch
                    }
                    
                    // Generar password automaticamente (el usuario nunca lo ve ni lo ingresa)
                    // Este password es solo para Firebase Auth interno
                    // El usuario solo usa correo + PIN para iniciar sesion
                    val password = generarPassword(email, pin)
                    
                    // Crear usuario en Firebase Auth (requiere email + password)
                    val result = withContext(Dispatchers.IO) {
                        auth.createUserWithEmailAndPassword(email, password).await()
                    }
                    
                    val uid = result.user?.uid ?: return@launch
                    CurrentUserHolder.uid = uid
                    prefs.edit().putString("uid", uid).apply()
                    
                    // Crear documento en Firestore
                    val crearUsuarioResult = withContext(Dispatchers.IO) {
                        repository.crearUsuario(uid, nombre, email, pin, password)
                    }
                    
                    crearUsuarioResult.fold(
                        onSuccess = {
                            // Guardar email en cache
                            prefs.edit().putString("user_email", email).apply()
                            prefs.edit().putString("user_pin_$uid", pin).apply()
                            
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    message = "Registro exitoso. Tu PIN es: $pin",
                                    navigateToHome = true
                                )
                            }
                        },
                        onFailure = { e ->
                            // Eliminar de Auth si falla
                            auth.currentUser?.delete()
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    message = "Error al crear usuario: ${e.message}"
                                )
                            }
                        }
                    )
                },
                onFailure = { e ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            message = "Error al verificar PIN: ${e.message}"
                        )
                    }
                }
            )
        } catch (e: Exception) {
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    message = "Error al registrar: ${e.message}"
                )
            }
        }
    }
}
```

## Factory para crear el ViewModel

```kotlin
class LoginFormViewModelFactory(
    private val auth: FirebaseAuth,
    private val repository: FirebaseRepository,
    private val prefs: SharedPreferences,
    private val isLoginMode: Boolean
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginFormViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginFormViewModel(auth, repository, prefs, isLoginMode) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```


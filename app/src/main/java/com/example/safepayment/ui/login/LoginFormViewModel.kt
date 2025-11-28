package com.example.safepayment.ui.login

import android.content.SharedPreferences
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

/**
 * Genera un password determinístico basado en email y PIN.
 * 
 * IMPORTANTE: Este password es SOLO para uso interno de Firebase Auth.
 * El usuario NUNCA lo ve ni lo ingresa. El usuario solo usa correo + PIN.
 * 
 * Firebase Authentication requiere email + password para autenticar usuarios,
 * por lo que generamos este password automáticamente en segundo plano.
 * 
 * Esto permite recrear el mismo password al iniciar sesión sin que el usuario
 * tenga que saberlo o recordarlo.
 */
private fun generarPassword(email: String, pin: String): String {
    val input = "${email.lowercase().trim()}:$pin"
    val digest = MessageDigest.getInstance("SHA-256")
    val hash = digest.digest(input.toByteArray())
    return hash.joinToString("") { "%02x".format(it) }.take(32) + pin
}

data class LoginFormUiState(
    val isLoginMode: Boolean = true,
    val isLoading: Boolean = false,
    val emailLogin: String = "",
    val pinLogin: String = "",
    val nombre: String = "",
    val emailRegister: String = "",
    val pinRegister: String = "",
    val showEmailField: Boolean = true,
    val subtitle: String = "Ingresa tus datos",
    val message: String? = null,
    val navigateToHome: Boolean = false
)

class LoginFormViewModel(
    private val auth: FirebaseAuth,
    private val repository: FirebaseRepository,
    private val prefs: SharedPreferences,
    isLoginMode: Boolean
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(
        LoginFormUiState(
            isLoginMode = isLoginMode,
            showEmailField = prefs.getString("user_email", null) == null,
            subtitle = if (isLoginMode) {
                if (prefs.getString("user_email", null) != null) {
                    "Ingresa tu PIN de 6 dígitos"
                } else {
                    "Ingresa tu correo y PIN"
                }
            } else {
                "Crea tu cuenta en SafePayment"
            }
        )
    )
    val uiState: StateFlow<LoginFormUiState> = _uiState.asStateFlow()
    
    fun updateEmailLogin(email: String) {
        _uiState.update { it.copy(emailLogin = email) }
    }
    
    fun updatePinLogin(pin: String) {
        _uiState.update { it.copy(pinLogin = pin) }
    }
    
    fun updateNombre(nombre: String) {
        _uiState.update { it.copy(nombre = nombre) }
    }
    
    fun updateEmailRegister(email: String) {
        _uiState.update { it.copy(emailRegister = email) }
    }
    
    fun updatePinRegister(pin: String) {
        _uiState.update { it.copy(pinRegister = pin) }
    }
    
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    fun clearNavigation() {
        _uiState.update { it.copy(navigateToHome = false) }
    }
    
    fun iniciarSesion() {
        val state = _uiState.value
        val pin = state.pinLogin.trim()
        val emailGuardado = prefs.getString("user_email", null)
        
        // Validaciones
        val email = if (emailGuardado != null) {
            emailGuardado
        } else {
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
                        
                        // Generar el password determinístico automáticamente (el usuario nunca lo ve)
                        // Este password es solo para Firebase Auth interno, el usuario solo usa correo + PIN
                        val password = generarPassword(email, pin)
                        
                        // Autenticar con Firebase Auth usando el password generado automáticamente
                        try {
                            val authResult = withContext(Dispatchers.IO) {
                                auth.signInWithEmailAndPassword(email, password).await()
                            }
                            
                            CurrentUserHolder.uid = uid
                            prefs.edit().putString("uid", uid).apply()
                            
                            // Guardar email en caché si es la primera vez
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
                            // Si falla la autenticación, puede ser un usuario antiguo que necesita migración
                            val errorMessage = e.message?.lowercase() ?: ""
                            if (errorMessage.contains("password") || 
                                errorMessage.contains("invalid") || 
                                errorMessage.contains("wrong") ||
                                errorMessage.contains("invalid-credential")) {
                                
                                // Intentar migración: verificar si el usuario está autenticado
                                // (por ejemplo, si hay una sesión activa de una sesión anterior)
                                val usuarioActual = auth.currentUser
                                if (usuarioActual != null && usuarioActual.email?.lowercase()?.trim() == email.lowercase().trim()) {
                                    // El usuario está autenticado, podemos actualizar el password
                                    try {
                                        usuarioActual.updatePassword(password).await()
                                        
                                        // Cerrar sesión y autenticar con el nuevo password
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
                                
                                // Si llegamos aquí, el usuario necesita migración
                                // El usuario existe en Firestore pero el password de Firebase Auth es antiguo
                                // Mostrar mensaje más claro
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
                // Verificar si el email ya está en uso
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
                
                // Verificar si el PIN ya está en uso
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
                        
                        // Generar password automáticamente (el usuario nunca lo ve ni lo ingresa)
                        // Este password es solo para Firebase Auth interno
                        // El usuario solo usa correo + PIN para iniciar sesión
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
                                // Guardar email en caché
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
}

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


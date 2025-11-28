# CÓDIGO FUENTE - UI DE LOGIN

## WelcomeActivity.kt

Actividad de bienvenida que muestra la pantalla inicial de la aplicación con opciones para iniciar sesión o registrarse.

```kotlin
package com.example.safepayment.ui.login

import android.content.Intent
import android.content.SharedPreferences
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.safepayment.ui.home.HomeActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.ui.utils.responsiveFontSize
import com.example.safepayment.ui.utils.responsivePadding
import com.example.safepayment.ui.utils.responsiveSpacing
import com.example.safepayment.ui.utils.responsiveTitleFontSize
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth

private fun verificarYMostrarDialogoNFC(context: android.content.Context, onShowDialog: () -> Unit) {
    val nfcAdapter = NfcAdapter.getDefaultAdapter(context)
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    val nfcDialogShown = prefs.getBoolean("nfc_dialog_shown", false)
    
    if (nfcAdapter != null && !nfcAdapter.isEnabled && !nfcDialogShown) {
        onShowDialog()
        prefs.edit().putBoolean("nfc_dialog_shown", true).apply()
    }
}

class WelcomeActivity : ComponentActivity() {
    
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Si ya hay un usuario logueado, redirigir directamente a Home
        val currentUser = auth.currentUser
        if (currentUser != null) {
            CurrentUserHolder.uid = currentUser.uid
            val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
            prefs.edit().putString("uid", currentUser.uid).apply()
            
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }
        
        setContent {
            SafePaymentTheme {
                WelcomeScreen(
                    onTengoCuentaClick = {
                        val intent = Intent(this, LoginFormActivity::class.java)
                        intent.putExtra("mode", "login")
                        startActivity(intent)
                    },
                    onRegistrarmeClick = {
                        val intent = Intent(this, LoginFormActivity::class.java)
                        intent.putExtra("mode", "register")
                        startActivity(intent)
                    }
                )
            }
        }
    }
    
    fun abrirConfiguracionNFC() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            Intent(Settings.ACTION_NFC_SETTINGS)
        } else {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
        startActivity(intent)
    }
}

@Composable
fun WelcomeScreen(
    onTengoCuentaClick: () -> Unit,
    onRegistrarmeClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? WelcomeActivity
    var showNfcDialog by remember { mutableStateOf(false) }
    
    // Verificar NFC al iniciar la app
    LaunchedEffect(Unit) {
        verificarYMostrarDialogoNFC(context) { showNfcDialog = true }
    }
    
    val padding = responsivePadding(32.dp)
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))
            
            // Card principal con logo y título
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(48.dp)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(responsivePadding(40.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Logo/Icono
                    Text(
                        text = "💳",
                        fontSize = responsiveFontSize(64.sp),
                        modifier = Modifier.padding(bottom = responsiveSpacing(16.dp))
                    )
                    
                    Text(
                        text = "SafePayment",
                        color = PrimaryBlue,
                        fontSize = responsiveTitleFontSize(42.sp),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.02.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = responsiveSpacing(12.dp)),
                        textAlign = TextAlign.Center
                    )
                    
                    Text(
                        text = "Sistema de Pagos NFC",
                        color = TextSecondary,
                        fontSize = responsiveFontSize(16.sp),
                        letterSpacing = 0.02.sp
                    )
                }
            }
            
            // Card de acciones
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(24.dp)),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(responsivePadding(24.dp))
                ) {
                    Text(
                        text = "Bienvenido",
                        color = TextPrimary,
                        fontSize = responsiveFontSize(20.sp),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = responsiveSpacing(8.dp))
                    )
                    
                    Text(
                        text = "Inicia sesión o crea una cuenta para comenzar",
                        color = TextSecondary,
                        fontSize = responsiveFontSize(14.sp),
                        modifier = Modifier.padding(bottom = responsiveSpacing(24.dp))
                    )
                    
                    // Botón principal: Tengo cuenta
                    Button(
                        onClick = onTengoCuentaClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(responsiveSpacing(60.dp))
                            .padding(bottom = responsiveSpacing(16.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ButtonPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = "Ya tengo una cuenta",
                            fontSize = responsiveFontSize(16.sp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    // Divider
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = responsiveSpacing(16.dp)),
                        color = Divider,
                        thickness = 1.dp
                    )
                    
                    // Botón secundario: Registrarme
                    OutlinedButton(
                        onClick = onRegistrarmeClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(responsiveSpacing(60.dp)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PrimaryBlue
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Crear nueva cuenta",
                            fontSize = responsiveFontSize(16.sp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Información adicional
            Text(
                text = "Pagos seguros y rápidos con tecnología NFC",
                color = TextTertiary,
                fontSize = responsiveFontSize(12.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(responsivePadding(16.dp))
            )
            
            Spacer(modifier = Modifier.weight(1f))
        }
    }
    
    // Diálogo para activar NFC
    if (showNfcDialog) {
        Dialog(onDismissRequest = { showNfcDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(responsivePadding(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier.padding(responsivePadding(24.dp))
                ) {
                    Text(
                        text = "Activar NFC",
                        fontSize = responsiveFontSize(20.sp),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = responsiveSpacing(8.dp))
                    )
                    
                    Text(
                        text = "SafePayment requiere NFC para funcionar. Por favor, activa NFC en la configuración de tu dispositivo.",
                        color = TextSecondary,
                        fontSize = responsiveFontSize(14.sp),
                        modifier = Modifier.padding(bottom = responsiveSpacing(24.dp))
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(responsiveSpacing(12.dp))
                    ) {
                        OutlinedButton(
                            onClick = { showNfcDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ahora no", fontSize = responsiveFontSize(14.sp))
                        }
                        
                        Button(
                            onClick = {
                                showNfcDialog = false
                                activity?.abrirConfiguracionNFC()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ButtonPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Activar NFC", fontSize = responsiveFontSize(14.sp))
                        }
                    }
                }
            }
        }
    }
}
```

## LoginFormActivity.kt

Actividad que maneja el formulario de login y registro de usuarios.

```kotlin
package com.example.safepayment.ui.login

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.ui.components.NoInternetScreen
import com.example.safepayment.ui.home.HomeActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.ui.utils.*
import com.example.safepayment.util.CurrentUserHolder
import com.example.safepayment.util.NetworkMonitor
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.livedata.observeAsState

class LoginFormActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val repository = FirebaseRepository()
    private lateinit var prefs: SharedPreferences
    private var networkMonitor: NetworkMonitor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        
        // Verificar si ya hay sesión activa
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
                val networkState by networkMonitor?.isConnected?.observeAsState(initial = networkMonitor?.hasInternetConnection() ?: true) 
                    ?: remember { mutableStateOf(true) }
                val hasConnection = networkState ?: true
                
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
    
    override fun onDestroy() {
        super.onDestroy()
        networkMonitor?.unregister()
        networkMonitor = null
    }
}

@Composable
fun LoginFormScreen(
    viewModel: LoginFormViewModel,
    onNavigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Observar navegación
    LaunchedEffect(uiState.navigateToHome) {
        if (uiState.navigateToHome) {
            onNavigateToHome()
            viewModel.clearNavigation()
        }
    }
    
    // Mostrar mensajes de error/éxito
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }
    
    val padding = responsivePadding(32.dp)
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(responsiveSpacing(48.dp)))
            
            // Título
            Text(
                text = if (uiState.isLoginMode) "Iniciar Sesión" else "Registrarse",
                color = TextPrimary,
                fontSize = responsiveFontSize(28.sp),
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.02.sp,
                modifier = Modifier.padding(bottom = responsiveSpacing(8.dp))
            )
            
            // Subtítulo
            Text(
                text = uiState.subtitle,
                color = TextSecondary,
                fontSize = responsiveFontSize(14.sp),
                modifier = Modifier.padding(bottom = responsiveSpacing(48.dp))
            )
            
            // Card del formulario
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(responsivePadding(24.dp))
                ) {
                    if (uiState.isLoginMode) {
                        // Formulario de Login
                        LoginForm(
                            email = uiState.emailLogin,
                            pin = uiState.pinLogin,
                            showEmailField = uiState.showEmailField,
                            isLoading = uiState.isLoading,
                            onEmailChange = viewModel::updateEmailLogin,
                            onPinChange = viewModel::updatePinLogin,
                            onLoginClick = viewModel::iniciarSesion
                        )
                    } else {
                        // Formulario de Registro
                        RegisterForm(
                            nombre = uiState.nombre,
                            email = uiState.emailRegister,
                            pin = uiState.pinRegister,
                            isLoading = uiState.isLoading,
                            onNombreChange = viewModel::updateNombre,
                            onEmailChange = viewModel::updateEmailRegister,
                            onPinChange = viewModel::updatePinRegister,
                            onRegisterClick = viewModel::registrarUsuario
                        )
                    }
                }
            }
        }
    }
}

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
        if (showEmailField) {
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Correo electrónico", fontSize = responsiveFontSize(14.sp)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = responsiveSpacing(16.dp)),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = responsiveFontSize(16.sp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = TextSecondary,
                    unfocusedLabelColor = TextTertiary
                )
            )
        }
        
        OutlinedTextField(
            value = pin,
            onValueChange = { newValue ->
                // Solo permitir números y máximo 6 dígitos
                val filtered = newValue.filter { it.isDigit() }.take(6)
                onPinChange(filtered)
            },
            label = { Text("PIN", fontSize = responsiveFontSize(14.sp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = responsiveSpacing(20.dp)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = responsiveFontSize(28.sp),
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
                textAlign = TextAlign.Center
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedLabelColor = TextSecondary,
                unfocusedLabelColor = TextTertiary
            )
        )
        
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(responsiveSpacing(56.dp)),
            enabled = !isLoading && pin.length == 6 && (!showEmailField || email.isNotBlank()),
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonPrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(responsiveSpacing(24.dp)),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Ingresar",
                    fontSize = responsiveFontSize(16.sp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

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
        OutlinedTextField(
            value = nombre,
            onValueChange = onNombreChange,
            label = { Text("Nombre completo", fontSize = responsiveFontSize(14.sp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = responsiveSpacing(16.dp)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = responsiveFontSize(16.sp)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedLabelColor = TextSecondary,
                unfocusedLabelColor = TextTertiary
            )
        )
        
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Correo electrónico", fontSize = responsiveFontSize(14.sp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = responsiveSpacing(16.dp)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = responsiveFontSize(16.sp)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedLabelColor = TextSecondary,
                unfocusedLabelColor = TextTertiary
            )
        )
        
        OutlinedTextField(
            value = pin,
            onValueChange = { newValue ->
                // Solo permitir números y máximo 6 dígitos
                val filtered = newValue.filter { it.isDigit() }.take(6)
                onPinChange(filtered)
            },
            label = { Text("PIN de 6 dígitos", fontSize = responsiveFontSize(14.sp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = responsiveSpacing(8.dp)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = responsiveFontSize(24.sp),
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
                textAlign = TextAlign.Center
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedLabelColor = TextSecondary,
                unfocusedLabelColor = TextTertiary
            )
        )
        
        Text(
            text = "El PIN debe tener exactamente 6 dígitos",
            color = TextTertiary,
            fontSize = responsiveFontSize(12.sp),
            modifier = Modifier.padding(bottom = responsiveSpacing(20.dp))
        )
        
        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(responsiveSpacing(56.dp)),
            enabled = !isLoading && nombre.isNotBlank() && email.isNotBlank() && 
                     Patterns.EMAIL_ADDRESS.matcher(email).matches() && 
                     pin.length == 6,
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonPrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(responsiveSpacing(24.dp)),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Registrarse",
                    fontSize = responsiveFontSize(16.sp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
```

## LoginFormViewModel.kt

ViewModel que maneja la lógica de negocio para login y registro, incluyendo autenticación con Firebase y generación de passwords determinísticos.

```kotlin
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
```


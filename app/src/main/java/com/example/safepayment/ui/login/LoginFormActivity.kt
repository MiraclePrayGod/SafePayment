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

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

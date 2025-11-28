# CODIGO FUENTE - WelcomeActivity.kt

## Importacion de modulos necesarios

```kotlin
import android.content.Intent  // Navegacion entre actividades
import android.nfc.NfcAdapter  // Adaptador NFC
import android.os.Build  // Version de Android
import android.os.Bundle  // Pasar datos entre actividades
import android.provider.Settings  // Configuraciones del sistema
import androidx.activity.ComponentActivity  // Actividad base con Compose
import androidx.activity.compose.setContent  // Establecer contenido con Compose
import androidx.compose.foundation.background  // Fondo de componentes
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.foundation.rememberScrollState  // Estado de scroll
import androidx.compose.foundation.shape.RoundedCornerShape  // Formas redondeadas
import androidx.compose.foundation.verticalScroll  // Scroll vertical
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.*  // Funciones reactivas
import androidx.compose.ui.*  // Componentes de UI
import androidx.compose.ui.text.style.TextOverflow  // Overflow de texto
import androidx.compose.ui.window.Dialog  // Dialogos
import com.example.safepayment.ui.home.HomeActivity  // Actividad principal
import com.example.safepayment.ui.theme.*  // Tema de la aplicacion
import com.example.safepayment.ui.utils.*  // Utilidades de UI
import com.example.safepayment.util.CurrentUserHolder  // Holder del UID del usuario
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
```

## Funcion auxiliar que verifica si NFC esta habilitado y muestra un dialogo si no lo esta

```kotlin
private fun verificarYMostrarDialogoNFC(context: android.content.Context, onShowDialog: () -> Unit) {
    val nfcAdapter = NfcAdapter.getDefaultAdapter(context)
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    val nfcDialogShown = prefs.getBoolean("nfc_dialog_shown", false)
    
    // Si NFC existe pero no esta habilitado y el dialogo no se ha mostrado antes
    if (nfcAdapter != null && !nfcAdapter.isEnabled && !nfcDialogShown) {
        onShowDialog()
        prefs.edit().putBoolean("nfc_dialog_shown", true).apply()
    }
}
```

## Variables de instancia

```kotlin
private val auth = FirebaseAuth.getInstance()  // Instancia de autenticacion
```

## Funciones principales

### Funcion que inicializa la actividad cuando se crea por primera vez

```kotlin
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
    
    // Configurar la UI usando Jetpack Compose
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
```

### Funcion que abre la configuracion de NFC del dispositivo

```kotlin
fun abrirConfiguracionNFC() {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
        Intent(Settings.ACTION_NFC_SETTINGS)  // Para Android 4.1+
    } else {
        Intent(Settings.ACTION_WIRELESS_SETTINGS)  // Para versiones anteriores
    }
    startActivity(intent)
}
```

## INTERFAZ GRAFICA - WelcomeScreen

WelcomeScreen es una funcion Composable que define la pantalla de bienvenida de la aplicacion. Muestra el logo, el nombre de la aplicacion, y botones para iniciar sesion o registrarse. Tambien verifica si NFC esta habilitado y muestra un dialogo si no lo esta.

### Funcion que verifica NFC al iniciar la app

```kotlin
LaunchedEffect(Unit) {
    verificarYMostrarDialogoNFC(context) { showNfcDialog = true }
}
```

La pantalla incluye:
- Card principal con logo y titulo de la aplicacion
- Card de acciones con botones "Ya tengo una cuenta" y "Crear nueva cuenta"
- Dialogo para activar NFC si no esta habilitado
- Informacion adicional sobre la aplicacion


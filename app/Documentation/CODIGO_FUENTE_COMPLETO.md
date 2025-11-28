<!-- 
NOTA IMPORTANTE: Para que los comentarios se muestren en VERDE al convertir a PDF:

1. Abre tu settings.json de VSCode (Ctrl+Shift+P > "Preferences: Open User Settings (JSON)")
2. Agrega esta configuración:

"markdown-pdf.styles": [
    "app/Documentation/markdown-pdf-styles.css"
],

3. Si el archivo .md está en otra ubicación, ajusta la ruta relativa.
4. Reinicia VSCode y convierte el Markdown a PDF.

El archivo CSS ya está creado en: app/Documentation/markdown-pdf-styles.css
-->

## ÍNDICE

- [CÓDIGO FUENTE - SAFEPAYMENT](#código-fuente---safepayment)
  - [ÍNDICE](#índice)
  - [1. CONFIGURACIÓN DEL PROYECTO](#1-configuración-del-proyecto)
- [CÓDIGO FUENTE - CONFIGURACIÓN DEL PROYECTO](#código-fuente---configuración-del-proyecto)
  - [AndroidManifest.xml](#androidmanifestxml)
  - [build.gradle.kts (App)](#buildgradlekts-app)
  - [build.gradle.kts (Root)](#buildgradlekts-root)
  - [settings.gradle.kts](#settingsgradlekts)
  - [gradle/libs.versions.toml](#gradlelibsversionstoml)
  - [2. UI DE LOGIN](#2-ui-de-login)
- [CÓDIGO FUENTE - UI DE LOGIN](#código-fuente---ui-de-login)
  - [WelcomeActivity.kt](#welcomeactivitykt)
  - [LoginFormActivity.kt](#loginformactivitykt)
  - [LoginFormViewModel.kt](#loginformviewmodelkt)
  - [3. UI HOME (ACTIVIDAD PRINCIPAL)](#3-ui-home-actividad-principal)
- [CÓDIGO FUENTE - UI HOME (ACTIVIDAD PRINCIPAL)](#código-fuente---ui-home-actividad-principal)
  - [HomeActivity.kt](#homeactivitykt)
  - [HomeViewModel.kt](#homeviewmodelkt)
  - [4. UI PASAJERO Y COBRADOR](#4-ui-pasajero-y-cobrador)
- [CÓDIGO FUENTE - UI PASAJERO Y COBRADOR](#código-fuente---ui-pasajero-y-cobrador)
  - [PasajeroHomeActivity.kt](#pasajerohomeactivitykt)
  - [PasajeroHomeViewModel.kt](#pasajerohomeviewmodelkt)
  - [CobradorHomeActivity.kt y CobradorHomeViewModel.kt](#cobradorhomeactivitykt-y-cobradorhomeviewmodelkt)
  - [5. UI SALDO E HISTORIAL](#5-ui-saldo-e-historial)
- [CÓDIGO FUENTE - UI SALDO E HISTORIAL](#código-fuente---ui-saldo-e-historial)
  - [UsuarioSaldoActivity.kt](#usuariosaldoactivitykt)
  - [UsuarioSaldoViewModel.kt](#usuariosaldoviewmodelkt)
  - [HistorialTransaccionesActivity.kt](#historialtransaccionesactivitykt)
  - [HistorialTransaccionesViewModel.kt](#historialtransaccionesviewmodelkt)
  - [6. NFC Y SERVICIOS](#6-nfc-y-servicios)
- [CÓDIGO FUENTE - NFC Y SERVICIOS](#código-fuente---nfc-y-servicios)
  - [CardEmulationService.kt](#cardemulationservicekt)
  - [7. DATA Y MODELOS](#7-data-y-modelos)
- [CÓDIGO FUENTE - DATA Y MODELOS](#código-fuente---data-y-modelos)
  - [FirebaseRepository.kt](#firebaserepositorykt)
  - [Usuario.kt](#usuariokt)
  - [Transaccion.kt](#transaccionkt)
  - [8. UTILIDADES Y COMPONENTES](#8-utilidades-y-componentes)
- [CÓDIGO FUENTE - UTILIDADES Y COMPONENTES](#código-fuente---utilidades-y-componentes)
  - [NetworkMonitor.kt](#networkmonitorkt)
  - [NoInternetScreen.kt](#nointernetscreenkt)
  - [CurrentUserHolder.kt](#currentuserholderkt)
  - [SaldoInsuficienteException.kt](#saldoinsuficienteexceptionkt)
  - [9. THEME Y UI](#9-theme-y-ui)
- [CÓDIGO FUENTE - THEME Y UI](#código-fuente---theme-y-ui)
  - [Theme.kt](#themekt)
  - [Color.kt](#colorkt)
  - [ResponsiveUtils.kt](#responsiveutilskt)
  - [NOTAS FINALES](#notas-finales)

---

\pagebreak

## 1. CONFIGURACIÓN DEL PROYECTO

# CÓDIGO FUENTE - CONFIGURACIÓN DEL PROYECTO

## AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.NFC" />
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    
    <uses-feature
        android:name="android.hardware.nfc"
        android:required="true" />
    
    <uses-feature
        android:name="android.hardware.nfc.hce"
        android:required="true" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.SafePayment">
        
        <activity
            android:name=".ui.login.WelcomeActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.SafePayment">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
        <activity
            android:name=".ui.login.LoginFormActivity"
            android:exported="false"
            android:label="SafePayment"
            android:theme="@style/Theme.SafePayment" />
        
        <activity
            android:name=".ui.home.HomeActivity"
            android:exported="false"
            android:label="SafePayment" />
        
        <activity
            android:name=".ui.pasajero.PasajeroHomeActivity"
            android:exported="false"
            android:label="@string/pasajero_title" />
        
        <activity
            android:name=".ui.cobrador.CobradorHomeActivity"
            android:exported="false"
            android:label="@string/cobrador_title" />
        
        <activity
            android:name=".ui.saldo.UsuarioSaldoActivity"
            android:exported="false"
            android:label="Mi Saldo" />
        
        <activity
            android:name=".ui.historial.HistorialTransaccionesActivity"
            android:exported="false"
            android:label="Historial" />
        
        <service
            android:name=".nfc.CardEmulationService"
            android:exported="true"
            android:permission="android.permission.BIND_NFC_SERVICE">
            <intent-filter>
                <action android:name="android.nfc.cardemulation.action.HOST_APDU_SERVICE" />
            </intent-filter>
            <meta-data
                android:name="android.nfc.cardemulation.host_apdu_service"
                android:resource="@xml/aid_list" />
        </service>
    </application>

</manifest>
```

## build.gradle.kts (App)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.safepayment"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.safepayment"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.runtime:runtime-livedata:1.5.4")
    
    // Firebase (Auth y Firestore para FieldValue en transacciones)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    
    // Coroutines para Firebase
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Android Views (solo para Toast y compatibilidad mínima)
    implementation("androidx.appcompat:appcompat:1.6.1")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
```

## build.gradle.kts (Root)

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.gms.google-services") version "4.4.4" apply false
}
```

## settings.gradle.kts

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SafePayment"
include(":app")
```

## gradle/libs.versions.toml

```toml
[versions]
agp = "8.13.1"
kotlin = "2.0.21"
coreKtx = "1.17.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.9.4"
activityCompose = "1.11.0"
composeBom = "2024.09.00"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { 
    group = "androidx.test.espresso", 
    name = "espresso-core", 
    version.ref = "espressoCore" 
}
androidx-lifecycle-runtime-ktx = { 
    group = "androidx.lifecycle", 
    name = "lifecycle-runtime-ktx", 
    version.ref = "lifecycleRuntimeKtx" 
}
androidx-activity-compose = { 
    group = "androidx.activity", 
    name = "activity-compose", 
    version.ref = "activityCompose" 
}
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```


---

\pagebreak

## 2. UI DE LOGIN

# CÓDIGO FUENTE - UI DE LOGIN

## WelcomeActivity.kt

Actividad de bienvenida que muestra la pantalla inicial de la aplicación con opciones para iniciar sesión o registrarse.

**Funciones principales:**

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

/**
 * Verifica si el NFC está habilitado en el dispositivo y muestra un diálogo
 * si está desactivado. Solo muestra el diálogo una vez por instalación.
 * 
 * @param context Contexto de la aplicación para acceder a SharedPreferences y NfcAdapter
 * @param onShowDialog Función callback que se ejecuta cuando se debe mostrar el diálogo
 */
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
    
    /**
     * Abre la configuración del sistema para que el usuario pueda activar NFC.
     * Usa diferentes intents según la versión de Android para compatibilidad.
     */
    fun abrirConfiguracionNFC() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            Intent(Settings.ACTION_NFC_SETTINGS)
        } else {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
        startActivity(intent)
    }
}

/**
 * Pantalla de bienvenida de la aplicación.
 * Muestra el logo, título y dos botones principales: "Ya tengo una cuenta" y "Crear nueva cuenta".
 * También verifica y muestra un diálogo si NFC no está activado.
 * 
 * @param onTengoCuentaClick Callback que se ejecuta cuando el usuario presiona "Ya tengo una cuenta"
 * @param onRegistrarmeClick Callback que se ejecuta cuando el usuario presiona "Crear nueva cuenta"
 */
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
                    // (Icono removido de la documentación)
                    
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
                        text = "SafePayment requiere NFC para funcionar. " +
                            "Por favor, activa NFC en la configuración de tu dispositivo.",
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
                val hasConnectionInitial = 
                    networkMonitor?.hasInternetConnection() ?: true
                val networkState by networkMonitor?.isConnected?.observeAsState(
                    initial = hasConnectionInitial
                ) 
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

/**
 * Pantalla del formulario de login/registro.
 * Muestra diferentes formularios según el modo (login o registro).
 * Maneja la navegación automática cuando el login es exitoso.
 * 
 * @param viewModel ViewModel que contiene la lógica de negocio y el estado de la UI
 * @param onNavigateToHome Callback que se ejecuta cuando el login/registro es exitoso
 */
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

/**
 * Componente del formulario de login.
 * Permite ingresar email (opcional si ya está guardado) y PIN de 6 dígitos.
 * El botón de login solo se habilita cuando el PIN tiene 6 dígitos.
 * 
 * @param email Email del usuario (puede estar vacío si ya está guardado)
 * @param pin PIN de 6 dígitos del usuario
 * @param showEmailField Si es true, muestra el campo de email. Si es false, solo muestra el PIN
 * @param isLoading Si es true, muestra un indicador de carga en el botón
 * @param onEmailChange Callback que se ejecuta cuando cambia el email
 * @param onPinChange Callback que se ejecuta cuando cambia el PIN (solo acepta números, máximo 6)
 * @param onLoginClick Callback que se ejecuta cuando se presiona el botón de login
 */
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

/**
 * Componente del formulario de registro.
 * Permite ingresar nombre completo, email y PIN de 6 dígitos.
 * Valida que el email sea válido y el PIN tenga exactamente 6 dígitos numéricos.
 * 
 * @param nombre Nombre completo del usuario
 * @param email Correo electrónico del usuario (debe ser válido)
 * @param pin PIN de 6 dígitos numéricos
 * @param isLoading Si es true, muestra un indicador de carga en el botón
 * @param onNombreChange Callback que se ejecuta cuando cambia el nombre
 * @param onEmailChange Callback que se ejecuta cuando cambia el email
 * @param onPinChange Callback que se ejecuta cuando cambia el PIN (solo acepta números, máximo 6)
 * @param onRegisterClick Callback que se ejecuta cuando se presiona el botón de registro
 */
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
 * 
 * @param email Email del usuario (se normaliza a minúsculas)
 * @param pin PIN de 6 dígitos del usuario
 * @return String con el password generado (hash SHA-256 de "email:pin" + PIN)
 */
private fun generarPassword(email: String, pin: String): String {
    // Combinar email normalizado y PIN con formato "email:pin"
    val input = "${email.lowercase().trim()}:$pin"
    // Obtener instancia de MessageDigest con algoritmo SHA-256
    val digest = MessageDigest.getInstance("SHA-256")
    // Calcular el hash del string combinado
    val hash = digest.digest(input.toByteArray())
    // Convertir hash a string hexadecimal, tomar primeros 32 caracteres y agregar PIN al final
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
    
    /**
     * Actualiza el email ingresado en el formulario de login.
     * 
     * @param email Email ingresado por el usuario
     */
    fun updateEmailLogin(email: String) {
        _uiState.update { it.copy(emailLogin = email) }
    }
    
    /**
     * Actualiza el PIN ingresado en el formulario de login.
     * 
     * @param pin PIN ingresado por el usuario (debe ser de 6 dígitos)
     */
    fun updatePinLogin(pin: String) {
        _uiState.update { it.copy(pinLogin = pin) }
    }
    
    /**
     * Actualiza el nombre ingresado en el formulario de registro.
     * 
     * @param nombre Nombre completo ingresado por el usuario
     */
    fun updateNombre(nombre: String) {
        _uiState.update { it.copy(nombre = nombre) }
    }
    
    /**
     * Actualiza el email ingresado en el formulario de registro.
     * 
     * @param email Email ingresado por el usuario
     */
    fun updateEmailRegister(email: String) {
        _uiState.update { it.copy(emailRegister = email) }
    }
    
    /**
     * Actualiza el PIN ingresado en el formulario de registro.
     * 
     * @param pin PIN ingresado por el usuario (debe ser de 6 dígitos)
     */
    fun updatePinRegister(pin: String) {
        _uiState.update { it.copy(pinRegister = pin) }
    }
    
    /**
     * Limpia el mensaje actual para que no se muestre nuevamente.
     * Se llama después de mostrar un Toast al usuario.
     */
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    /**
     * Limpia la bandera de navegación después de navegar a HomeActivity.
     * Evita navegaciones múltiples.
     */
    fun clearNavigation() {
        _uiState.update { it.copy(navigateToHome = false) }
    }
    
    /**
     * Inicia sesión del usuario usando email y PIN.
     * 
     * Proceso:
     * 1. Valida que el email y PIN sean correctos
     * 2. Busca el usuario en Firestore usando email y PIN
     * 3. Genera un password determinístico automáticamente (el usuario nunca lo ve)
     * 4. Autentica con Firebase Auth usando el password generado
     * 5. Guarda el UID en CurrentUserHolder y SharedPreferences
     * 6. Navega a HomeActivity si todo es exitoso
     * 
     * Maneja casos especiales:
     * - Si el email está guardado en caché, no lo pide nuevamente
     * - Si el password de Firebase Auth es antiguo, intenta migrarlo
     * - Muestra mensajes de error apropiados según el caso
     */
    fun iniciarSesion() {
        // Obtener el estado actual de la UI
        val state = _uiState.value
        // Limpiar espacios en blanco del PIN ingresado
        val pin = state.pinLogin.trim()
        // Verificar si hay un email guardado en caché (para no pedirlo nuevamente)
        val emailGuardado = prefs.getString("user_email", null)
        
        // Validaciones: Determinar qué email usar
        val email = if (emailGuardado != null) {
            // Si hay email guardado, usarlo directamente
            emailGuardado
        } else {
            // Si no hay email guardado, obtenerlo del formulario
            val emailInput = state.emailLogin.trim()
            // Validar que el email no esté vacío
            if (emailInput.isEmpty()) {
                _uiState.update { it.copy(message = "Ingresa tu correo electrónico") }
                return
            }
            // Validar formato de email usando Patterns
            if (!Patterns.EMAIL_ADDRESS.matcher(emailInput).matches()) {
                _uiState.update { it.copy(message = "Ingresa un correo electrónico válido") }
                return
            }
            emailInput
        }
        
        // Validar que el PIN tenga exactamente 6 dígitos
        if (pin.length != 6) {
            _uiState.update { it.copy(message = "Ingresa un PIN de 6 dígitos") }
            return
        }
        
        // Validar que el PIN solo contenga números
        if (!pin.all { it.isDigit() }) {
            _uiState.update { it.copy(message = "El PIN solo puede contener números") }
            return
        }
        
        // Activar indicador de carga mientras se procesa el login
        _uiState.update { it.copy(isLoading = true) }
        
        // Ejecutar operaciones asíncronas en una coroutine
        viewModelScope.launch {
            try {
                // Buscar usuario en Firestore usando email y PIN
                // Se ejecuta en hilo de IO para no bloquear la UI
                val usuarioResult = withContext(Dispatchers.IO) {
                    repository.buscarUsuarioPorEmailYPin(email, pin)
                }
                
                // Procesar el resultado de la búsqueda
                usuarioResult.fold(
                    onSuccess = { (usuario, uid) ->
                        // Verificar que el usuario existe y tiene UID válido
                        if (usuario == null || uid == null) {
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    message = "Correo o PIN incorrectos"
                                )
                            }
                            return@launch
                        }
                        
                        // Generar password determinístico basado en email y PIN
                        // Este password es SOLO para Firebase Auth interno
                        // El usuario NUNCA lo ve ni lo ingresa, solo usa correo + PIN
                        val password = generarPassword(email, pin)
                        
                        // Intentar autenticar con Firebase Auth usando el password generado
                        try {
                            // Autenticar en Firebase Auth (requiere email + password)
                            val authResult = withContext(Dispatchers.IO) {
                                auth.signInWithEmailAndPassword(email, password).await()
                            }
                            
                            // Guardar el UID del usuario autenticado en el singleton
                            CurrentUserHolder.uid = uid
                            // Guardar UID en SharedPreferences para persistencia
                            prefs.edit().putString("uid", uid).apply()
                            
                            // Si es la primera vez que inicia sesión, guardar email en caché
                            if (emailGuardado == null) {
                                prefs.edit().putString("user_email", email).apply()
                            }
                            
                            // Activar bandera de navegación para ir a HomeActivity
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
                                val emailCoincide = usuarioActual?.email?.lowercase()?.trim() == 
                                    email.lowercase().trim()
                                if (usuarioActual != null && emailCoincide) {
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
                                        message = "Tu cuenta necesita actualizarse. Por favor, cierra la app " +
                                            "completamente, vuelve a abrirla e intenta iniciar sesión nuevamente. " +
                                            "Si el problema persiste, crea una nueva cuenta."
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
    
    /**
     * Registra un nuevo usuario en el sistema.
     * 
     * Proceso:
     * 1. Valida que nombre, email y PIN sean correctos
     * 2. Verifica que el email no esté en uso
     * 3. Verifica que el PIN no esté en uso
     * 4. Genera un password determinístico automáticamente (el usuario nunca lo ve)
     * 5. Crea el usuario en Firebase Auth con email + password generado
     * 6. Crea el documento del usuario en Firestore con nombre, email, PIN y saldo inicial (S/ 100.00)
     * 7. Crea documentos auxiliares en colecciones 'pins' y 'emails' para búsquedas rápidas
     * 8. Guarda el email y PIN en caché local
     * 9. Navega a HomeActivity si todo es exitoso
     * 
     * Si falla la creación en Firestore, elimina el usuario de Firebase Auth para mantener consistencia.
     * 
     * @return No retorna valor, pero actualiza el estado de la UI y navega a HomeActivity si es exitoso
     */
    fun registrarUsuario() {
        // Obtener valores del formulario y limpiar espacios
        val state = _uiState.value
        val nombre = state.nombre.trim()
        val email = state.emailRegister.trim()
        val pin = state.pinRegister.trim()
        
        // Validaciones: Verificar que todos los campos estén completos
        if (nombre.isEmpty()) {
            _uiState.update { it.copy(message = "Ingresa tu nombre") }
            return
        }
        
        if (email.isEmpty()) {
            _uiState.update { it.copy(message = "Ingresa tu correo electrónico") }
            return
        }
        
        // Validar formato de email usando expresión regular
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(message = "Ingresa un correo electrónico válido") }
            return
        }
        
        // Validar que el PIN tenga exactamente 6 dígitos
        if (pin.length != 6) {
            _uiState.update { it.copy(message = "El PIN debe tener exactamente 6 dígitos") }
            return
        }
        
        // Validar que el PIN solo contenga números
        if (!pin.all { it.isDigit() }) {
            _uiState.update { it.copy(message = "El PIN solo puede contener números") }
            return
        }
        
        // Activar indicador de carga
        _uiState.update { it.copy(isLoading = true) }
        
        // Ejecutar registro en coroutine para no bloquear la UI
        viewModelScope.launch {
            try {
                // Paso 1: Verificar que el email no esté en uso
                val emailDisponibleResult = withContext(Dispatchers.IO) {
                    repository.verificarEmailDisponible(email)
                }
                
                emailDisponibleResult.fold(
                    onSuccess = { disponible ->
                        // Si el email ya está registrado, mostrar error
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
                        // Si hay error al verificar, mostrar mensaje
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                message = "Error al verificar email: ${e.message}"
                            )
                        }
                        return@launch
                    }
                )
                
                // Paso 2: Verificar que el PIN no esté en uso
                val pinDisponibleResult = withContext(Dispatchers.IO) {
                    repository.verificarPinDisponible(pin)
                }
                
                pinDisponibleResult.fold(
                    onSuccess = { disponible ->
                        // Si el PIN ya está en uso, mostrar error
                        if (!disponible) {
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    message = "Este PIN ya está en uso. Elige otro."
                                )
                            }
                            return@launch
                        }
                        
                        // Paso 3: Generar password determinístico para Firebase Auth
                        // El usuario NUNCA ve este password, solo usa correo + PIN
                        val password = generarPassword(email, pin)
                        
                        // Paso 4: Crear usuario en Firebase Authentication
                        // Firebase Auth requiere email + password, por eso generamos el password
                        val result = withContext(Dispatchers.IO) {
                            auth.createUserWithEmailAndPassword(email, password).await()
                        }
                        
                        // Obtener el UID generado por Firebase Auth
                        val uid = result.user?.uid ?: return@launch
                        // Guardar UID en el singleton y en SharedPreferences
                        CurrentUserHolder.uid = uid
                        prefs.edit().putString("uid", uid).apply()
                        
                        // Paso 5: Crear documento del usuario en Firestore
                        // Esto incluye nombre, email, PIN y saldo inicial (S/ 100.00)
                        val crearUsuarioResult = withContext(Dispatchers.IO) {
                            repository.crearUsuario(uid, nombre, email, pin, password)
                        }
                        
                        crearUsuarioResult.fold(
                            onSuccess = {
                                // Si todo es exitoso, guardar datos en caché local
                                prefs.edit().putString("user_email", email).apply()
                                prefs.edit().putString("user_pin_$uid", pin).apply()
                                
                                // Mostrar mensaje de éxito y navegar a Home
                                _uiState.update { 
                                    it.copy(
                                        isLoading = false,
                                        message = "Registro exitoso. Tu PIN es: $pin",
                                        navigateToHome = true
                                    )
                                }
                            },
                            onFailure = { e ->
                                // Si falla la creación en Firestore, eliminar usuario de Auth
                                // para mantener consistencia (rollback)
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



---

\pagebreak

## 3. UI HOME (ACTIVIDAD PRINCIPAL)

# CÓDIGO FUENTE - UI HOME (ACTIVIDAD PRINCIPAL)

## HomeActivity.kt

Actividad principal que maneja las transacciones NFC (cobrar y pagar), incluyendo modo lector y modo tarjeta (HCE).

**Funcionalidades principales:**
- Modo COBRAR: Activa HCE (Host Card Emulation) para que el dispositivo funcione como tarjeta
- Modo PAGAR: Activa lector NFC para leer otros dispositivos y realizar pagos
- Modo autocobro: Permite cobrar a múltiples usuarios de forma continua
- Manejo de transacciones con Firebase Firestore
- Validación de saldo y cooldown entre transacciones

**Constantes importantes:**
```kotlin
companion object {
    private const val MONTO_COBRO = 1.0  // Monto fijo para cobrar
    private const val COOLDOWN_MS = 3000L
    private const val TIMEOUT_TRANSACCION_MS = 15000L
}
```

**Funciones clave de NFC:**
- `setupNFC()`: Inicializa el adaptador NFC
- `startNfcReaderMode()`: Activa el modo lector para leer otros dispositivos
- `stopNfcReaderMode()`: Desactiva el modo lector
- `handleTagDiscovered(tag: Tag)`: Procesa cuando se detecta un dispositivo NFC
- `buildSelectApdu()`: Construye el comando APDU para comunicarse con HCE
- `procesarCobro(uidDestino: String)`: Procesa un cobro desde otro usuario
- `procesarPago(uidDestino: String, monto: Double)`: Procesa un pago a otro usuario

**Nota:** El archivo completo tiene 1564 líneas. Las funciones principales incluyen:
- Manejo de estados de NFC (lector activo, HCE activo)
- Procesamiento de transacciones con transacciones atómicas de Firestore
- Validación de saldo insuficiente
- Manejo de errores de red y timeout
- Cooldown para evitar transacciones duplicadas

## HomeViewModel.kt

ViewModel que maneja el estado de la UI principal.

```kotlin
package com.example.safepayment.ui.home

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.data.models.Usuario
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val nombre: String = "",
    val saldo: Double = 0.0,
    val estado: String = "Listo",
    val isReading: Boolean = false,
    val isLoading: Boolean = false,
    val autoCobroEnabled: Boolean = false,
    val montoPago: String = "",
    val message: String? = null,
    // true = modo TARJETA, false = modo LECTOR o inactivo
    val isHceActive: Boolean = false,
    // true = mostrar "CANCELAR" en botón Cobrar
    val showCancelCobrar: Boolean = false,
    // true = mostrar "CANCELAR" en botón Pagar
    val showCancelPagar: Boolean = false
)

class HomeViewModel(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        cargarDatosIniciales()
    }
    
    private fun cargarDatosIniciales() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        val nombreCacheado = prefs.getString("user_name_$uid", null)
        val saldoCacheado = prefs.getFloat("user_balance_$uid", -1f)
        
        _uiState.update { state ->
            state.copy(
                nombre = nombreCacheado ?: "",
                saldo = if (saldoCacheado >= 0) saldoCacheado.toDouble() else 0.0
            )
        }
    }
    
    /**
     * Actualiza el nombre del usuario en el estado de la UI.
     * 
     * @param nombre Nombre completo del usuario
     */
    fun updateNombre(nombre: String) {
        _uiState.update { it.copy(nombre = nombre) }
    }
    
    /**
     * Actualiza el saldo del usuario en el estado de la UI.
     * 
     * @param saldo Saldo actual del usuario en soles (S/)
     */
    fun updateSaldo(saldo: Double) {
        _uiState.update { it.copy(saldo = saldo) }
    }
    
    /**
     * Actualiza el mensaje de estado que se muestra en la UI.
     * 
     * @param estado Mensaje de texto que describe el estado actual (ej: "Procesando pago...")
     */
    fun updateStatus(estado: String) {
        _uiState.update { it.copy(estado = estado) }
    }
    
    /**
     * Actualiza si el lector NFC está activo o no.
     * 
     * @param isReading true si el lector NFC está activo, false si está desactivado
     */
    fun updateIsReading(isReading: Boolean) {
        _uiState.update { it.copy(isReading = isReading) }
    }
    
    /**
     * Actualiza si hay una operación en proceso (loading).
     * 
     * @param isLoading true si hay una operación en proceso, false si no hay ninguna
     */
    fun updateIsLoading(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading) }
    }
    
    /**
     * Actualiza el monto que se va a pagar.
     * 
     * @param monto Monto en formato string (ej: "10.50")
     */
    fun updateMontoPago(monto: String) {
        _uiState.update { it.copy(montoPago = monto) }
    }
    
    /**
     * Actualiza si el modo autocobro está activo.
     * 
     * @param enabled true si el modo autocobro está activo, false si está desactivado
     */
    fun updateAutoCobroEnabled(enabled: Boolean) {
        _uiState.update { it.copy(autoCobroEnabled = enabled) }
    }
    
    /**
     * Muestra un mensaje temporal al usuario (Toast).
     * 
     * @param message Mensaje a mostrar al usuario
     */
    fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }
    
    /**
     * Limpia el mensaje actual para que no se muestre nuevamente.
     */
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    /**
     * Actualiza si el HCE (Host Card Emulation) está activo.
     * 
     * @param isActive true si HCE está activo (modo TARJETA), false si está desactivado
     */
    fun updateHceActive(isActive: Boolean) {
        _uiState.update { it.copy(isHceActive = isActive) }
    }
    
    /**
     * Actualiza si se debe mostrar "CANCELAR" en el botón de cobrar.
     * 
     * @param show true para mostrar "CANCELAR", false para mostrar "COBRAR"
     */
    fun updateShowCancelCobrar(show: Boolean) {
        _uiState.update { it.copy(showCancelCobrar = show) }
    }
    
    /**
     * Actualiza si se debe mostrar "CANCELAR" en el botón de pagar.
     * 
     * @param show true para mostrar "CANCELAR", false para mostrar "PAGAR"
     */
    fun updateShowCancelPagar(show: Boolean) {
        _uiState.update { it.copy(showCancelPagar = show) }
    }
}

class HomeViewModelFactory(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository, auth, prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```


---

\pagebreak

## 4. UI PASAJERO Y COBRADOR

# CÓDIGO FUENTE - UI PASAJERO Y COBRADOR

## PasajeroHomeActivity.kt

Actividad para usuarios pasajeros que permite activar/desactivar el modo pago (HCE).

```kotlin
package com.example.safepayment.ui.pasajero

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity
import com.example.safepayment.ui.login.WelcomeActivity
import com.example.safepayment.ui.saldo.UsuarioSaldoActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth

class PasajeroHomeActivity : ComponentActivity() {
    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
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
        
        setContent {
            SafePaymentTheme {
                val viewModel: PasajeroHomeViewModel = viewModel(
                    factory = PasajeroHomeViewModelFactory(repository, auth, prefs)
                )
                
                PasajeroHomeScreen(
                    viewModel = viewModel,
                    onVerSaldoClick = {
                        startActivity(Intent(this, UsuarioSaldoActivity::class.java))
                    },
                    onVerHistorialClick = {
                        startActivity(Intent(this, HistorialTransaccionesActivity::class.java))
                    },
                    onCerrarSesionClick = {
                        auth.signOut()
                        CurrentUserHolder.uid = null
                        prefs.edit().clear().apply()
                        startActivity(Intent(this, WelcomeActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun PasajeroHomeScreen(
    viewModel: PasajeroHomeViewModel,
    onVerSaldoClick: () -> Unit,
    onVerHistorialClick: () -> Unit,
    onCerrarSesionClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Mostrar mensajes
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
            viewModel.clearMessage()
        }
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header
            Text(
                text = "Bienvenido",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            
            Text(
                text = uiState.nombre,
                color = TextSecondary,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            
            // Card de Saldo
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Saldo Disponible",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        letterSpacing = 0.05.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "Saldo: S/ ${String.format("%.2f", uiState.saldo)}",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen,
                        letterSpacing = 0.02.sp
                    )
                }
            }
            
            // Botón Principal: Activar/Desactivar Pago
            Button(
                onClick = { viewModel.togglePago() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isPagoActivo) ErrorRed else SuccessGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = if (uiState.isPagoActivo) "DESACTIVAR PAGO" else "ACTIVAR PAGO",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Botones secundarios
            OutlinedButton(
                onClick = onVerSaldoClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Ver Saldo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            OutlinedButton(
                onClick = onVerHistorialClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Ver Historial",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Botón cerrar sesión
            TextButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Cerrar Sesión",
                    color = ErrorRed,
                    fontSize = 14.sp
                )
            }
        }
    }
}
```

## PasajeroHomeViewModel.kt

```kotlin
package com.example.safepayment.ui.pasajero

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.data.models.Usuario
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasajeroHomeUiState(
    val nombre: String = "",
    val saldo: Double = 0.0,
    val isPagoActivo: Boolean = false,
    val message: String? = null
)

class PasajeroHomeViewModel(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(
        PasajeroHomeUiState(
            isPagoActivo = prefs.getBoolean("hce_active", false)
        )
    )
    val uiState: StateFlow<PasajeroHomeUiState> = _uiState.asStateFlow()
    
    private var listenerRegistration: ListenerRegistration? = null
    
    init {
        cargarDatosIniciales()
        cargarDatosUsuario()
    }
    
    private fun cargarDatosIniciales() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        val nombreCacheado = prefs.getString("user_name_$uid", null)
        val saldoCacheado = prefs.getFloat("user_balance_$uid", -1f)
        
        _uiState.update { state ->
            state.copy(
                nombre = nombreCacheado ?: "",
                saldo = if (saldoCacheado >= 0) saldoCacheado.toDouble() else 0.0
            )
        }
    }
    
    private fun cargarDatosUsuario() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        
        // Remover listener anterior si existe
        listenerRegistration?.remove()
        
        // Crear nuevo listener
        listenerRegistration = repository.obtenerUsuarioEnTiempoReal(uid) { usuario ->
            if (usuario != null) {
                viewModelScope.launch {
                    actualizarUI(usuario)
                }
            }
        }
    }
    
    private fun actualizarUI(usuario: Usuario) {
        _uiState.update { state ->
            state.copy(
                nombre = usuario.nombre,
                saldo = usuario.balance_simulado
            )
        }
        
        // Guardar en caché
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        prefs.edit()
            .putString("user_name_$uid", usuario.nombre)
            .putFloat("user_balance_$uid", usuario.balance_simulado.toFloat())
            .apply()
    }
    
    /**
     * Activa o desactiva el modo pago (HCE).
     * 
     * Cuando se activa, el dispositivo funciona como una tarjeta NFC y puede
     * ser leído por otros dispositivos para recibir pagos.
     * 
     * El estado se guarda en SharedPreferences para que persista entre sesiones.
     * 
     * @return No retorna nada, pero actualiza el estado de la UI y muestra un mensaje
     */
    fun togglePago() {
        val nuevoEstado = !_uiState.value.isPagoActivo
        prefs.edit().putBoolean("hce_active", nuevoEstado).apply()
        
        _uiState.update { it.copy(isPagoActivo = nuevoEstado) }
        
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid
        Log.d("HCE_DEBUG", "Botón HCE ${if (nuevoEstado) "ACTIVADO" else "DESACTIVADO"}. UID: $uid")
        
        val mensaje = if (nuevoEstado) {
            "Pago activado. Asegúrate de que SafePayment sea la app de pago predeterminada"
        } else {
            "Pago desactivado"
        }
        
        _uiState.update { it.copy(message = mensaje) }
    }
    
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}

class PasajeroHomeViewModelFactory(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PasajeroHomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PasajeroHomeViewModel(repository, auth, prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```

## CobradorHomeActivity.kt y CobradorHomeViewModel.kt

**Nota:** Estas actividades están deprecadas en favor de HomeActivity, pero se mantienen para compatibilidad. La funcionalidad principal de cobro se maneja ahora en HomeActivity.

El código es similar a PasajeroHomeActivity pero enfocado en cobrar a pasajeros usando el lector NFC.



---

\pagebreak

## 5. UI SALDO E HISTORIAL
# CÓDIGO FUENTE - UI SALDO E HISTORIAL

## UsuarioSaldoActivity.kt

Actividad que muestra el saldo y la información del usuario.

```kotlin
package com.example.safepayment.ui.saldo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.ui.components.NoInternetScreen
import com.example.safepayment.ui.historial.HistorialTransaccionesActivity
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.NetworkMonitor
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import androidx.compose.runtime.livedata.observeAsState

class UsuarioSaldoActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var listenerRegistration: ListenerRegistration? = null
    private var networkMonitor: NetworkMonitor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val currentUser = auth.currentUser
        if (currentUser == null) {
            finish()
            return
        }
        
        networkMonitor = NetworkMonitor(this)
        
        setContent {
            SafePaymentTheme {
                val hasConnectionInitial = 
                    networkMonitor?.hasInternetConnection() ?: true
                val networkState by networkMonitor?.isConnected?.observeAsState(
                    initial = hasConnectionInitial
                ) 
                    ?: remember { mutableStateOf(true) }
                val hasConnection = networkState ?: true
                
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
    
    override fun onDestroy() {
        super.onDestroy()
        listenerRegistration?.remove()
        listenerRegistration = null
        networkMonitor?.unregister()
        networkMonitor = null
    }
}

@Composable
fun UsuarioSaldoScreen(
    viewModel: UsuarioSaldoViewModel,
    onVerHistorialClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        viewModel.cargarDatosUsuario()
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Título
            Text(
                text = "Mi Saldo",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.02.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
            )
            
            // Card Principal de Saldo
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Saldo disponible",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        letterSpacing = 0.05.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "S/ ${String.format("%.2f", uiState.saldo)}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
            
            // Card de Información del Usuario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Información de cuenta",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.05.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Text(
                        text = "Nombre: ${uiState.nombre}",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Text(
                        text = "Email: ${uiState.email}",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
            
            // Loading
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp)
                )
            }
            
            // Estado
            Text(
                text = uiState.estado,
                color = TextTertiary,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            // Divider
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 24.dp),
                color = Divider,
                thickness = 1.dp
            )
            
            // Botón Ver Historial
            Button(
                onClick = onVerHistorialClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = "Ver historial de transacciones",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
```

## UsuarioSaldoViewModel.kt

```kotlin
package com.example.safepayment.ui.saldo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuarioSaldoUiState(
    val nombre: String = "-",
    val email: String = "-",
    val tipo: String = "-",
    val saldo: Double = 0.0,
    val estado: String = "",
    val isLoading: Boolean = false
)

class UsuarioSaldoViewModel(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UsuarioSaldoUiState())
    val uiState: StateFlow<UsuarioSaldoUiState> = _uiState.asStateFlow()
    
    private var listenerRegistration: ListenerRegistration? = null
    
    /**
     * Carga los datos del usuario desde Firestore en tiempo real.
     * 
     * Configura un listener que se actualiza automáticamente cuando cambian
     * los datos del usuario en Firestore. Esto permite que la UI se actualice
     * en tiempo real cuando cambia el saldo o cualquier otro dato.
     * 
     * El listener se debe remover en onCleared() para evitar memory leaks.
     */
    fun cargarDatosUsuario() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _uiState.update { it.copy(estado = "Usuario no autenticado") }
            return
        }
        
        _uiState.update { 
            it.copy(
                isLoading = true,
                estado = "Cargando datos..."
            )
        }
        
        val uid = currentUser.uid
        val docRef = db.collection("usuarios").document(uid)
        
        listenerRegistration = docRef.addSnapshotListener { snapshot, e ->
            _uiState.update { it.copy(isLoading = false) }
            
            if (e != null) {
                _uiState.update { it.copy(estado = "Error al cargar datos") }
                return@addSnapshotListener
            }
            
            if (snapshot != null && snapshot.exists()) {
                val nombre = snapshot.getString("nombre") ?: "-"
                val email = snapshot.getString("email") ?: currentUser.email ?: "-"
                val saldo = snapshot.getDouble("balance_simulado") ?: 0.0
                
                _uiState.update {
                    it.copy(
                        nombre = nombre,
                        email = email,
                        tipo = "Usuario", // Ya no hay tipos, solo mostramos "Usuario"
                        saldo = saldo,
                        estado = "Datos actualizados"
                    )
                }
            } else {
                _uiState.update { it.copy(estado = "Usuario no encontrado") }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}

class UsuarioSaldoViewModelFactory(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioSaldoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuarioSaldoViewModel(auth, db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```

## HistorialTransaccionesActivity.kt

Actividad que muestra el historial de transacciones del usuario.

```kotlin
package com.example.safepayment.ui.historial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safepayment.data.models.Transaccion
import com.example.safepayment.ui.components.NoInternetScreen
import com.example.safepayment.ui.theme.*
import com.example.safepayment.util.NetworkMonitor
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.livedata.observeAsState
import java.text.SimpleDateFormat
import java.util.*

class HistorialTransaccionesActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var networkMonitor: NetworkMonitor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val currentUser = auth.currentUser
        if (currentUser == null) {
            finish()
            return
        }
        
        networkMonitor = NetworkMonitor(this)
        
        setContent {
            SafePaymentTheme {
                val hasConnectionInitial = 
                    networkMonitor?.hasInternetConnection() ?: true
                val networkState by networkMonitor?.isConnected?.observeAsState(
                    initial = hasConnectionInitial
                ) 
                    ?: remember { mutableStateOf(true) }
                val hasConnection = networkState ?: true
                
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
    
    override fun onDestroy() {
        super.onDestroy()
        networkMonitor?.unregister()
        networkMonitor = null
    }
}

@Composable
fun HistorialTransaccionesScreen(
    viewModel: HistorialTransaccionesViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        viewModel.cargarHistorial()
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Título
            Text(
                text = "Historial de Transacciones",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.02.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )
            
            // Loading
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Lista de transacciones
                if (uiState.transacciones.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay transacciones aún",
                            color = TextTertiary,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.transacciones) { transaccion ->
                            TransaccionItem(
                                transaccion = transaccion,
                                currentUid = uiState.currentUid,
                                nombresUsuarios = uiState.nombresUsuarios
                            )
                        }
                    }
                }
            }
            
            // Estado
            Text(
                text = uiState.estado,
                color = TextTertiary,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun TransaccionItem(
    transaccion: Transaccion,
    currentUid: String,
    nombresUsuarios: Map<String, String>
) {
    val esCobrador = transaccion.cobrador_uid == currentUid
    val rol = if (esCobrador) "Cobraste a" else "Pagaste a"
    val otroUid = if (esCobrador) transaccion.pasajero_uid else transaccion.cobrador_uid
    
    val nombreUsuario = nombresUsuarios[otroUid] ?: otroUid.take(8) + "..."
    
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val fechaTexto = transaccion.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "-"
    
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
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$rol $nombreUsuario",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Text(
                        text = fechaTexto,
                        color = TextTertiary,
                        fontSize = 12.sp,
                        letterSpacing = 0.02.sp
                    )
                }
                
                Text(
                    text = String.format("S/ %.2f", transaccion.monto),
                    color = SuccessGreen,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.02.sp
                )
            }
            
            HorizontalDivider(
                color = Divider,
                thickness = 1.dp
            )
        }
    }
}
```

## HistorialTransaccionesViewModel.kt

```kotlin
package com.example.safepayment.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.models.Transaccion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class HistorialTransaccionesUiState(
    val transacciones: List<Transaccion> = emptyList(),
    val nombresUsuarios: Map<String, String> = emptyMap(),
    val currentUid: String = "",
    val estado: String = "",
    val isLoading: Boolean = false
)

class HistorialTransaccionesViewModel(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HistorialTransaccionesUiState())
    val uiState: StateFlow<HistorialTransaccionesUiState> = _uiState.asStateFlow()
    
    /**
     * Carga el historial de transacciones del usuario.
     * 
     * Busca todas las transacciones donde el usuario actual es:
     * - Pasajero (pagó a alguien)
     * - Cobrador (le cobró a alguien)
     * 
     * Proceso:
     * 1. Hace dos consultas a Firestore: una para transacciones como pasajero, otra como cobrador
     * 2. Combina los resultados y elimina duplicados
     * 3. Ordena las transacciones por fecha (más recientes primero)
     * 4. Carga los nombres de los otros usuarios involucrados en las transacciones
     * 5. Actualiza el estado de la UI con las transacciones y nombres
     * 
     * Manejo de errores:
     * - Errores de red: Muestra mensaje apropiado
     * - Timeout: Muestra mensaje de error de conexión
     */
    fun cargarHistorial() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _uiState.update { it.copy(estado = "Usuario no autenticado") }
            return
        }
        
        _uiState.update { 
            it.copy(
                isLoading = true,
                estado = "Cargando historial...",
                currentUid = currentUser.uid
            )
        }
        
        viewModelScope.launch {
            try {
                val coleccion = db.collection("transacciones")
                
                val qPasajero = coleccion.whereEqualTo("pasajero_uid", currentUser.uid)
                val qCobrador = coleccion.whereEqualTo("cobrador_uid", currentUser.uid)
                
                val snapPasajero = qPasajero.get().await()
                val snapCobrador = qCobrador.get().await()
                
                val lista = mutableListOf<Transaccion>()
                
                for (doc in snapPasajero.documents) {
                    lista.add(
                        Transaccion(
                            id = doc.getString("id") ?: doc.id,
                            pasajero_uid = doc.getString("pasajero_uid") ?: "",
                            cobrador_uid = doc.getString("cobrador_uid") ?: "",
                            monto = doc.getDouble("monto") ?: 0.0,
                            timestamp = doc.getTimestamp("timestamp"),
                            estado = doc.getString("estado") ?: ""
                        )
                    )
                }
                
                for (doc in snapCobrador.documents) {
                    lista.add(
                        Transaccion(
                            id = doc.getString("id") ?: doc.id,
                            pasajero_uid = doc.getString("pasajero_uid") ?: "",
                            cobrador_uid = doc.getString("cobrador_uid") ?: "",
                            monto = doc.getDouble("monto") ?: 0.0,
                            timestamp = doc.getTimestamp("timestamp"),
                            estado = doc.getString("estado") ?: ""
                        )
                    )
                }
                
                val listaSinDuplicados = lista.distinctBy { it.id }
                val listaOrdenada = listaSinDuplicados.sortedByDescending { 
                    it.timestamp?.toDate()?.time ?: 0L 
                }
                
                val uidsUnicos = listaOrdenada.flatMap { 
                    listOf(it.pasajero_uid, it.cobrador_uid) 
                }.distinct()
                
                _uiState.update { 
                    it.copy(
                        transacciones = listaOrdenada,
                        isLoading = false
                    )
                }
                
                cargarNombresUsuarios(uidsUnicos)
                
                _uiState.update {
                    it.copy(
                        estado = if (listaOrdenada.isEmpty()) {
                            "No hay transacciones aún"
                        } else {
                            "Total transacciones: ${listaOrdenada.size}"
                        }
                    )
                }
                
            } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
                val errorMessage = when (e.code) {
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE,
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> {
                        "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
                    }
                    else -> "Error al cargar historial: ${e.message}"
                }
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        estado = errorMessage
                    )
                }
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("connection", ignoreCase = true) == true ||
                    e.message?.contains("unavailable", ignoreCase = true) == true -> {
                        "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
                    }
                    else -> "Error al cargar historial: ${e.message}"
                }
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        estado = errorMessage
                    )
                }
            }
        }
    }
    
    /**
     * Carga los nombres de los usuarios involucrados en las transacciones.
     * 
     * Para cada UID en la lista, busca el nombre del usuario en Firestore.
     * Si no se puede obtener el nombre, usa un fallback (primeros 8 caracteres del UID).
     * 
     * @param uids Lista de UIDs de usuarios de los cuales se necesita el nombre
     * 
     * Actualiza el estado de la UI con un mapa de UID -> nombre cuando todos
     * los nombres han sido cargados.
     */
    private fun cargarNombresUsuarios(uids: List<String>) {
        if (uids.isEmpty()) {
            return
        }
        
        viewModelScope.launch {
            val nombresMap = mutableMapOf<String, String>()
            var completados = 0
            val total = uids.size
            
            uids.forEach { uid ->
                try {
                    val doc = db.collection("usuarios").document(uid).get().await()
                    val nombre = doc.getString("nombre") ?: "Usuario"
                    nombresMap[uid] = nombre
                } catch (e: Exception) {
                    nombresMap[uid] = uid.take(8) + "..."
                } finally {
                    completados++
                    if (completados == total) {
                        _uiState.update { it.copy(nombresUsuarios = nombresMap) }
                    }
                }
            }
        }
    }
}

class HistorialTransaccionesViewModelFactory(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistorialTransaccionesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistorialTransaccionesViewModel(auth, db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```


---

\pagebreak

## 6. NFC Y SERVICIOS

# CÓDIGO FUENTE - NFC Y SERVICIOS

## CardEmulationService.kt

Servicio de emulación de tarjeta NFC (HCE - Host Card Emulation) que permite que el dispositivo funcione como una tarjeta NFC.

```kotlin
package com.example.safepayment.nfc

import android.content.SharedPreferences
import android.nfc.cardemulation.HostApduService
import android.util.Log
import com.example.safepayment.util.CurrentUserHolder

class CardEmulationService : HostApduService() {

    private val STATUS_SUCCESS = byteArrayOf(0x90.toByte(), 0x00.toByte())
    private val STATUS_FAIL = byteArrayOf(0x6A.toByte(), 0x82.toByte())

    /**
     * Tamaño máximo de respuesta APDU (sin incluir status bytes).
     * Los UIDs de Firebase suelen ser de 28 caracteres, pero algunos sistemas NFC
     * tienen límites más estrictos. Usamos 200 bytes como límite seguro.
     */
    private val MAX_RESPONSE_SIZE = 200

    /**
     * Procesa comandos APDU recibidos desde un lector NFC externo.
     * 
     * Esta función se ejecuta cuando otro dispositivo con lector NFC se acerca
     * y envía un comando SELECT APDU para solicitar el UID del usuario.
     * 
     * Proceso:
     * 1. Verifica que HCE esté activo (el usuario debe haber presionado "Cobrar")
     * 2. Obtiene el UID del usuario actual desde CurrentUserHolder o SharedPreferences
     * 3. Valida que el UID tenga un formato válido
     * 4. Convierte el UID a bytes UTF-8
     * 5. Valida que el UID no exceda el tamaño máximo permitido (200 bytes)
     * 6. Construye la respuesta: UID + Status Word de éxito (0x90 0x00)
     * 7. Retorna la respuesta al lector NFC
     * 
     * @param commandApdu Comando APDU recibido del lector NFC (normalmente SELECT)
     * @param extras Bundle con información adicional (no usado en este caso)
     * @return ByteArray con la respuesta APDU que contiene el UID del usuario + Status Word
     * 
     * Si HCE no está activo o el UID es inválido, retorna STATUS_FAIL (0x6A 0x82).
     */
    override fun processCommandApdu(
        commandApdu: ByteArray?, 
        extras: android.os.Bundle?
    ): ByteArray {
        // Convertir el comando APDU a string hexadecimal para logging
        val commandStr = commandApdu?.joinToString(" ") { 
            String.format("%02X", it) 
        } ?: "null"
        Log.d("HCE_DEBUG", "processCommandApdu llamado: $commandStr")

        // Obtener SharedPreferences para verificar el estado de HCE
        val prefs: SharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
        
        // Verificar si el usuario activó HCE presionando "Cobrar" o "Pagar"
        // Si no está activo, rechazar la solicitud del lector NFC
        val hceActivo = prefs.getBoolean("hce_active", false)
        Log.d("HCE_DEBUG", "HCE activo: $hceActivo")
        
        if (!hceActivo) {
            // Si HCE no está activo, retornar STATUS_FAIL para rechazar la solicitud
            Log.w("HCE_DEBUG", 
                "HCE no está activo. El usuario no ha activado 'Cobrar' o 'Pagar'. " +
                "Rechazando solicitud.")
            return STATUS_FAIL
        }
        
        // Obtener el UID del usuario actual desde el singleton o SharedPreferences
        // El UID es necesario para identificar al usuario en la transacción
        val uid = CurrentUserHolder.uid
            ?: prefs.getString("uid", null)
        
        Log.d("HCE_DEBUG", "UID actual = $uid")
        
        // Validar que el UID existe y no está vacío
        if (uid == null || uid.isBlank()) {
            Log.e("HCE_DEBUG", "UID es null o vacío, no se puede responder")
            return STATUS_FAIL
        }
        
        // Validar que el UID tenga un formato válido
        // Firebase UIDs suelen tener 28 caracteres, pero aceptamos entre 20 y 128
        if (uid.length < 20 || uid.length > 128) {
            Log.e("HCE_DEBUG", "UID tiene formato inválido (longitud: ${uid.length})")
            return STATUS_FAIL
        }

        // Convertir el UID de String a bytes UTF-8 para enviarlo por NFC
        val uidBytes = uid.toByteArray(Charsets.UTF_8)
        
        // Validar que el UID no exceda el tamaño máximo permitido en la respuesta APDU
        // Algunos lectores NFC tienen límites estrictos de tamaño
        if (uidBytes.size > MAX_RESPONSE_SIZE) {
            Log.e("HCE_DEBUG", 
                "UID demasiado largo (${uidBytes.size} bytes). Máximo permitido: $MAX_RESPONSE_SIZE")
            // Si es muy largo, truncar a los primeros 200 bytes como fallback
            val uidTruncado = uidBytes.copyOf(MAX_RESPONSE_SIZE)
            val response = uidTruncado + STATUS_SUCCESS
            Log.w("HCE_DEBUG", "UID truncado a ${uidTruncado.size} bytes")
            return response
        }

        // Construir la respuesta APDU: UID del usuario + Status Word de éxito (0x90 0x00)
        // El lector NFC recibirá esta respuesta y podrá identificar al usuario
        val response = uidBytes + STATUS_SUCCESS

        // Logging de la respuesta para debugging
        val responseStr = response.joinToString(" ") { 
            String.format("%02X", it) 
        }
        Log.d("HCE_DEBUG", "Respuesta enviada: $responseStr")
        Log.d("HCE_DEBUG", "UID en respuesta: $uid (${uidBytes.size} bytes)")
        return response
    }

    /**
     * Se llama cuando se pierde la conexión NFC o el servicio HCE es desactivado.
     * 
     * @param reason Razón de la desactivación:
     *               - DEACTIVATION_LINK_LOSS: Se perdió la conexión física
     *               - DEACTIVATION_DESELECTED: El lector deseleccionó el servicio
     *               - Otros: Razones desconocidas
     */
    override fun onDeactivated(reason: Int) {
        val reasonText = when (reason) {
            DEACTIVATION_LINK_LOSS -> "DEACTIVATION_LINK_LOSS"
            DEACTIVATION_DESELECTED -> "DEACTIVATION_DESELECTED"
            else -> "UNKNOWN($reason)"
        }
        Log.d("HCE_DEBUG", "HCE desactivado, reason=$reasonText")
    }
}
```

**Funcionalidad:**
- `processCommandApdu()`: Procesa comandos APDU recibidos desde un lector NFC externo
- Verifica si HCE está activo antes de responder
- Retorna el UID del usuario actual como respuesta
- Maneja errores y validaciones de formato
- `onDeactivated()`: Se llama cuando se pierde la conexión NFC

**Nota:** Este servicio debe estar registrado en AndroidManifest.xml con los permisos y metadatos necesarios para HCE.



---

\pagebreak

## 7. DATA Y MODELOS

# CÓDIGO FUENTE - DATA Y MODELOS

## FirebaseRepository.kt

Repositorio que maneja todas las operaciones con Firebase Firestore y Firebase Auth.

```kotlin
package com.example.safepayment.data

import android.util.Patterns
import com.example.safepayment.data.models.Usuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    /**
     * Normaliza un email para usarlo como document ID en Firestore.
     * 
     * Convierte el email a minúsculas y elimina espacios en blanco.
     * Esto asegura que emails como "Usuario@Email.com" y "usuario@email.com"
     * se traten como el mismo email.
     * 
     * @param email Email a normalizar
     * @return Email normalizado (minúsculas, sin espacios)
     */
    private fun normalizarEmail(email: String): String {
        return email.lowercase().trim()
    }

    /**
     * Crea un nuevo usuario en Firestore y también crea documentos auxiliares
     * en las colecciones `pins` y `emails` para búsquedas rápidas sin índices.
     * 
     * Usa una transacción atómica para garantizar que todos los documentos se creen
     * correctamente o ninguno (todo o nada).
     * 
     * @param uid ID único del usuario (generado por Firebase Auth)
     * @param nombre Nombre completo del usuario
     * @param email Correo electrónico del usuario
     * @param pin PIN de 6 dígitos
     * @param password Password generado automáticamente para Firebase Auth (el usuario nunca lo ve).
     *                 NOTA: Este password es solo para uso interno. El usuario solo usa correo + PIN.
     *                 NO se guarda en Firestore por seguridad.
     * @return Result<Unit> Success si se creó correctamente, Failure con el error si falla
     */
    suspend fun crearUsuario(uid: String, nombre: String, email: String, pin: String, password: String): Result<Unit> {
        return try {
            // Paso 1: Validar que todos los datos de entrada sean correctos
            if (nombre.isBlank()) {
                return Result.failure(IllegalArgumentException("El nombre no puede estar vacío"))
            }
            // Validar formato de email usando expresión regular de Android
            if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                return Result.failure(IllegalArgumentException("El email no es válido"))
            }
            // Validar que el PIN tenga exactamente 6 dígitos numéricos
            if (pin.length != 6 || !pin.all { it.isDigit() }) {
                return Result.failure(IllegalArgumentException("El PIN debe ser de 6 dígitos numéricos"))
            }
            
            // Paso 2: Configurar valores iniciales
            // Todos los usuarios nuevos reciben S/ 100.00 de saldo inicial
            val balanceInicial = 100.0
            // Normalizar email para búsquedas consistentes (minúsculas, sin espacios)
            val emailNormalizado = normalizarEmail(email)
            
            // Paso 3: Verificar que el PIN no esté en uso por otro usuario
            val pinDisponible = verificarPinDisponible(pin).getOrElse { return Result.failure(it) }
            if (!pinDisponible) {
                return Result.failure(IllegalArgumentException("El PIN ya está en uso"))
            }
            
            // Paso 4: Verificar que el email no esté en uso por otro usuario
            val emailDisponible = verificarEmailDisponible(email).getOrElse { return Result.failure(it) }
            if (!emailDisponible) {
                return Result.failure(IllegalArgumentException("El email ya está en uso"))
            }
            
            // Paso 5: Crear objeto Usuario (sin guardar password por seguridad)
            // El password solo se usa en Firebase Auth, nunca se guarda en Firestore
            val usuario = Usuario(
                nombre = nombre,
                email = email,
                balance_simulado = balanceInicial,
                pin = pin,
                password = "" // No guardamos el password por seguridad
            )
            
            // Paso 6: Usar transacción atómica para crear todos los documentos
            // Esto garantiza que si falla algo, no se crea nada (todo o nada)
            db.runTransaction { transaction ->
                // Referencias a los 3 documentos que se van a crear
                val usuarioRef = db.collection("usuarios").document(uid)
                val pinRef = db.collection("pins").document(pin)
                val emailRef = db.collection("emails").document(emailNormalizado)
                
                // Verificar nuevamente dentro de la transacción (doble verificación)
                // Esto previene condiciones de carrera si dos usuarios se registran simultáneamente
                val pinDoc = transaction.get(pinRef)
                if (pinDoc.exists()) {
                    throw Exception("El PIN ya está en uso")
                }
                
                val emailDoc = transaction.get(emailRef)
                if (emailDoc.exists()) {
                    throw Exception("El email ya está en uso")
                }
                
                // Crear los 3 documentos de forma atómica:
                // 1. Documento principal del usuario en colección "usuarios"
                transaction.set(usuarioRef, usuario)
                // 2. Documento auxiliar en colección "pins" para búsqueda rápida por PIN
                transaction.set(pinRef, hashMapOf("uid" to uid))
                // 3. Documento auxiliar en colección "emails" para búsqueda rápida por email
                transaction.set(emailRef, hashMapOf("uid" to uid))
                
                null
            }.await()
            
            // Si llegamos aquí, todo se creó correctamente
            Result.success(Unit)
        } catch (e: Exception) {
            // Cualquier error se retorna como Failure
            Result.failure(e)
        }
    }
    
    /**
     * Busca un usuario por su PIN usando la colección auxiliar `pins/{pin}`.
     * Esto evita la necesidad de índices compuestos en Firestore.
     * 
     * @param pin PIN de 6 dígitos del usuario
     * @return Result con Pair(Usuario, UID) si se encuentra, Pair(null, null) si no existe,
     *         o Failure si hay error de red o de Firestore
     */
    suspend fun buscarUsuarioPorPin(pin: String): Result<Pair<Usuario?, String?>> {
        return try {
            // Paso 1: Buscar en la colección auxiliar "pins" usando el PIN como document ID
            // Esto es más eficiente que hacer una query con whereEqualTo
            val pinDoc = db.collection("pins").document(pin).get().await()
            
            // Si el documento no existe, el PIN no está registrado
            if (!pinDoc.exists()) {
                return Result.success(Pair(null, null))
            }
            
            // Paso 2: Obtener el UID asociado a este PIN desde el documento auxiliar
            val uid = pinDoc.getString("uid") ?: return Result.success(Pair(null, null))
            
            // Paso 3: Usar el UID para obtener el documento completo del usuario
            val usuarioDoc = db.collection("usuarios").document(uid).get().await()
            
            // Verificar que el usuario existe (por si hay inconsistencia en la BD)
            if (!usuarioDoc.exists()) {
                // El documento auxiliar existe pero el usuario no (inconsistencia de datos)
                return Result.success(Pair(null, null))
            }
            
            // Paso 4: Convertir el documento de Firestore a objeto Usuario
            val usuario = usuarioDoc.toObject(Usuario::class.java)
            // Retornar el usuario y su UID
            Result.success(Pair(usuario, uid))
        } catch (e: Exception) {
            // Si hay error de red o de Firestore, retornar Failure
            Result.failure(e)
        }
    }
    
    /**
     * Busca un usuario por email y verifica que el PIN coincida.
     * Usa la colección auxiliar `emails/{email_normalizado}` para evitar índices.
     * 
     * @param email Correo electrónico del usuario
     * @param pin PIN de 6 dígitos del usuario
     * @return Result con Pair(Usuario, UID) si se encuentra y PIN coincide, Pair(null, null) si no,
     *         o Failure si hay error de red o de Firestore
     */
    suspend fun buscarUsuarioPorEmailYPin(email: String, pin: String): Result<Pair<Usuario?, String?>> {
        return try {
            // Paso 1: Normalizar el email para búsqueda consistente
            val emailNormalizado = normalizarEmail(email)
            
            // Paso 2: Buscar en la colección auxiliar "emails" usando el email normalizado como document ID
            val emailDoc = db.collection("emails").document(emailNormalizado).get().await()
            
            // Si el email no está registrado, retornar null
            if (!emailDoc.exists()) {
                return Result.success(Pair(null, null))
            }
            
            // Paso 3: Obtener el UID asociado a este email desde el documento auxiliar
            val uid = emailDoc.getString("uid") ?: return Result.success(Pair(null, null))
            
            // Paso 4: Usar el UID para obtener el documento completo del usuario
            val usuarioDoc = db.collection("usuarios").document(uid).get().await()
            
            // Verificar que el usuario existe
            if (!usuarioDoc.exists()) {
                // El documento auxiliar existe pero el usuario no (inconsistencia de datos)
                return Result.success(Pair(null, null))
            }
            
            // Paso 5: Convertir el documento a objeto Usuario
            val usuario = usuarioDoc.toObject(Usuario::class.java)
            
            // Paso 6: Verificar que el PIN ingresado coincida con el PIN del usuario
            // Si no coincide, retornar null (credenciales incorrectas)
            if (usuario?.pin != pin) {
                Result.success(Pair(null, null))
            } else {
                // Si el PIN coincide, retornar el usuario y su UID
                Result.success(Pair(usuario, uid))
            }
        } catch (e: Exception) {
            // Si hay error de red o de Firestore, retornar Failure
            Result.failure(e)
        }
    }
    
    /**
     * Verifica si un PIN está disponible (no está en uso).
     * Usa la colección auxiliar `pins/{pin}` para búsqueda directa sin índices.
     * 
     * @param pin PIN de 6 dígitos a verificar
     * @return Result<Boolean> true si está disponible, false si ya está en uso,
     *         o Failure si hay error de red o de Firestore
     */
    suspend fun verificarPinDisponible(pin: String): Result<Boolean> {
        return try {
            // Buscar directamente en la colección "pins" usando el PIN como document ID
            // Si el documento existe, significa que el PIN ya está en uso
            val pinDoc = db.collection("pins").document(pin).get().await()
            
            // Si el documento no existe, el PIN está disponible (true)
            // Si el documento existe, el PIN no está disponible (false)
            Result.success(!pinDoc.exists())
        } catch (e: Exception) {
            // Si hay error de red o de Firestore, retornar Failure
            Result.failure(e)
        }
    }
    
    /**
     * Verifica si un email está disponible (no está en uso).
     * Usa la colección auxiliar `emails/{email_normalizado}` para búsqueda directa sin índices.
     * 
     * @param email Correo electrónico a verificar
     * @return Result<Boolean> true si está disponible, false si ya está en uso,
     *         o Failure si hay error de red o de Firestore
     */
    suspend fun verificarEmailDisponible(email: String): Result<Boolean> {
        return try {
            // Normalizar el email para búsqueda consistente
            val emailNormalizado = normalizarEmail(email)
            
            // Buscar directamente en la colección "emails" usando el email normalizado como document ID
            // Si el documento existe, significa que el email ya está en uso
            val emailDoc = db.collection("emails").document(emailNormalizado).get().await()
            
            // Si el documento no existe, el email está disponible (true)
            // Si el documento existe, el email no está disponible (false)
            Result.success(!emailDoc.exists())
        } catch (e: Exception) {
            // Si hay error de red o de Firestore, retornar Failure
            Result.failure(e)
        }
    }

    /**
     * Obtiene un usuario por su UID desde Firestore.
     * 
     * @param uid UID del usuario a obtener
     * @return Result<Usuario> Success con el usuario si existe, Failure si no existe o hay error
     */
    suspend fun obtenerUsuario(uid: String): Result<Usuario> {
        return try {
            // Obtener el documento del usuario desde Firestore usando su UID
            val snapshot = db.collection("usuarios").document(uid).get().await()
            // Verificar que el documento existe
            if (snapshot.exists()) {
                // Convertir el documento de Firestore a objeto Usuario
                val usuario = snapshot.toObject(Usuario::class.java)
                    ?: return Result.failure(Exception("Error al parsear usuario"))
                // Retornar el usuario si se parseó correctamente
                Result.success(usuario)
            } else {
                // Si el documento no existe, retornar error
                Result.failure(Exception("Usuario no encontrado"))
            }
        } catch (e: Exception) {
            // Si hay error de red o de Firestore, retornar Failure
            Result.failure(e)
        }
    }

    /**
     * Obtiene un usuario en tiempo real desde Firestore y retorna el ListenerRegistration
     * para que pueda ser removido cuando ya no se necesite, evitando memory leaks.
     * 
     * @param uid ID del usuario a escuchar
     * @param callback Función que se ejecuta cada vez que hay cambios en el usuario
     * @return ListenerRegistration que debe ser guardado y removido en onDestroy()
     */
    fun obtenerUsuarioEnTiempoReal(uid: String, callback: (Usuario?) -> Unit): ListenerRegistration {
        // Configurar listener en tiempo real para el documento del usuario
        return db.collection("usuarios").document(uid)
            .addSnapshotListener { snapshot, error ->
                // Si hay error, notificar al callback con null
                if (error != null) {
                    callback(null)
                    return@addSnapshotListener
                }
                // Si el documento existe, convertirlo a objeto Usuario y notificar
                if (snapshot != null && snapshot.exists()) {
                    val usuario = snapshot.toObject(Usuario::class.java)
                    callback(usuario)
                } else {
                    // Si el documento no existe, notificar con null
                    callback(null)
                }
            }
    }
    
    /**
     * Intenta actualizar el password de un usuario en Firebase Auth.
     * Requiere que el usuario esté autenticado previamente.
     * 
     * @param nuevoPassword Nuevo password a establecer
     * @return Boolean true si se actualizó correctamente, false si falló o el usuario no está autenticado
     */
    suspend fun actualizarPasswordUsuario(nuevoPassword: String): Boolean {
        return try {
            // Obtener el usuario actualmente autenticado
            val user = auth.currentUser
            // Si no hay usuario autenticado, no se puede actualizar
            if (user == null) {
                return false
            }
            
            // Actualizar el password del usuario en Firebase Auth
            user.updatePassword(nuevoPassword).await()
            // Si llegamos aquí, la actualización fue exitosa
            true
        } catch (e: Exception) {
            // Si hay cualquier error, retornar false
            false
        }
    }
}
```

## Usuario.kt

Modelo de datos para usuarios.

```kotlin
package com.example.safepayment.data.models

data class Usuario(
    val nombre: String = "",
    val email: String = "",
    val balance_simulado: Double = 0.0,
    val pin: String = "",  // PIN de 6 dígitos para login
    // NOTA: El campo password ya no se usa. Las contraseñas se manejan solo en Firebase Auth
    // por seguridad, no se guardan en Firestore.
    @Deprecated("No usar. Las contraseñas se manejan solo en Firebase Auth")
    val password: String = ""
)
```

## Transaccion.kt

Modelo de datos para transacciones.

```kotlin
package com.example.safepayment.data.models

import com.google.firebase.Timestamp

data class Transaccion(
    val id: String = "",
    val pasajero_uid: String = "",
    val cobrador_uid: String = "",
    val monto: Double = 0.0,
    val timestamp: Timestamp? = null,
    val estado: String = ""
)
```



---

\pagebreak

## 8. UTILIDADES Y COMPONENTES

# CÓDIGO FUENTE - UTILIDADES Y COMPONENTES

## NetworkMonitor.kt

Clase que monitorea el estado de la conexión a Internet.

```kotlin
package com.example.safepayment.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * Clase que monitorea el estado de la conexión a Internet en tiempo real.
 * 
 * Usa ConnectivityManager.NetworkCallback para detectar cambios en la conectividad
 * y actualiza automáticamente el estado cuando se conecta o desconecta.
 * 
 * @param context Contexto de la aplicación para acceder a ConnectivityManager
 */
class NetworkMonitor(private val context: Context) {
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val _isConnected = MutableLiveData<Boolean>()
    val isConnected: LiveData<Boolean> = _isConnected
    
    /**
     * Callback que se ejecuta cuando cambia el estado de la red.
     * Actualiza automáticamente el LiveData _isConnected.
     */
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isConnected.postValue(true)
        }
        
        override fun onLost(network: Network) {
            _isConnected.postValue(false)
        }
        
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            _isConnected.postValue(hasInternet)
        }
    }
    
    init {
        checkConnectivity()
        registerNetworkCallback()
    }
    
    private fun checkConnectivity() {
        val isConnected = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected == true
        }
        _isConnected.value = isConnected
    }
    
    private fun registerNetworkCallback() {
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build()
        
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
    }
    
    /**
     * Desregistra el callback de red para evitar memory leaks.
     * 
     * Debe llamarse en onDestroy() de las Activities que usen NetworkMonitor.
     */
    fun unregister() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
    
    /**
     * Verifica si hay conexión a Internet en este momento.
     * 
     * @return true si hay conexión a Internet válida, false si no hay conexión
     */
    fun hasInternetConnection(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected == true
        }
    }
}
```

## NoInternetScreen.kt

Componente Compose que muestra una pantalla cuando no hay conexión a Internet.

```kotlin
package com.example.safepayment.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safepayment.ui.theme.*

@Composable
fun NoInternetScreen(
    onRetry: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono de WiFi
            // (Icono removido de la documentación)
            
            Text(
                text = "Sin conexión a Internet",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Text(
                text = "No tienes conexión a Internet.\nPor favor, verifica tu conexión y vuelve a intentar.",
                color = TextSecondary,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonPrimary,
                    contentColor = Color.White
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "Reintentar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
```

## CurrentUserHolder.kt

Singleton simple que mantiene el UID del usuario actual en memoria.

```kotlin
package com.example.safepayment.util

object CurrentUserHolder {
    var uid: String? = null
}
```

## SaldoInsuficienteException.kt

Excepción personalizada para cuando un usuario no tiene saldo suficiente.

```kotlin
package com.example.safepayment.util

class SaldoInsuficienteException : Exception("Saldo insuficiente")
```



---

\pagebreak

## 9. THEME Y UI

# CÓDIGO FUENTE - THEME Y UI

## Theme.kt

Configuración del tema de Material Design 3 para la aplicación.

```kotlin
package com.example.safepayment.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueLight,
    secondary = SecondaryGrayLight,
    tertiary = ErrorRedLight,
    background = BackgroundGray,
    surface = SecondaryGrayDark,
    onPrimary = BackgroundWhite,
    onSecondary = BackgroundWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = SecondaryGray,
    tertiary = ErrorRed,
    background = BackgroundGray,
    surface = BackgroundWhite,
    onPrimary = BackgroundWhite,
    onSecondary = BackgroundWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun SafePaymentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

## Color.kt

Definición de todos los colores utilizados en la aplicación.

```kotlin
package com.example.safepayment.ui.theme

import androidx.compose.ui.graphics.Color

// Colores principales tipo banco
val PrimaryBlue = Color(0xFF1E3A5F)
val PrimaryBlueDark = Color(0xFF152A47)
val PrimaryBlueLight = Color(0xFF2E5A8F)

// Colores secundarios
val SecondaryGray = Color(0xFF4A5568)
val SecondaryGrayLight = Color(0xFF718096)
val SecondaryGrayDark = Color(0xFF2D3748)

// Colores de estado
val SuccessGreen = Color(0xFF2D7A4E)
val SuccessGreenLight = Color(0xFF38A169)
val WarningOrange = Color(0xFFC05621)
val ErrorRed = Color(0xFFC53030)
val ErrorRedLight = Color(0xFFE53E3E)

// Colores neutros
val BackgroundWhite = Color(0xFFFFFFFF)
val BackgroundGray = Color(0xFFF7FAFC)
val TextPrimary = Color(0xFF1A202C)
val TextSecondary = Color(0xFF4A5568)
val TextTertiary = Color(0xFF718096)
val Divider = Color(0xFFE2E8F0)

// Colores de botones
val ButtonPrimary = Color(0xFF1E3A5F)
val ButtonPrimaryPressed = Color(0xFF152A47)
val ButtonSecondary = Color(0xFF4A5568)
val ButtonSuccess = Color(0xFF2D7A4E)
val ButtonWarning = Color(0xFFC05621)
val ButtonDanger = Color(0xFFC53030)

// Colores legacy para compatibilidad con Theme.kt
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
```

## ResponsiveUtils.kt

Utilidades para hacer la UI responsive según el tamaño de pantalla.

```kotlin
package com.example.safepayment.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ScreenSize(
    val width: Dp,
    val height: Dp,
    val isSmall: Boolean,
    val isMedium: Boolean,
    val isLarge: Boolean
)

/**
 * Obtiene el tamaño de la pantalla y la clasifica como pequeña, mediana o grande.
 * 
 * Usa el smallestScreenWidthDp para determinar el tamaño:
 * - Pequeña: < 360dp (teléfonos pequeños)
 * - Mediana: 360dp - 599dp (teléfonos normales)
 * - Grande: >= 600dp (tablets)
 * 
 * @return ScreenSize con las dimensiones y clasificación de la pantalla
 */
@Composable
fun getScreenSize(): ScreenSize {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val smallestWidth = configuration.smallestScreenWidthDp
    
    return ScreenSize(
        width = screenWidth,
        height = screenHeight,
        isSmall = smallestWidth < 360,
        isMedium = smallestWidth >= 360 && smallestWidth < 600,
        isLarge = smallestWidth >= 600
    )
}

/**
 * Ajusta el padding según el tamaño de pantalla.
 * 
 * En pantallas pequeñas reduce el padding al 75%, en pantallas grandes lo aumenta al 125%.
 * 
 * @param base Padding base a ajustar
 * @return Padding ajustado según el tamaño de pantalla
 */
@Composable
fun responsivePadding(base: Dp): Dp {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.75f
        screenSize.isLarge -> base * 1.25f
        else -> base
    }
}

/**
 * Ajusta el tamaño de fuente según el tamaño de pantalla.
 * 
 * En pantallas pequeñas reduce la fuente al 75%, en pantallas grandes la aumenta al 115%.
 * 
 * @param base Tamaño de fuente base a ajustar
 * @return Tamaño de fuente ajustado según el tamaño de pantalla
 */
@Composable
fun responsiveFontSize(base: TextUnit): TextUnit {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.75f
        screenSize.isLarge -> base * 1.15f
        else -> base
    }
}

/**
 * Ajusta el tamaño de fuente de títulos con más granularidad.
 * 
 * Para títulos grandes, ajusta más agresivamente en pantallas pequeñas para evitar
 * que se corten o se vean demasiado grandes.
 * 
 * @param base Tamaño de fuente base del título
 * @return Tamaño de fuente ajustado con mayor granularidad
 */
@Composable
fun responsiveTitleFontSize(base: TextUnit): TextUnit {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    
    // Para títulos grandes, ajustar más agresivamente en pantallas pequeñas
    return when {
        screenWidth < 320 -> base * 0.55f   // Muy pequeño (pantallas muy pequeñas)
        screenWidth < 360 -> base * 0.65f   // Pequeño
        screenWidth < 400 -> base * 0.75f   // Pequeño-mediano
        screenWidth < 480 -> base * 0.85f   // Mediano
        screenWidth < 600 -> base * 0.95f   // Mediano-grande
        else -> base * 1.1f                 // Grande
    }
}

/**
 * Ajusta el espaciado entre elementos según el tamaño de pantalla.
 * 
 * En pantallas pequeñas reduce el espaciado al 80%, en pantallas grandes lo aumenta al 120%.
 * 
 * @param base Espaciado base a ajustar
 * @return Espaciado ajustado según el tamaño de pantalla
 */
@Composable
fun responsiveSpacing(base: Dp): Dp {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.8f
        screenSize.isLarge -> base * 1.2f
        else -> base
    }
}
```

**Funciones principales:**
- `getScreenSize()`: Obtiene el tamaño de la pantalla y clasifica si es pequeña, mediana o grande
- `responsivePadding()`: Ajusta el padding según el tamaño de pantalla
- `responsiveFontSize()`: Ajusta el tamaño de fuente según el tamaño de pantalla
- `responsiveTitleFontSize()`: Ajusta el tamaño de fuente de títulos con más granularidad
- `responsiveSpacing()`: Ajusta el espaciado entre elementos según el tamaño de pantalla


---

## NOTAS FINALES

Código fuente del proyecto SafePayment, organizado por módulos y funcionalidades principales.

**Estructura del Proyecto:**
- Lenguaje: Kotlin
- Framework UI: Jetpack Compose
- Backend: Firebase (Auth + Firestore)
- Tecnología NFC: Host Card Emulation (HCE) + Reader Mode
- Arquitectura: MVVM (Model-View-ViewModel)

**Características principales:**
- Sistema de autenticación con email + PIN
- Transacciones NFC entre dispositivos
- Modo cobrar (HCE) y modo pagar (Reader)
- Modo autocobro para múltiples usuarios
- Historial de transacciones en tiempo real
- Monitoreo de conexión a Internet
- UI responsive adaptada a diferentes tamaños de pantalla

---




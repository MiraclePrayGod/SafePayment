# CODIGO FUENTE - Tema de la Aplicacion

## Color.kt

### Importacion de modulos necesarios

```kotlin
import androidx.compose.ui.graphics.Color  // Clase Color de Compose
```

### Colores principales tipo banco

```kotlin
val PrimaryBlue = Color(0xFF1E3A5F)  // Azul principal oscuro
val PrimaryBlueDark = Color(0xFF152A47)  // Azul principal mas oscuro
val PrimaryBlueLight = Color(0xFF2E5A8F)  // Azul principal claro
```

### Colores secundarios

```kotlin
val SecondaryGray = Color(0xFF4A5568)  // Gris secundario
val SecondaryGrayLight = Color(0xFF718096)  // Gris secundario claro
val SecondaryGrayDark = Color(0xFF2D3748)  // Gris secundario oscuro
```

### Colores de estado

```kotlin
val SuccessGreen = Color(0xFF2D7A4E)  // Verde de exito
val SuccessGreenLight = Color(0xFF38A169)  // Verde de exito claro
val WarningOrange = Color(0xFFC05621)  // Naranja de advertencia
val ErrorRed = Color(0xFFC53030)  // Rojo de error
val ErrorRedLight = Color(0xFFE53E3E)  // Rojo de error claro
```

### Colores neutros

```kotlin
val BackgroundWhite = Color(0xFFFFFFFF)  // Fondo blanco
val BackgroundGray = Color(0xFFF7FAFC)  // Fondo gris claro
val TextPrimary = Color(0xFF1A202C)  // Texto principal (muy oscuro)
val TextSecondary = Color(0xFF4A5568)  // Texto secundario (gris)
val TextTertiary = Color(0xFF718096)  // Texto terciario (gris claro)
val Divider = Color(0xFFE2E8F0)  // Color de divisores
```

### Colores de botones

```kotlin
val ButtonPrimary = Color(0xFF1E3A5F)  // Boton primario
val ButtonPrimaryPressed = Color(0xFF152A47)  // Boton primario presionado
val ButtonSecondary = Color(0xFF4A5568)  // Boton secundario
val ButtonSuccess = Color(0xFF2D7A4E)  // Boton de exito
val ButtonWarning = Color(0xFFC05621)  // Boton de advertencia
val ButtonDanger = Color(0xFFC53030)  // Boton de peligro
```

### Colores legacy para compatibilidad

```kotlin
val Purple80 = Color(0xFFD0BCFF)  // Morado claro (legacy)
val PurpleGrey80 = Color(0xFFCCC2DC)  // Morado gris claro (legacy)
val Pink80 = Color(0xFFEFB8C8)  // Rosa claro (legacy)
val Purple40 = Color(0xFF6650a4)  // Morado oscuro (legacy)
val PurpleGrey40 = Color(0xFF625b71)  // Morado gris oscuro (legacy)
val Pink40 = Color(0xFF7D5260)  // Rosa oscuro (legacy)
```

## Theme.kt

### Importacion de modulos necesarios

```kotlin
import android.app.Activity  // Actividad de Android
import android.os.Build  // Version de Android
import androidx.compose.foundation.isSystemInDarkTheme  // Verificar si el sistema esta en modo oscuro
import androidx.compose.material3.MaterialTheme  // Tema de Material Design 3
import androidx.compose.material3.darkColorScheme  // Esquema de colores oscuro
import androidx.compose.material3.dynamicDarkColorScheme  // Esquema de colores dinamico oscuro
import androidx.compose.material3.dynamicLightColorScheme  // Esquema de colores dinamico claro
import androidx.compose.material3.lightColorScheme  // Esquema de colores claro
import androidx.compose.runtime.Composable  // Anotacion para funciones Composable
import androidx.compose.ui.platform.LocalContext  // Contexto local
```

### Esquema de colores oscuro

```kotlin
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueLight,  // Color primario
    secondary = SecondaryGrayLight,  // Color secundario
    tertiary = ErrorRedLight,  // Color terciario
    background = BackgroundGray,  // Color de fondo
    surface = SecondaryGrayDark,  // Color de superficie
    onPrimary = BackgroundWhite,  // Color sobre primario
    onSecondary = BackgroundWhite,  // Color sobre secundario
    onBackground = TextPrimary,  // Color sobre fondo
    onSurface = TextPrimary  // Color sobre superficie
)
```

### Esquema de colores claro

```kotlin
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,  // Color primario
    secondary = SecondaryGray,  // Color secundario
    tertiary = ErrorRed,  // Color terciario
    background = BackgroundGray,  // Color de fondo
    surface = BackgroundWhite,  // Color de superficie
    onPrimary = BackgroundWhite,  // Color sobre primario
    onSecondary = BackgroundWhite,  // Color sobre secundario
    onBackground = TextPrimary,  // Color sobre fondo
    onSurface = TextPrimary  // Color sobre superficie
)
```

### Funcion Composable que aplica el tema de SafePayment

```kotlin
@Composable
fun SafePaymentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),  // Si usar tema oscuro (por defecto sigue el sistema)
    dynamicColor: Boolean = true,  // Si usar colores dinamicos (Android 12+)
    content: @Composable () -> Unit  // Contenido al que se aplica el tema
) {
    // Determinar el esquema de colores a usar
    val colorScheme = when {
        // Si dynamicColor esta habilitado y el dispositivo es Android 12+ (API 31+)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            // Usar colores dinamicos del sistema
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        
        // Si no se usan colores dinamicos, usar esquema personalizado
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Aplicar el tema de Material Design 3
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,  // Tipografia definida en Type.kt
        content = content
    )
}
```


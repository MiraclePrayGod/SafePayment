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

@Composable
fun responsivePadding(base: Dp): Dp {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.75f
        screenSize.isLarge -> base * 1.25f
        else -> base
    }
}

@Composable
fun responsiveFontSize(base: TextUnit): TextUnit {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.75f
        screenSize.isLarge -> base * 1.15f
        else -> base
    }
}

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


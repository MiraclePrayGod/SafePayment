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


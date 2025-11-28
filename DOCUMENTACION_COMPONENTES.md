# CODIGO FUENTE - Componentes de UI

## NoInternetScreen.kt

### Importacion de modulos necesarios

```kotlin
import androidx.compose.foundation.layout.*  // Componentes de layout
import androidx.compose.material3.*  // Componentes Material Design 3
import androidx.compose.runtime.Composable  // Anotacion para funciones Composable
import androidx.compose.ui.*  // Componentes de UI
import androidx.compose.ui.text.font.FontWeight  // Peso de fuente
import androidx.compose.ui.text.style.TextAlign  // Alineacion de texto
import androidx.compose.ui.unit.dp  // Unidades de dimension
import androidx.compose.ui.unit.sp  // Unidades de tamaño de fuente
import com.example.safepayment.ui.theme.*  // Tema de la aplicacion
```

### Funcion Composable que muestra una pantalla cuando no hay conexion a Internet

```kotlin
@Composable
fun NoInternetScreen(
    onRetry: () -> Unit = {}  // Funcion callback para reintentar (opcional)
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
            Text(
                text = "📶",
                fontSize = 80.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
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
            
            // Boton para reintentar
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

## ResponsiveUtils.kt

### Importacion de modulos necesarios

```kotlin
import androidx.compose.runtime.Composable  // Anotacion para funciones Composable
import androidx.compose.ui.platform.LocalConfiguration  // Configuracion del dispositivo
import androidx.compose.ui.unit.Dp  // Unidades de dimension
import androidx.compose.ui.unit.TextUnit  // Unidades de tamaño de texto
import androidx.compose.ui.unit.dp  // Unidades de dimension
import androidx.compose.ui.unit.sp  // Unidades de tamaño de fuente
```

### Clase de datos que representa el tamaño de la pantalla

```kotlin
data class ScreenSize(
    val width: Dp,  // Ancho de la pantalla
    val height: Dp,  // Alto de la pantalla
    val isSmall: Boolean,  // Si la pantalla es pequena (smallestWidth < 360dp)
    val isMedium: Boolean,  // Si la pantalla es mediana (360dp <= smallestWidth < 600dp)
    val isLarge: Boolean  // Si la pantalla es grande (smallestWidth >= 600dp)
)
```

### Funcion que obtiene el tamaño de la pantalla actual

```kotlin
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
```

### Funcion que calcula padding responsive segun el tamaño de la pantalla

```kotlin
@Composable
fun responsivePadding(base: Dp): Dp {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.75f  // Reducir padding en pantallas pequenas
        screenSize.isLarge -> base * 1.25f  // Aumentar padding en pantallas grandes
        else -> base  // Mantener padding original en pantallas medianas
    }
}
```

### Funcion que calcula tamaño de fuente responsive segun el tamaño de la pantalla

```kotlin
@Composable
fun responsiveFontSize(base: TextUnit): TextUnit {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.75f  // Reducir tamaño de fuente en pantallas pequenas
        screenSize.isLarge -> base * 1.15f  // Aumentar tamaño de fuente en pantallas grandes
        else -> base  // Mantener tamaño original en pantallas medianas
    }
}
```

### Funcion que calcula tamaño de fuente responsive para titulos grandes

```kotlin
@Composable
fun responsiveTitleFontSize(base: TextUnit): TextUnit {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    
    // Para titulos grandes, ajustar mas agresivamente en pantallas pequenas
    return when {
        screenWidth < 320 -> base * 0.55f   // Muy pequeno (pantallas muy pequenas)
        screenWidth < 360 -> base * 0.65f   // Pequeno
        screenWidth < 400 -> base * 0.75f   // Pequeno-mediano
        screenWidth < 480 -> base * 0.85f   // Mediano
        screenWidth < 600 -> base * 0.95f   // Mediano-grande
        else -> base * 1.1f                 // Grande
    }
}
```

### Funcion que calcula espaciado responsive segun el tamaño de la pantalla

```kotlin
@Composable
fun responsiveSpacing(base: Dp): Dp {
    val screenSize = getScreenSize()
    return when {
        screenSize.isSmall -> base * 0.8f  // Reducir espaciado en pantallas pequenas
        screenSize.isLarge -> base * 1.2f  // Aumentar espaciado en pantallas grandes
        else -> base  // Mantener espaciado original en pantallas medianas
    }
}
```


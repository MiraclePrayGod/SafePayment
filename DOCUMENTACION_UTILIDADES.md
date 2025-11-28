# CODIGO FUENTE - Utilidades

## NetworkMonitor.kt

### Importacion de modulos necesarios

```kotlin
import android.content.Context  // Contexto de la aplicacion
import android.net.ConnectivityManager  // Gestion de conectividad
import android.net.Network  // Red del sistema
import android.net.NetworkCapabilities  // Capacidades de la red
import android.net.NetworkRequest  // Solicitud de red
import android.os.Build  // Version de Android
import androidx.lifecycle.LiveData  // LiveData de solo lectura
import androidx.lifecycle.MutableLiveData  // LiveData mutable
```

### Variables de instancia

```kotlin
private val connectivityManager  // Gestor de conectividad del sistema
private val _isConnected = MutableLiveData<Boolean>()  // Estado de conexion mutable
val isConnected: LiveData<Boolean> = _isConnected  // Estado de conexion publico de solo lectura
```

### Funcion callback que se ejecuta cuando cambia el estado de la red

```kotlin
private val networkCallback = object : ConnectivityManager.NetworkCallback() {
    override fun onAvailable(network: Network) {
        // Se ejecuta cuando una red esta disponible
        _isConnected.postValue(true)
    }
    
    override fun onLost(network: Network) {
        // Se ejecuta cuando se pierde la conexion a una red
        _isConnected.postValue(false)
    }
    
    override fun onCapabilitiesChanged(
        network: Network,
        networkCapabilities: NetworkCapabilities
    ) {
        // Se ejecuta cuando cambian las capacidades de la red
        val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        _isConnected.postValue(hasInternet)
    }
}
```

### Funcion que se ejecuta al inicializar la clase

```kotlin
init {
    checkConnectivity()  // Verificar estado inicial de la conexion
    registerNetworkCallback()  // Registrar callback para cambios de red
}
```

### Funcion que verifica el estado actual de la conexion

```kotlin
private fun checkConnectivity() {
    val isConnected = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        // Para Android 6.0+ (API 23+)
        val network = connectivityManager.activeNetwork ?: return
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } else {
        // Para versiones anteriores a Android 6.0
        @Suppress("DEPRECATION")
        val networkInfo = connectivityManager.activeNetworkInfo
        networkInfo?.isConnected == true
    }
    _isConnected.value = isConnected
}
```

### Funcion que registra el callback para recibir notificaciones de cambios de red

```kotlin
private fun registerNetworkCallback() {
    val networkRequest = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)  // Requiere capacidad de Internet
        .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)  // Requiere validacion de Internet
        .build()
    
    connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
}
```

### Funcion que desregistra el callback cuando ya no se necesita

```kotlin
fun unregister() {
    connectivityManager.unregisterNetworkCallback(networkCallback)
}
```

### Funcion que verifica si hay conexion a Internet en el momento actual

```kotlin
fun hasInternetConnection(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        // Para Android 6.0+ (API 23+)
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } else {
        // Para versiones anteriores a Android 6.0
        @Suppress("DEPRECATION")
        val networkInfo = connectivityManager.activeNetworkInfo
        networkInfo?.isConnected == true
    }
}
```

## CurrentUserHolder.kt

### Importacion de modulos necesarios

```kotlin
// No requiere importaciones especiales
```

### Objeto singleton que mantiene el UID del usuario actual en memoria

```kotlin
object CurrentUserHolder {
    var uid: String? = null  // UID del usuario actual, null si no hay usuario logueado
}
```

Este objeto se usa para acceder rapidamente al UID del usuario sin necesidad de consultar Firebase Auth cada vez. Se actualiza cuando el usuario inicia sesion y se limpia cuando cierra sesion.

## SaldoInsuficienteException.kt

### Importacion de modulos necesarios

```kotlin
// No requiere importaciones especiales, solo extiende Exception
```

### Excepcion personalizada que se lanza cuando un usuario no tiene saldo suficiente para realizar una transaccion

```kotlin
class SaldoInsuficienteException : Exception("Saldo insuficiente")
```

Esta excepcion se usa en las funciones de procesamiento de pagos y cobros para indicar que el usuario no tiene suficiente saldo para completar la transaccion.


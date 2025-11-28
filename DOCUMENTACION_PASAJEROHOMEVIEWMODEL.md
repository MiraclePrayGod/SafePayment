# CODIGO FUENTE - PasajeroHomeViewModel.kt

## Importacion de modulos necesarios

```kotlin
import android.content.SharedPreferences  // Almacenamiento persistente
import android.util.Log  // Registro de mensajes de depuracion
import androidx.lifecycle.ViewModel  // Clase base para ViewModels
import androidx.lifecycle.viewModelScope  // Scope de coroutines para ViewModel
import com.example.safepayment.data.FirebaseRepository  // Repositorio para acceso a datos
import com.example.safepayment.data.models.Usuario  // Modelo de datos de usuario
import com.example.safepayment.util.CurrentUserHolder  // Holder del UID del usuario
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import com.google.firebase.firestore.ListenerRegistration  // Registro de listener
import kotlinx.coroutines.flow.*  // Flujos de estado
```

## Clase de datos para el estado de la UI

```kotlin
data class PasajeroHomeUiState(
    val nombre: String = "",  // Nombre del usuario actual
    val saldo: Double = 0.0,  // Saldo disponible del usuario
    val isPagoActivo: Boolean = false,  // Si el modo pago (HCE) esta activo
    val message: String? = null  // Mensaje temporal para mostrar al usuario
)
```

## Variables de instancia

```kotlin
private val repository: FirebaseRepository  // Repositorio para acceso a datos
private val auth: FirebaseAuth  // Instancia de autenticacion
private val prefs: SharedPreferences  // Almacenamiento persistente
private val _uiState = MutableStateFlow(PasajeroHomeUiState(...))  // Estado mutable interno
val uiState: StateFlow<PasajeroHomeUiState> = _uiState.asStateFlow()  // Estado publico de solo lectura
private var listenerRegistration: ListenerRegistration? = null  // Listener de Firestore
```

## Funciones principales

### Funcion que se ejecuta cuando se crea el ViewModel

```kotlin
init {
    cargarDatosIniciales()
    cargarDatosUsuario()
}
```

### Funcion que carga los datos del usuario desde cache local

```kotlin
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
```

### Funcion que configura un listener de Firestore para obtener los datos del usuario en tiempo real

```kotlin
private fun cargarDatosUsuario() {
    val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
    
    // Remover listener anterior si existe
    listenerRegistration?.remove()
    
    // Crear nuevo listener que se ejecuta cada vez que los datos del usuario cambian
    listenerRegistration = repository.obtenerUsuarioEnTiempoReal(uid) { usuario ->
        if (usuario != null) {
            viewModelScope.launch {
                actualizarUI(usuario)
            }
        }
    }
}
```

### Funcion que actualiza la UI con los datos del usuario

```kotlin
private fun actualizarUI(usuario: Usuario) {
    _uiState.update { state ->
        state.copy(
            nombre = usuario.nombre,
            saldo = usuario.balance_simulado
        )
    }
    
    // Guardar en cache
    val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
    prefs.edit()
        .putString("user_name_$uid", usuario.nombre)
        .putFloat("user_balance_$uid", usuario.balance_simulado.toFloat())
        .apply()
}
```

### Funcion que alterna el estado del modo pago (HCE)

```kotlin
fun togglePago() {
    val nuevoEstado = !_uiState.value.isPagoActivo
    // Guardar el estado en SharedPreferences para que CardEmulationService pueda leerlo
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
```

### Funcion que limpia el mensaje temporal

```kotlin
fun clearMessage() {
    _uiState.update { it.copy(message = null) }
}
```

### Funcion que se ejecuta cuando el ViewModel se limpia

```kotlin
override fun onCleared() {
    super.onCleared()
    // Remover listener de Firestore para evitar memory leaks
    listenerRegistration?.remove()
    listenerRegistration = null
}
```

## Factory para crear el ViewModel

```kotlin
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


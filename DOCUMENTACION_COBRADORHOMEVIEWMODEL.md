# CODIGO FUENTE - CobradorHomeViewModel.kt

## Importacion de modulos necesarios

```kotlin
import android.content.SharedPreferences  // Almacenamiento persistente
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
data class CobradorHomeUiState(
    val nombre: String = "",  // Nombre del usuario actual
    val saldo: Double = 0.0,  // Saldo disponible del usuario
    val estado: String = "Listo para cobrar",  // Mensaje de estado actual
    val isReading: Boolean = false,  // Si el dispositivo esta en modo LECTOR
    val isLoading: Boolean = false,  // Si hay una transaccion en proceso
    val autoCobroEnabled: Boolean = false,  // Si el modo autocobro esta activo
    val message: String? = null  // Mensaje temporal para mostrar al usuario
)
```

## Variables de instancia

```kotlin
private val repository: FirebaseRepository  // Repositorio para acceso a datos
private val auth: FirebaseAuth  // Instancia de autenticacion
private val prefs: SharedPreferences  // Almacenamiento persistente
private val _uiState = MutableStateFlow(CobradorHomeUiState())  // Estado mutable interno
val uiState: StateFlow<CobradorHomeUiState> = _uiState.asStateFlow()  // Estado publico de solo lectura
```

## Funciones principales

### Funcion que se ejecuta cuando se crea el ViewModel

```kotlin
init {
    cargarDatosIniciales()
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

### Funcion que actualiza el nombre del usuario en el estado

```kotlin
fun updateNombre(nombre: String) {
    _uiState.update { it.copy(nombre = nombre) }
}
```

### Funcion que actualiza el saldo del usuario en el estado

```kotlin
fun updateSaldo(saldo: Double) {
    _uiState.update { it.copy(saldo = saldo) }
}
```

### Funcion que actualiza el mensaje de estado

```kotlin
fun updateStatus(estado: String) {
    _uiState.update { it.copy(estado = estado) }
}
```

### Funcion que actualiza si el dispositivo esta en modo lectura

```kotlin
fun updateIsReading(isReading: Boolean) {
    _uiState.update { it.copy(isReading = isReading) }
}
```

### Funcion que actualiza si hay una transaccion en proceso

```kotlin
fun updateIsLoading(isLoading: Boolean) {
    _uiState.update { it.copy(isLoading = isLoading) }
}
```

### Funcion que muestra un mensaje temporal al usuario

```kotlin
fun showMessage(message: String) {
    _uiState.update { it.copy(message = message) }
}
```

### Funcion que limpia el mensaje temporal

```kotlin
fun clearMessage() {
    _uiState.update { it.copy(message = null) }
}
```

### Funcion que actualiza si el modo autocobro esta activo

```kotlin
fun updateAutoCobroEnabled(enabled: Boolean) {
    _uiState.update { it.copy(autoCobroEnabled = enabled) }
}
```

## Factory para crear el ViewModel

```kotlin
class CobradorHomeViewModelFactory(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CobradorHomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CobradorHomeViewModel(repository, auth, prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
```


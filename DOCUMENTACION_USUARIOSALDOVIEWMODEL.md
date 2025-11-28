# CODIGO FUENTE - UsuarioSaldoViewModel.kt

## Importacion de modulos necesarios

```kotlin
import androidx.lifecycle.ViewModel  // Clase base para ViewModels
import androidx.lifecycle.viewModelScope  // Scope de coroutines para ViewModel
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import com.google.firebase.firestore.FirebaseFirestore  // Base de datos Firestore
import com.google.firebase.firestore.ListenerRegistration  // Registro de listener
import kotlinx.coroutines.flow.*  // Flujos de estado
```

## Clase de datos para el estado de la UI

```kotlin
data class UsuarioSaldoUiState(
    val nombre: String = "-",  // Nombre del usuario
    val email: String = "-",  // Email del usuario
    val tipo: String = "-",  // Tipo de usuario (deprecado, siempre "Usuario")
    val saldo: Double = 0.0,  // Saldo disponible del usuario
    val estado: String = "",  // Mensaje de estado
    val isLoading: Boolean = false  // Si se estan cargando los datos
)
```

## Variables de instancia

```kotlin
private val auth: FirebaseAuth  // Instancia de autenticacion
private val db: FirebaseFirestore  // Instancia de Firestore
private val _uiState = MutableStateFlow(UsuarioSaldoUiState())  // Estado mutable interno
val uiState: StateFlow<UsuarioSaldoUiState> = _uiState.asStateFlow()  // Estado publico de solo lectura
private var listenerRegistration: ListenerRegistration? = null  // Listener de Firestore
```

## Funciones principales

### Funcion que carga los datos del usuario en tiempo real desde Firestore

```kotlin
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
    
    // Crear listener que se ejecuta cada vez que los datos del usuario cambian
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
                    tipo = "Usuario",  // Ya no hay tipos, solo mostramos "Usuario"
                    saldo = saldo,
                    estado = "Datos actualizados"
                )
            }
        } else {
            _uiState.update { it.copy(estado = "Usuario no encontrado") }
        }
    }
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


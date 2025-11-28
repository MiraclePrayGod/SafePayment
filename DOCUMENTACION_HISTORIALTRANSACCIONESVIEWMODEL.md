# CODIGO FUENTE - HistorialTransaccionesViewModel.kt

## Importacion de modulos necesarios

```kotlin
import androidx.lifecycle.ViewModel  // Clase base para ViewModels
import androidx.lifecycle.viewModelScope  // Scope de coroutines para ViewModel
import com.example.safepayment.data.models.Transaccion  // Modelo de transaccion
import com.google.firebase.auth.FirebaseAuth  // Autenticacion Firebase
import com.google.firebase.firestore.FirebaseFirestore  // Base de datos Firestore
import kotlinx.coroutines.flow.*  // Flujos de estado
import kotlinx.coroutines.*  // Operaciones asincronas
```

## Clase de datos para el estado de la UI

```kotlin
data class HistorialTransaccionesUiState(
    val transacciones: List<Transaccion> = emptyList(),  // Lista de transacciones
    val nombresUsuarios: Map<String, String> = emptyMap(),  // Mapa de UID a nombre de usuario
    val currentUid: String = "",  // UID del usuario actual
    val estado: String = "",  // Mensaje de estado
    val isLoading: Boolean = false  // Si se esta cargando el historial
)
```

## Variables de instancia

```kotlin
private val auth: FirebaseAuth  // Instancia de autenticacion
private val db: FirebaseFirestore  // Instancia de Firestore
private val _uiState = MutableStateFlow(HistorialTransaccionesUiState())  // Estado mutable interno
val uiState: StateFlow<HistorialTransaccionesUiState> = _uiState.asStateFlow()  // Estado publico de solo lectura
```

## Funciones principales

### Funcion que carga el historial de transacciones del usuario

```kotlin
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
            
            // Buscar transacciones donde el usuario es pasajero
            val qPasajero = coleccion.whereEqualTo("pasajero_uid", currentUser.uid)
            // Buscar transacciones donde el usuario es cobrador
            val qCobrador = coleccion.whereEqualTo("cobrador_uid", currentUser.uid)
            
            val snapPasajero = qPasajero.get().await()
            val snapCobrador = qCobrador.get().await()
            
            val lista = mutableListOf<Transaccion>()
            
            // Agregar transacciones donde el usuario es pasajero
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
            
            // Agregar transacciones donde el usuario es cobrador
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
            
            // Eliminar duplicados y ordenar por fecha descendente
            val listaSinDuplicados = lista.distinctBy { it.id }
            val listaOrdenada = listaSinDuplicados.sortedByDescending { 
                it.timestamp?.toDate()?.time ?: 0L 
            }
            
            // Obtener UIDs unicos de todos los usuarios involucrados
            val uidsUnicos = listaOrdenada.flatMap { 
                listOf(it.pasajero_uid, it.cobrador_uid) 
            }.distinct()
            
            _uiState.update { 
                it.copy(
                    transacciones = listaOrdenada,
                    isLoading = false
                )
            }
            
            // Cargar nombres de usuarios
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
```

### Funcion que carga los nombres de los usuarios involucrados en las transacciones

```kotlin
private fun cargarNombresUsuarios(uids: List<String>) {
    if (uids.isEmpty()) {
        return
    }
    
    viewModelScope.launch {
        val nombresMap = mutableMapOf<String, String>()
        var completados = 0
        val total = uids.size
        
        // Cargar nombre de cada usuario
        uids.forEach { uid ->
            try {
                val doc = db.collection("usuarios").document(uid).get().await()
                val nombre = doc.getString("nombre") ?: "Usuario"
                nombresMap[uid] = nombre
            } catch (e: Exception) {
                // Si hay error, usar UID truncado como fallback
                nombresMap[uid] = uid.take(8) + "..."
            } finally {
                completados++
                // Actualizar estado cuando se completen todos
                if (completados == total) {
                    _uiState.update { it.copy(nombresUsuarios = nombresMap) }
                }
            }
        }
    }
}
```

## Factory para crear el ViewModel

```kotlin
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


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



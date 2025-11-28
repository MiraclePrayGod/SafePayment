package com.example.safepayment.ui.saldo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuarioSaldoUiState(
    val nombre: String = "-",
    val email: String = "-",
    val tipo: String = "-",
    val saldo: Double = 0.0,
    val estado: String = "",
    val isLoading: Boolean = false
)

class UsuarioSaldoViewModel(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UsuarioSaldoUiState())
    val uiState: StateFlow<UsuarioSaldoUiState> = _uiState.asStateFlow()
    
    private var listenerRegistration: ListenerRegistration? = null
    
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
                        tipo = "Usuario", // Ya no hay tipos, solo mostramos "Usuario"
                        saldo = saldo,
                        estado = "Datos actualizados"
                    )
                }
            } else {
                _uiState.update { it.copy(estado = "Usuario no encontrado") }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}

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



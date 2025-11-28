package com.example.safepayment.ui.cobrador

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safepayment.data.FirebaseRepository
import com.example.safepayment.data.models.Usuario
import com.example.safepayment.util.CurrentUserHolder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CobradorHomeUiState(
    val nombre: String = "",
    val saldo: Double = 0.0,
    val estado: String = "Listo para cobrar",
    val isReading: Boolean = false,
    val isLoading: Boolean = false,
    val autoCobroEnabled: Boolean = false,
    val message: String? = null
)

class CobradorHomeViewModel(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CobradorHomeUiState())
    val uiState: StateFlow<CobradorHomeUiState> = _uiState.asStateFlow()
    
    init {
        cargarDatosIniciales()
    }
    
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
    
    fun updateNombre(nombre: String) {
        _uiState.update { it.copy(nombre = nombre) }
    }
    
    fun updateSaldo(saldo: Double) {
        _uiState.update { it.copy(saldo = saldo) }
    }
    
    fun updateStatus(estado: String) {
        _uiState.update { it.copy(estado = estado) }
    }
    
    fun updateIsReading(isReading: Boolean) {
        _uiState.update { it.copy(isReading = isReading) }
    }
    
    fun updateIsLoading(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading) }
    }
    
    fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }
    
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    fun updateAutoCobroEnabled(enabled: Boolean) {
        _uiState.update { it.copy(autoCobroEnabled = enabled) }
    }
}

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


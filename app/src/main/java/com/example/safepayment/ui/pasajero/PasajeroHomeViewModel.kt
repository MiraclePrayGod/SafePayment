package com.example.safepayment.ui.pasajero

import android.content.SharedPreferences
import android.util.Log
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

data class PasajeroHomeUiState(
    val nombre: String = "",
    val saldo: Double = 0.0,
    val isPagoActivo: Boolean = false,
    val message: String? = null
)

class PasajeroHomeViewModel(
    private val repository: FirebaseRepository,
    private val auth: FirebaseAuth,
    private val prefs: SharedPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(
        PasajeroHomeUiState(
            isPagoActivo = prefs.getBoolean("hce_active", false)
        )
    )
    val uiState: StateFlow<PasajeroHomeUiState> = _uiState.asStateFlow()
    
    private var listenerRegistration: ListenerRegistration? = null
    
    init {
        cargarDatosIniciales()
        cargarDatosUsuario()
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
    
    private fun cargarDatosUsuario() {
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        
        // Remover listener anterior si existe
        listenerRegistration?.remove()
        
        // Crear nuevo listener
        listenerRegistration = repository.obtenerUsuarioEnTiempoReal(uid) { usuario ->
            if (usuario != null) {
                viewModelScope.launch {
                    actualizarUI(usuario)
                }
            }
        }
    }
    
    private fun actualizarUI(usuario: Usuario) {
        _uiState.update { state ->
            state.copy(
                nombre = usuario.nombre,
                saldo = usuario.balance_simulado
            )
        }
        
        // Guardar en caché
        val uid = CurrentUserHolder.uid ?: auth.currentUser?.uid ?: return
        prefs.edit()
            .putString("user_name_$uid", usuario.nombre)
            .putFloat("user_balance_$uid", usuario.balance_simulado.toFloat())
            .apply()
    }
    
    fun togglePago() {
        val nuevoEstado = !_uiState.value.isPagoActivo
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
    
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
    
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}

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



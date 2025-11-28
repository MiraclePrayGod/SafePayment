# CÓDIGO FUENTE - DATA Y MODELOS

## FirebaseRepository.kt

Repositorio que maneja todas las operaciones con Firebase Firestore y Firebase Auth.

```kotlin
package com.example.safepayment.data

import android.util.Patterns
import com.example.safepayment.data.models.Usuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    /**
     * Normaliza un email para usarlo como document ID (minúsculas, sin espacios)
     */
    private fun normalizarEmail(email: String): String {
        return email.lowercase().trim()
    }

    /**
     * Crea un nuevo usuario en Firestore y también crea documentos auxiliares
     * en las colecciones `pins` y `emails` para búsquedas rápidas sin índices.
     * 
     * @param uid ID único del usuario (generado por Firebase Auth)
     * @param nombre Nombre completo del usuario
     * @param email Correo electrónico del usuario
     * @param pin PIN de 6 dígitos
     * @param password Password generado automáticamente para Firebase Auth (el usuario nunca lo ve)
     *                 NOTA: Este password es solo para uso interno. El usuario solo usa correo + PIN.
     *                 NO se guarda en Firestore por seguridad.
     * @return Result<Unit> Success si se creó correctamente, Failure con el error
     */
    suspend fun crearUsuario(uid: String, nombre: String, email: String, pin: String, password: String): Result<Unit> {
        return try {
            // Validaciones de entrada
            if (nombre.isBlank()) {
                return Result.failure(IllegalArgumentException("El nombre no puede estar vacío"))
            }
            if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                return Result.failure(IllegalArgumentException("El email no es válido"))
            }
            if (pin.length != 6 || !pin.all { it.isDigit() }) {
                return Result.failure(IllegalArgumentException("El PIN debe ser de 6 dígitos numéricos"))
            }
            
            val balanceInicial = 100.0  // Balance inicial para todos los usuarios
            val emailNormalizado = normalizarEmail(email)
            
            // Verificar que el PIN y email no estén en uso
            val pinDisponible = verificarPinDisponible(pin).getOrElse { return Result.failure(it) }
            if (!pinDisponible) {
                return Result.failure(IllegalArgumentException("El PIN ya está en uso"))
            }
            
            val emailDisponible = verificarEmailDisponible(email).getOrElse { return Result.failure(it) }
            if (!emailDisponible) {
                return Result.failure(IllegalArgumentException("El email ya está en uso"))
            }
            
            // NOTA: No guardamos el password en Firestore por seguridad
            // Firebase Auth ya maneja las contraseñas de forma segura
            val usuario = Usuario(
                nombre = nombre,
                email = email,
                balance_simulado = balanceInicial,
                pin = pin,
                password = "" // No guardamos el password por seguridad
            )
            
            // Usar transacción para garantizar consistencia atómica
            db.runTransaction { transaction ->
                val usuarioRef = db.collection("usuarios").document(uid)
                val pinRef = db.collection("pins").document(pin)
                val emailRef = db.collection("emails").document(emailNormalizado)
                
                // Verificar nuevamente dentro de la transacción (doble verificación)
                val pinDoc = transaction.get(pinRef)
                if (pinDoc.exists()) {
                    throw Exception("El PIN ya está en uso")
                }
                
                val emailDoc = transaction.get(emailRef)
                if (emailDoc.exists()) {
                    throw Exception("El email ya está en uso")
                }
                
                // Crear los 3 documentos de forma atómica
                transaction.set(usuarioRef, usuario)
                transaction.set(pinRef, hashMapOf("uid" to uid))
                transaction.set(emailRef, hashMapOf("uid" to uid))
                
                null
            }.await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Busca un usuario por su PIN usando la colección auxiliar `pins/{pin}`.
     * Esto evita la necesidad de índices compuestos en Firestore.
     * 
     * @param pin PIN de 6 dígitos del usuario
     * @return Result con Pair(Usuario, UID) si se encuentra, Pair(null, null) si no existe
     */
    suspend fun buscarUsuarioPorPin(pin: String): Result<Pair<Usuario?, String?>> {
        return try {
            // Buscar en la colección auxiliar pins/{pin}
            val pinDoc = db.collection("pins").document(pin).get().await()
            
            if (!pinDoc.exists()) {
                // PIN no existe
                return Result.success(Pair(null, null))
            }
            
            // Obtener el UID del documento auxiliar
            val uid = pinDoc.getString("uid") ?: return Result.success(Pair(null, null))
            
            // Obtener el usuario completo usando el UID
            val usuarioDoc = db.collection("usuarios").document(uid).get().await()
            
            if (!usuarioDoc.exists()) {
                // El documento auxiliar existe pero el usuario no (inconsistencia)
                return Result.success(Pair(null, null))
            }
            
            val usuario = usuarioDoc.toObject(Usuario::class.java)
            Result.success(Pair(usuario, uid))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Busca un usuario por email y verifica que el PIN coincida.
     * Usa la colección auxiliar `emails/{email_normalizado}` para evitar índices.
     * 
     * @param email Correo electrónico del usuario
     * @param pin PIN de 6 dígitos del usuario
     * @return Result con Pair(Usuario, UID) si se encuentra y PIN coincide, Pair(null, null) si no
     */
    suspend fun buscarUsuarioPorEmailYPin(email: String, pin: String): Result<Pair<Usuario?, String?>> {
        return try {
            val emailNormalizado = normalizarEmail(email)
            
            // Buscar en la colección auxiliar emails/{email_normalizado}
            val emailDoc = db.collection("emails").document(emailNormalizado).get().await()
            
            if (!emailDoc.exists()) {
                // Email no existe
                return Result.success(Pair(null, null))
            }
            
            // Obtener el UID del documento auxiliar
            val uid = emailDoc.getString("uid") ?: return Result.success(Pair(null, null))
            
            // Obtener el usuario completo usando el UID
            val usuarioDoc = db.collection("usuarios").document(uid).get().await()
            
            if (!usuarioDoc.exists()) {
                // El documento auxiliar existe pero el usuario no (inconsistencia)
                return Result.success(Pair(null, null))
            }
            
            val usuario = usuarioDoc.toObject(Usuario::class.java)
            
            // Verificar que el PIN coincida
            if (usuario?.pin != pin) {
                Result.success(Pair(null, null))
            } else {
                Result.success(Pair(usuario, uid))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Verifica si un PIN está disponible (no está en uso).
     * Usa la colección auxiliar `pins/{pin}` para búsqueda directa sin índices.
     * 
     * @param pin PIN de 6 dígitos a verificar
     * @return Result<Boolean> true si está disponible, false si ya está en uso
     */
    suspend fun verificarPinDisponible(pin: String): Result<Boolean> {
        return try {
            // Buscar directamente en pins/{pin}
            val pinDoc = db.collection("pins").document(pin).get().await()
            
            // Si el documento no existe, el PIN está disponible
            Result.success(!pinDoc.exists())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Verifica si un email está disponible (no está en uso).
     * Usa la colección auxiliar `emails/{email_normalizado}` para búsqueda directa sin índices.
     * 
     * @param email Correo electrónico a verificar
     * @return Result<Boolean> true si está disponible, false si ya está en uso
     */
    suspend fun verificarEmailDisponible(email: String): Result<Boolean> {
        return try {
            val emailNormalizado = normalizarEmail(email)
            
            // Buscar directamente en emails/{email_normalizado}
            val emailDoc = db.collection("emails").document(emailNormalizado).get().await()
            
            // Si el documento no existe, el email está disponible
            Result.success(!emailDoc.exists())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerUsuario(uid: String): Result<Usuario> {
        return try {
            val snapshot = db.collection("usuarios").document(uid).get().await()
            if (snapshot.exists()) {
                val usuario = snapshot.toObject(Usuario::class.java)
                    ?: return Result.failure(Exception("Error al parsear usuario"))
                Result.success(usuario)
            } else {
                Result.failure(Exception("Usuario no encontrado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene un usuario en tiempo real desde Firestore y retorna el ListenerRegistration
     * para que pueda ser removido cuando ya no se necesite, evitando memory leaks.
     * 
     * @param uid ID del usuario a escuchar
     * @param callback Función que se ejecuta cada vez que hay cambios en el usuario
     * @return ListenerRegistration que debe ser guardado y removido en onDestroy()
     */
    fun obtenerUsuarioEnTiempoReal(uid: String, callback: (Usuario?) -> Unit): ListenerRegistration {
        return db.collection("usuarios").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    callback(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val usuario = snapshot.toObject(Usuario::class.java)
                    callback(usuario)
                } else {
                    callback(null)
                }
            }
    }
    
    /**
     * Intenta actualizar el password de un usuario en Firebase Auth.
     * Requiere que el usuario esté autenticado previamente.
     * 
     * @param nuevoPassword Nuevo password a establecer
     * @return Boolean true si se actualizó correctamente, false si falló
     */
    suspend fun actualizarPasswordUsuario(nuevoPassword: String): Boolean {
        return try {
            val user = auth.currentUser
            if (user == null) {
                return false
            }
            
            user.updatePassword(nuevoPassword).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
```

## Usuario.kt

Modelo de datos para usuarios.

```kotlin
package com.example.safepayment.data.models

data class Usuario(
    val nombre: String = "",
    val email: String = "",
    val balance_simulado: Double = 0.0,
    val pin: String = "",  // PIN de 6 dígitos para login
    // NOTA: El campo password ya no se usa. Las contraseñas se manejan solo en Firebase Auth
    // por seguridad, no se guardan en Firestore.
    @Deprecated("No usar. Las contraseñas se manejan solo en Firebase Auth")
    val password: String = ""
)
```

## Transaccion.kt

Modelo de datos para transacciones.

```kotlin
package com.example.safepayment.data.models

import com.google.firebase.Timestamp

data class Transaccion(
    val id: String = "",
    val pasajero_uid: String = "",
    val cobrador_uid: String = "",
    val monto: Double = 0.0,
    val timestamp: Timestamp? = null,
    val estado: String = ""
)
```


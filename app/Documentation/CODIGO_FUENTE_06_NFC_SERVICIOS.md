# CÓDIGO FUENTE - NFC Y SERVICIOS

## CardEmulationService.kt

Servicio de emulación de tarjeta NFC (HCE - Host Card Emulation) que permite que el dispositivo funcione como una tarjeta NFC.

```kotlin
package com.example.safepayment.nfc

import android.content.SharedPreferences
import android.nfc.cardemulation.HostApduService
import android.util.Log
import com.example.safepayment.util.CurrentUserHolder

class CardEmulationService : HostApduService() {

    private val STATUS_SUCCESS = byteArrayOf(0x90.toByte(), 0x00.toByte())
    private val STATUS_FAIL = byteArrayOf(0x6A.toByte(), 0x82.toByte())

    /**
     * Tamaño máximo de respuesta APDU (sin incluir status bytes).
     * Los UIDs de Firebase suelen ser de 28 caracteres, pero algunos sistemas NFC
     * tienen límites más estrictos. Usamos 200 bytes como límite seguro.
     */
    private val MAX_RESPONSE_SIZE = 200

    override fun processCommandApdu(commandApdu: ByteArray?, extras: android.os.Bundle?): ByteArray {
        Log.d("HCE_DEBUG", "processCommandApdu llamado: ${commandApdu?.joinToString(" ") { String.format("%02X", it) }}")

        // Obtener SharedPreferences
        val prefs: SharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
        
        // Verificar si el HCE está activo (el usuario debe haber presionado "Cobrar" o "Pagar")
        val hceActivo = prefs.getBoolean("hce_active", false)
        Log.d("HCE_DEBUG", "HCE activo: $hceActivo")
        
        if (!hceActivo) {
            Log.w("HCE_DEBUG", "HCE no está activo. El usuario no ha activado 'Cobrar' o 'Pagar'. Rechazando solicitud.")
            return STATUS_FAIL
        }
        
        // Obtener UID del usuario actual
        val uid = CurrentUserHolder.uid
            ?: prefs.getString("uid", null)
        
        Log.d("HCE_DEBUG", "UID actual = $uid")
        
        if (uid == null || uid.isBlank()) {
            Log.e("HCE_DEBUG", "UID es null o vacío, no se puede responder")
            return STATUS_FAIL
        }
        
        // Validar formato básico del UID (Firebase UIDs suelen tener 28 caracteres alfanuméricos)
        if (uid.length < 20 || uid.length > 128) {
            Log.e("HCE_DEBUG", "UID tiene formato inválido (longitud: ${uid.length})")
            return STATUS_FAIL
        }

        // Convertir UID a bytes UTF-8
        val uidBytes = uid.toByteArray(Charsets.UTF_8)
        
        // Validar longitud del UID antes de enviarlo
        if (uidBytes.size > MAX_RESPONSE_SIZE) {
            Log.e("HCE_DEBUG", "UID demasiado largo (${uidBytes.size} bytes). Máximo permitido: $MAX_RESPONSE_SIZE")
            // Usar solo los primeros bytes del UID como fallback
            val uidTruncado = uidBytes.copyOf(MAX_RESPONSE_SIZE)
            val response = uidTruncado + STATUS_SUCCESS
            Log.w("HCE_DEBUG", "UID truncado a ${uidTruncado.size} bytes")
            return response
        }

        // Construir respuesta: UID + status success
        val response = uidBytes + STATUS_SUCCESS

        Log.d("HCE_DEBUG", "Respuesta enviada: ${response.joinToString(" ") { String.format("%02X", it) }}")
        Log.d("HCE_DEBUG", "UID en respuesta: $uid (${uidBytes.size} bytes)")
        return response
    }

    override fun onDeactivated(reason: Int) {
        val reasonText = when (reason) {
            DEACTIVATION_LINK_LOSS -> "DEACTIVATION_LINK_LOSS"
            DEACTIVATION_DESELECTED -> "DEACTIVATION_DESELECTED"
            else -> "UNKNOWN($reason)"
        }
        Log.d("HCE_DEBUG", "HCE desactivado, reason=$reasonText")
    }
}
```

**Funcionalidad:**
- `processCommandApdu()`: Procesa comandos APDU recibidos desde un lector NFC externo
- Verifica si HCE está activo antes de responder
- Retorna el UID del usuario actual como respuesta
- Maneja errores y validaciones de formato
- `onDeactivated()`: Se llama cuando se pierde la conexión NFC

**Nota:** Este servicio debe estar registrado en AndroidManifest.xml con los permisos y metadatos necesarios para HCE.


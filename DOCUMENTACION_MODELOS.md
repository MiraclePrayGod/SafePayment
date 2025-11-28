# CODIGO FUENTE - Modelos de Datos

## Usuario.kt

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


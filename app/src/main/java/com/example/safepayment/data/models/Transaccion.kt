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


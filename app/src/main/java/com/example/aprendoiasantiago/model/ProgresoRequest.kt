package com.example.aprendoiasantiago.model

data class ProgresoRequest(
    val id: Int? = null,
    val playerId: Int,
    val pointId: Int,
    val categoria: String = "Historia IA",
    val puntosGanados: Int = 10
)
package com.nyp.scaffoldingapp.data.dataClasses

data class Play(
    val id: Int,
    val gameId: Int,
    val datePlayed: Long,
    val durationMinutes: Int,
    val players: List<String>,
    val winner: String
)
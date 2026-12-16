package com.example.berliner_notfallrettung_sop.data

data class Sop(
    val id: String,
    val name: String,
    val massnahmen: List<Massnahme> = emptyList()
)
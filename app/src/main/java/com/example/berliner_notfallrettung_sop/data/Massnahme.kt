package com.example.berliner_notfallrettung_sop.data

class Massnahme(
    val id: String,
    val name: String,
    val themen: List<Thema> = emptyList()
)
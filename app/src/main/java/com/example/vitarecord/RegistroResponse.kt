package com.example.vitarecord


data class RegistroResponse(
    val mensaje: String,
    val persona: Persona?,
    val usuario: Usuario?
)

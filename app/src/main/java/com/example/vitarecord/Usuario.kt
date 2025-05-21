package com.example.vitarecord

data class Usuario(
    val _id: String?,  // lo genera MongoDB
    val Nombre_usuario: String,
    val Email: String,
    val Password: String,
    val Activo: Boolean,
    val id_persona: Persona
)

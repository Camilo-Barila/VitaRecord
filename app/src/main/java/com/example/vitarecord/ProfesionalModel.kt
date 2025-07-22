package com.example.vitarecord

data class ProfesionalModel(
    val _id: String?,
    val usuarioId: String,
    val nombre: String,
    val apellido: String,
    val especialidad: String,
    val domicilio: String,
    val localidad: String,
    val provincia: String,
    val telFijo: String,
    val telCelular: String,
    val matriculaNacional: String,
    val matriculaProvincial: String,
    val horarioAtencion: String,
    val observaciones: String,
    val activo: Boolean = true
)


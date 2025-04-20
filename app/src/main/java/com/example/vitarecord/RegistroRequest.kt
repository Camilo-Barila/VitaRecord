package com.example.vitarecord

data class RegistroRequest(val Apellido: String,
                           val Nombres: String,
                           val Dni: String,
                           val Nombre_usuario: String,
                           val Email: String,
                           val Password: String,
                           val Sexo: String? = null,
                           val Domicilio: String? = null,
                           val Descripcion: String? = null
)

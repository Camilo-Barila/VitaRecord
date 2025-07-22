package com.example.vitarecord

import com.example.vitarecord.ProfesionalModel
import com.example.vitarecord.TipoTurnoModel

data class TurnoModel(
    val _id: String? = null,
    val fechaRegistro: String,
    val paciente: String,
    val profesionalId: ProfesionalModel?,
    val tipoTurnoId: TipoTurnoModel?,
    val fechaTurno: String,
    val horario: String,
    val observaciones: String?,
    val activo: Boolean = true
)
data class TurnoPostModel(
    val fechaRegistro: String,
    val paciente: String,
    val profesionalId: String,
    val tipoTurnoId: String,
    val fechaTurno: String,
    val horario: String,
    val observaciones: String?,
    val usuarioId: String
)




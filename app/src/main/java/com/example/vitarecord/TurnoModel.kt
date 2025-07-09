package com.example.vitarecord

data class TurnoModel(
    val fechaRegistro: String,    // Fecha de registro (fecha actual)
    val paciente: String,          // Nombre y apellido paciente
    val profesionalId: String,     // Id del profesional seleccionado
    val tipoTurnoId: String,       // Id del tipo de turno seleccionado
    val fechaTurno: String,        // Fecha para el turno
    val horario: String,           // Horario seleccionado (puede ser rango o id según cómo lo manejes)
    val observaciones: String      // Observaciones del paciente
)

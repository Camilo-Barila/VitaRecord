const mongoose = require('mongoose');

const TurnoSchema = new mongoose.Schema({
  fechaRegistro: { type: String, required: true },
  paciente: { type: String, required: true },
  profesionalId: { type: mongoose.Schema.Types.ObjectId, ref: 'Profesional' },
  tipoTurnoId: { type: mongoose.Schema.Types.ObjectId, ref: 'TipoTurno' },
  fechaTurno: { type: String, required: true },
  horario: { type: String, required: true },
  observaciones: { type: String },
  activo: { type: Boolean, default: true },
  usuarioId: { type: String, required: true }
});

module.exports = mongoose.model('Turno', TurnoSchema, 'Turno');

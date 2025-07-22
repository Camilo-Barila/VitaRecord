const mongoose = require('mongoose');

const ProfesionalSchema = new mongoose.Schema({
  nombre: String,
  apellido: String,
  especialidad: String,
  domicilio: String,
  localidad: String,
  provincia: String,
  telFijo: String,
  telCelular: String,
  matriculaNacional: String,
  matriculaProvincial: String,
  horarioAtencion: String,
  observaciones: String,
  activo: { type: Boolean, default: true },
  usuarioId: { type: mongoose.Schema.Types.ObjectId, ref: 'Usuario' }
});

module.exports = mongoose.model('Profesional', ProfesionalSchema, 'Profesional');
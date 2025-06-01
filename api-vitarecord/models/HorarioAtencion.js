const mongoose = require('mongoose');

const HorarioAtencionSchema = new mongoose.Schema({
  rango: String
});

module.exports = mongoose.model('HorarioAtencion', HorarioAtencionSchema, 'HorarioAtencion');

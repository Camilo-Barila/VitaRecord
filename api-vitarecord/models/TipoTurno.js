const mongoose = require('mongoose');

const TipoTurnoSchema = new mongoose.Schema({
  nombre: {
    type: String,
    required: true
  }
});

module.exports = mongoose.model('TipoTurno', TipoTurnoSchema, 'TipoTurno');

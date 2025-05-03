const mongoose = require('mongoose');

const personaSchema = new mongoose.Schema({
  Apellido: { type: String, required: true },
  Nombres: { type: String, required: true },
  Dni: { type: String, required: true, unique: true }
});

personaSchema.set('toJSON', {
  transform: function (doc, ret) {
    delete ret.__v;
    return ret;
  }
});


module.exports = mongoose.model('Persona', personaSchema, 'Persona');

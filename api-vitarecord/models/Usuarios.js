const mongoose = require('mongoose');


const usuarioSchema = new mongoose.Schema({
  id_persona: { type: mongoose.Schema.Types.ObjectId, ref: 'Persona', required: true },
  Nombre_usuario: { type: String, required: true },
  Email: { type: String, required: true, unique: true },
  Password: { type: String, required: true },
  Activo: { type: Boolean, default: true }
});

usuarioSchema.set('toJSON', {
  transform: function (doc, ret) {
    delete ret.__v;
    return ret;
  }
});

module.exports = mongoose.model('Usuario', usuarioSchema, 'Usuario');

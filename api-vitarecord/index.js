const express = require('express');
const mongoose = require('mongoose');
require('dotenv').config();

const Usuario = require('./models/Usuarios');
const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log(' Conectado a MongoDB Atlas'))
  .catch(err => console.error('Error de conexión:', err));

app.get('/', (req, res) => {
  res.send('API VitaRecord funcionando 🚀');
});

app.get('/usuarios', async (req, res) => {
  try {
    const usuarios = await Usuario.find();
    res.json(usuarios);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener usuarios', error: err });
  }
});

// Nueva ruta para recuperar contraseña
app.post('/recuperar-password', async (req, res) => {
  const { nombre, dni, email } = req.body;

  try {
    const usuario = await Usuario.findOne({ nombre, dni, email });

    if (!usuario) {
      return res.status(404).json({ mensaje: 'Usuario no encontrado con los datos proporcionados' });
    }

    // Por ahora, solo devolvemos los datos del usuario para probar (⚠️ sin mostrar la contraseña real en producción)
    res.json({
      mensaje: 'Usuario encontrado',
      usuario: {
        nombre: usuario.nombre,
        email: usuario.email,
        clave: usuario.clave  // ⚠️ solo para pruebas, en producción no se debe enviar nunca así
      }
    });

  } catch (err) {
    res.status(500).json({ mensaje: 'Error al buscar usuario', error: err });
  }
});

app.listen(PORT, () => {
  console.log(`🌐 Servidor corriendo en el puerto ${PORT}`);
});

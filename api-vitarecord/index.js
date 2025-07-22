const express = require('express');
const mongoose = require('mongoose');
require('dotenv').config();

const Usuario = require('./models/Usuarios');
const Persona = require('./models/Persona');
const ProfesionalModel = require('./models/Profesional');
const especialidadRoutes = require('./routes/especialidad.routes');
const provinciaRoutes = require('./routes/provincia.routes');
const horarioRoutes = require('./routes/horarioRoutes');
const TipoTurno = require('./models/TipoTurno');
// NO hace falta: const Turno = require('./models/Turno');


const turnosRoutes = require('./routes/turnosRoutes');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

// Montar rutas API
app.use('/api', especialidadRoutes);
app.use('/api', provinciaRoutes);
app.use('/api', horarioRoutes);

// --- 👇 ACA MONTÁS TODAS LAS RUTAS DE TURNOS COMO /api/turnos 👇 ---
app.use('/api/turnos', turnosRoutes);

mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log(' Conectado a MongoDB Atlas'))
  .catch(err => console.error('Error de conexión:', err));

app.get('/', (req, res) => {
  res.send('API VitaRecord funcionando');
});

app.get('/prueba', (req, res) => {
  res.send('Funciona');
});

// Usuarios
app.get('/usuarios', async (req, res) => {
  try {
    const usuarios = await Usuario.find().populate('id_persona');
    res.json(usuarios);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener usuarios', error: err });
  }
});

app.get('/usuarios/:id', async (req, res) => {
  try {
    const usuario = await Usuario.findById(req.params.id).populate('id_persona');
    if (!usuario) {
      return res.status(404).json({ mensaje: 'Usuario no encontrado' });
    }
    res.json(usuario);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener usuario', error: err });
  }
});

// Registro
app.post('/registrarse', async (req, res) => {
  const { Apellido, Nombres, Dni, Nombre_usuario, Email, Password } = req.body;
  if (!Apellido || !Nombres || !Dni || !Nombre_usuario || !Email || !Password) {
    return res.status(400).json({ mensaje: 'Faltan datos para el registro' });
  }
  try {
    const persona = new Persona({ Apellido, Nombres, Dni });
    const personaGuardada = await persona.save();
    const usuario = new Usuario({
      id_persona: personaGuardada._id,
      Nombre_usuario,
      Email,
      Password,
      Activo: true
    });
    const usuarioGuardado = await usuario.save();
    res.status(201).json({
      mensaje: 'Registro exitoso',
      persona: personaGuardada,
      usuario: usuarioGuardado
    });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al registrar', error: err });
  }
});

// Login
app.post('/login', async (req, res) => {
  const { Nombre_usuario, Password } = req.body;
  if (!Nombre_usuario || !Password) {
    return res.status(400).json({ message: 'Faltan datos' });
  }
  try {
    const usuario = await Usuario.findOne({ Nombre_usuario, Password }).populate('id_persona');
    if (!usuario) {
      return res.status(401).json({ message: 'Credenciales incorrectas' });
    }
    res.status(200).json({ message: 'Login exitoso', Id: usuario._id });
  } catch (error) {
    res.status(500).json({ message: 'Error del servidor', error });
  }
});

// Recuperar contraseña
app.post('/recuperar-password', async (req, res) => {
  const nodemailer = require('nodemailer');
  const { Nombre_usuario, Dni, Email } = req.body;
  if (!Nombre_usuario || !Dni || !Email) {
    return res.status(400).json({ mensaje: 'Faltan datos para la recuperación' });
  }
  try {
    const usuario = await Usuario.findOne({ Nombre_usuario, Email }).populate('id_persona');
    if (!usuario) {
      return res.status(404).json({ mensaje: 'Usuario no encontrado con esos datos' });
    }
    if (usuario.id_persona.Dni !== Dni) {
      return res.status(404).json({ mensaje: 'DNI incorrecto para el usuario indicado' });
    }
    const transporter = nodemailer.createTransport({
      service: 'gmail',
      auth: {
        user: 'vitarecordsalud@gmail.com',
        pass: 'uaxo cpxf qaer bkej'
      }
    });
    const mailOptions = {
      from: 'vitarecordsalud@gmail.com',
      to: Email,
      subject: 'Recuperación de contraseña - VitaRecord',
      html: `
        <div style="font-family: Arial, sans-serif; color: #333;">
          <h2 style="color: #007BFF;">VitaRecord - Recuperación de contraseña</h2>
          <p>Hola <strong>${Nombre_usuario}</strong>,</p>
          <p>Recibimos una solicitud para recuperar la contraseña de tu cuenta.</p>
          <p><strong>Tu contraseña actual es:</strong> <code style="background-color:#f2f2f2;padding:4px;">${usuario.Password}</code></p>
          <p style="color: red;"><strong>No compartas esta información con nadie.</strong></p>
          <hr>
          <p style="font-size: 0.9em;">
            VitaRecord - Tu salud, organizada.<br>
            Este correo fue generado automáticamente. Por favor, no respondas.
          </p>
        </div>
      `
    };
    await transporter.sendMail(mailOptions);
    res.status(200).json({
      mensaje: 'La contraseña fue enviada al correo electrónico registrado.',
      enviado: true
    });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error del servidor', error: err });
  }
});

// Modificar usuario
app.put('/usuarios/:id', async (req, res) => {
  try {
    const { Apellido, Nombres, Dni, Nombre_usuario, Email, Password } = req.body;
    const usuario = await Usuario.findById(req.params.id);
    if (!usuario) {
      return res.status(404).json({ mensaje: 'Usuario no encontrado' });
    }
    usuario.Nombre_usuario = Nombre_usuario;
    usuario.Email = Email;
    usuario.Password = Password;
    if (usuario.id_persona) {
      const persona = await Persona.findById(usuario.id_persona);
      if (persona) {
        persona.Apellido = Apellido;
        persona.Nombres = Nombres;
        persona.Dni = Dni;
        await persona.save();
      }
    }
    await usuario.save();
    res.json({ mensaje: 'Usuario actualizado correctamente' });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al actualizar usuario', error: err });
  }
});

// Profesionales
app.post('/profesionales', async (req, res) => {
  const {
    nombre, apellido, especialidad, domicilio, localidad,
    provincia, telFijo, telCelular, matriculaNacional,
    matriculaProvincial, horarioAtencion, observaciones, usuarioId
  } = req.body;

console.log('Datos recibidos del cliente:', req.body);

  if (!nombre || !apellido || !especialidad || !provincia || !usuarioId) {
    return res.status(400).json({ mensaje: 'Faltan datos obligatorios' });
  }

  try {
    const nuevoProfesional = new ProfesionalModel({
      nombre, apellido, especialidad, domicilio, localidad, provincia,
      telFijo, telCelular, matriculaNacional, matriculaProvincial,
      horarioAtencion, observaciones, usuarioId
    });
    await nuevoProfesional.save();
    res.status(201).json({ mensaje: 'Profesional guardado correctamente' });
  } catch (error) {
    res.status(500).json({ mensaje: 'Error al guardar el profesional', error });
  }
});

app.get('/profesionales', async (req, res) => {
  try {
    const profesionales = await ProfesionalModel.find();
    res.json(profesionales);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener profesionales', error: err });
  }
});

app.get('/profesionales/:id', async (req, res) => {
  try {
    const profesional = await ProfesionalModel.findById(req.params.id);
    if (!profesional) {
      return res.status(404).json({ mensaje: 'Profesional no encontrado' });
    }
    res.json(profesional);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener profesional', error: err });
  }
});

app.put('/profesionales/:id', async (req, res) => {
  try {
    const profesionalActualizado = await ProfesionalModel.findByIdAndUpdate(req.params.id, req.body, { new: true });
    if (!profesionalActualizado) return res.status(404).json({ mensaje: 'No encontrado' });
    res.json({ mensaje: 'Profesional actualizado correctamente' });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al actualizar profesional', error: err });
  }
});

app.delete('/profesionales/:id', async (req, res) => {
  try {
    const result = await ProfesionalModel.findByIdAndUpdate(
      req.params.id,
      { activo: false },
      { new: true }
    );

    if (!result) return res.status(404).json({ mensaje: 'No encontrado' });

    res.json({ mensaje: 'Profesional marcado como inactivo' });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al actualizar profesional', error: err });
  }
});


// Tipo turno
app.get('/api/tipo-turno', async (req, res) => {
  try {
    const tipos = await TipoTurno.find();
    res.json(tipos);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener tipos de turno', error: err });
  }
});

app.listen(PORT, () => {
  console.log(`🌐 Servidor corriendo en el puerto ${PORT}`);
});//Muchos comentarios!!!!!!

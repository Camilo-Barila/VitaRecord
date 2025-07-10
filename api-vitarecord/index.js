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
const Turno = require('./models/Turno');


const app = express(); // 👈 PRIMERO declarás app
app.get('/prueba', (req, res) => {
  res.send('Funciona');
});

const PORT = process.env.PORT || 3000;

app.use(express.json());
app.use('/api', especialidadRoutes);
app.use('/api', provinciaRoutes);
app.use('/api', horarioRoutes);

mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log(' Conectado a MongoDB Atlas'))
  .catch(err => console.error('Error de conexión:', err));

app.get('/', (req, res) => {
  res.send('API VitaRecord funcionando');
});

app.get('/usuarios', async (req, res) => {
  try {
    const usuarios = await Usuario.find().populate('id_persona');
    console.log('Usuarios encontrados:', usuarios);
    res.json(usuarios);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener usuarios', error: err });
  }
});

app.get('/profesionales/:id', async (req, res) => {
    try {
        const profesional = await ProfesionalModel.findById(req.params.id);
        if (!profesional) return res.status(404).json({ mensaje: 'No encontrado' });
        res.json(profesional);
    } catch (err) {
        res.status(500).json({ mensaje: 'Error al obtener profesional', error: err });
    }
});


app.delete('/profesionales/:id', async (req, res) => {
  try {
    const result = await ProfesionalModel.findByIdAndDelete(req.params.id);
    if (!result) return res.status(404).json({ mensaje: 'No encontrado' });
    res.json({ mensaje: 'Eliminado correctamente' });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al eliminar profesional', error: err });
  }
});





// Registro
app.post('/registrarse', async (req, res) => {
  const { Apellido, Nombres, Dni, Nombre_usuario, Email, Password } = req.body;

  if (!Apellido || !Nombres || !Dni || !Nombre_usuario || !Email || !Password) {
    return res.status(400).json({ mensaje: 'Faltan datos para el registro' });
  }

  try {
    // Creamos primero la persona
    const persona = new Persona({
      Apellido,
      Nombres,
      Dni
    });

    const personaGuardada = await persona.save();

    // Luego el usuario, con referencia al ID de persona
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

// login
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

    res.status(200).json({ message: 'Login exitoso', Id: usuario._id }); // devuelvo el Id del usuario
  } catch (error) {
    res.status(500).json({ message: 'Error del servidor', error });
  }
});

// Recuperar contraseña
app.post('/recuperar-password', async (req, res) => {
  const nodemailer = require('nodemailer');
  const { Nombre_usuario, Dni, Email } = req.body; //formulario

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

    const transporter = nodemailer.createTransport({ //preparar el correo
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
    console.error('Error en recuperación:', err);
    res.status(500).json({ mensaje: 'Error del servidor', error: err });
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


// Obtener usuario por ID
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

app.put('/profesionales/:id', async (req, res) => {
  try {
    const profesionalActualizado = await ProfesionalModel.findByIdAndUpdate(req.params.id, req.body, { new: true });
    if (!profesionalActualizado) return res.status(404).json({ mensaje: 'No encontrado' });
    res.json({ mensaje: 'Profesional actualizado correctamente' });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al actualizar profesional', error: err });
  }
});

app.get('/turnos', async (req, res) => {
  try {
    const turnos = await Turno.find()
      .populate('profesionalId')    // Trae todos los campos del profesional
      .populate('tipoTurnoId');     // Trae todos los campos del tipo de turno
    res.json(turnos);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener turnos', error: err });
  }
});

app.get('/turnos/:id', async (req, res) => {
  try {
    const turno = await Turno.findById(req.params.id)
      .populate('profesionalId')
      .populate('tipoTurnoId');
    if (!turno) return res.status(404).json({ mensaje: 'Turno no encontrado' });
    res.json(turno);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener turno', error: err });
  }
});


app.get('/api/tipo-turno', async (req, res) => {
  try {
    const tipos = await TipoTurno.find();
    res.json(tipos);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener tipos de turno', error: err });
  }
});



app.post('/turnos', async (req, res) => {
  try {
    const {
      fechaRegistro,
      paciente,
      profesionalId,
      tipoTurnoId,
      fechaTurno,
      horario,
      observaciones
    } = req.body;

    if (!fechaRegistro || !paciente || !profesionalId || !tipoTurnoId || !fechaTurno || !horario) {
      return res.status(400).json({ mensaje: 'Faltan datos obligatorios para el turno' });
    }

    const nuevoTurno = new Turno({
      fechaRegistro,
      paciente,
      profesionalId,
      tipoTurnoId,
      fechaTurno,
      horario,
      observaciones
    });

    await nuevoTurno.save();
    res.status(201).json({ mensaje: 'Turno guardado correctamente', turno: nuevoTurno });

  } catch (error) {
    console.error('❌ Error al guardar el turno:', error);
    res.status(500).json({ mensaje: 'Error del servidor', error: error.message });
  }
});

app.delete('/turnos/:id', async (req, res) => {
  try {
    console.log('Intentando eliminar turno:', req.params.id);
    const result = await Turno.findByIdAndDelete(req.params.id);
    if (!result) return res.status(404).json({ mensaje: 'Turno no encontrado' });
    res.json({ mensaje: 'Turno eliminado correctamente' });
  } catch (err) {
    console.error('Error al eliminar turno:', err);
    res.status(500).json({ mensaje: 'Error al eliminar turno', error: err });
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

    // Actualiza Persona asociada si existe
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

app.listen(PORT, () => {
  console.log(`🌐 Servidor corriendo en el puerto ${PORT}`);
});
app.post('/profesionales', async (req, res) => {
  console.log('📩 Llegó una solicitud a POST /profesionales');
  console.log('📦 Body recibido:', req.body);
  const {
    nombre, apellido, especialidad, domicilio, localidad,
    provincia, telFijo, telCelular, matriculaNacional,
    matriculaProvincial, horarioAtencion, observaciones, usuarioId
  } = req.body;

  if (!nombre || !apellido || !especialidad || !provincia || !usuarioId) {
    return res.status(400).json({ mensaje: 'Faltan datos obligatorios' });
  }

  try {
    const nuevoProfesional = new ProfesionalModel({
      nombre,
      apellido,
      especialidad,
      domicilio,
      localidad,
      provincia,
      telFijo,
      telCelular,
      matriculaNacional,
      matriculaProvincial,
      horarioAtencion,
      observaciones,
      usuarioId
    });

    await nuevoProfesional.save();
    console.log('✅ Profesional guardado:', nuevoProfesional);
    res.status(201).json({ mensaje: 'Profesional guardado correctamente' });
  } catch (error) {
    console.error(error);
    res.status(500).json({ mensaje: 'Error al guardar el profesional', error });
  }
});

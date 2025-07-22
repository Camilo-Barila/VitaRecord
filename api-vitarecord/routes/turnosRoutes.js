// routes/turnosRoutes.js
const express = require('express');
const router = express.Router();
const Turno = require('../models/Turno');

router.get('/:id', async (req, res) => {
  try {
    const turno = await Turno.findById(req.params.id)
      .populate('profesionalId')
      .populate('tipoTurnoId');
    if (!turno) {
      return res.status(404).json({ mensaje: 'Turno no encontrado' });
    }
    res.json(turno);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener turno', error: err });
  }
});




// GET /api/turnos/:id
router.get('/', async (req, res) => {
  try {
    const { usuarioId } = req.query;
    if (!usuarioId) {
      return res.status(400).json({ mensaje: 'Falta el id de usuario' });
    }
    const turnos = await Turno.find({ activo: true, usuarioId })
      .populate('profesionalId')
      .populate('tipoTurnoId');
    res.json(turnos);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener turnos', error: err });
  }
});

// POST /api/turnos
router.post('/', async (req, res) => {
console.log("REQ BODY TURNO:", req.body);
  try {
    const {
      fechaRegistro, paciente, profesionalId,
      tipoTurnoId, fechaTurno, horario, observaciones, usuarioId
    } = req.body;

    if (!fechaRegistro || !paciente || !profesionalId || !tipoTurnoId || !fechaTurno || !horario || !usuarioId) {
      return res.status(400).json({ mensaje: 'Faltan datos obligatorios para el turno' });
    }

    const nuevoTurno = new Turno({
      fechaRegistro, paciente, profesionalId,
      tipoTurnoId, fechaTurno, horario, observaciones, usuarioId
    });

    await nuevoTurno.save();
    res.status(201).json({ mensaje: 'Turno guardado correctamente', turno: nuevoTurno });
  } catch (error) {
    res.status(500).json({ mensaje: 'Error del servidor', error: error.message });
  }
});

// PUT /api/turnos/:id
router.put('/:id', async (req, res) => {
  try {
    const turnoActualizado = await Turno.findByIdAndUpdate(req.params.id, req.body, { new: true });
    if (!turnoActualizado) return res.status(404).json({ mensaje: 'Turno no encontrado' });
    res.json({ mensaje: 'Turno actualizado correctamente', turno: turnoActualizado });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al actualizar turno', error: err });
  }
});

// DELETE /api/turnos/:id (borrado lógico)
router.delete('/:id', async (req, res) => {
  try {
    const turnoDesactivado = await Turno.findByIdAndUpdate(
      req.params.id,
      { activo: false },
      { new: true }
    );

    if (!turnoDesactivado) {
      return res.status(404).json({ mensaje: 'Turno no encontrado' });
    }

    res.json({ mensaje: 'Turno desactivado correctamente', turno: turnoDesactivado });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al desactivar turno', error: err });
  }
});


module.exports = router;
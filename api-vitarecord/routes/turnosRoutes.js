// routes/turnosRoutes.js
const express = require('express');
const router = express.Router();
const Turno = require('../models/Turno');

// GET /api/turnos
router.get('/', async (req, res) => {
  try {
    const turnos = await Turno.find()
      .populate('profesionalId')
      .populate('tipoTurnoId');
    res.json(turnos);
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al obtener turnos', error: err });
  }
});

// GET /api/turnos/:id
router.get('/:id', async (req, res) => {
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

// POST /api/turnos
router.post('/', async (req, res) => {
  try {
    const {
      fechaRegistro, paciente, profesionalId,
      tipoTurnoId, fechaTurno, horario, observaciones
    } = req.body;

    if (!fechaRegistro || !paciente || !profesionalId || !tipoTurnoId || !fechaTurno || !horario) {
      return res.status(400).json({ mensaje: 'Faltan datos obligatorios para el turno' });
    }

    const nuevoTurno = new Turno({
      fechaRegistro, paciente, profesionalId,
      tipoTurnoId, fechaTurno, horario, observaciones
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

// DELETE /api/turnos/:id
router.delete('/:id', async (req, res) => {
  try {
    const result = await Turno.findByIdAndDelete(req.params.id);
    if (!result) return res.status(404).json({ mensaje: 'Turno no encontrado' });
    res.json({ mensaje: 'Turno eliminado correctamente' });
  } catch (err) {
    res.status(500).json({ mensaje: 'Error al eliminar turno', error: err });
  }
});

module.exports = router;
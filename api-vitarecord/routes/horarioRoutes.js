const express = require('express');
const router = express.Router();
const Horario = require('../models/HorarioAtencion'); // Asegurate que el modelo esté correcto

// Obtener todos los horarios de atención
router.get('/horarios', async (req, res) => {
  try {
    const horarios = await Horario.find();
    res.json(horarios);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;

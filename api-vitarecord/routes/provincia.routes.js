const express = require('express');
const router = express.Router();
const Provincia = require('../models/Provincia'); // Asegurate que el modelo esté bien creado

// Obtener todas las provincias
router.get('/provincias', async (req, res) => {
  try {
    const provincias = await Provincia.find(); // Trae todas las provincias
    res.json(provincias);
  } catch (error) {
    console.error('Error al obtener provincias:', error);
    res.status(500).json({ message: 'Error al obtener provincias' });
  }
});

module.exports = router;

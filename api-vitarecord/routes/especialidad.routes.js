const express = require("express");
const router = express.Router();
const Especialidad = require("../models/Especialidad"); // Asegurate de que el modelo esté bien importado

// Ruta GET para obtener todas las especialidades
router.get("/especialidades", async (req, res) => {
  try {
    const especialidades = await Especialidad.find();
    res.json(especialidades);
  } catch (error) {
    console.error("Error al obtener especialidades:", error);
    res.status(500).json({ message: "Error al obtener especialidades" });
  }
});

module.exports = router;

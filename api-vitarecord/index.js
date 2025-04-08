const express = require('express');
const mongoose = require('mongoose');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log(' Conectado a MongoDB Atlas'))
  .catch(err => console.error(' Error de conexión:', err));

app.get('/', (req, res) => {
  res.send('API VitaRecord funcionando 🚀');
});

app.listen(PORT, () => {
  console.log(`🌐 Servidor corriendo en el puerto ${PORT}`);
});

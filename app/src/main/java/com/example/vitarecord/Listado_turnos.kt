package com.example.vitarecord

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.appcompat.app.AlertDialog
import android.util.Log



class ListadoTurnos : AppCompatActivity() {

    private lateinit var tabla: TableLayout
    private var listaTurnos: List<TurnoModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listado_turnos)

        tabla = findViewById(R.id.TblListado)

        cargarTurnos()

        val btnCancel = findViewById<ImageButton>(R.id.btnCancel2)
        btnCancel.setOnClickListener {
            val intent = Intent(this, escritorio::class.java)
            startActivity(intent)
            finish()
        }



        val etBuscarApellido = findViewById<EditText>(R.id.etBuscarApellido)
        val btnBuscar = findViewById<ImageButton>(R.id.btnBuscar2)

        btnBuscar.setOnClickListener {
            val apellidoBuscado = etBuscarApellido.text.toString().trim()

            if (apellidoBuscado.isEmpty()) {
                // Si está vacío, mostrar todos los turnos
                mostrarTurnos()
            } else {
                // Filtrar los turnos por apellido del profesional
                val turnosFiltrados = listaTurnos.filter {
                    val nombre = it.profesionalId?.nombre ?: ""
                    val apellido = it.profesionalId?.apellido ?: ""
                    (nombre + " " + apellido).contains(apellidoBuscado, ignoreCase = true)
                }

                mostrarTurnos(turnosFiltrados)
            }
        }


    }

    private fun cargarTurnos() {
        val prefs = getSharedPreferences("mis_prefs", MODE_PRIVATE)
        val usuarioId = prefs.getString("usuarioId", null)

        if (usuarioId == null) {
            Toast.makeText(this, "Error: usuario no logueado", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.retrofit.obtenerTurnos(usuarioId).enqueue(object : Callback<List<TurnoModel>> {
            override fun onResponse(call: Call<List<TurnoModel>>, response: Response<List<TurnoModel>>) {
                if (response.isSuccessful) {
                    listaTurnos = response.body() ?: emptyList()
                    mostrarTurnos()
                } else {
                    Toast.makeText(this@ListadoTurnos, "Error al obtener turnos", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<TurnoModel>>, t: Throwable) {
                Toast.makeText(this@ListadoTurnos, "Error de conexión: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun mostrarTurnos(turnos: List<TurnoModel> = listaTurnos) {

        tabla.removeAllViews()

        val turnosActivos = turnos.filter { it.activo != false }

        for (turno in turnosActivos) {
            Log.d("DEBUG_TURNOS", "Paciente: ${turno.paciente} - _id: ${turno._id}")
            // resto del código...
        }

        // Encabezado
        val encabezado = TableRow(this)
        val colProfesional = TextView(this).apply {
            text = "Profesional"
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(10, 10, 10, 10)
        }
        val colFecha = TextView(this).apply {
            text = "Fecha"
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(10, 10, 10, 10)
        }
        val colHorario = TextView(this).apply {
            text = "Horario"
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(10, 10, 10, 10)
        }
        val colAcciones = TextView(this).apply {
            text = "Acciones"
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(10, 10, 10, 10)
        }

        encabezado.addView(colProfesional)
        encabezado.addView(colFecha)
        encabezado.addView(colHorario)
        encabezado.addView(colAcciones)
        tabla.addView(encabezado)

        // Cuerpo de la tabla
        for (turno in turnosActivos) {
            val fila = TableRow(this)

            val profesional = TextView(this)
            val nombreProfesional = "${turno.profesionalId?.nombre} ${turno.profesionalId?.apellido}"
            profesional.text = nombreProfesional
            profesional.setPadding(10, 10, 10, 10)
            profesional.layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            fila.addView(profesional)

            val fecha = TextView(this)
            fecha.text = turno.fechaTurno
            fecha.setPadding(10, 10, 10, 10)
            fecha.layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)

            val horario = TextView(this)
            horario.text = turno.horario
            horario.setPadding(10, 10, 10, 10)
            horario.layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)

// Botones
            val btnEditar = Button(this).apply {
                text = "Editar"
                textSize = 16f               // Texto más grande
                setPadding(20, 12, 20, 12)  // Más espacio interno (izquierda, arriba, derecha, abajo)
                minEms = 5                  // Mínimo ancho (cantidad de letras "M" ancho)
                setBackgroundColor(Color.parseColor("#2196F3"))  // Azul
                setTextColor(Color.WHITE)   // Texto blanco
                setOnClickListener {
                    val intent = Intent(this@ListadoTurnos, TurnoMedico::class.java)
                    intent.putExtra("turnoId", turno._id)
                    startActivity(intent)
                }
            }


// Botón Eliminar
            val btnEliminar = Button(this).apply {
                text = "Eliminar"
                textSize = 16f
                setPadding(20, 12, 20, 12)
                minEms = 5
                setBackgroundColor(Color.parseColor("#F44336"))  // Rojo
                setTextColor(Color.WHITE)
                setOnClickListener {
                    val id = turno._id
                    if (id.isNullOrEmpty()) {
                        Toast.makeText(this@ListadoTurnos, "Error: ID de turno vacío", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    confirmarEliminarTurno(turno)
                }
            }



            val layoutBotones = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(btnEditar)
                addView(btnEliminar)
                layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            }


            fila.addView(fecha)
            fila.addView(horario)
            fila.addView(layoutBotones)
            tabla.addView(fila)
        }
    }
    // Función de confirmación antes de eliminar
    private fun confirmarEliminarTurno(turno: TurnoModel) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar turno")
            .setMessage("¿Seguro que querés eliminar el turno de ${turno.paciente}?")
            .setPositiveButton("Sí") { dialog, _ ->
                eliminarTurno(turno._id ?: "")
                dialog.dismiss()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }


    private fun eliminarTurno(turnoId: String) {
        Log.d("ELIMINAR_TURNO", "Intentando eliminar turno con ID: $turnoId")
        ApiClient.retrofit.eliminarTurno(turnoId).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ListadoTurnos, "Turno eliminado", Toast.LENGTH_SHORT).show()
                    cargarTurnos() // Refresca la lista
                } else {
                    Toast.makeText(this@ListadoTurnos, "Error al eliminar", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@ListadoTurnos, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        })
    }

}


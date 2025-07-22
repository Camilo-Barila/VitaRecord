package com.example.vitarecord

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*


class TurnoMedico : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_turno_medico)

        val turnoId = intent.getStringExtra("turnoId")
        if (!turnoId.isNullOrEmpty()) {
            // Trae los datos del turno desde la API y llénalos en los campos
            ApiClient.retrofit.obtenerTurnoPorId(turnoId).enqueue(object : Callback<TurnoModel> {
                override fun onResponse(call: Call<TurnoModel>, response: Response<TurnoModel>) {
                    if (response.isSuccessful) {
                        val turno = response.body()
                        if (turno != null) {
                            // Ahora llenás los campos de la UI:
                            findViewById<EditText>(R.id.txtPaciente).setText(turno.paciente)
                            findViewById<EditText>(R.id.DateFechaTurno).setText(turno.fechaTurno)
                            findViewById<EditText>(R.id.TxtObservaciones).setText(turno.observaciones ?: "")
                            // Y lo mismo para los spinners, usando turno.profesionalId, turno.tipoTurnoId y turno.horario
                            // (¡Te ayudo con eso si lo necesitás!)
                        }
                    }
                }
                override fun onFailure(call: Call<TurnoModel>, t: Throwable) {
                    Log.e("EDITAR_TURNO", "Fallo conexión", t)
                    Toast.makeText(this@TurnoMedico, "Error al cargar turno", Toast.LENGTH_SHORT).show()
                }
            })
        }

        val txtFechaRegistro = findViewById<TextView>(R.id.TxtVFechaRegistro)
        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        txtFechaRegistro.text = fechaActual


        val dateEditText = findViewById<EditText>(R.id.DateFechaTurno)

        dateEditText.isFocusable = false
        dateEditText.isClickable = true

        dateEditText.setOnClickListener {
            val calendario = Calendar.getInstance()
            val año = calendario.get(Calendar.YEAR)
            val mes = calendario.get(Calendar.MONTH)
            val dia = calendario.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val fechaSeleccionada = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                dateEditText.setText(fechaSeleccionada)
            }, año, mes, dia)

            val hoy = Calendar.getInstance()
            val maxFecha = Calendar.getInstance()
            maxFecha.add(Calendar.DAY_OF_YEAR, 30)

            datePicker.datePicker.minDate = hoy.timeInMillis
            datePicker.datePicker.maxDate = maxFecha.timeInMillis
            datePicker.show()
        }


        val spinnerProfesional = findViewById<Spinner>(R.id.spiProfesional)
        ApiClient.retrofit.obtenerProfesionales().enqueue(object : Callback<List<ProfesionalModel>> {
            override fun onResponse(call: Call<List<ProfesionalModel>>, response: Response<List<ProfesionalModel>>) {
                if (response.isSuccessful) {
                    val profesionales = response.body() ?: emptyList()

                    val nombres = mutableListOf("* Nombre del Profesional Disponible")
                    nombres.addAll(profesionales.map { "${it.nombre} ${it.apellido}" })

                    val adapter = ArrayAdapter(
                        this@TurnoMedico,
                        android.R.layout.simple_spinner_item,
                        nombres
                    )
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerProfesional.adapter = adapter

                    spinnerProfesional.tag = profesionales
                }
            }

            override fun onFailure(call: Call<List<ProfesionalModel>>, t: Throwable) {
                Toast.makeText(this@TurnoMedico, "Error al cargar profesionales", Toast.LENGTH_SHORT).show()
            }
        })


        // -----------------------------
        val spinnerTipoTurno = findViewById<Spinner>(R.id.spiTipoTurno)

        ApiClient.retrofit.obtenerTiposTurno().enqueue(object : Callback<List<TipoTurnoModel>> {
            override fun onResponse(
                call: Call<List<TipoTurnoModel>>,
                response: Response<List<TipoTurnoModel>>
            ) {
                if (response.isSuccessful) {
                    val tipos = response.body() ?: emptyList()

                    val nombresTipos = mutableListOf("* Tipo de Turno")
                    nombresTipos.addAll(tipos.map { it.nombre })

                    val adapter = ArrayAdapter(
                        this@TurnoMedico,
                        android.R.layout.simple_spinner_item,
                        nombresTipos
                    )

                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerTipoTurno.adapter = adapter

                    spinnerTipoTurno.tag = tipos
                } else {
                    Toast.makeText(
                        this@TurnoMedico,
                        "Error al obtener tipos de turno",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.e("TIPO_TURNO", "Código de error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<TipoTurnoModel>>, t: Throwable) {
                Toast.makeText(
                    this@TurnoMedico,
                    "Fallo en la conexión con el servidor",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("TIPO_TURNO", "Error de conexión: ${t.message}", t)
            }
        })

        val spinnerHorarioDisponible = findViewById<Spinner>(R.id.spiHorarioDisponible)

        ApiClient.retrofit.obtenerHorarios().enqueue(object : Callback<List<HorarioAtencion>> {
            override fun onResponse(call: Call<List<HorarioAtencion>>, response: Response<List<HorarioAtencion>>) {
                if (response.isSuccessful) {
                    val horarios = response.body() ?: emptyList()

                    val rangosHorarios = mutableListOf("* Horarios disponibles")
                    rangosHorarios.addAll(horarios.map { it.rango })

                    val adapter = ArrayAdapter(
                        this@TurnoMedico,
                        android.R.layout.simple_spinner_item,
                        rangosHorarios
                    )

                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerHorarioDisponible.adapter = adapter


                    spinnerHorarioDisponible.tag = horarios
                } else {
                    Log.e("EDITAR_TURNO", "Código de error: ${response.code()}, errorBody: ${response.errorBody()?.string()}")
                    Toast.makeText(this@TurnoMedico, "Error al cargar horarios", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<HorarioAtencion>>, t: Throwable) {
                Toast.makeText(this@TurnoMedico, "Fallo en la conexión al cargar horarios", Toast.LENGTH_SHORT).show()
            }
        })




        // Cancelar y volver

        val btnCancel = findViewById<ImageButton>(R.id.btnCancel3)
        btnCancel.setOnClickListener {
            val intent = Intent(this, escritorio::class.java)
            startActivity(intent)
            finish()
        }


        // GUARDAR TURNO

        val btnGuardar = findViewById<ImageButton>(R.id.btnGuardar)
        btnGuardar.setOnClickListener {
            val txtPaciente = findViewById<EditText>(R.id.txtPaciente)
            val paciente = txtPaciente.text.toString()
            val fechaTurno = dateEditText.text.toString()

            val txtObservaciones = findViewById<EditText>(R.id.TxtObservaciones)
            val observaciones = txtObservaciones.text.toString()

            if (paciente.isBlank() || fechaTurno.isBlank()) {
                Toast.makeText(this, "Complete todos los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listaProfesionales = spinnerProfesional.tag as? List<ProfesionalModel>
            val posicionProfesional = spinnerProfesional.selectedItemPosition
            if (posicionProfesional == 0 || listaProfesionales == null || posicionProfesional - 1 >= listaProfesionales.size) {
                Toast.makeText(this, "Seleccione un profesional válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val profesionalSeleccionado = listaProfesionales[posicionProfesional - 1]


            val listaTiposTurno = spinnerTipoTurno.tag as? List<TipoTurnoModel>

            val posicionTipo = spinnerTipoTurno.selectedItemPosition
            if (posicionTipo == 0 || listaTiposTurno == null || posicionTipo - 1 >= listaTiposTurno.size) {
                Toast.makeText(this, "Seleccione un tipo de turno válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val tipoTurnoSeleccionado = listaTiposTurno[posicionTipo - 1]



            if (tipoTurnoSeleccionado == null) {
                Toast.makeText(this, "Seleccione un tipo de turno", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listaHorarios = spinnerHorarioDisponible.tag as? List<HorarioAtencion>


            val posicionHorario = spinnerHorarioDisponible.selectedItemPosition
            if (posicionHorario == 0 || listaHorarios == null || posicionHorario - 1 >= listaHorarios.size) {
                Toast.makeText(this, "Seleccione un horario válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val horarioSeleccionado = listaHorarios[posicionHorario - 1]


            // Fecha de registro actual del TextView (txtFechaRegistro)
            val fechaRegistro = findViewById<TextView>(R.id.TxtVFechaRegistro).text.toString()

            // Armamos el objeto Turno
            val prefs = getSharedPreferences("mis_prefs", MODE_PRIVATE)
            val usuarioId = prefs.getString("usuarioId", null)

            if (usuarioId == null) {
                Toast.makeText(this, "Error: usuario no logueado", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val turno = TurnoPostModel(
                fechaRegistro = fechaRegistro,
                paciente = paciente,
                profesionalId = profesionalSeleccionado._id ?: "",
                tipoTurnoId = tipoTurnoSeleccionado._id,
                fechaTurno = fechaTurno,
                horario = horarioSeleccionado.rango,
                observaciones = observaciones,
                usuarioId = usuarioId // <-- nuevo campo
            )


            val turnoId = intent.getStringExtra("turnoId")
            if (!turnoId.isNullOrEmpty()) {
                // Está editando (PUT)
                ApiClient.retrofit.modificarTurno(turnoId, turno).enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Log.e("API_ERROR", "Código: ${response.code()} - Body: ${response.errorBody()?.string()}")
                        if (response.isSuccessful) {
                            Toast.makeText(this@TurnoMedico, "Turno actualizado con éxito", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@TurnoMedico, "Error al actualizar turno: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(this@TurnoMedico, "Error de conexión al actualizar turno", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                // Está creando (POST)
                ApiClient.retrofit.guardarTurno(turno).enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Log.e("API_ERROR", "Código: ${response.code()} - Body: ${response.errorBody()?.string()}")
                        if (response.isSuccessful) {
                            Toast.makeText(this@TurnoMedico, "Turno guardado con éxito", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@TurnoMedico, "Error al guardar turno: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(this@TurnoMedico, "Error de conexión al guardar turno", Toast.LENGTH_SHORT).show()
                    }
                })
            }

            // Para debug
            println("Turno a guardar: $turno")
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}

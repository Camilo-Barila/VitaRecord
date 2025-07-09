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

        // -----------------------------
        // Fecha actual en txtFechaRegistro
        // -----------------------------
        val txtFechaRegistro = findViewById<TextView>(R.id.TxtVFechaRegistro)
        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        txtFechaRegistro.text = fechaActual

        // -----------------------------
        // DatePicker para fecha del turno
        // -----------------------------
        val dateEditText = findViewById<EditText>(R.id.DateFechaTurno)
        dateEditText.hint = "Elija la fecha del turno"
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

        // -----------------------------
        // Cargar spinner de Profesionales
        // -----------------------------
        val spinnerProfesional = findViewById<Spinner>(R.id.spiProfesional)
        ApiClient.retrofit.obtenerProfesionales().enqueue(object : Callback<List<ProfesionalModel>> {
            override fun onResponse(call: Call<List<ProfesionalModel>>, response: Response<List<ProfesionalModel>>) {
                if (response.isSuccessful) {
                    val profesionales = response.body() ?: emptyList()
                    val adapter = ArrayAdapter(
                        this@TurnoMedico,
                        android.R.layout.simple_spinner_item,
                        profesionales.map { "${it.nombre} ${it.apellido}" }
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
        // Cargar spinner de TipoTurno
        // -----------------------------
        val spinnerTipoTurno = findViewById<Spinner>(R.id.spiTipoTurno)

        ApiClient.retrofit.obtenerTiposTurno().enqueue(object : Callback<List<TipoTurnoModel>> {
            override fun onResponse(
                call: Call<List<TipoTurnoModel>>,
                response: Response<List<TipoTurnoModel>>
            ) {
                if (response.isSuccessful) {
                    val tipos = response.body() ?: emptyList()

                    val adapter = ArrayAdapter(
                        this@TurnoMedico,
                        android.R.layout.simple_spinner_item,
                        tipos.map { it.nombre } // Mostrar el campo "nombre"
                    )
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerTipoTurno.adapter = adapter

                    spinnerTipoTurno.tag = tipos // ⬅️ Guardás la lista entera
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

                    val adapter = ArrayAdapter(
                        this@TurnoMedico,
                        android.R.layout.simple_spinner_item,
                        horarios.map { it.rango } // Mostrar el campo rango
                    )
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerHorarioDisponible.adapter = adapter

                    // Guardamos la lista para obtener el id o lo que necesites luego
                    spinnerHorarioDisponible.tag = horarios
                } else {
                    Toast.makeText(this@TurnoMedico, "Error al cargar horarios", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<HorarioAtencion>>, t: Throwable) {
                Toast.makeText(this@TurnoMedico, "Fallo en la conexión al cargar horarios", Toast.LENGTH_SHORT).show()
            }
        })



        // -----------------------------
        // Cancelar y volver
        // -----------------------------
        val btnCancel = findViewById<ImageButton>(R.id.btnCancel3)
        btnCancel.setOnClickListener {
            val intent = Intent(this, escritorio::class.java)
            startActivity(intent)
            finish()
        }

        // -----------------------------
        // GUARDAR TURNO (sólo captura por ahora)
        // -----------------------------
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
            val profesionalSeleccionado = listaProfesionales?.get(spinnerProfesional.selectedItemPosition)
            if (profesionalSeleccionado == null) {
                Toast.makeText(this, "Seleccione un profesional", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listaTiposTurno = spinnerTipoTurno.tag as? List<TipoTurnoModel>
            val tipoTurnoSeleccionado = listaTiposTurno?.get(spinnerTipoTurno.selectedItemPosition)
            if (tipoTurnoSeleccionado == null) {
                Toast.makeText(this, "Seleccione un tipo de turno", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listaHorarios = spinnerHorarioDisponible.tag as? List<HorarioAtencion>
            val horarioSeleccionado = listaHorarios?.get(spinnerHorarioDisponible.selectedItemPosition)
            if (horarioSeleccionado == null) {
                Toast.makeText(this, "Seleccione un horario disponible", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Fecha de registro actual del TextView (txtFechaRegistro)
            val fechaRegistro = findViewById<TextView>(R.id.TxtVFechaRegistro).text.toString()

            // Armamos el objeto Turno
            val turno = TurnoModel(
                fechaRegistro = fechaRegistro,
                paciente = paciente,
                profesionalId = profesionalSeleccionado._id!!,
                tipoTurnoId = tipoTurnoSeleccionado._id,
                fechaTurno = fechaTurno,
                horario = horarioSeleccionado.rango,
                observaciones = observaciones
            )

            // Aquí deberías llamar al endpoint POST para guardar el turno en tu backend
            ApiClient.retrofit.guardarTurno(turno).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {

                    Log.e("API_ERROR", "Código: ${response.code()} - Body: ${response.errorBody()?.string()}")

                    if (response.isSuccessful) {
                        Toast.makeText(this@TurnoMedico, "Turno guardado con éxito", Toast.LENGTH_SHORT).show()
                        // Opcional: volver a la pantalla anterior o limpiar campos
                        finish()
                    } else {
                        Toast.makeText(this@TurnoMedico, "Error al guardar turno: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@TurnoMedico, "Error de conexión al guardar turno", Toast.LENGTH_SHORT).show()
                }
            })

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

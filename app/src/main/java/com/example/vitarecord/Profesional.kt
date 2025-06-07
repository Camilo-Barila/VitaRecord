package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Profesional : AppCompatActivity() {
    private var listaProvincias: List<ProvinciaModel> = emptyList()
    private var profesionalId: String? = null
    private var usuarioId: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profesional)

        profesionalId = intent.getStringExtra("profesionalId")
        usuarioId = intent.getStringExtra("usuarioId") ?: ""

        val spinnerEspecialidad: Spinner = findViewById(R.id.SpiEspecialidad)
        cargarEspecialidadesDesdeApi(spinnerEspecialidad)

        val spinnerHorarios = findViewById<Spinner>(R.id.SpiHorarios)
        cargarHorariosDesdeApi(spinnerHorarios)

        val idUsuario = intent.getStringExtra("usuarioId") ?: ""

        val spinnerProvincia = findViewById<Spinner>(R.id.SpiProvincia)
        cargarProvinciasDesdeApi(spinnerProvincia)

        val spinnerLocalidad = findViewById<Spinner>(R.id.SpiLocalidad)
        spinnerLocalidad.isEnabled = false

        spinnerProvincia.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val provinciaSeleccionada = parent.getItemAtPosition(position).toString()

                if (provinciaSeleccionada != "* Elija una provincia") {
                    val provincia = listaProvincias.find { it.nombre == provinciaSeleccionada }
                    val localidades = provincia?.localidades ?: emptyList()

                    val nombresLocalidades = mutableListOf("* Elija una localidad")
                    nombresLocalidades.addAll(localidades)

                    val adapter = ArrayAdapter(
                        this@Profesional,
                        android.R.layout.simple_spinner_item,
                        nombresLocalidades
                    )
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerLocalidad.adapter = adapter
                    spinnerLocalidad.setSelection(0)
                    spinnerLocalidad.isEnabled = true
                } else {
                    spinnerLocalidad.adapter = null
                    spinnerLocalidad.isEnabled = false
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right,
                bottom = systemBars.bottom
            )
            insets
        }
        if (!profesionalId.isNullOrEmpty()) {
            cargarDatosProfesional(profesionalId!!)
        }

        val btnGuardar = findViewById<ImageButton>(R.id.BtnGuardar)
                btnGuardar.setOnClickListener {
                val nombreEdit = findViewById<EditText>(R.id.TxtNombreProfesional)
                val apellidoEdit = findViewById<EditText>(R.id.TxtApellidoProfesional)
                val domicilioEdit = findViewById<EditText>(R.id.TxtDomicilioProfesional)

                val nombre = nombreEdit.text.toString().trim()
                val apellido = apellidoEdit.text.toString().trim()
                val domicilio = domicilioEdit.text.toString().trim()

                val especialidad = spinnerEspecialidad.selectedItem.toString()
                val spinnerLocalidad = findViewById<Spinner>(R.id.SpiLocalidad)
                val localidad = spinnerLocalidad.selectedItem?.toString() ?: ""
                val provincia = findViewById<Spinner>(R.id.SpiProvincia).selectedItem.toString()
                val horarioAtencion = findViewById<Spinner>(R.id.SpiHorarios).selectedItem.toString()

                val telFijo = findViewById<EditText>(R.id.TxtTelFijoProf).text.toString().trim()
                val telCelular = findViewById<EditText>(R.id.TxtTelCelProf).text.toString().trim()
                val matriculaNac = findViewById<EditText>(R.id.TxtMatriculaNac).text.toString().trim()
                val matriculaProv = findViewById<EditText>(R.id.TxtMatriculaProv).text.toString().trim()
                val observaciones = findViewById<EditText>(R.id.TxtObservacionesProfesional).text.toString().trim()


                var hayErrores = false

                if (nombre.isEmpty()) {
                    nombreEdit.error = "Campo obligatorio"
                    hayErrores = true
                }

                if (apellido.isEmpty()) {
                    apellidoEdit.error = "Campo obligatorio"
                    hayErrores = true
                }

                if (domicilio.isEmpty()) {
                    domicilioEdit.error = "Campo obligatorio"
                    hayErrores = true
                }

                if (especialidad == "Seleccione..." || especialidad == "* Elija la especialidad") {
                    marcarErrorEnSpinner(spinnerEspecialidad)
                    hayErrores = true
                }

                if (provincia == "Seleccione..." || provincia == "* Elija una provincia") {
                    marcarErrorEnSpinner(findViewById(R.id.SpiProvincia))
                    hayErrores = true
                }

                if (localidad == "* Elija una localidad") {
                    marcarErrorEnSpinner(findViewById(R.id.SpiLocalidad))
                    hayErrores = true
                }

                if (horarioAtencion == "* Elija un horario") {
                    marcarErrorEnSpinner(findViewById(R.id.SpiHorarios))
                    hayErrores = true
                }

                if (hayErrores) {
                    Toast.makeText(
                        this,
                        "Por favor completá todos los campos obligatorios",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

            val profesional = ProfesionalModel(
                _id = profesionalId,
                usuarioId = usuarioId ?: "",
                nombre = nombre,
                apellido = apellido,
                especialidad = especialidad,
                domicilio = domicilio,
                localidad = localidad,
                provincia = provincia,
                telFijo = telFijo,
                telCelular = telCelular,
                matriculaNacional = matriculaNac,
                matriculaProvincial = matriculaProv,
                horarioAtencion = horarioAtencion,
                observaciones = observaciones
            )

            // Lógica: si hay id -> editar (PUT). Si no, alta (POST)
            if (profesionalId.isNullOrEmpty()) {
                // POST
                val call = ApiClient.retrofit.registrarProfesional(profesional)
                call.enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@Profesional, "Profesional registrado con éxito", Toast.LENGTH_LONG).show()
                            finish()
                        } else {
                            Toast.makeText(this@Profesional, "Error al registrar: ${response.code()}", Toast.LENGTH_LONG).show()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(this@Profesional, "Error de conexión: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
            } else {
                // PUT
                val call = ApiClient.retrofit.modificarProfesional(profesionalId!!, profesional)
                call.enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@Profesional, "Profesional actualizado", Toast.LENGTH_LONG).show()
                            finish()
                        } else {
                            Toast.makeText(this@Profesional, "Error al actualizar: ${response.code()}", Toast.LENGTH_LONG).show()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(this@Profesional, "Error de conexión: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
            }
        }

        val btnCancel = findViewById<ImageButton>(R.id.BtnCancel)
        btnCancel.setOnClickListener {
            val intent = Intent(this, escritorio::class.java)
            intent.putExtra("usuarioId", idUsuario)
            startActivity(intent)
            finish()
        }

    }

    private fun cargarDatosProfesional(id: String) {
        ApiClient.retrofit.obtenerProfesionalPorId(id).enqueue(object : Callback<ProfesionalModel> {
            override fun onResponse(call: Call<ProfesionalModel>, response: Response<ProfesionalModel>) {
                if (response.isSuccessful) {
                    val prof = response.body()
                    if (prof != null) {
                        findViewById<EditText>(R.id.TxtNombreProfesional).setText(prof.nombre)
                        findViewById<EditText>(R.id.TxtApellidoProfesional).setText(prof.apellido)
                        findViewById<EditText>(R.id.TxtDomicilioProfesional).setText(prof.domicilio)
                        findViewById<EditText>(R.id.TxtTelFijoProf).setText(prof.telFijo)
                        findViewById<EditText>(R.id.TxtTelCelProf).setText(prof.telCelular)
                        findViewById<EditText>(R.id.TxtMatriculaNac).setText(prof.matriculaNacional)
                        findViewById<EditText>(R.id.TxtMatriculaProv).setText(prof.matriculaProvincial)
                        findViewById<EditText>(R.id.TxtObservacionesProfesional).setText(prof.observaciones)
                        // Los Spinners se seleccionan después cuando ya estén cargados (si querés te paso cómo)
                        usuarioId = prof.usuarioId
                    }
                } else {
                    Toast.makeText(this@Profesional, "Error al obtener profesional", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<ProfesionalModel>, t: Throwable) {
                Toast.makeText(this@Profesional, "Error al conectar", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun cargarEspecialidadesDesdeApi(spinner: Spinner) {
        ApiClient.retrofit.obtenerEspecialidades().enqueue(object : Callback<List<Especialidad>> {
            override fun onResponse(
                call: Call<List<Especialidad>>,
                response: Response<List<Especialidad>>
            ) {
                if (response.isSuccessful) {
                    val listaEspecialidades = response.body()
                    Log.d("ESPECIALIDADES", "Respuesta completa: $listaEspecialidades")

                    if (!listaEspecialidades.isNullOrEmpty()) {
                        val nombresEspecialidades = mutableListOf("* Elija la especialidad")
                        nombresEspecialidades.addAll(listaEspecialidades.map { it.nombre })

                        Log.d("ESPECIALIDADES", "Nombres: $nombresEspecialidades")

                        val adapter = ArrayAdapter(
                            this@Profesional,
                            android.R.layout.simple_spinner_item,
                            nombresEspecialidades
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinner.adapter = adapter
                        spinner.setSelection(0)
                    }
                }
            }

            override fun onFailure(call: Call<List<Especialidad>>, t: Throwable) {
                Toast.makeText(
                    this@Profesional,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("ESPECIALIDADES", "Error de red: ${t.message}", t)
            }
        })
    }

    private fun cargarProvinciasDesdeApi(spinner: Spinner) {
        ApiClient.retrofit.obtenerProvincias().enqueue(object : Callback<List<ProvinciaModel>> {
            override fun onResponse(call: Call<List<ProvinciaModel>>, response: Response<List<ProvinciaModel>>) {
                if (response.isSuccessful) {
                    val listaProvincias = response.body()
                    if (!listaProvincias.isNullOrEmpty()) {
                        this@Profesional.listaProvincias = listaProvincias
                        val nombresProvincias = mutableListOf("* Elija una provincia")
                        nombresProvincias.addAll(listaProvincias.map { it.nombre })

                        val adapter = ArrayAdapter(
                            this@Profesional,
                            android.R.layout.simple_spinner_item,
                            nombresProvincias
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinner.adapter = adapter
                    } else {
                        Toast.makeText(this@Profesional, "No hay provincias disponibles", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@Profesional, "Error al obtener provincias", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<ProvinciaModel>>, t: Throwable) {
                Toast.makeText(this@Profesional, "Error de red: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    private fun cargarHorariosDesdeApi(spinner: Spinner) {
        ApiClient.retrofit.obtenerHorarios().enqueue(object : Callback<List<HorarioAtencion>> {
            override fun onResponse(
                call: Call<List<HorarioAtencion>>,
                response: Response<List<HorarioAtencion>>
            ) {
                if (response.isSuccessful) {
                    val listaHorarios = response.body()
                    if (!listaHorarios.isNullOrEmpty()) {
                        val nombresHorarios = mutableListOf("* Elija un horario")
                        nombresHorarios.addAll(listaHorarios.map { it.rango })

                        val adapter = ArrayAdapter(
                            this@Profesional,
                            android.R.layout.simple_spinner_item,
                            nombresHorarios
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinner.adapter = adapter
                        spinner.setSelection(0)
                    }
                } else {
                    Toast.makeText(this@Profesional, "Error al obtener horarios", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<HorarioAtencion>>, t: Throwable) {
                Toast.makeText(this@Profesional, "Error de conexión: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun marcarErrorEnSpinner(spinner: Spinner) {
        val view = spinner.selectedView
        if (view is android.widget.TextView) {
            view.setTextColor(resources.getColor(android.R.color.holo_red_dark))
            view.text = "¡Campo obligatorio!"
        }
    }

}




package com.example.vitarecord

import android.os.Bundle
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profesional)

        val idUsuario = intent.getStringExtra("usuarioId") ?: ""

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

        val btnGuardar = findViewById<ImageButton>(R.id.BtnGuardar)
        btnGuardar.setOnClickListener {
            val nombre = findViewById<EditText>(R.id.TxtNombreProfesional).text.toString().trim()
            val apellido = findViewById<EditText>(R.id.TxtApellidoProfesional).text.toString().trim()
            val especialidad = findViewById<Spinner>(R.id.SpiEspecialidad).selectedItem.toString()
            val domicilio = findViewById<EditText>(R.id.TxtDomicilioProfesional).text.toString().trim()
            val localidad = findViewById<Spinner>(R.id.SpiLocalidad).selectedItem.toString()
            val provincia = findViewById<Spinner>(R.id.SpiProvincia).selectedItem.toString()
            val telFijo = findViewById<EditText>(R.id.TxtTelFijoProf).text.toString().trim()
            val telCelular = findViewById<EditText>(R.id.TxtTelCelProf).text.toString().trim()
            val matriculaNac = findViewById<EditText>(R.id.TxtMatriculaNac).text.toString().trim()
            val matriculaProv = findViewById<EditText>(R.id.TxtMatriculaProv).text.toString().trim()
            val horarioAtencion = findViewById<Spinner>(R.id.SpiHorarios).selectedItem.toString()
            val observaciones = findViewById<EditText>(R.id.TxtObservacionesProfesional).text.toString().trim()

            // Validación básica
            if (nombre.isEmpty() || apellido.isEmpty() || especialidad == "Seleccione..." || provincia == "Seleccione...") {
                Toast.makeText(this, "Por favor completá todos los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val profesional = ProfesionalModel(
                idUsuario, nombre, apellido, especialidad, domicilio, localidad,
                provincia, telFijo, telCelular, matriculaNac, matriculaProv,
                horarioAtencion, observaciones
            )

            Toast.makeText(this, "Profesional creado correctamente", Toast.LENGTH_SHORT).show()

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
        }
    }
}


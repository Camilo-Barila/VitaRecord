package com.example.vitarecord

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response



class RecuperarPassActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_pass)

        val txtNombre = findViewById<EditText>(R.id.txtNombreUsuario3)
        val txtDni = findViewById<EditText>(R.id.txtDni2)
        val txtEmail = findViewById<EditText>(R.id.txtEmail2)
        val btnRecuperar = findViewById<Button>(R.id.btnRecuperar)
        val txtResultado = findViewById<TextView>(R.id.txtResultado)


        btnRecuperar.setOnClickListener {
            val nombre = txtNombre.text.toString().trim()
            val dni = txtDni.text.toString().trim()
            val email = txtEmail.text.toString().trim()



            if (nombre.isEmpty() || dni.isEmpty() || email.isEmpty()) {
                txtResultado.text = "Por favor, complete todos los campos."
                return@setOnClickListener
            }

            // Validación básica de email
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                txtResultado.text = "Ingrese un email válido."
                return@setOnClickListener
            }

            val datos = mapOf(
                "Nombre_usuario" to nombre,
                "Dni" to dni,
                "Email" to email
            )

            val llamada = ApiClient.retrofit.recuperarPassword(datos)


            llamada.enqueue(object : Callback<RespuestaRecuperacion> {
                override fun onResponse(
                    call: Call<RespuestaRecuperacion>,
                    response: Response<RespuestaRecuperacion>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val respuesta = response.body()!!
                        val mensaje = "Usuario verificado. La contraseña fue enviada al correo ingresado."

                        txtResultado.text = mensaje
                        txtResultado.setTextColor(Color.WHITE) // Blanco bien visible
                        txtResultado.setShadowLayer(4f, 2f, 2f, Color.BLACK) // Sombra para contraste
                        txtResultado.textSize = 18f // Tamaño más grande
                        txtResultado.setBackgroundColor(Color.parseColor("#AA000000")) // Fondo negro semitransparente
                        txtResultado.setPadding(16, 16, 16, 16) // Espaciado interno
                    } else {
                        txtResultado.text = "No se encontró el usuario o hubo un error."
                        txtResultado.setTextColor(Color.WHITE)
                        txtResultado.setShadowLayer(4f, 2f, 2f, Color.BLACK)
                        txtResultado.textSize = 16f
                        txtResultado.setBackgroundColor(Color.parseColor("#AA000000"))
                        txtResultado.setPadding(16, 16, 16, 16)
                    }
                }

                override fun onFailure(call: Call<RespuestaRecuperacion>, t: Throwable) {
                    Log.e("API_ERROR", "Error al conectar con la API", t)
                    txtResultado.text = "Error técnico: ${t.localizedMessage}"
                }
            })
        }
    }


    fun LoginStart(view: View) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}


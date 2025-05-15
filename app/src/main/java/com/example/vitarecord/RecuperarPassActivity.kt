package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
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
            val nombre = txtNombre.text.toString()
            val dni = txtDni.text.toString()
            val email = txtEmail.text.toString()

            val datos = mapOf(
                "nombre" to nombre,
                "dni" to dni,
                "email" to email
            )

            val llamada = ApiConfiguracion.getApiService().recuperarPassword(datos)

            llamada.enqueue(object : Callback<RespuestaRecuperacion> {
                override fun onResponse(
                    call: Call<RespuestaRecuperacion>,
                    response: Response<RespuestaRecuperacion>
                ) {
                    if (response.isSuccessful) {
                        val respuesta = response.body()
                        txtResultado.text = "Usuario: ${respuesta?.usuario?.Nombre_usuario}\nClave: ${respuesta?.usuario?.Password}"
                    } else {
                        txtResultado.text = "No se encontró el usuario."
                    }
                }

                override fun onFailure(call: Call<RespuestaRecuperacion>, t: Throwable) {
                    txtResultado.text = "Error al conectar con la API"
                }
            })


        }
    }

    fun LoginStart(view: View) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}


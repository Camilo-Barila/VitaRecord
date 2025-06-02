package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {
    private var intentosFallidos = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btnLogin = findViewById<Button>(R.id.btnConfirmarRegistro)
        btnLogin.setOnClickListener {
            loginUsuario()
        }

        val textOlvidaste = findViewById<TextView>(R.id.textOlvidaste)
        textOlvidaste.setOnClickListener {
            val intent = Intent(this, RecuperarPassActivity::class.java)
            startActivity(intent)
        }

    }

    fun IrARegistro(view: View) {
        val intent = Intent(this, ActualizacionActivity::class.java)
        startActivity(intent)
    }

    private fun loginUsuario() {
        val usuario = findViewById<EditText>(R.id.txtNombreUsuario).text.toString()
        val clave = findViewById<EditText>(R.id.txtContraseña).text.toString()

        if (usuario.isEmpty() || clave.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val loginRequest = LoginRequest(
            Nombre_usuario = usuario,
            Password = clave
        )

        ApiClient.retrofit.loginUsuario(loginRequest).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse=response.body()!!
                    val Id = loginResponse.Id

                    val sharedPreferences = getSharedPreferences("VitaPrefs", MODE_PRIVATE)
                    sharedPreferences.edit().putString("usuarioId", Id).apply()

                    Toast.makeText(this@LoginActivity, "Login exitoso", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@LoginActivity, escritorio::class.java)
                    //intent.putExtra("ID", Id) NO BORRAR
                    intent.putExtra("usuarioId", Id)
                    startActivity(intent)
                    finish()

                } else {
                    Toast.makeText(this@LoginActivity, "Credenciales incorrectas", Toast.LENGTH_LONG).show()
                    intentosFallidos++
                    if (intentosFallidos >= 3) {
                        val textOlvidaste = findViewById<TextView>(R.id.textOlvidaste)
                        textOlvidaste.visibility = View.VISIBLE
                    }
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Error de red: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}





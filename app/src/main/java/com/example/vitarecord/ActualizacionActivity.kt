package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ActualizacionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_actualizacion)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Enlazar el botón de registro con la función
        val btnRegistrar = findViewById<Button>(R.id.btnConfirmarRegistro3) // Usa el ID del botón que
        // tienes en el XML
        btnRegistrar.setOnClickListener {
            registrarUsuario()
        }
    }

    // Función para registrar usuario
    fun registrarUsuario() {
        val nombre = findViewById<EditText>(R.id.txtNombre).text.toString()
        val apellido = findViewById<EditText>(R.id.txtApellido).text.toString()
        val dni = findViewById<EditText>(R.id.txtDni).text.toString()
        val email = findViewById<EditText>(R.id.txtEmail).text.toString()
        val usuario = findViewById<EditText>(R.id.txtNombreUsuario2).text.toString()
        val clave = findViewById<EditText>(R.id.txtContraseña2).text.toString()

        val registroRequest = RegistroRequest(
            nombre = nombre,
            apellido = apellido,
            dni = dni,
            nombre_usuario = usuario,
            email = email,
            password = clave )

        ApiClient.retrofit.registrarUsuario(registroRequest).enqueue(object : Callback<RegistroResponse> {
            override fun onResponse(call: Call<RegistroResponse>, response: Response<RegistroResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ActualizacionActivity, "¡Usuario registrado!", Toast.LENGTH_SHORT).show()
                    // Ir al login si querés
                    val intent = Intent(this@ActualizacionActivity, LoginActivity::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@ActualizacionActivity, "Error: ${response.message()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RegistroResponse>, t: Throwable) {
                Toast.makeText(this@ActualizacionActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // Si necesitas redirigir al Login
    fun LoginStart(_view: View) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}

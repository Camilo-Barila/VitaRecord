package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.vitarecord.ApiClient
import com.example.vitarecord.RegistroRequest
import com.example.vitarecord.RegistroResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ActualizacionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_actualizacion)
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

        //validaciones
        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || email.isEmpty() || usuario.isEmpty() || clave.isEmpty()) {
            Toast.makeText(this, "carga todos los campos, porfa", Toast.LENGTH_SHORT).show()
            return
        }

        if (!nombre.matches(Regex("^[a-zA-ZáñÑ\\s]{2,}$"))) {
            Toast.makeText(this, "Nombre inválido. Solo letras y mínimo 2 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (!apellido.matches(Regex("^[a-zA-ZáñÑ\\s]{2,}$"))) {
            Toast.makeText(this, "Apellido inválido. Solo letras y mínimo 2 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (!dni.matches(Regex("\\d{7,8}"))) {
            Toast.makeText(this, "DNI inválido. Debe tener 7 o 8 caracters", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email inválido", Toast.LENGTH_SHORT).show()
            return
        }

        if (clave.length < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            return
        }
        //fin validaciones

        val registroRequest = RegistroRequest(
            Nombres = nombre,
            Apellido = apellido,
            Dni = dni,
            Nombre_usuario = usuario,
            Email = email,
            Password = clave
        )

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
    fun LoginStart(view: View) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}

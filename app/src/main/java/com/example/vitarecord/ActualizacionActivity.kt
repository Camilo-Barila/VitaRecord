package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.util.Log

class ActualizacionActivity : AppCompatActivity() {

    private var usuarioId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_actualizacion)

        // Recupera el ID si viene de otra pantalla (edición)
        usuarioId = intent.getStringExtra("usuarioId")
        Log.d("VitaRecord", "ID de usuario recibido: $usuarioId")
        if (usuarioId != null) {
            cargarDatosUsuario(usuarioId!!)
        }

        val btnRegistrar = findViewById<Button>(R.id.btnConfirmarRegistro3)
        btnRegistrar.setOnClickListener {
            if (usuarioId != null) {
                modificarUsuario(usuarioId!!)
            } else {
                registrarUsuario()
            }
        }
    }

    private fun cargarDatosUsuario(usuarioId: String) {
        ApiClient.retrofit.obtenerUsuarioPorId(usuarioId)
            .enqueue(object : Callback<Usuario> {
                override fun onResponse(call: Call<Usuario>, response: Response<Usuario>) {
                    if (response.isSuccessful && response.body() != null) {
                        val usuario = response.body()!!
                        findViewById<EditText>(R.id.txtNombre).setText(usuario.id_persona?.Nombres)
                        findViewById<EditText>(R.id.txtApellido).setText(usuario.id_persona?.Apellido)
                        findViewById<EditText>(R.id.txtDni).setText(usuario.id_persona?.Dni)
                        findViewById<EditText>(R.id.txtEmail).setText(usuario.Email)
                        findViewById<EditText>(R.id.txtNombreUsuario2).setText(usuario.Nombre_usuario)
                        findViewById<EditText>(R.id.txtContraseña2).setText(usuario.Password)
                    }
                }
                override fun onFailure(call: Call<Usuario>, t: Throwable) {
                    Toast.makeText(this@ActualizacionActivity, "Error al cargar usuario", Toast.LENGTH_LONG).show()
                }
            })
    }



    private fun registrarUsuario() {
        val registroRequest = getDatosUsuarioDesdeForm()
        if (registroRequest == null) return // validación falló

        ApiClient.retrofit.registrarUsuario(registroRequest)
            .enqueue(object : Callback<RegistroResponse> {
                override fun onResponse(call: Call<RegistroResponse>, response: Response<RegistroResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val mensaje = response.body()!!.mensaje
                        Toast.makeText(this@ActualizacionActivity, mensaje, Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@ActualizacionActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        // Leé el error real del backend, si lo hay
                        val errorBody = response.errorBody()?.string()
                        Toast.makeText(this@ActualizacionActivity,
                            "Error: ${errorBody ?: response.message()}",
                            Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<RegistroResponse>, t: Throwable) {
                    if (t.message?.contains("Expected BEGIN_OBJECT") == true) {
                        Toast.makeText(this@ActualizacionActivity, "Usuario registrado con éxito", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@ActualizacionActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@ActualizacionActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                }
            })
    }

    // Modificar usuario existente
    private fun modificarUsuario(usuarioId: String) {
        val registroRequest = getDatosUsuarioDesdeForm()
        if (registroRequest == null) return // validación falló

        ApiClient.retrofit.modificarUsuario(usuarioId, registroRequest)
            .enqueue(object : Callback<RegistroResponse> {
                override fun onResponse(call: Call<RegistroResponse>, response: Response<RegistroResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ActualizacionActivity, "¡Usuario modificado!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@ActualizacionActivity, "Error: ${response.message()}", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<RegistroResponse>, t: Throwable) {
                    Toast.makeText(this@ActualizacionActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }


    private fun getDatosUsuarioDesdeForm(): RegistroRequest? {
        val nombre = findViewById<EditText>(R.id.txtNombre).text.toString()
        val apellido = findViewById<EditText>(R.id.txtApellido).text.toString()
        val dni = findViewById<EditText>(R.id.txtDni).text.toString()
        val email = findViewById<EditText>(R.id.txtEmail).text.toString()
        val usuario = findViewById<EditText>(R.id.txtNombreUsuario2).text.toString()
        val clave = findViewById<EditText>(R.id.txtContraseña2).text.toString()

        // Validaciones (igual que antes)
        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || email.isEmpty() || usuario.isEmpty() || clave.isEmpty()) {
            Toast.makeText(this, "Carga todos los campos, porfa", Toast.LENGTH_SHORT).show()
            return null
        }

        if (!nombre.matches(Regex("^[a-zA-ZáñÑ\\s]{2,}$"))) {
            Toast.makeText(this, "Nombre inválido. Solo letras y mínimo 2 caracteres", Toast.LENGTH_SHORT).show()
            return null
        }

        if (!apellido.matches(Regex("^[a-zA-ZáñÑ\\s]{2,}$"))) {
            Toast.makeText(this, "Apellido inválido. Solo letras y mínimo 2 caracteres", Toast.LENGTH_SHORT).show()
            return null
        }

        if (!dni.matches(Regex("\\d{7,8}"))) {
            Toast.makeText(this, "DNI inválido. Debe tener 7 u 8 caracteres", Toast.LENGTH_SHORT).show()
            return null
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email inválido", Toast.LENGTH_SHORT).show()
            return null
        }

        if (clave.length < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            return null
        }

        return RegistroRequest(
            Nombres = nombre,
            Apellido = apellido,
            Dni = dni,
            Nombre_usuario = usuario,
            Email = email,
            Password = clave
        )
    }
}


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

        usuarioId = intent.getStringExtra("usuarioId")
        if (usuarioId == null) {
            val prefs = getSharedPreferences("mis_prefs", MODE_PRIVATE)
            usuarioId = prefs.getString("usuarioId", null)
        }

        val btnRegistrar = findViewById<Button>(R.id.btnConfirmarRegistro3)
        if (usuarioId != null) {
            Log.d("VitaRecord", "ID de usuario final: $usuarioId")
            cargarDatosUsuario(usuarioId!!)
            btnRegistrar.setOnClickListener {
                modificarUsuario(usuarioId!!)
            }
        } else {
            // Solo para registro
            btnRegistrar.setOnClickListener {
                registrarUsuario()
            }
        }
    }

    private fun cargarDatosUsuario(usuarioId: String) {//Llama al endpoint de la API que trae el usuario por su ID (GET /usuarios/:id).  Carga los datos recibidos en los campos del formulario para que el usuario los pueda modificar.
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



    private fun registrarUsuario() { //Arma un objeto de datos (RegistroRequest) con los campos del formulario. es para registrar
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
    private fun modificarUsuario(usuarioId: String) {//Llama al endpoint de la API para modificar usuario (PUT /usuarios/:id), pasando el ID y los datos nuevos.
        val registroRequest = getDatosUsuarioDesdeForm()
        if (registroRequest == null) return // validación falló

        ApiClient.retrofit.modificarUsuario(usuarioId, registroRequest)
            .enqueue(object : Callback<RegistroResponse> {
                override fun onResponse(call: Call<RegistroResponse>, response: Response<RegistroResponse>) {
                    if (response.isSuccessful) {
                        val prefs = getSharedPreferences("mis_prefs", MODE_PRIVATE)
                        prefs.edit().putString("usuarioId", usuarioId).apply()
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
        val confirmarClave = findViewById<EditText>(R.id.txtConfirmarContraseña).text.toString()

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

        if (clave != confirmarClave) {
            Toast.makeText(this, "La contraseña y su confirmación no coinciden", Toast.LENGTH_SHORT).show()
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


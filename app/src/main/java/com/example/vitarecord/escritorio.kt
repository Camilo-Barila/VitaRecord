package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.vitarecord.ListadoTurnos




class escritorio : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_escritorio)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvCerrarSesion = findViewById<TextView>(R.id.tvCerrarSesion)
        tvCerrarSesion.setOnClickListener {
            cerrarSesion()
        }

        //no borrar-  val idUsuario = intent.getStringExtra("ID") ?: ""
        val prefs = getSharedPreferences("mis_prefs", MODE_PRIVATE)
        val idUsuario = prefs.getString("usuarioId", null)

        val imageButton = findViewById<ImageButton>(R.id.imageButton2)
        imageButton.setOnClickListener {
            val intent = Intent(this, ActualizacionActivity::class.java)
            intent.putExtra("usuarioId", idUsuario)
            startActivity(intent)
        }

        val btnProfesional = findViewById<ImageView>(R.id.BtnABMProfesional)
        btnProfesional.setOnClickListener {
            val intent = Intent(this, Profesional::class.java)
            intent.putExtra("usuarioId", idUsuario)  // reenviamos el ID
            startActivity(intent)
        }

        val btnListado = findViewById<ImageView>(R.id.BtnListProfesionales)
        btnListado.setOnClickListener {
            val intent = Intent(this, ListadoProfesionales::class.java)
            startActivity(intent)
        }

        val btnTurnos = findViewById<ImageView>(R.id.btnABMTurnos)
        btnTurnos.setOnClickListener {
            val intent = Intent(this, TurnoMedico::class.java)
            startActivity(intent)
        }

        val btnListadoTurnos = findViewById<ImageView>(R.id.btnLisTurnos)
        btnListadoTurnos.setOnClickListener {
            val intent = Intent(this, ListadoTurnos::class.java)

            startActivity(intent)
        }




    }

    private fun cerrarSesion() {
        // Limpiamos las SharedPreferences o donde guardes la sesión
        val prefs = getSharedPreferences("mis_prefs", MODE_PRIVATE)
        prefs.edit().clear().apply()

        // Regresamos a LoginActivity (cambia por la actividad de login que tengas)
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}

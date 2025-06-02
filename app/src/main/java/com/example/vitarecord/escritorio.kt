package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        //no borrar-  val idUsuario = intent.getStringExtra("ID") ?: ""
        val idUsuario = intent.getStringExtra("usuarioId") ?: ""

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


    }
}

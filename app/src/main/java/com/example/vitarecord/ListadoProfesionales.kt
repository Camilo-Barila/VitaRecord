package com.example.vitarecord

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.widget.Toast
import android.widget.Button



class ListadoProfesionales : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_listado_profesionales)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val tabla = findViewById<TableLayout>(R.id.TblListado)

        ApiClient.retrofit.obtenerProfesionales().enqueue(object : Callback<List<ProfesionalModel>> {
            override fun onResponse(call: Call<List<ProfesionalModel>>, response: Response<List<ProfesionalModel>>) {
                if (response.isSuccessful) {
                    val lista = response.body()
                    if (!lista.isNullOrEmpty()) {
                        for (prof in lista) {
                            val fila = TableRow(this@ListadoProfesionales)

                            val nombreText = TextView(this@ListadoProfesionales)
                            nombreText.text = prof.nombre
                            nombreText.setPadding(8, 8, 8, 8)

                            val espText = TextView(this@ListadoProfesionales)
                            espText.text = prof.especialidad
                            espText.setPadding(8, 8, 8, 8)

                            fila.addView(nombreText)
                            fila.addView(espText)

                            // ---------- BOTÓN ELIMINAR ----------
                            val btnEliminar = Button(this@ListadoProfesionales)
                            btnEliminar.text = "Eliminar"
                            btnEliminar.setOnClickListener {
                                val id = prof._id ?: return@setOnClickListener
                                ApiClient.retrofit.eliminarProfesional(prof._id).enqueue(object : Callback<Void> {
                                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                        if (response.isSuccessful) {
                                            Toast.makeText(this@ListadoProfesionales, "Eliminado", Toast.LENGTH_SHORT).show()
                                            recreate() // Refresca la pantalla
                                        } else {
                                            Toast.makeText(this@ListadoProfesionales, "Error al eliminar", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    override fun onFailure(call: Call<Void>, t: Throwable) {
                                        Toast.makeText(this@ListadoProfesionales, "Error de red", Toast.LENGTH_SHORT).show()
                                    }
                                })
                            }
                            fila.addView(btnEliminar)


                            val btnEditar = Button(this@ListadoProfesionales)
                            btnEditar.text = "Editar"
                            btnEditar.setOnClickListener {
                                val intent = Intent(this@ListadoProfesionales, Profesional::class.java)
                                intent.putExtra("profesionalId", prof._id) // OJO, pasá el ID del profesional
                                startActivity(intent)
                            }

                            fila.addView(btnEditar)

                            tabla.addView(fila)
                        }
                    }
                } else {
                    Toast.makeText(this@ListadoProfesionales, "Error al obtener profesionales", Toast.LENGTH_SHORT).show()
                }
            }


            override fun onFailure(call: Call<List<ProfesionalModel>>, t: Throwable) {
                Toast.makeText(this@ListadoProfesionales, "Error de conexión: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })

        val btnCancel = findViewById<ImageButton>(R.id.btnCancel)
        btnCancel.setOnClickListener {
            val intent = Intent(this, escritorio::class.java)
            startActivity(intent)
            finish()
        }

    }

}
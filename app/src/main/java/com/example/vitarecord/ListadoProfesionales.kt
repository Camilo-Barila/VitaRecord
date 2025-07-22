package com.example.vitarecord

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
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
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog



class ListadoProfesionales : AppCompatActivity() {

    private lateinit var spinnerEspecialidad: Spinner
    private lateinit var spinnerProvincia: Spinner
    private lateinit var spinnerLocalidad: Spinner
    private lateinit var tabla: TableLayout
    private var listaProfesionales: List<ProfesionalModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_listado_profesionales)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tabla = findViewById(R.id.TblListado)
        spinnerEspecialidad = findViewById(R.id.spiEspecialidad)
        spinnerProvincia = findViewById(R.id.spiProvincia)
        spinnerLocalidad = findViewById(R.id.spiLocalidad)

        ApiClient.retrofit.obtenerProfesionales().enqueue(object : Callback<List<ProfesionalModel>> {
            override fun onResponse(call: Call<List<ProfesionalModel>>, response: Response<List<ProfesionalModel>>) {
                if (response.isSuccessful) {
                    val lista = response.body()
                    if (!lista.isNullOrEmpty()) {
                        listaProfesionales = lista

                        // Llenar spinners con opciones únicas
                        val especialidades = lista.map { it.especialidad }.distinct().sorted()
                        val provincias = lista.map { it.provincia }.distinct().sorted()
                        val localidades = lista.map { it.localidad }.distinct().sorted()

                        spinnerEspecialidad.adapter = ArrayAdapter(this@ListadoProfesionales, android.R.layout.simple_spinner_dropdown_item, listOf("Filtrar por especialidad") + especialidades)
                        spinnerProvincia.adapter = ArrayAdapter(this@ListadoProfesionales, android.R.layout.simple_spinner_dropdown_item, listOf("Filtrar por provincia") + provincias)
                        spinnerLocalidad.adapter = ArrayAdapter(this@ListadoProfesionales, android.R.layout.simple_spinner_dropdown_item, listOf("Filtrar por localidad") + localidades)

                        mostrarProfesionalesFiltrados() // Mostrar todos inicialmente

                        val listener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                                mostrarProfesionalesFiltrados()
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {}
                        }

                        spinnerEspecialidad.onItemSelectedListener = listener
                        spinnerProvincia.onItemSelectedListener = listener
                        spinnerLocalidad.onItemSelectedListener = listener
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

    private fun mostrarProfesionalesFiltrados() {
        tabla.removeAllViews()

        val filtroEsp = spinnerEspecialidad.selectedItem.toString()
        val filtroProv = spinnerProvincia.selectedItem.toString()
        val filtroLoc = spinnerLocalidad.selectedItem.toString()

        val filtrados = listaProfesionales.filter {
            it.activo == true &&
            (filtroEsp == "Filtrar por especialidad" || it.especialidad == filtroEsp) &&
                    (filtroProv == "Filtrar por provincia" || it.provincia == filtroProv) &&
                    (filtroLoc == "Filtrar por localidad" || it.localidad == filtroLoc)
        }

        for (prof in filtrados) {
            val fila = TableRow(this)

            val nombreText = TextView(this)
            nombreText.text = prof.nombre
            nombreText.setPadding(8, 8, 8, 8)
            nombreText.setTextColor(Color.BLACK)
            nombreText.setTypeface(null, Typeface.BOLD)


            val espText = TextView(this)
            espText.text = prof.especialidad
            espText.setPadding(8, 8, 8, 8)
            espText.setTextColor(Color.BLACK)
            espText.setTypeface(null, Typeface.BOLD)

            fila.addView(nombreText)
            fila.addView(espText)

            val btnEliminar = Button(this)
            btnEliminar.text = "Eliminar"
            btnEliminar.setOnClickListener {
                btnEliminar.setOnClickListener {
                    val id = prof._id ?: return@setOnClickListener

                    // validacion
                    AlertDialog.Builder(this)
                        .setTitle("Confirmar eliminación")
                        .setMessage("¿Seguro que deseas eliminar a ${prof.nombre}? Esta acción no se puede deshacer.")
                        .setPositiveButton("Eliminar") { _, _ ->
                            // Si confirma, se ejecuta esto
                            ApiClient.retrofit.eliminarProfesional(id).enqueue(object : Callback<Void> {
                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                    if (response.isSuccessful) {
                                        Toast.makeText(this@ListadoProfesionales, "Eliminado", Toast.LENGTH_SHORT).show()
                                        recreate()
                                    } else {
                                        Toast.makeText(this@ListadoProfesionales, "Error al eliminar", Toast.LENGTH_SHORT).show()
                                    }
                                }

                                override fun onFailure(call: Call<Void>, t: Throwable) {
                                    Toast.makeText(this@ListadoProfesionales, "Error de red", Toast.LENGTH_SHORT).show()
                                }
                            })
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
            }

            fila.addView(btnEliminar)

            val btnEditar = Button(this)
            btnEditar.text = "Editar"
            btnEditar.setOnClickListener {
                val intent = Intent(this, Profesional::class.java)
                intent.putExtra("profesionalId", prof._id)
                startActivity(intent)
            }

            fila.addView(btnEditar)

            tabla.addView(fila)
        }
    }
}

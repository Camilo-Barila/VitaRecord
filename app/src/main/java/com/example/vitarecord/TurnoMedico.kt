package com.example.vitarecord

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.TextView
import android.app.DatePickerDialog
import android.content.Intent
import android.widget.EditText
import android.widget.ImageButton
import java.util.Calendar


class TurnoMedico : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_turno_medico)
        val txtFechaRegistro = findViewById<TextView>(R.id.TxtVFechaRegistro)
        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        txtFechaRegistro.text = fechaActual

        val dateEditText = findViewById<EditText>(R.id.DateFechaTurno)
        dateEditText.hint = "Elija la fecha del turno"
        dateEditText.isFocusable = false
        dateEditText.isClickable = true

        dateEditText.setOnClickListener {
            val calendario = Calendar.getInstance()
            val año = calendario.get(Calendar.YEAR)
            val mes = calendario.get(Calendar.MONTH)
            val dia = calendario.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val fechaSeleccionada = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                dateEditText.setText(fechaSeleccionada)
            }, año, mes, dia)

            // Restringir fechas
            val hoy = Calendar.getInstance()
            val maxFecha = Calendar.getInstance()
            maxFecha.add(Calendar.DAY_OF_YEAR, 30) // +30 días desde hoy

            datePicker.datePicker.minDate = hoy.timeInMillis
            datePicker.datePicker.maxDate = maxFecha.timeInMillis

            datePicker.show()
        }



        val btnCancel = findViewById<ImageButton>(R.id.btnCancel3)
        btnCancel.setOnClickListener {
            val intent = Intent(this, escritorio::class.java)
            startActivity(intent)
            finish()
        }

        val btnGuardar = findViewById<ImageButton>(R.id.btnGuardar)
        btnGuardar.setOnClickListener {
            val campoPaciente = findViewById<EditText>(R.id.txtPaciente)
            val nombrePaciente = campoPaciente.text.toString().trim()

            if (nombrePaciente.isEmpty()) {
                campoPaciente.error = "Debe ingresar un paciente"
                return@setOnClickListener
            }

            // Por ahora solo mostramos el dato para verificar que funciona
            println("Paciente: $nombrePaciente")




        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets


        }
    }
}
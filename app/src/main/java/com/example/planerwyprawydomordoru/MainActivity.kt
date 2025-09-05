package com.example.planerwyprawydomordoru

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val spinner: Spinner = findViewById(R.id.mySpinner)
        val myImageView: ImageView = findViewById(R.id.myImageView)

        val rasa = arrayOf("hobbit", "czlowiek", "elf", "krasnolud", "czarodziej")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            rasa
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val opcja = parent.getItemAtPosition(position) as String
                Toast.makeText(this@MainActivity, "Wybrałeś: $opcja", Toast.LENGTH_SHORT).show()

                when (opcja) {
                    "hobbit" -> myImageView.setImageResource(R.drawable.pierscien)
                    "czlowiek" -> myImageView.setImageResource(R.drawable.miecz)
                    "elf" -> myImageView.setImageResource(R.drawable.luk)
                    "krasnolud" -> myImageView.setImageResource(R.drawable.krasnolud_z_toporem)
                    "czarodziej" -> myImageView.setImageResource(R.drawable.czarodziej)
                    else -> myImageView.setImageDrawable(null)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        val showDatePickerButton: Button = findViewById(R.id.open_datepicker_button)
        showDatePickerButton.setOnClickListener {
            showDatePickerDialog()
        }


    }
    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)


        Log.i("test", "${Calendar.YEAR}")
        Log.i("test", "$year")

        val datePickerDialog =
            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "$selectedYear/${selectedMonth + 1}/$selectedDay"
                Toast.makeText(this, "Wybrano: $selectedDate", Toast.LENGTH_LONG).show()
            }, year, month, day)

        datePickerDialog.show()
    }
}

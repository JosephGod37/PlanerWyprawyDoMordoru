package com.example.planerwyprawydomordoru

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.Gravity
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.*

class MainActivity : AppCompatActivity() {

    private var selectedDate: String = "nie wybrano"
    private var running = false
    private var pauseOffset: Long = 0
    private var selectedRace: String = "hobbit"
    private var seekValue: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val nameInput = findViewById<EditText>(R.id.myEditText)
        val spinner: Spinner = findViewById(R.id.mySpinner)
        val myImageView: ImageView = findViewById(R.id.myImageView)
        val rasa = arrayOf("hobbit", "czlowiek", "elf", "krasnolud", "czarodziej")
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rasa)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                selectedRace = parent.getItemAtPosition(position) as String
                when (selectedRace) {
                    "hobbit" -> myImageView.setImageResource(R.drawable.pierscien)
                    "czlowiek" -> myImageView.setImageResource(R.drawable.miecz)
                    "elf" -> myImageView.setImageResource(R.drawable.luk)
                    "krasnolud" -> myImageView.setImageResource(R.drawable.krasnolud_z_toporem)
                    "czarodziej" -> myImageView.setImageResource(R.drawable.czarodziej)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        val dateButton = findViewById<Button>(R.id.open_datepicker_button)
        val timePicker = findViewById<TimePicker>(R.id.spinner_timepicker)
        timePicker.setIs24HourView(true)

        dateButton.setOnClickListener { showDatePickerDialog() }

        val seekBar = findViewById<SeekBar>(R.id.MyseekBar)
        val progressText = findViewById<TextView>(R.id.Progress)
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                seekValue = progress
                progressText.text = "Priorytet: $progress"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        val chronometer = findViewById<Chronometer>(R.id.myChronometr)
        val startBtn = findViewById<Button>(R.id.startButton)
        val stopBtn = findViewById<Button>(R.id.stopButton)
        val resetBtn = findViewById<Button>(R.id.resetButton)

        startBtn.setOnClickListener {
            if (!running) {
                chronometer.base = SystemClock.elapsedRealtime() - pauseOffset
                chronometer.start()
                running = true
            }
        }
        stopBtn.setOnClickListener {
            if (running) {
                pauseOffset = SystemClock.elapsedRealtime() - chronometer.base
                chronometer.stop()
                running = false
            }
        }
        resetBtn.setOnClickListener {
            chronometer.base = SystemClock.elapsedRealtime()
            pauseOffset = 0
            chronometer.stop()
            running = false
        }

        val ratingBar = findViewById<RatingBar>(R.id.my_ratingbar)
        val ratingValue = findViewById<TextView>(R.id.rating_value_textview)
        val sharedPreferences = getSharedPreferences("RatingPrefs", Context.MODE_PRIVATE)
        val savedRating = sharedPreferences.getFloat("rating", 2.5f)
        ratingBar.rating = savedRating
        ratingValue.text = "Morale: $savedRating/5"
        ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            ratingValue.text = "Morale: $rating/5"
            sharedPreferences.edit().putFloat("rating", rating).apply()
        }

        val checkBox1 = findViewById<CheckBox>(R.id.checkBox)
        val checkBox2 = findViewById<CheckBox>(R.id.checkBox2)
        val checkBox3 = findViewById<CheckBox>(R.id.checkBox3)

        val radioGroup = findViewById<RadioGroup>(R.id.radiogroup)

        val summaryBtn = findViewById<Button>(R.id.summaryButton)
        summaryBtn.setOnClickListener {
            val currentTime = if (running) SystemClock.elapsedRealtime() - chronometer.base else pauseOffset
            val czasMarszuMin = (currentTime / 1000 / 60).toInt()
            val name = nameInput.text.toString().ifBlank { "Nieznany bohater" }
            val wyposazenie = listOfNotNull(
                checkBox1.takeIf { it.isChecked }?.text,
                checkBox2.takeIf { it.isChecked }?.text,
                checkBox3.takeIf { it.isChecked }?.text
            ).joinToString(", ").ifBlank { "Brak" }
            val selectedRadio = radioGroup.findViewById<RadioButton>(radioGroup.checkedRadioButtonId)
            val priorytetText = selectedRadio?.text ?: seekValue.toString()
            val godzina = "%02d:%02d".format(timePicker.hour, timePicker.minute)

            val summaryText = """
                Bohater: $name ($selectedRace)
                Priorytet: $priorytetText
                Wyposażenie: $wyposazenie
                Czas marszu: $czasMarszuMin min • Morale: ${ratingBar.rating}/5
                Termin: $selectedDate o $godzina
            """.trimIndent()

            Toast.makeText(this, summaryText, Toast.LENGTH_LONG).apply {
                setGravity(Gravity.BOTTOM, 0, 100)
                show()
            }
            Log.i("PODSUMOWANIE", summaryText)
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this, { _, y, m, d ->
            selectedDate = String.format("%02d.%02d.%04d", d, m + 1, y)
        }, year, month, day)
        datePickerDialog.show()
    }
}

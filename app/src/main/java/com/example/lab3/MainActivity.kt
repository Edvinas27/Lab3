package com.example.lab3

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var root: View
    private lateinit var editTextName: EditText
    private lateinit var autoCompleteDepartment: AutoCompleteTextView
    private lateinit var ratingBarDifficulty: RatingBar
    private lateinit var spinnerCity: Spinner
    private lateinit var switchStatus: SwitchCompat
    private lateinit var timePicker: TimePicker
    private lateinit var datePicker: DatePicker
    private lateinit var buttonSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        initializeProperties()
        setupPickers()
        setupDepartments()
        setupCities()
        setupSaveButton()
    }

    private fun initializeProperties() {
        root = findViewById(R.id.main)
        editTextName = findViewById(R.id.editTextName)
        autoCompleteDepartment = findViewById(R.id.autoCompleteDepartment)
        ratingBarDifficulty = findViewById(R.id.ratingBarDifficulty)
        spinnerCity = findViewById(R.id.spinnerCity)
        switchStatus = findViewById(R.id.switchStatus)
        timePicker = findViewById(R.id.timePicker)
        datePicker = findViewById(R.id.datePicker)
        buttonSave = findViewById(R.id.buttonSave)
    }

    private fun setupPickers() {
        timePicker.setIs24HourView(true)
    }

    private fun setupDepartments() {
        val departments = resources.getStringArray(R.array.padaliniai_array)
        val depAdapter = ArrayAdapter(
            this,
            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
            departments
        )
        autoCompleteDepartment.setAdapter(depAdapter)

        autoCompleteDepartment.setOnItemClickListener { parent, _, pos, _ ->
            val selectedDep = parent.getItemAtPosition(pos).toString()
            showToast("Pasirinktas padalinys: $selectedDep")
        }
    }

    private fun setupCities() {
        val cities = resources.getStringArray(R.array.miestai_array)
        val cityAdapter = ArrayAdapter(
            this,
            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
            cities
        ).apply {
            setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item)
        }
        spinnerCity.adapter = cityAdapter
    }

    private fun setupSaveButton() {
        buttonSave.setOnClickListener {
            if (!switchStatus.isChecked) {
                showToast("Pažymėkite jungiklį „Registruoti“!")
                return@setOnClickListener
            }

            val name = getEnteredName()
            val formattedSummary = buildSummaryText(name)
            showConfirmationSnackbar(name, formattedSummary)
        }
    }

    private fun getEnteredName(): String {
        return editTextName.text.toString().trim().ifEmpty { "Vardenis Pavardenis" }
    }

    private fun buildSummaryText(name: String): String {
        val difficulty = ratingBarDifficulty.rating.toInt()
        val timeFormatted = String.format(Locale.US, "%02d:%02d", timePicker.hour, timePicker.minute)
        val dateFormatted = String.format(
            Locale.US,
            "%04d-%02d-%02d",
            datePicker.year,
            datePicker.month + 1,
            datePicker.dayOfMonth
        )
        val department = autoCompleteDepartment.text.toString().trim().ifEmpty { "Nenurodyta" }
        val city = spinnerCity.selectedItem?.toString() ?: "Nenurodyta"

        return "Pavadinimas: $name; sudėtingumas: $difficulty;\n" +
                "Laikas: $timeFormatted , data: $dateFormatted\n" +
                "Padalinys: $department; Miestas: $city"
    }

    private fun showConfirmationSnackbar(name: String, resultText: String) {
        val snackbar = Snackbar.make(root, resultText, 6000)
        val snackbarTextView = snackbar.view.findViewById<TextView>(
            com.google.android.material.R.id.snackbar_text
        )
        snackbarTextView.maxLines = 5

        snackbar.setAction("Patvirtinu, informacija teisinga") {
            saveToFile(name, resultText)
        }

        snackbar.addCallback(object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
            override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                if (event == DISMISS_EVENT_TIMEOUT) {
                    showToast(
                        "Laikas baigėsi, bandykite dar kartą išsaugoti duomenis",
                        Toast.LENGTH_LONG
                    )
                }
            }
        })

        snackbar.show()
    }

    private fun saveToFile(name: String, content: String) {
        val cleanFileName = name.replace("\\s+".toRegex(), "") + ".txt"
        val file = File(filesDir, cleanFileName)
        file.writeText(content)
        showToast("Duomenys įrašyti sėkmingai: ${file.absolutePath}", Toast.LENGTH_LONG)
    }

    private fun showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this, message, duration).show()
    }
}
package se.gritacademy.maryam.rasouli.malmo.lifecyclev4

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.firestore.FirebaseFirestore

/**
 * ProfileActivity ansvarar för att visa och hantera användarens profilinformation.
 * Den sparar och hämtar data både lokalt (SharedPreferences) och i Firestore.
 */
class ProfileActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    /**
     * onCreate körs när aktiviteten skapas.
     * Den sätter upp layouten och toolbar
     * Hämtar sparad data från SharedPreferences
     * Hämtar data från Firestore om den finns
     * Dessutom hanterar den knapptryck för att spara data både lokalt och i Firestore
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Setup för toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.overflowIcon?.setTint(Color.BLACK)

        // UI-komponenter
        val ageInput = findViewById<EditText>(R.id.ageInput)
        val emailInput = findViewById<EditText>(R.id.emailInput)
        val hasLicense = findViewById<CheckBox>(R.id.checkboxLicense)
        val genderGroup = findViewById<RadioGroup>(R.id.genderGroup)
        val countrySpinner = findViewById<Spinner>(R.id.spinnerCountry)
        val submitButton = findViewById<Button>(R.id.submitButton)

        // Setup för spinner
        val countries = listOf("Välj land", "Sverige", "Norge", "Danmark", "Finland")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, countries)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        countrySpinner.adapter = adapter

        val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

        //Här hämtas sparad data lokalt
        ageInput.setText(prefs.getInt("age", 0).takeIf { it != 0 }?.toString() ?: "")
        emailInput.setText(prefs.getString("email", ""))
        hasLicense.isChecked = prefs.getBoolean("hasLicense", false)
        when (prefs.getString("gender", "")) {
            "Male" -> genderGroup.check(R.id.radioMale)
            "Female" -> genderGroup.check(R.id.radioFemale)
        }
        val country = prefs.getString("country", "Välj land") ?: "Välj land"
        countrySpinner.setSelection(countries.indexOf(country).takeIf { it >= 0 } ?: 0)

        // Här hämta sparad data från Firestore
        db.collection("users").document("user1").get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                ageInput.setText(doc.getLong("age")?.toString() ?: ageInput.text.toString())
                emailInput.setText(doc.getString("email") ?: emailInput.text.toString())
                hasLicense.isChecked = doc.getBoolean("hasLicense") ?: hasLicense.isChecked
                val gender = doc.getString("gender") ?: ""
                when (gender) {
                    "Male" -> genderGroup.check(R.id.radioMale)
                    "Female" -> genderGroup.check(R.id.radioFemale)
                }
                val firestoreCountry = doc.getString("country") ?: country
                val position = countries.indexOf(firestoreCountry)
                if (position >= 0) countrySpinner.setSelection(position)
            }
        }

        // Här hanteras sparaknappen
        submitButton.setOnClickListener {
            val age = ageInput.text.toString().toIntOrNull() ?: 0
            val email = emailInput.text.toString()
            val license = hasLicense.isChecked
            val gender = when (genderGroup.checkedRadioButtonId) {
                R.id.radioMale -> "Male"
                R.id.radioFemale -> "Female"
                else -> ""
            }
            val countrySelected = countrySpinner.selectedItem.toString()

            //Sparas data i Firestore
            val userData = hashMapOf(
                "age" to age,
                "email" to email,
                "hasLicense" to license,
                "gender" to gender,
                "country" to countrySelected
            )
            db.collection("users").document("user1").set(userData)

            // Här sparas data lokalt för autologin & återställning
            with(prefs.edit()) {
                putInt("age", age)
                putString("email", email)
                putBoolean("hasLicense", license)
                putString("gender", gender)
                putString("country", countrySelected)
                apply()
            }

            Toast.makeText(this, "Data sparad!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Skapar menyn i toolbaren.
     * Här laddas main_menu.xml in.
     */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    /**
     * Här hanteras klick på menyvalen.
     * Om "Logga ut" väljs rensas sparad data och användaren skickas tillbaka till LoginActivity.
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                // Rensar all sparad data
                val prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE)
                prefs.edit().clear().apply()

                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            R.id.menu_profile -> {
                // Visar toast eftersom användaren redan är på profilen
                Toast.makeText(this, "Du är redan på profilen", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}


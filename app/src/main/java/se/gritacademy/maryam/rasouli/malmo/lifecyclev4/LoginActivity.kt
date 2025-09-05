package se.gritacademy.maryam.rasouli.malmo.lifecyclev4

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * LoginActivity hanterar inloggningen av användaren.
 * Den använder hårdkodade testuppgifter samt SharedPreferences för att stödja autologin vid nästa appstart.
 */
class LoginActivity : AppCompatActivity() {

    // Här är hårdkodade testuppgifter
    private val testUsername = "Maryam"
    private val testPassword = "program123"

    /**
     * onCreate körs när aktiviteten skapas.
     * Den Sätter layout
     * Den Kollar  även om användaren redan är inloggad (autologin)
     * -Dessutom hanterar den klick på login-knappen
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // UI-komponenter i appen
        val usernameInput = findViewById<EditText>(R.id.usernameInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)

        //SharedPreferences för att spara inloggningsuppgifter
        val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

        // Autologin: Här kontrolleras om sparade credentials matchar de hårdkodade
        val savedUsername = prefs.getString("username", null)
        val savedPassword = prefs.getString("password", null)
        if (savedUsername == testUsername && savedPassword == testPassword) {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }

        // Lyssnare för Klick på loginknappen
        loginButton.setOnClickListener {
            val username = usernameInput.text.toString()
            val password = passwordInput.text.toString()

            //Kontrollerar credentials
            if (username == testUsername && password == testPassword) {
                // Sparar credentials för autologin
                with(prefs.edit()) {
                    putString("username", username)
                    putString("password", password)
                    apply()
                }

                // Går till profil
                startActivity(Intent(this, ProfileActivity::class.java))
                finish()
            } else {
                //Felmeddelande för credentials
                Toast.makeText(this, "Fel användarnamn eller lösenord", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

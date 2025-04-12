package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper

class SmokeDrinkActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smoke_drink)

        firestoreHelper = FirestoreHelper(this)

        val radioGroupSmoke: RadioGroup = findViewById(R.id.radioGroupSmoke)
        val radioGroupDrink: RadioGroup = findViewById(R.id.radioGroupDrink)
        val submitButton: Button = findViewById(R.id.submit_button)

        submitButton.setOnClickListener {
            val selectedSmokeId = radioGroupSmoke.checkedRadioButtonId
            val selectedDrinkId = radioGroupDrink.checkedRadioButtonId

            if (selectedSmokeId == -1 || selectedDrinkId == -1) {
                Toast.makeText(this, "Please select an option for both smoking and drinking", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val smokeChoice = findViewById<RadioButton>(selectedSmokeId).text.toString()
            val drinkChoice = findViewById<RadioButton>(selectedDrinkId).text.toString()

            val smokeSaved = firestoreHelper.insertUserData(username.toString(), "smoke", smokeChoice)
            val drinkSaved = firestoreHelper.insertUserData(username.toString(), "drink", drinkChoice)

            if (smokeSaved && drinkSaved) {
                Toast.makeText(this, "Preferences Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, PreexistingConditionsActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

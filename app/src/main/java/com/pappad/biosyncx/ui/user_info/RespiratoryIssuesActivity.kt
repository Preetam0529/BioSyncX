package com.pappad.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.MainActivity
import com.pappad.biosyncx.R
import com.pappad.biosyncx.UsernameHelper

class RespiratoryIssuesActivity : AppCompatActivity() {

    private lateinit var radioGroupBreath: RadioGroup
    private lateinit var radioGroupCough: RadioGroup
    private lateinit var submitButton: Button

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_respiratory_issues)

        firestoreHelper = FirestoreHelper(this)

        // Initializing the views
        radioGroupBreath = findViewById(R.id.radioGroupBreath)
        radioGroupCough = findViewById(R.id.radioGroupCough)
        submitButton = findViewById(R.id.submit_button)

        // Submit button click listener
        submitButton.setOnClickListener {
            val breathAnswer = getAnswer(radioGroupBreath)
            val coughAnswer = getAnswer(radioGroupCough)

            // Check if all required inputs are provided
            if (breathAnswer == -1 || coughAnswer == -1) {
                Toast.makeText(this, "Please answer all questions before submitting", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save all data to Firestore
            val breathSaved = firestoreHelper.insertShortnessOfBreath(username.toString(), breathAnswer.toString())
            val coughSaved = firestoreHelper.insertPersistentCough(username.toString(), coughAnswer.toString())

            // Check if both data items were saved successfully
            if (breathSaved && coughSaved) {
                Toast.makeText(this, "Data saved successfully", Toast.LENGTH_SHORT).show()
                // Navigate to MainActivity only after all data is saved
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Function to get the answer (1 for Yes, 0 for No)
    private fun getAnswer(radioGroup: RadioGroup): Int {
        val selectedRadioButtonId = radioGroup.checkedRadioButtonId
        if (selectedRadioButtonId == -1) {
            return -1 // No selection made
        }

        val radioButton = findViewById<RadioButton>(selectedRadioButtonId)
        return when (radioButton?.text) {
            "Yes" -> 1
            "No" -> 0
            else -> -1 // This case is for safety
        }
    }
}

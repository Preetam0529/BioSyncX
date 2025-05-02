package com.pappad.biosyncx.ui.user_info

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.R

class RespiratoryIssuesActivity : AppCompatActivity() {

    private lateinit var radioGroupBreath: RadioGroup
    private lateinit var radioGroupCough: RadioGroup
    private lateinit var submitButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_respiratory_issues)

        // Initializing the views
        radioGroupBreath = findViewById(R.id.radioGroupBreath)
        radioGroupCough = findViewById(R.id.radioGroupCough)
        submitButton = findViewById(R.id.submit_button)

        // Submit button click listener
        submitButton.setOnClickListener {
            val breathAnswer = getAnswer(radioGroupBreath)
            val coughAnswer = getAnswer(radioGroupCough)

            // Displaying the answers (just for demo)
            Toast.makeText(
                this,
                "Shortness of Breath: $breathAnswer, Persistent Cough: $coughAnswer",
                Toast.LENGTH_LONG
            ).show()

            // You can use the answers here for further processing
            // breathAnswer = 1 or 0 based on "Yes" or "No"
            // coughAnswer = 1 or 0 based on "Yes" or "No"
        }
    }

    // Function to get the answer (1 for Yes, 0 for No)
    private fun getAnswer(radioGroup: RadioGroup): Int {
        val selectedRadioButtonId = radioGroup.checkedRadioButtonId
        val radioButton = findViewById<RadioButton>(selectedRadioButtonId)

        return when (radioButton?.text) {
            "Yes" -> 1
            "No" -> 0
            else -> -1 // This case is for safety in case nothing is selected
        }
    }
}

package com.pappad.biosyncx.ui.user_info

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.R

class FatigueActivity : AppCompatActivity() {

    private lateinit var radioGroupChestPain: RadioGroup
    private lateinit var radioGroupFatigue: RadioGroup
    private lateinit var radioGroupDizziness: RadioGroup
    private lateinit var submitButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fatigue)

        // Initializing views
        radioGroupChestPain = findViewById(R.id.radioGroupChestPain)
        radioGroupFatigue = findViewById(R.id.radioGroupFatigue)
        radioGroupDizziness = findViewById(R.id.radioGroupDizziness)
        submitButton = findViewById(R.id.submit_button)

        // Submit button click listener
        submitButton.setOnClickListener {
            val chestPainAnswer = getAnswer(radioGroupChestPain)
            val fatigueAnswer = getAnswer(radioGroupFatigue)
            val dizzinessAnswer = getAnswer(radioGroupDizziness)

            // Displaying the answers (for demo purposes)
            Toast.makeText(
                this,
                "Chest Pain: $chestPainAnswer, Fatigue: $fatigueAnswer, Dizziness: $dizzinessAnswer",
                Toast.LENGTH_LONG
            ).show()

            // You can process the answers here (return 1 for Yes, 0 for No)
        }
    }

    // Function to get the answer (1 for Yes, 0 for No)
    private fun getAnswer(radioGroup: RadioGroup): Int {
        val selectedRadioButtonId = radioGroup.checkedRadioButtonId
        val radioButton = findViewById<RadioButton>(selectedRadioButtonId)

        return when (radioButton?.text) {
            "Yes" -> 1
            "No" -> 0
            else -> -1 // Safety in case nothing is selected
        }
    }
}

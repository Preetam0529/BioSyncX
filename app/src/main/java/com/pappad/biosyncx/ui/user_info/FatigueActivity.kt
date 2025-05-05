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

class FatigueActivity : AppCompatActivity() {

    private lateinit var radioGroupChestPain: RadioGroup
    private lateinit var radioGroupFatigue: RadioGroup
    private lateinit var radioGroupDizziness: RadioGroup
    private lateinit var submitButton: Button

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fatigue)

        // Initializing views
        radioGroupChestPain = findViewById(R.id.radioGroupChestPain)
        radioGroupFatigue = findViewById(R.id.radioGroupFatigue)
        radioGroupDizziness = findViewById(R.id.radioGroupDizziness)
        submitButton = findViewById(R.id.submit_button)

        firestoreHelper = FirestoreHelper(this)

        // Submit button click listener
        submitButton.setOnClickListener {
            val chestPainAnswer = getAnswer(radioGroupChestPain)
            val fatigueAnswer = getAnswer(radioGroupFatigue)
            val dizzinessAnswer = getAnswer(radioGroupDizziness)

            // Check if all required inputs are provided
            if (chestPainAnswer == -1 || fatigueAnswer == -1 || dizzinessAnswer == -1) {
                Toast.makeText(this, "Please answer all questions before submitting", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save all data to Firestore
            val chestPainSaved = firestoreHelper.insertChestPain(username.toString(), chestPainAnswer.toString())
            val fatigueSaved = firestoreHelper.insertFatigue(username.toString(), fatigueAnswer.toString())
            val dizzinessSaved = firestoreHelper.insertDizziness(username.toString(), dizzinessAnswer.toString())

            // Check if all data items were saved successfully
            if (chestPainSaved && fatigueSaved && dizzinessSaved) {
                Toast.makeText(this, "All data saved successfully", Toast.LENGTH_SHORT).show()
                // Navigate to MainActivity only after all data is saved
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save some or all data", Toast.LENGTH_SHORT).show()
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
            else -> -1 // Safety in case of unexpected option
        }
    }
}

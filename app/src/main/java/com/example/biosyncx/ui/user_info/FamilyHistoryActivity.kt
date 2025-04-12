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

class FamilyHistoryActivity : AppCompatActivity() {

    private lateinit var radioGroupFamilyHistory: RadioGroup
    private lateinit var submitButton: Button
    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_family_history)

        radioGroupFamilyHistory = findViewById(R.id.radioGroupFamilyHistory)
        submitButton = findViewById(R.id.fhsubmit)

        firestoreHelper = FirestoreHelper(this)

        submitButton.setOnClickListener {
            saveFamilyHistory()
        }
    }

    private fun saveFamilyHistory() {
        val selectedId = radioGroupFamilyHistory.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an option for family history!", Toast.LENGTH_SHORT).show()
            return
        }

        val familyHistoryChoice = findViewById<RadioButton>(selectedId).text.toString()

        val isSuccess = firestoreHelper.insertUserData(username.toString(), "family_history", familyHistoryChoice)

        if (isSuccess) {
            Toast.makeText(this, "Family history saved successfully!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, RecentIllnessActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
        }
    }
}
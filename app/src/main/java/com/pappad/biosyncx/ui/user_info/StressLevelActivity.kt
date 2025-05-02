package com.pappad.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.R
import com.pappad.biosyncx.UsernameHelper

class StressLevelActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stress_level)

        firestoreHelper = FirestoreHelper(this)

        val stressLevelSpinner: Spinner = findViewById(R.id.stressLevelSpinner)
        val submitButton: Button = findViewById(R.id.submitSL)

        // Set up Spinner options (1 to 7)
        val options = listOf("--Select--") + (1..7).map { it.toString() }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        stressLevelSpinner.adapter = adapter

        submitButton.setOnClickListener {
            val selectedStressLevel = stressLevelSpinner.selectedItem?.toString()

            if (selectedStressLevel.isNullOrEmpty()) {
                Toast.makeText(this, "Please select your stress level!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firestoreHelper.insertUserData(username.toString(), "stress_level", selectedStressLevel)) {
                Toast.makeText(this, "Stress Level Saved", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, SmokeDrinkActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

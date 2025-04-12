package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper

class AgeSelectActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private lateinit var ageSpinner: Spinner
    private lateinit var submitButton: Button
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_age_select)

        // Initialize Firestore Helper
        firestoreHelper = FirestoreHelper(this)

        // Initialize UI elements
        ageSpinner = findViewById(R.id.ageSpinner)
        submitButton = findViewById(R.id.submitButton)

        // Populate Spinner with age options (1 to 100)
        val ageList = listOf("--Select--") + (1..100).map { it.toString() }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, ageList)
        ageSpinner.adapter = adapter

        // Handle Submit Button Click
        submitButton.setOnClickListener {
            val selectedAge = ageSpinner.selectedItem.toString()
            if (selectedAge == "--Select--") {
                Toast.makeText(this, "Please select your age", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val isSuccess = firestoreHelper.insertAge(username.toString(), selectedAge.toInt())

            if (isSuccess) {
                Toast.makeText(this, "Age saved successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, GenderSelectActivity::class.java)) // Navigate to next activity
                finish()
            } else {
                Toast.makeText(this, "Failed to save age", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

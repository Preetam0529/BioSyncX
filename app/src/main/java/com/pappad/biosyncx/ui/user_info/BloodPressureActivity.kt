package com.pappad.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.MainActivity
import com.pappad.biosyncx.R
import com.pappad.biosyncx.UsernameHelper

class BloodPressureActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blood_pressure)

        firestoreHelper = FirestoreHelper(this)

        val systolicInput = findViewById<EditText>(R.id.systolicInput)
        val diastolicInput = findViewById<EditText>(R.id.diastolicInput)
        val submitButton = findViewById<Button>(R.id.submitBP)

        submitButton.setOnClickListener {
            val systolicText = systolicInput.text.toString()
            val diastolicText = diastolicInput.text.toString()

            if (systolicText.isEmpty() || diastolicText.isEmpty()) {
                Toast.makeText(this, "Please enter both systolic and diastolic values", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val systolic = systolicText.toIntOrNull()
            val diastolic = diastolicText.toIntOrNull()

            if (systolic == null || diastolic == null) {
                Toast.makeText(this, "Invalid input. Please enter numeric values.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isSuccess = firestoreHelper.insertBloodPressure(username.toString(), systolic, diastolic)

            if (isSuccess) {
                Toast.makeText(this, "Blood Pressure saved successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Failed to save blood pressure", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

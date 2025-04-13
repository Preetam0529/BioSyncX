package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper

class BmiActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private lateinit var heightInput: EditText
    private lateinit var weightInput: EditText
    private lateinit var bmiResult: TextView
    private lateinit var calculateButton: Button
    private lateinit var submitButton: Button
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bmi)

        // Initialize Firestore Helper
        firestoreHelper = FirestoreHelper(this)

        // Initialize UI Elements
        heightInput = findViewById(R.id.heightInput)
        weightInput = findViewById(R.id.weightInput)
        bmiResult = findViewById(R.id.bmiResult)
        calculateButton = findViewById(R.id.calculateButton)
        submitButton = findViewById(R.id.submitbmi)

        // Calculate BMI when button is clicked
        calculateButton.setOnClickListener {
            calculateBMI()
        }

        // Save data when submit button is clicked
        submitButton.setOnClickListener {
            saveBMIData()
        }
    }

    private fun calculateBMI() {
        val heightStr = heightInput.text.toString()
        val weightStr = weightInput.text.toString()

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Please enter both height and weight!", Toast.LENGTH_SHORT).show()
            return
        }

        val height = heightStr.toFloatOrNull()
        val weight = weightStr.toFloatOrNull()

        if (height == null || weight == null || height <= 0 || weight <= 0) {
            Toast.makeText(this, "Invalid height or weight values!", Toast.LENGTH_SHORT).show()
            return
        }

        // BMI Calculation
        val height_m = height/100
        val bmiRaw = weight / (height_m * height_m)

        val bmi = Math.round(bmiRaw * 100) / 100.0

        bmiResult.text = String.format("%.2f", bmi)
    }

    private fun saveBMIData() {
        val heightStr = heightInput.text.toString()
        val weightStr = weightInput.text.toString()
        val bmiStr = bmiResult.text.toString()

        if (heightStr.isEmpty() || weightStr.isEmpty() || bmiStr == "--") {
            Toast.makeText(this, "Please calculate BMI before saving!", Toast.LENGTH_SHORT).show()
            return
        }

        val height = heightStr.toFloatOrNull()
        val weight = weightStr.toFloatOrNull()
        val bmi = bmiStr.toFloatOrNull()

        if (height == null || weight == null || bmi == null) {
            Toast.makeText(this, "Invalid data!", Toast.LENGTH_SHORT).show()
            return
        }


        // Save height, weight and BMI to Firestore
        val heightSuccess = firestoreHelper.insertUserData(username.toString(), "height", height.toString())
        val weightSuccess = firestoreHelper.insertUserData(username.toString(), "weight", weight.toString())
        val bmiSuccess = firestoreHelper.insertUserData(username.toString(), "bmi", bmi.toString())

        if (heightSuccess && weightSuccess && bmiSuccess) {
            Toast.makeText(this, "Data saved successfully!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, DietTypeActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
        }
    }
}

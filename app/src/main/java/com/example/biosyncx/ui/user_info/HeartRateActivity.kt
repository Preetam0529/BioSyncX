package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.MainActivity
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper

class HeartRateActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_heart_rate)

        firestoreHelper = FirestoreHelper(this)

        val heartRateInput: EditText = findViewById(R.id.heartRateInput)
        val submitButton: Button = findViewById(R.id.submitHeartRate)

        submitButton.setOnClickListener {
            val heartRate = heartRateInput.text.toString().trim()

            if (heartRate.isEmpty()) {
                Toast.makeText(this, "Please enter your heart rate!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firestoreHelper.insertHeartRate(username.toString(), heartRate)) {
                Toast.makeText(this, "Heart Rate Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

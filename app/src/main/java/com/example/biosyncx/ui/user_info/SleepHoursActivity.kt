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

class SleepHoursActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sleep_hours)

        firestoreHelper = FirestoreHelper(this)

        val sleepHourInput: EditText = findViewById(R.id.sleephourInput)
        val submitButton: Button = findViewById(R.id.submitsleepHour)

        submitButton.setOnClickListener {
            val sleepHours = sleepHourInput.text.toString().trim()

            if (sleepHours.isEmpty()) {
                Toast.makeText(this, "Please enter your sleep hours!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firestoreHelper.insertSleepHours(username.toString(), sleepHours)) {
                Toast.makeText(this, "Sleep Hours Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

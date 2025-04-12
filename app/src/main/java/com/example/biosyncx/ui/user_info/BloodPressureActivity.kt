package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.MainActivity
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper

class BloodPressureActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blood_pressure)

        firestoreHelper = FirestoreHelper(this)

        val bpStatusOptions = findViewById<RadioGroup>(R.id.bpStatusOptions)
        val submitButton = findViewById<Button>(R.id.submitBP)

        submitButton.setOnClickListener {
            val selectedId = bpStatusOptions.checkedRadioButtonId

            if (selectedId == -1) {
                Toast.makeText(this, "Please select your BP status!", Toast.LENGTH_SHORT).show()
            } else {
                val selectedBP = findViewById<RadioButton>(selectedId).text.toString()

                val isSuccess = firestoreHelper.insertBloodPressure(username.toString(), selectedBP)

                if (isSuccess) {
                    Toast.makeText(this, "Blood Pressure status saved successfully!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

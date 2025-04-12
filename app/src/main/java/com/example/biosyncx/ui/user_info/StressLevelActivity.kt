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

class StressLevelActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stress_level)

        firestoreHelper = FirestoreHelper(this)

        val bpStatusOptions: RadioGroup = findViewById(R.id.bpStatusOptions)
        val submitButton: Button = findViewById(R.id.submitBP)

        submitButton.setOnClickListener {
            val selectedId = bpStatusOptions.checkedRadioButtonId

            if (selectedId == -1) {
                Toast.makeText(this, "Please select your stress level!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedButton: RadioButton = findViewById(selectedId)
            val stressLevel = selectedButton.text.toString()

            if (firestoreHelper.insertUserData(username.toString(), "stress_level", stressLevel)) {
                Toast.makeText(this, "Stress Level Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, SmokeDrinkActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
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

class OxygenSaturationActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oxygen_saturation)

        firestoreHelper = FirestoreHelper(this)

        val oxygenLevelInput: EditText = findViewById(R.id.oxygenLevelInput)
        val submitButton: Button = findViewById(R.id.submitOxygenLevel)

        submitButton.setOnClickListener {
            val oxygenLevel = oxygenLevelInput.text.toString().trim()

            if (oxygenLevel.isEmpty()) {
                Toast.makeText(this, "Please enter your oxygen level!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val oxygenValue = oxygenLevel.toIntOrNull()
            if (oxygenValue == null || oxygenValue !in 70..100) {
                Toast.makeText(this, "Please enter a valid oxygen level (70-100%)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firestoreHelper.insertOxygenSaturation(username.toString(), oxygenValue)) {
                Toast.makeText(this, "Oxygen Level Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

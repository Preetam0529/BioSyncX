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

class BodyTempActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_body_temp)

        firestoreHelper = FirestoreHelper(this)

        val bodyTemperatureInput = findViewById<EditText>(R.id.bodyTemperatureInput)
        val submitButton = findViewById<Button>(R.id.submitBodyTemperature)

        submitButton.setOnClickListener {
            val bodyTemp = bodyTemperatureInput.text.toString().trim()

            if (bodyTemp.isEmpty()) {
                Toast.makeText(this, "Please enter your body temperature!", Toast.LENGTH_SHORT).show()
            } else {
                val isSuccess = firestoreHelper.insertBodyTemperature(username.toString(), bodyTemp)

                if (isSuccess) {
                    Toast.makeText(this, "Body temperature saved successfully!", Toast.LENGTH_SHORT).show()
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

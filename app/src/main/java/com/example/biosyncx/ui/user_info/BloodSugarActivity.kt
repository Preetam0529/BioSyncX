package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.*
import com.example.biosyncx.UsernameHelper

class BloodSugarActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blood_sugar)

        firestoreHelper = FirestoreHelper(this)

        val bloodSugarInput = findViewById<EditText>(R.id.bloodsugarInput)
        val submitButton = findViewById<Button>(R.id.submitbloodSugar)

        submitButton.setOnClickListener {
            val bloodSugar = bloodSugarInput.text.toString().trim()

            if (bloodSugar.isEmpty()) {
                Toast.makeText(this, "Please enter your blood sugar level!", Toast.LENGTH_SHORT).show()
            } else {
                val isSuccess = firestoreHelper.insertBloodSugar(username.toString(), bloodSugar)

                if (isSuccess) {
                    Toast.makeText(this, "Blood sugar level saved successfully!", Toast.LENGTH_SHORT).show()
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

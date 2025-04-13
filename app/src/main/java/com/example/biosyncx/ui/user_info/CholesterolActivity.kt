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

class CholesterolActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cholesterol)

        firestoreHelper = FirestoreHelper(this)

        val submitButton: Button = findViewById(R.id.submitCholesterol)
        val cholesterolInput = findViewById<EditText>(R.id.cholesterolInput)

        submitButton.setOnClickListener {
            val colInput = cholesterolInput.text.toString().trim()

            if (firestoreHelper.insertCholesterol(username.toString(), colInput)) {
                Toast.makeText(this, "Cholesterol Level Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

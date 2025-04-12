package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper

class GenderSelectActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gender_select)

        // Initialize Firestore Helper
        firestoreHelper = FirestoreHelper(this)

        // Initialize UI Elements
        val maleButton = findViewById<ImageButton>(R.id.maleButton)
        val femaleButton = findViewById<ImageButton>(R.id.femaleButton)

        // Click listeners for gender selection
        maleButton.setOnClickListener {
            saveGender("Male")
        }

        femaleButton.setOnClickListener {
            saveGender("Female")
        }
    }

    private fun saveGender(gender: String) {

        val isSuccess = firestoreHelper.insertGender(username.toString(), gender)

        if (isSuccess) {
            Toast.makeText(this, "$gender selected successfully!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, BmiActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Failed to save gender", Toast.LENGTH_SHORT).show()
        }
    }
}
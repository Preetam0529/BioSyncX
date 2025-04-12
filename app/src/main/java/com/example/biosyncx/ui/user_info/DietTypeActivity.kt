package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.google.android.material.button.MaterialButton
import com.example.biosyncx.UsernameHelper

class DietTypeActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diet_type)

        firestoreHelper = FirestoreHelper(this)

        val buttonVeg = findViewById<MaterialButton>(R.id.button_veg)
        val buttonNonVeg = findViewById<MaterialButton>(R.id.button_non_veg)
        val buttonVegan = findViewById<MaterialButton>(R.id.button_vegan)
        val buttonKeto = findViewById<MaterialButton>(R.id.button_keto)

        buttonVeg.setOnClickListener { saveDietType("Veg") }
        buttonNonVeg.setOnClickListener { saveDietType("Non-Veg") }
        buttonVegan.setOnClickListener { saveDietType("Vegan") }
        buttonKeto.setOnClickListener { saveDietType("Keto") }
    }

    private fun saveDietType(dietType: String) {

        val isSuccess = firestoreHelper.insertUserData(username.toString(), "diet_type", dietType)

        if (isSuccess) {
            Toast.makeText(this, "Diet type saved successfully!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, StressLevelActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Failed to save diet type", Toast.LENGTH_SHORT).show()
        }
    }
}
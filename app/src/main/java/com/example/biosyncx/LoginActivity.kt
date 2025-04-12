package com.example.biosyncx

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        firestoreHelper = FirestoreHelper(this)

        val usernameInput = findViewById<EditText>(R.id.Username)
        val passwordInput = findViewById<EditText>(R.id.pass)
        val loginButton = findViewById<Button>(R.id.buttonlogin)
        val registerLink = findViewById<TextView>(R.id.registerHere)

        // Handle login button click
        loginButton.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show()
            } else {
                // First validate if the user exists
                firestoreHelper.validateUser(username) { userExists ->
                    if (userExists) {
                        // If user exists, get user data to check password
                        firestoreHelper.getUserData(username) { userData ->
                            if (userData != null && userData.getAsString("password") == password) {
                                // Save username for future use
                                val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                                val editor = sharedPreferences.edit()
                                editor.putString("username", username)
                                editor.apply()

                                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Handle registration link click
        registerLink.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity1::class.java))
        }
    }
}

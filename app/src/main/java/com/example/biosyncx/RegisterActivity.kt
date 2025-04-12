package com.example.biosyncx

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.ui.user_info.NameActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private lateinit var progressBar: ProgressBar
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        supportActionBar?.hide()

        firestoreHelper = FirestoreHelper(this)

        // Initialize views
        val usernameInput = findViewById<EditText>(R.id.regUsername)
        val emailInput = findViewById<EditText>(R.id.regEmailid)
        val passwordInput = findViewById<EditText>(R.id.regpass1)
        val confirmPasswordInput = findViewById<EditText>(R.id.regpass2)
        registerButton = findViewById<Button>(R.id.regbutton)
        progressBar = findViewById<ProgressBar>(R.id.registerProgressBar)

        registerButton.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            if (validateInputs(username, email, password, confirmPassword)) {
                // Show progress and disable button
                showProgress(true)

                Log.d("RegisterActivity", "Validating user: $username")

                // First check if the username already exists
                firestoreHelper.validateUser(username) { userExists ->
                    if (userExists) {
                        Log.d("RegisterActivity", "Username already exists: $username")
                        runOnUiThread {
                            showProgress(false)
                            Toast.makeText(this, "Username already exists!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.d("RegisterActivity", "Registering new user: $username")
                        // Register the new user
                        firestoreHelper.registerUser(username, email, password) { isSuccess ->
                            runOnUiThread {
                                showProgress(false)

                                if (isSuccess) {
                                    Log.d("RegisterActivity", "Registration successful")

                                    // Save username using UsernameHelper
                                    UsernameHelper.getInstance(this).saveUsername(username)

                                    Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, NameActivity::class.java))
                                    finish()
                                } else {
                                    Log.e("RegisterActivity", "Registration failed")
                                    Toast.makeText(this, "Registration Failed! Please try again.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun validateInputs(username: String, email: String, password: String, confirmPassword: String): Boolean {
        when {
            username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() -> {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return false
            }
            password != confirmPassword -> {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                return false
            }
            password.length < 6 -> {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return false
            }
            !email.contains("@") -> {
                Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
                return false
            }
            else -> return true
        }
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        registerButton.isEnabled = !show
    }
}
package com.pappad.biosyncx.ui.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.R
import androidx.core.graphics.scale

class ProfileActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private var username: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        firestoreHelper = FirestoreHelper(this)
        username = intent.getStringExtra("username")

        if (username.isNullOrEmpty()) {
            Toast.makeText(this, "Error: Username not found!", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val profileImageView = findViewById<ImageView>(R.id.ivProfilePic)

        firestoreHelper.getUserData(username!!) { userData ->
            if (userData != null) {
                val imageBase64 = userData.getAsString("profile_image")
                if (!imageBase64.isNullOrEmpty()) {
                    try {
                        val imageBytes = Base64.decode(imageBase64, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            .scale(500, 500)
                        profileImageView.setImageBitmap(bitmap)
                    } catch (e: Exception) {
                        profileImageView.setImageResource(R.drawable.default_background_image)
                    }
                } else {
                    profileImageView.setImageResource(R.drawable.default_background_image)
                }

                fun safeText(value: String?) = value ?: "N/A"

                findViewById<TextView>(R.id.tvUsername).text = "Username: ${safeText(userData.getAsString("username"))}"
                findViewById<TextView>(R.id.tvFullname).text = "Full Name: ${safeText(userData.getAsString("fullname"))}"
                findViewById<TextView>(R.id.tvEmail).text = "Email: ${safeText(userData.getAsString("email"))}"
                findViewById<TextView>(R.id.tvAge).text = "Age: ${safeText(userData.getAsString("age"))}"
                findViewById<TextView>(R.id.tvGender).text = "Gender: ${safeText(userData.getAsString("gender"))}"
                findViewById<TextView>(R.id.tvDietType).text = "Diet Type: ${safeText(userData.getAsString("diet_type"))}"

                findViewById<TextView>(R.id.tvHeight).text = "Height: ${safeText(userData.getAsString("height"))}"
                findViewById<TextView>(R.id.tvWeight).text = "Weight: ${safeText(userData.getAsString("weight"))}"
                findViewById<TextView>(R.id.tvBmi).text = "BMI: ${safeText(userData.getAsString("bmi"))}"
                findViewById<TextView>(R.id.tvBP).text = "Blood Pressure: ${safeText(userData.getAsString("bp"))}"
                findViewById<TextView>(R.id.tvHR).text = "Heart Rate: ${safeText(userData.getAsString("hr"))}"
                findViewById<TextView>(R.id.tvBS).text = "Blood Sugar: ${safeText(userData.getAsString("bs"))}"
                findViewById<TextView>(R.id.tvOS).text = "Oxygen Saturation: ${safeText(userData.getAsString("os"))}"
                findViewById<TextView>(R.id.tvPA).text = "Physical Activity: ${safeText(userData.getAsString("physical_activity"))}"
                findViewById<TextView>(R.id.tvSH).text = "Sleep Hours: ${safeText(userData.getAsString("sleep_hours"))}"
                findViewById<TextView>(R.id.tvBT).text = "Body Temperature: ${safeText(userData.getAsString("bt"))}"
                findViewById<TextView>(R.id.tvCH).text = "Cholesterol: ${safeText(userData.getAsString("cholesterol"))}"
                findViewById<TextView>(R.id.tvStress).text = "Stress Level: ${safeText(userData.getAsString("stress"))}"
                findViewById<TextView>(R.id.tvSmokeDrink).text = "Smoke/Drink: ${safeText(userData.getAsString("smoke"))}, ${safeText(userData.getAsString("drink"))}"
                findViewById<TextView>(R.id.tvPreExistingConditions).text = "Preexisting Conditions: ${safeText(userData.getAsString("preexisting_conditions"))}"
                findViewById<TextView>(R.id.tvFamilyHistory).text = "Family History: ${safeText(userData.getAsString("family_history"))}"
                findViewById<TextView>(R.id.tvRecentIllness).text = "Recent Illness: ${safeText(userData.getAsString("recent_illness"))}"

            } else {
                Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

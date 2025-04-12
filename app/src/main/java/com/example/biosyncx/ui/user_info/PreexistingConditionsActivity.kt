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

class PreexistingConditionsActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preexisting_conditions)

        firestoreHelper = FirestoreHelper(this)

        val bpStatusOptions: RadioGroup = findViewById(R.id.radioGroupConditions)
        val submitButton: Button = findViewById(R.id.submit_button)

        submitButton.setOnClickListener {
            val selectedId = bpStatusOptions.checkedRadioButtonId

            if (selectedId == -1) {
                Toast.makeText(this, "Please select a condition!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedButton: RadioButton = findViewById(selectedId)
            val condition = selectedButton.text.toString()

            if (firestoreHelper.insertPreexistingCondition(username.toString(), condition)) {
                Toast.makeText(this, "Condition Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, FamilyHistoryActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

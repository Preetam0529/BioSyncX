package com.pappad.biosyncx.ui.diagnosis

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.databinding.ActivityShowDietBinding
import com.pappad.biosyncx.api.DietRecommendation

class ShowDietActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShowDietBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShowDietBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dietList = intent.getParcelableArrayListExtra<DietRecommendation>("diet_list")

        binding.dietTextView.text = dietList?.joinToString("\n\n") { diet ->
            buildString {
                append("Disease: ${diet.Disease}\n")
                diet.Eat?.let { append("Eat: ${it.joinToString(", ")}\n") }
                diet.Avoid?.let { append("Avoid: ${it.joinToString(", ")}\n") }
                diet.Calories?.let { append("Calories: $it\n") }
                diet.Protein_g?.let { append("Protein: $it g\n") }
                diet.Carbs_g?.let { append("Carbs: $it g\n") }
                diet.Fats_g?.let { append("Fats: $it g\n") }
                diet.message?.let { append("Message: $it\n") }
            }
        } ?: "No diet recommendations available."
    }
}

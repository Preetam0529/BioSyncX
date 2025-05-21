package com.pappad.biosyncx.api

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


data class ApiResponse(
    val status: Int,
    val Diet_Recommendation: List<DietRecommendation>,
    val Top_3_Diseases: List<DiseasePrediction>
)


@Parcelize
data class DietRecommendation(
    val Disease: String,
    val Eat: List<String>?,
    val Avoid: List<String>?,
    val Calories: Double?,
    val Protein_g: Double?,
    val Carbs_g: Double?,
    val Fats_g: Double?,
    val message: String?
) : Parcelable


data class DiseasePrediction(
    val label: String,
    val probability: Double
)

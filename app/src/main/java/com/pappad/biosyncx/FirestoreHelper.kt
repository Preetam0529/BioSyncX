package com.pappad.biosyncx

import android.content.ContentValues
import android.content.Context
import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlin.text.toIntOrNull

class FirestoreHelper(context: Context) {

    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    private val prescriptionsCollection = "prescriptions"

    // Insert or Update User Data in Firestore for basic info
    private fun insertOrUpdateBasicInfo(username: String, data: Map<String, Any>): Boolean {
        usersCollection.document(username)
            .collection("basicInfo").document("profile")
            .set(data, SetOptions.merge())
        return true
    }

    // Insert vital data that should be appended as an array
    private fun insertVitalData(username: String, vitalType: String, vitalData: Map<String, Any>): Boolean {
        val vitalWithTimestamp = vitalData.toMutableMap()
        vitalWithTimestamp["timestamp"] = Timestamp.now()

        usersCollection.document(username)
            .collection("vitals").document(vitalType)
            .update(vitalType, FieldValue.arrayUnion(vitalWithTimestamp))
            .addOnFailureListener {
                // If document doesn't exist yet, create it
                val initialData = hashMapOf(vitalType to listOf(vitalWithTimestamp))
                usersCollection.document(username)
                    .collection("vitals").document(vitalType)
                    .set(initialData)
            }
        return true
    }

    // Retrieve User Data from Firestore
    fun getUserData(username: String, callback: (ContentValues?) -> Unit) {
        // First get basic info
        usersCollection.document(username)
            .collection("basicInfo").document("profile")
            .get()
            .addOnSuccessListener { basicInfoDoc ->
                val values = ContentValues()

                if (basicInfoDoc != null && basicInfoDoc.exists()) {
                    for ((key, value) in basicInfoDoc.data!!) {
                        when (value) {
                            is String -> values.put(key, value)
                            is Number -> values.put(key, value.toString())
                            is Boolean -> values.put(key, value.toString())
                        }
                    }
                }

                // Now add the most recent vital data if available
                usersCollection.document(username)
                    .collection("vitals")
                    .get()
                    .addOnSuccessListener { vitalsSnapshot ->
                        for (vitalDoc in vitalsSnapshot.documents) {
                            val vitalType = vitalDoc.id
                            val dataArray = vitalDoc.get(vitalType) as? List<Map<String, Any>>

                            if (dataArray != null && dataArray.isNotEmpty()) {
                                // Get the most recent entry
                                val mostRecent = dataArray.maxByOrNull {
                                    (it["timestamp"] as? Timestamp)?.toDate()?.time ?: 0
                                }

                                // Add to content values based on vital type
                                when (vitalType) {
                                    "bloodPressure" -> {
                                        // Handle both formats - either separate systolic/diastolic or combined value
                                        if (mostRecent?.containsKey("systolic") == true && mostRecent.containsKey("diastolic")) {
                                            val systolic = mostRecent["systolic"]?.toString()
                                            val diastolic = mostRecent["diastolic"]?.toString()
                                            if (systolic != null && diastolic != null) {
                                                values.put("bp", "$systolic/$diastolic")
                                            }
                                        } else {
                                            val value = mostRecent?.get("value")?.toString()
                                            if (value != null) {
                                                values.put("bp", value)
                                            }
                                        }
                                    }
                                    "bloodSugar" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("bs", value)
                                        }
                                    }
                                    "bodyTemperature" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("bt", value)
                                        }
                                    }
                                    "cholesterol" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("cholesterol", value)
                                        }
                                    }
                                    "heartRate" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("hr", value)
                                        }
                                    }
                                    "oxygenSaturation" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("os", value)
                                        }
                                    }
                                    "physicalActivity" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("physical_activity", value)
                                        }
                                    }
                                    "sleepHours" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("sleep_hours", value)
                                        }
                                    }
                                    "stressLevel" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("stress", value)
                                        }
                                    }
                                    "fatigue" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("fatigue", value)
                                        }
                                    }
                                    "shortnessOfBreath" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("shortnessOfBreath", value)
                                        }
                                    }
                                    "persistentCough" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("persistentCough", value)
                                        }
                                    }
                                    "chestPain" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("chestPain", value)
                                        }
                                    }
                                    "dizziness" -> {
                                        val value = mostRecent?.get("value")?.toString()
                                        if (value != null) {
                                            values.put("dizziness", value)
                                        }
                                    }

                                }
                            }
                        }
                        callback(values)
                    }
                    .addOnFailureListener {
                        callback(values) // Return basic info even if vitals fail
                    }
            }
            .addOnFailureListener {
                callback(null)
            }
    }

    // Validate user login (check if document exists)
    fun validateUser(username: String, callback: (Boolean) -> Unit) {
        usersCollection.document(username)
            .get()
            .addOnSuccessListener { document ->
                callback(document.exists())
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreHelper", "Error validating user: ${e.message}", e)
                callback(false) // Ensure callback is always called even on error
            }
    }

    // Insert Profile Data
    fun insertProfileData(username: String, fullName: String, profileImageUri: String?): Boolean {
        val data = hashMapOf<String, Any>(
            "fullname" to fullName,
            "username" to username
        )

        profileImageUri?.let {
            data["profile_image"] = it
        }

        return insertOrUpdateBasicInfo(username, data)
    }


    // Insert a new prescription
    fun insertPrescription(
        username: String,
        prescriptionId: String,
        prescriptionData: Map<String, Any>
    ): Boolean {
        usersCollection.document(username)
            .collection(prescriptionsCollection)
            .document(prescriptionId)
            .set(prescriptionData)
        return true
    }

    // Insert specific data functions for each activity
    fun insertBloodPressure(username: String, systolic: Int, diastolic: Int): Boolean {
        // Use HashMap instead of mapOf to avoid the Pair<K,V> issue
        val vitalData = HashMap<String, Any>()
        vitalData["systolic"] = systolic
        vitalData["diastolic"] = diastolic
        return insertVitalData(username, "bloodPressure", vitalData)
    }


    fun insertBloodSugar(username: String, bs: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = bs.toFloatOrNull() ?: 0f
        return insertVitalData(username, "bloodSugar", vitalData)
    }

    fun insertBodyTemperature(username: String, bt: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = bt.toFloatOrNull() ?: 0f
        return insertVitalData(username, "bodyTemperature", vitalData)
    }

    fun insertCholesterol(username: String, cholesterol: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = cholesterol.toIntOrNull() ?: 0
        return insertVitalData(username, "cholesterol", vitalData)
    }

    fun insertHeartRate(username: String, hr: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = hr.toIntOrNull() ?: 0
        return insertVitalData(username, "heartRate", vitalData)
    }

    fun insertOxygenSaturation(username: String, os: Int): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = os
        return insertVitalData(username, "oxygenSaturation", vitalData)
    }

    fun insertShortnessOfBreath(username: String, shortbreath: String): Boolean{
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = shortbreath.toIntOrNull() ?: 0
        return insertVitalData(username, "shortnessOfBreath",vitalData)
    }

    fun insertPersistentCough(username: String, cough: String): Boolean{
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = cough.toIntOrNull() ?: 0
        return insertVitalData(username, "persistentCough",vitalData)
    }


    fun insertChestPain(username: String, chestpain: String): Boolean{
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = chestpain.toIntOrNull() ?: 0
        return insertVitalData(username, "chestPain",vitalData)
    }

    fun insertFatigue(username: String, fatigue: String): Boolean{
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = fatigue.toIntOrNull() ?: 0
        return insertVitalData(username, "fatigue",vitalData)
    }

    fun insertDizziness(username: String, dizziness: String): Boolean{
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = dizziness.toIntOrNull() ?: 0
        return insertVitalData(username, "dizziness",vitalData)
    }

    fun insertPhysicalActivity(username: String, pa: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = pa
        return insertVitalData(username, "physicalActivity", vitalData)
    }

    fun insertSleepHours(username: String, sh: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = sh.toFloatOrNull() ?: 0f
        return insertVitalData(username, "sleepHours", vitalData)
    }

    // FIXED: Changed to use the actual field name instead of "value"
    fun insertAge(username: String, age: Int): Boolean {
        val data = HashMap<String, Any>()
        data["age"] = age
        return insertOrUpdateBasicInfo(username, data)
    }

    // FIXED: Changed to use the actual field name instead of "value"
    fun insertGender(username: String, gender: String): Boolean {
        val data = HashMap<String, Any>()
        data["gender"] = gender
        return insertOrUpdateBasicInfo(username, data)
    }

    // FIXED: Changed to use the actual field name instead of "value"
    fun insertPreexistingCondition(username: String, condition: String): Boolean {
        val data = HashMap<String, Any>()
        data["preexisting_conditions"] = condition
        return insertOrUpdateBasicInfo(username, data)
    }

    // FIXED: Changed to use the actual field name instead of "value"
    fun insertRecentIllness(username: String, illness: String): Boolean {
        val data = HashMap<String, Any>()
        data["recent_illness"] = illness
        return insertOrUpdateBasicInfo(username, data)
    }

//    // FIXED: Now inserts directly with the key "stress" to match ProfileActivity
//    fun insertStressLevel(username: String, stressLevel: String): Boolean {
//        val data = HashMap<String, Any>()
//        data["stress"] = stressLevel.toIntOrNull() ?: 0
//        return insertOrUpdateBasicInfo(username, data)
//
//        // Option 2: Store as vital data (historical tracking)
//        // val vitalData = HashMap<String, Any>()
//        // vitalData["value"] = stressLevel
//        // return insertVitalData(username, "stressLevel", vitalData)
//    }



    fun insertUserData(username: String, column: String, value: String): Boolean {
        // FIXED: Special handling for stress_level to map it correctly to "stress"
        if (column == "stress_level") {
            val data = HashMap<String, Any>()
            data["stress"] = value.toIntOrNull() ?: 0
            return insertOrUpdateBasicInfo(username, data)
        }

        // Determine if this is a vital or basic info
        return when (column) {
            "bp", "bs", "bt", "cholesterol", "hr", "os", "physical_activity", "sleep_hours",
            "shortbreath", "cough", "chestpain", "fatigue", "dizziness" -> {
                val vitalType = when (column) {
                    "bp" -> "bloodPressure"
                    "bs" -> "bloodSugar"
                    "bt" -> "bodyTemperature"
                    "hr" -> "heartRate"
                    "os" -> "oxygenSaturation"
                    "physical_activity" -> "physicalActivity"
                    "sleep_hours" -> "sleepHours"
                    "shortbreath" -> "shortnessOfBreath"
                    "cough" -> "persistentCough"
                    "chestpain" -> "chestPain"
                    "fatigue" -> "fatigue"
                    "dizziness" -> "dizziness"
                    else -> column
                }
                val vitalData = HashMap<String, Any>()

                // Convert to appropriate numeric type based on column
                vitalData["value"] = when (column) {
                    "bs" -> value.toFloatOrNull() ?: 0f  // Blood Sugar as float
                    "bt" -> value.toFloatOrNull() ?: 0f  // Body Temperature as float
                    "cholesterol" -> value.toIntOrNull() ?: 0  // Cholesterol as int
                    "hr" -> value.toIntOrNull() ?: 0  // Heart Rate as int
                    "os" -> value.toIntOrNull() ?: 0  // Oxygen Saturation as int
                    "sleep_hours" -> value.toFloatOrNull() ?: 0f  // Sleep Hours as float
                    "bp" -> value  // Blood Pressure remains as string (format: systolic/diastolic)
                    else -> value
                }

                insertVitalData(username, vitalType, vitalData)
            }
            // Handle specific basic info fields
            "height" -> {
                val basicData = HashMap<String, Any>()
                basicData[column] = value.toFloatOrNull() ?: 0f
                insertOrUpdateBasicInfo(username, basicData)
            }
            "weight" -> {
                val basicData = HashMap<String, Any>()
                basicData[column] = value.toFloatOrNull() ?: 0f
                insertOrUpdateBasicInfo(username, basicData)
            }
            "bmi" -> {
                val basicData = HashMap<String, Any>()
                basicData[column] = value.toFloatOrNull() ?: 0f
                insertOrUpdateBasicInfo(username, basicData)
            }
            else -> {
                val basicData = HashMap<String, Any>()
                basicData[column] = value
                insertOrUpdateBasicInfo(username, basicData)
            }
        }
    }

    fun getProfileImage(username: String, callback: (Result<ByteArray?>) -> Unit) {
        usersCollection.document(username)
            .collection("basicInfo").document("profile")
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val field = document.get("profile_image")
                    val imageBytes = when (field) {
                        is com.google.firebase.firestore.Blob -> field.toBytes()
                        is String -> {
                            // If you store image as URL or base64 string, handle accordingly
                            // For example, if base64:
                            // Base64.decode(field, Base64.DEFAULT)
                            // Or if URL, you may want to load it asynchronously elsewhere
                            null
                        }
                        null -> null
                        else -> {
                            // Unexpected type, log and treat as null
                            Log.w("FirestoreHelper", "profile_image field is of unexpected type: ${field.javaClass.simpleName}")
                            null
                        }
                    }
                    callback(Result.success(imageBytes))
                } else {
                    callback(Result.success(null))  // Document missing
                }
            }
            .addOnFailureListener { exception ->
                callback(Result.failure(exception))
            }
    }




    // Get all prescriptions for a user
    fun getUserPrescriptions(username: String, callback: (List<String>) -> Unit) {
        usersCollection.document(username)
            .collection(prescriptionsCollection)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val prescriptionUris = mutableListOf<String>()
                for (document in documents) {
                    val uri = document.getString("prescription_image")
                    if (uri != null) {
                        prescriptionUris.add(uri)
                    }
                }
                callback(prescriptionUris)
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreHelper", "Error getting prescriptions", e)
                callback(emptyList())
            }
    }

    // Delete a prescription by URI
    fun deletePrescriptionByUri(username: String, uri: String, callback: (Boolean) -> Unit) {
        usersCollection.document(username)
            .collection(prescriptionsCollection)
            .whereEqualTo("prescription_image", uri)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    callback(false)
                    return@addOnSuccessListener
                }

                // Delete the found document
                val batch = db.batch()
                for (document in documents) {
                    batch.delete(document.reference)
                }

                batch.commit()
                    .addOnSuccessListener {
                        callback(true)
                    }
                    .addOnFailureListener {
                        callback(false)
                    }
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    // Function to register a new user
    fun registerUser(
        username: String,
        email: String,
        password: String,
        callback: (Boolean) -> Unit
    ) {
        val userData = hashMapOf(
            "username" to username,
            "email" to email,
            "password" to password
        )

        usersCollection.document(username)
            .set(mapOf<String, Any>()) // Create empty main document
            .addOnSuccessListener {
                // Then create the basicInfo document with user data
                usersCollection.document(username)
                    .collection("basicInfo").document("profile")
                    .set(userData)
                    .addOnSuccessListener {
                        callback(true)
                    }
                    .addOnFailureListener { e ->
                        Log.e("FirestoreHelper", "Error registering user: ${e.message}", e)
                        callback(false)
                    }
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreHelper", "Error registering user: ${e.message}", e)
                callback(false)
            }
    }
}



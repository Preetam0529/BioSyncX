/*package com.example.biosyncx

import android.content.ContentValues
import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlin.collections.iterator

class FirestoreHelper(context: Context) {

    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    private val prescriptionsCollection = "prescriptions"

    // Insert or Update User Data in Firestore
    private fun insertOrUpdateData(username: String, data: Map<String, Any>): Boolean {
        usersCollection.document(username)
            .set(data, SetOptions.merge())
        return true
    }

    // Retrieve User Data from Firestore
    fun getUserData(username: String, callback: (ContentValues?) -> Unit) {
        usersCollection.document(username)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val values = ContentValues()
                    for ((key, value) in document.data!!) {
                        when (value) {
                            is String -> values.put(key, value)
                            is Number -> values.put(key, value.toString())
                            is Boolean -> values.put(key, value.toString())
                        }
                    }
                    callback(values)
                } else {
                    callback(null)
                }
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

    fun insertProfileData(username: String, fullName: String, profileImage: ByteArray?): Boolean {
        val data = hashMapOf<String, Any>(
            "fullname" to fullName
        )
        // Only add profile_image to the map if it's not null
        profileImage?.let {
            data["profile_image"] = it
        }
        return insertOrUpdateData(username, data)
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
    fun insertBloodPressure(username: String, bp: String): Boolean {
        return insertOrUpdateData(username, mapOf("bp" to bp))
    }

    fun insertBloodSugar(username: String, bs: String): Boolean {
        return insertOrUpdateData(username, mapOf("bs" to bs))
    }

    fun insertBodyTemperature(username: String, bt: String): Boolean {
            return insertOrUpdateData(username, mapOf("bt" to bt))
    }

    fun insertCholesterol(username: String, cholesterol: String): Boolean {
        return insertOrUpdateData(username, mapOf("cholesterol" to cholesterol))
    }

    fun insertHeartRate(username: String, hr: String): Boolean {
        return insertOrUpdateData(username, mapOf("hr" to hr))
    }

    fun insertOxygenSaturation(username: String, os: Int): Boolean {
        return insertOrUpdateData(username, mapOf("os" to os))
    }

    fun insertPhysicalActivity(username: String, pa: String): Boolean {
        return insertOrUpdateData(username, mapOf("physical_activity" to pa))
    }

    fun insertSleepHours(username: String, sh: String): Boolean {
        return insertOrUpdateData(username, mapOf("sleep_hours" to sh))
    }

    fun insertAge(username: String, age: Int): Boolean {
        return insertOrUpdateData(username, mapOf("age" to age))
    }

    fun insertGender(username: String, gender: String): Boolean {
        return insertOrUpdateData(username, mapOf("gender" to gender))
    }

    fun insertPreexistingCondition(username: String, condition: String): Boolean {
        return insertOrUpdateData(username, mapOf("preexisting_conditions" to condition))
    }

    fun insertRecentIllness(username: String, illness: String): Boolean {
        return insertOrUpdateData(username, mapOf("recent_illness" to illness))
    }

    fun insertUserData(username: String, column: String, value: String): Boolean {
        return insertOrUpdateData(username, mapOf(column to value))
    }

    fun getProfileImage(username: String, callback: (ByteArray?) -> Unit) {
        usersCollection.document(username)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val imageBytes = document.getBlob("profile_image")?.toBytes()
                    callback(imageBytes)
                } else {
                    callback(null)
                }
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
            .set(userData)
            .addOnSuccessListener {
                callback(true)
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreHelper", "Error registering user: ${e.message}", e)
                callback(false) // Notify the activity about the failure
            }
    }
}

 */

package com.example.biosyncx

import android.content.ContentValues
import android.content.Context
import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.util.Date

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
                                        val systolic = mostRecent?.get("systolic")?.toString()
                                        val diastolic = mostRecent?.get("diastolic")?.toString()
                                        if (systolic != null && diastolic != null) {
                                            values.put("bp", "$systolic/$diastolic")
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
    fun insertProfileData(username: String, fullName: String, profileImage: ByteArray?): Boolean {
        val data = hashMapOf<String, Any>(
            "fullname" to fullName,
            "username" to username
        )
        // Only add profile_image to the map if it's not null
        profileImage?.let {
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
    fun insertBloodPressure(username: String, bp: String): Boolean {
        val parts = bp.split("/")

        // Use HashMap instead of mapOf to avoid the Pair<K,V> issue
        val vitalData = HashMap<String, Any>()

        if (parts.size == 2) {
            vitalData["systolic"] = parts[0].trim().toIntOrNull() ?: 0
            vitalData["diastolic"] = parts[1].trim().toIntOrNull() ?: 0
        } else {
            vitalData["value"] = bp
        }

        return insertVitalData(username, "bloodPressure", vitalData)
    }


    fun insertBloodSugar(username: String, bs: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = bs
        return insertVitalData(username, "bloodSugar", vitalData)
    }

    fun insertBodyTemperature(username: String, bt: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = bt
        return insertVitalData(username, "bodyTemperature", vitalData)
    }

    fun insertCholesterol(username: String, cholesterol: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = cholesterol
        return insertVitalData(username, "cholesterol", vitalData)
    }

    fun insertHeartRate(username: String, hr: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = hr
        return insertVitalData(username, "heartRate", vitalData)
    }

    fun insertOxygenSaturation(username: String, os: Int): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = os
        return insertVitalData(username, "oxygenSaturation", vitalData)
    }

    fun insertPhysicalActivity(username: String, pa: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = pa
        return insertVitalData(username, "physicalActivity", vitalData)
    }

    fun insertSleepHours(username: String, sh: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = sh
        return insertVitalData(username, "sleepHours", vitalData)
    }

    fun insertAge(username: String, age: Int): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = age
        return insertOrUpdateBasicInfo(username, vitalData)
    }

    fun insertGender(username: String, gender: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = gender
        return insertOrUpdateBasicInfo(username, vitalData)
    }

    fun insertPreexistingCondition(username: String, condition: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = condition
        return insertOrUpdateBasicInfo(username, vitalData)
    }

    fun insertRecentIllness(username: String, illness: String): Boolean {
        val vitalData = HashMap<String, Any>()
        vitalData["value"] = illness
        return insertOrUpdateBasicInfo(username, vitalData)
    }

    fun insertUserData(username: String, column: String, value: String): Boolean {
        // Determine if this is a vital or basic info
        return when (column) {
            "bp", "bs", "bt", "cholesterol", "hr", "os", "physical_activity", "sleep_hours" -> {
                val vitalType = when (column) {
                    "bp" -> "bloodPressure"
                    "bs" -> "bloodSugar"
                    "bt" -> "bodyTemperature"
                    "hr" -> "heartRate"
                    "os" -> "oxygenSaturation"
                    "physical_activity" -> "physicalActivity"
                    "sleep_hours" -> "sleepHours"
                    else -> column
                }
                val vitalData = HashMap<String, Any>()
                vitalData["value"] = value
                insertVitalData(username, vitalType, vitalData)
            }
            else -> {
                val basicData = HashMap<String, Any>()
                basicData[column] = value
                insertOrUpdateBasicInfo(username, basicData)
            }
        }
    }


    fun getProfileImage(username: String, callback: (ByteArray?) -> Unit) {
        usersCollection.document(username)
            .collection("basicInfo").document("profile")
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val imageBytes = document.getBlob("profile_image")?.toBytes()
                    callback(imageBytes)
                } else {
                    callback(null)
                }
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





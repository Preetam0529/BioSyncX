package com.pappad.biosyncx.ui.profile

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.pappad.biosyncx.R
import com.pappad.biosyncx.UsernameHelper
import java.io.ByteArrayOutputStream

class FullScreenProfilePicActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var changePicButton: Button
    private lateinit var progressBar: ProgressBar

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val username get() = UsernameHelper.currentUsername

    // Launcher for selecting image from gallery
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val selectedBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (selectedBitmap != null) {
                    // Optional: Resize or scale bitmap here if needed
                    updateProfileImage(selectedBitmap)
                } else {
                    Toast.makeText(this, "Failed to decode selected image", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error loading image: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("FullScreenProfilePic", "Image loading error", e)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fullscreen_profile_pic)

        imageView = findViewById(R.id.fullscreenProfilePic)
        changePicButton = findViewById(R.id.btnChangePic)
        progressBar = findViewById(R.id.progressBar)

        loadProfileImage()

        changePicButton.setOnClickListener {
            // Open image picker
            pickImageLauncher.launch("image/*")
        }
    }

    private fun loadProfileImage() {
        progressBar.visibility = View.VISIBLE
        val username = this.username

        if (username.isNullOrEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
            finish()
            return
        }

        val profileDocRef = db.collection("users")
            .document(username)
            .collection("basicInfo")
            .document("profile")

        profileDocRef.get()
            .addOnSuccessListener { document ->
                progressBar.visibility = View.GONE
                if (document.exists()) {
                    val imageBase64 = document.getString("profile_image")
                    if (!imageBase64.isNullOrEmpty()) {
                        val imageBytes = Base64.decode(imageBase64, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        imageView.setImageBitmap(bitmap)
                    } else {
                        imageView.setImageResource(R.drawable.default_background_image)
                    }
                } else {
                    imageView.setImageResource(R.drawable.default_background_image)
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to load profile image: ${e.message}", Toast.LENGTH_SHORT).show()
                imageView.setImageResource(R.drawable.default_background_image)
            }
    }

    private fun updateProfileImage(bitmap: Bitmap) {
        progressBar.visibility = View.VISIBLE

        // Convert bitmap to Base64 string
        val base64Image = bitmapToBase64(bitmap)

        if (base64Image == null) {
            progressBar.visibility = View.GONE
            Toast.makeText(this, "Failed to encode image", Toast.LENGTH_SHORT).show()
            return
        }

        val username = this.username
        if (username.isNullOrEmpty()) {
            progressBar.visibility = View.GONE
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val profileDocRef = db.collection("users")
            .document(username)
            .collection("basicInfo")
            .document("profile")

        profileDocRef.update("profile_image", base64Image)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Profile image updated", Toast.LENGTH_SHORT).show()
                imageView.setImageBitmap(bitmap)

                // Prepare result intent to notify profile updated
                val resultIntent = Intent().apply {putExtra("profile_image_updated", true)}
                setResult(RESULT_OK, resultIntent)
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to update profile image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String? {
        return try {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream) // compress to JPEG with quality 80%
            val byteArray = outputStream.toByteArray()
            Base64.encodeToString(byteArray, Base64.DEFAULT)
        } catch (e: Exception) {
            Log.e("FullScreenProfilePic", "bitmapToBase64 error", e)
            null
        }
    }
}

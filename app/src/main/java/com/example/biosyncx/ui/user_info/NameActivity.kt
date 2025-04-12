package com.example.biosyncx.ui.user_info

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.example.biosyncx.UsernameHelper
import java.io.ByteArrayOutputStream
import java.io.InputStream

class NameActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername
    private val PICK_IMAGE_REQUEST = 1
    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_name)

        firestoreHelper = FirestoreHelper(this)

        val imgProfile: ImageView = findViewById(R.id.imgProfile)
        val btnSelectImage: Button = findViewById(R.id.btnSelectImage)
        val etFullName: EditText = findViewById(R.id.etFullName)
        val btnSubmit: Button = findViewById(R.id.btnSubmit)

        // Select Image button click
        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        // Submit button click
        btnSubmit.setOnClickListener {
            val fullName = etFullName.text.toString().trim()

            if (fullName.isEmpty()) {
                Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firestoreHelper.insertProfileData(username.toString(), fullName, imageUri?.let { uriToByteArray(it) })) {
                Toast.makeText(this, "Profile Saved", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, AgeSelectActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Handle the image result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.data
            val imgProfile: ImageView = findViewById(R.id.imgProfile)
            imgProfile.setImageURI(imageUri)
        }
    }

    // Convert image URI to byte array
    private fun uriToByteArray(uri: Uri): ByteArray? {
        return try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val byteBuffer = ByteArrayOutputStream()
            val buffer = ByteArray(1024)
            var length: Int
            while (inputStream?.read(buffer).also { length = it ?: -1 } != -1) {
                byteBuffer.write(buffer, 0, length)
            }
            byteBuffer.toByteArray()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

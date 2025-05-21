package com.pappad.biosyncx.ui.user_info

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.MainActivity
import com.pappad.biosyncx.R
import com.pappad.biosyncx.UsernameHelper
import java.io.ByteArrayOutputStream

class NameActivity : AppCompatActivity() {

    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername
    private val PICK_IMAGE_REQUEST = 1
    private var imageUri: Uri? = null
    private lateinit var imgProfile: ImageView
    private lateinit var etFullName: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_name)

        firestoreHelper = FirestoreHelper(this)

        imgProfile = findViewById(R.id.imgProfile)
        etFullName = findViewById(R.id.etFullName)
        val btnSelectImage: Button = findViewById(R.id.btnSelectImage)
        val btnSubmit: Button = findViewById(R.id.btnSubmit)

        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        btnSubmit.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            if (fullName.isEmpty()) {
                Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val drawable = imgProfile.drawable
            if (drawable != null && drawable is BitmapDrawable) {
                val bitmap = drawable.bitmap
                val outputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                val imageBytes = outputStream.toByteArray()
                val imageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT)

                firestoreHelper.insertProfileData(username!!, fullName, imageBase64)
            } else {
                firestoreHelper.insertProfileData(username!!, fullName, null)
            }

            Toast.makeText(this, "Profile Saved", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, AgeSelectActivity::class.java))
            finish()
        }


    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.data
            imgProfile.setImageURI(imageUri)
        }
    }
}

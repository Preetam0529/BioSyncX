package com.pappad.biosyncx.ui.profile

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.LoginActivity
import com.pappad.biosyncx.R
import com.pappad.biosyncx.databinding.FragmentProfileBinding
import com.pappad.biosyncx.UsernameHelper

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root

        firestoreHelper = FirestoreHelper(requireContext())

        // Fetch user data from database and display it
        loadUserProfile()

        binding.viewProfile.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            intent.putExtra("username", username)  // Replace with actual username from database
            startActivity(intent)
        }

        binding.changePass.setOnClickListener {
            val username = UsernameHelper.currentUsername

            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null)
            val inputPassword = dialogView.findViewById<EditText>(R.id.inputPassword)
            val inputConfirmPassword = dialogView.findViewById<EditText>(R.id.inputConfirmPassword)

            AlertDialog.Builder(requireContext())
                .setTitle("Change Password")
                .setView(dialogView)
                .setPositiveButton("Update") { _, _ ->
                    val newPassword = inputPassword.text.toString()
                    val confirmPassword = inputConfirmPassword.text.toString()

                    if (newPassword.isBlank() || confirmPassword.isBlank()) {
                        Toast.makeText(requireContext(), "Both fields are required", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    if (newPassword != confirmPassword) {
                        Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val db = FirebaseFirestore.getInstance()
                    db.collection("users")
                        .document(username.toString())
                        .collection("basicInfo")
                        .document("profile")
                        .update("password", newPassword)
                        .addOnSuccessListener {
                            Toast.makeText(requireContext(), "Password changed successfully", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(requireContext(), "Failed to change password: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.logOut.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Confirm Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes") { _, _ ->
                    // Clear the session
                    UsernameHelper.currentUsername = ""

                    // Navigate to LoginActivity
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                    Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.deleteAcc.setOnClickListener {
            val username = UsernameHelper.currentUsername

            AlertDialog.Builder(requireContext())
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    val db = FirebaseFirestore.getInstance()

                    // Delete user data
                    db.collection("users").document(username.toString())
                        .delete()
                        .addOnSuccessListener {
                            Toast.makeText(requireContext(), "Account deleted.", Toast.LENGTH_SHORT).show()
                            UsernameHelper.currentUsername = ""

                            val intent = Intent(requireContext(), LoginActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(requireContext(), "Failed to delete account: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        return root
    }

    private fun loadUserProfile() {
        // Using "123" as username - replace with actual username retrieval logic

        firestoreHelper.getUserData(username.toString()) { userData ->
            if (userData != null) {
                // Set Full Name
                val fullName = userData.getAsString("fullname")
                binding.tvFullname.text = fullName

                // Get profile image
                firestoreHelper.getProfileImage(username.toString()) { imageBlob ->
                    if (imageBlob != null) {
                        val bitmap: Bitmap? = BitmapFactory.decodeByteArray(imageBlob, 0, imageBlob.size)
                        binding.profilePic.setImageBitmap(bitmap)
                    } else {
                        // Set a default image if the profile image is null
                        binding.profilePic.setImageResource(R.drawable.default_background_image)
                    }
                }
            } else {
                // Set default values if no user data found
                binding.profilePic.setImageResource(R.drawable.default_background_image)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

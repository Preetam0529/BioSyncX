package com.pappad.biosyncx.ui.profile

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.pappad.biosyncx.FirestoreHelper
import com.pappad.biosyncx.LoginActivity
import com.pappad.biosyncx.R
import com.pappad.biosyncx.databinding.FragmentProfileBinding
import com.pappad.biosyncx.UsernameHelper
import androidx.core.graphics.scale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreHelper: FirestoreHelper
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val username get() = UsernameHelper.currentUsername

    private val REQUEST_CODE_FULLSCREEN_IMAGE = 1001
    private var lastLoadedImageBase64: String? = null


    private lateinit var progressBar: ProgressBar

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root

        progressBar = binding.progressBar  // Bind ProgressBar

        firestoreHelper = FirestoreHelper(requireContext())

        // Redirect to login if no user logged in
        if (username.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            navigateToLogin()
            return root
        }

        loadUserProfile()

        // Button listeners
        binding.viewProfile.setOnClickListener {
            val intent = Intent(requireContext(), com.pappad.biosyncx.ui.profile.ProfileActivity::class.java)
            intent.putExtra("username", username)
            startActivity(intent)
        }

        binding.changePass.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.logOut.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.deleteAcc.setOnClickListener {
            showDeleteAccountDialog()
        }

        val fullscreenPicLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == AppCompatActivity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("profile_image_updated", false) ?: false
                if (updated) {
                    loadUserProfile()
                }
            }
        }

        binding.profilePic.setOnClickListener {
            val intent = Intent(requireContext(), FullScreenProfilePicActivity::class.java)
            intent.putExtra("profile_image_base64", lastLoadedImageBase64)
            fullscreenPicLauncher.launch(intent)
        }


        return root
    }

    private fun loadUserProfile() {
        progressBar.visibility = View.VISIBLE

        firestoreHelper.getUserData(username!!) { userData ->
            progressBar.visibility = View.GONE
            if (userData != null) {
                binding.tvFullname.text = userData.getAsString("fullname") ?: "No Name"

                val imageBase64 = userData.getAsString("profile_image")
                if (!imageBase64.isNullOrEmpty()) {
                    try {
                        val imageBytes = android.util.Base64.decode(imageBase64, android.util.Base64.DEFAULT)
                        val Bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            .scale(500, 500)
                        if (Bitmap != null) {
                            binding.profilePic.setImageBitmap(Bitmap)
                        } else {
                            Log.e("ProfileFragment", "Bitmap decoding failed")
                            binding.profilePic.setImageResource(R.drawable.default_background_image)
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileFragment", "Error decoding Base64 image", e)
                        binding.profilePic.setImageResource(R.drawable.default_background_image)
                    }
                } else {
                    Log.w("ProfileFragment", "No profile_image found")
                    binding.profilePic.setImageResource(R.drawable.default_background_image)
                }

            } else {
                Toast.makeText(requireContext(), "No user data found", Toast.LENGTH_SHORT).show()
                binding.profilePic.setImageResource(R.drawable.default_background_image)
            }
        }
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null)
        val inputPassword = dialogView.findViewById<EditText>(R.id.inputPassword)
        val inputConfirmPassword = dialogView.findViewById<EditText>(R.id.inputConfirmPassword)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Update", null) // Override later
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val newPassword = inputPassword.text.toString()
            val confirmPassword = inputConfirmPassword.text.toString()

            if (newPassword.isBlank() || confirmPassword.isBlank()) {
                Toast.makeText(requireContext(), "Both fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            db.collection("users")
                .document(username!!)
                .collection("basicInfo")
                .document("profile")
                .update("password", newPassword)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Password changed successfully", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Failed to change password: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Logout")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Yes") { _, _ ->
                UsernameHelper.currentUsername = ""
                navigateToLogin()
                Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteAccountDialog() {
        val inputConfirm = EditText(requireContext())
        inputConfirm.hint = "Type DELETE to confirm"

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
            .setView(inputConfirm)
            .setPositiveButton("Delete", null) // Override click later
            .setNegativeButton("Cancel", null)
            .create()
            .also { dialog ->
                dialog.show()
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val confirmText = inputConfirm.text.toString()
                    if (confirmText != "DELETE") {
                        Toast.makeText(requireContext(), "You must type DELETE to confirm", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    db.collection("users")
                        .document(username!!)
                        .delete()
                        .addOnSuccessListener {
                            Toast.makeText(requireContext(), "Account deleted.", Toast.LENGTH_SHORT).show()
                            UsernameHelper.currentUsername = ""
                            navigateToLogin()
                            dialog.dismiss()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(requireContext(), "Failed to delete account: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

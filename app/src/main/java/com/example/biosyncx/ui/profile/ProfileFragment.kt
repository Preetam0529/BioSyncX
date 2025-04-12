package com.example.biosyncx.ui.profile

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.example.biosyncx.databinding.FragmentProfileBinding
import com.example.biosyncx.UsernameHelper

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var firestoreHelper: FirestoreHelper
    private val username = UsernameHelper.currentUsername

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

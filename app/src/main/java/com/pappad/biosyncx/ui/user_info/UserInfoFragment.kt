package com.pappad.biosyncx.ui.user_info

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.pappad.biosyncx.R
import com.pappad.biosyncx.databinding.FragmentUserInfoBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.pappad.biosyncx.UsernameHelper
import com.pappad.biosyncx.api.ApiClient
import com.pappad.biosyncx.BuildConfig
import com.pappad.biosyncx.api.SharedViewModel
import androidx.fragment.app.activityViewModels
import com.pappad.biosyncx.FirestoreHelper

class UserInfoFragment : Fragment() {
    private var _binding: FragmentUserInfoBinding? = null
    private val binding get() = _binding!!
    private val username = UsernameHelper.currentUsername
    private val sharedViewModel: SharedViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardBloodPressure.setOnClickListener {
            startActivity(Intent(requireContext(), BloodPressureActivity::class.java))
        }

        binding.cardHeartRate.setOnClickListener {
            startActivity(Intent(requireContext(), HeartRateActivity::class.java))
        }

        binding.cardBloodSugar.setOnClickListener {
            startActivity(Intent(requireContext(), BloodSugarActivity::class.java))
        }

        binding.cardCholesterol.setOnClickListener {
            startActivity(Intent(requireContext(), CholesterolActivity::class.java))
        }

        binding.cardOxygenSaturation.setOnClickListener {
            startActivity(Intent(requireContext(), OxygenSaturationActivity::class.java))
        }

        binding.cardBodyTemp.setOnClickListener {
            startActivity(Intent(requireContext(), BodyTempActivity::class.java))
        }

        binding.cardSleepHours.setOnClickListener {
            startActivity(Intent(requireContext(), SleepHoursActivity::class.java))
        }

        binding.cardPhysicalActivity.setOnClickListener {
            startActivity(Intent(requireContext(), PhysicalActivityActivity::class.java))
        }

        binding.cardRI.setOnClickListener {
            startActivity(Intent(requireContext(), RespiratoryIssuesActivity::class.java))
        }

        binding.cardFD.setOnClickListener {
            startActivity(Intent(requireContext(), FatigueActivity::class.java))
        }

//        binding.predictButton.setOnClickListener {
//            val userName = username ?: "defaultUsername"
//            val apiKey = BuildConfig.API_KEY
//
//            ApiClient.fetchPrediction(userName, apiKey) { response ->
//                if (response != null) {
//                    sharedViewModel.setApiResponse(response)  // Store response here
//
//                    // Navigate to DiagnosisFragment
//                    val navView = requireActivity().findViewById<BottomNavigationView>(R.id.nav_view)
//                    navView.selectedItemId = R.id.navigation_diagnosis
//                } else {
//                    Toast.makeText(requireContext(), "Prediction failed. Please try again.", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }

        binding.predictButton.setOnClickListener {
            val userName = username ?: "defaultUsername"
            val apiKey = BuildConfig.API_KEY
            val firestoreHelper = FirestoreHelper(requireContext())

            firestoreHelper.getUserData(username.toString()) { values ->
                if (values == null) {
                    Toast.makeText(
                        requireContext(),
                        "Failed to fetch health data",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@getUserData
                }

                // Check for required non-empty fields
                val requiredKeys = listOf(
                    "bp", "hr", "bs", "cholesterol", "os", "bt", "sleep_hours", "physical_activity",
                    "fatigue", "shortbreath", "cough", "chestpain", "dizziness"
                )

                val missingFields = requiredKeys.filter { key ->
                    !values.containsKey(key) || values.getAsString(key).isNullOrBlank()
                }


            }
        }


        binding.predictButton.setOnClickListener {
            val userName = username ?: "defaultUsername"
            val apiKey = BuildConfig.API_KEY
            val firestoreHelper = FirestoreHelper(requireContext())
            binding.predictButton.isEnabled = false


            firestoreHelper.getUserData(username.toString()) { values ->
                if (values == null) {
                    Toast.makeText(
                        requireContext(),
                        "Failed to fetch health data",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@getUserData
                }

                // Check for required non-empty fields
                val requiredKeys = listOf(
                    "bp", "hr", "bs", "cholesterol", "os", "bt", "sleep_hours", "physical_activity",
                    "fatigue", "shortbreath", "cough", "chestpain", "dizziness"
                )

                val missingFields = requiredKeys.filter { key ->
                    !values.containsKey(key) || values.getAsString(key).isNullOrBlank()
                }

                // You can add a progress indicator here
                // binding.progressBar.visibility = View.VISIBLE

                if (missingFields.isEmpty()) {
                    Toast.makeText(requireContext(), "Making prediction...", Toast.LENGTH_SHORT).show()
                    ApiClient.fetchPrediction(userName, apiKey) { response ->
                        // Make sure we're on the UI thread
                        requireActivity().runOnUiThread {
                            // Hide loading state
                            binding.predictButton.isEnabled = true
                            // binding.progressBar.visibility = View.GONE

                            if (response != null) {
                                Log.d("PredictionFragment", "API call successful, setting response")
                                sharedViewModel.setApiResponse(response)

                                try {
                                    val navView = requireActivity().findViewById<BottomNavigationView>(R.id.nav_view)
                                    navView.selectedItemId = R.id.navigation_diagnosis
                                } catch (e: Exception) {
                                    Log.e("PredictionFragment", "Navigation failed", e)
                                    Toast.makeText(requireContext(), "Navigation failed: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                Log.e("PredictionFragment", "API call returned null response")
                                Toast.makeText(requireContext(), "Prediction failed. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    Toast.makeText(requireContext(),"Please fill all health details before predicting.",Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

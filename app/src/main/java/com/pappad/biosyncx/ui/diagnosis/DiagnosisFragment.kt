package com.pappad.biosyncx.ui.diagnosis

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.pappad.biosyncx.api.ApiResponse
import com.pappad.biosyncx.databinding.FragmentDiagnosisBinding
import com.pappad.biosyncx.api.SharedViewModel

class DiagnosisFragment : Fragment() {

    private var _binding: FragmentDiagnosisBinding? = null
    private val binding get() = _binding!!

    // Get shared ViewModel instance
    private val sharedViewModel: SharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiagnosisBinding.inflate(inflater, container, false)

        // Observe ApiResponse data
        sharedViewModel.apiResponse.observe(viewLifecycleOwner) { response ->
            if (response != null) {
                binding.resultTextView.text = buildTopDiseasesText(response)

                // Store diet recommendations for later use
                binding.showDiet.setOnClickListener {
                    val intent = Intent(requireContext(), ShowDietActivity::class.java)
                    intent.putParcelableArrayListExtra("diet_list",
                        ArrayList(response.Diet_Recommendation)
                    )
                    startActivity(intent)
                }
            } else {
                binding.resultTextView.text = "No prediction data available."
            }
        }
        return binding.root
    }

    private fun buildTopDiseasesText(response: ApiResponse): String {
        val sb = StringBuilder()
        sb.append("Top 3 Diseases:\n")
        response.Top_3_Diseases.forEachIndexed { index, disease ->
            sb.append("${index + 1}. ${disease.label} - Probability: ${"%.2f".format(disease.probability)}\n")
        }
        return sb.toString()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


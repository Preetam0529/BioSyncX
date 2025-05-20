//package com.pappad.biosyncx.ui.diagnosis
//
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.fragment.app.Fragment
//import androidx.lifecycle.ViewModelProvider
//import com.pappad.biosyncx.databinding.FragmentDiagnosisBinding
//
//class DiagnosisFragment : Fragment() {
//
//    private var _binding: FragmentDiagnosisBinding? = null
//
//    // This property is only valid between onCreateView and
//    // onDestroyView.
//    private val binding get() = _binding!!
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View {
//        val notificationsViewModel =
//            ViewModelProvider(this).get(DiagnosisViewModel::class.java)
//
//        _binding = FragmentDiagnosisBinding.inflate(inflater, container, false)
//        val root: View = binding.root
//
//
//        return root
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        _binding = null
//    }
//}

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
                binding.resultTextView.text = formatApiResponse(response)
            } else {
                binding.resultTextView.text = "No prediction data available."
            }
        }

        binding.showDiet.setOnClickListener {
            startActivity(Intent(requireContext(), ShowDietActivity::class.java))
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun formatApiResponse(response: ApiResponse): String {
        val sb = StringBuilder()

        sb.append("Status: ${response.status}\n\n")

        sb.append("Top 3 Diseases:\n")
        response.Top_3_Diseases.forEachIndexed { index, disease ->
            sb.append("${index + 1}. ${disease.label} - Probability: ${"%.2f".format(disease.probability)}\n")
        }

        sb.append("\nDiet Recommendations:\n")
        response.Diet_Recommendation.forEach { diet ->
            sb.append("Disease: ${diet.Disease}\n")
            diet.Eat?.let {
                sb.append("Eat: ${it.joinToString(", ")}\n")
            }
            diet.Avoid?.let {
                sb.append("Avoid: ${it.joinToString(", ")}\n")
            }
            diet.Calories?.let {
                sb.append("Calories: $it\n")
            }
            diet.Protein_g?.let {
                sb.append("Protein: $it g\n")
            }
            diet.Carbs_g?.let {
                sb.append("Carbs: $it g\n")
            }
            diet.Fats_g?.let {
                sb.append("Fats: $it g\n")
            }
            diet.message?.let {
                sb.append("Message: $it\n")
            }
            sb.append("\n")
        }

        return sb.toString()
    }
}

package com.example.biosyncx.ui.prescriptions

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biosyncx.*
import androidx.lifecycle.ViewModelProvider

class PrescriptionsFragment : Fragment() {
    private lateinit var viewModel: PrescriptionsViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PrescriptionsAdapter
    private lateinit var firestoreHelper: FirestoreHelper
    private lateinit var prefsHelper: UserPreferencesHelper

    private val PICK_IMAGE = 100

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_prescriptions, container, false)

        // Initialize FirestoreHelper
        firestoreHelper = FirestoreHelper(requireContext())

        // Initialize PreferencesHelper to get current username
        prefsHelper = UserPreferencesHelper(requireContext())
        val username = prefsHelper.getUsername() ?: ""

        // If no username is stored, show a message and return
        if (username.isEmpty()) {
            Toast.makeText(requireContext(), "Please log in first", Toast.LENGTH_LONG).show()
            // Optionally navigate to login screen
            return view
        }

        // Set up ViewModel with FirestoreHelper and username
        viewModel = ViewModelProvider(this,
            PrescriptionsViewModelFactory(firestoreHelper, username)
        ).get(PrescriptionsViewModel::class.java)

        // Set up RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewPrescriptions)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Initialize adapter with FirestoreHelper and username
        adapter = PrescriptionsAdapter(viewModel, firestoreHelper, username)
        recyclerView.adapter = adapter

        // Load prescriptions when fragment is created
        viewModel.loadPrescriptions()

        // Observe ViewModel
        viewModel.prescriptions.observe(viewLifecycleOwner) {
            adapter.submitList(it.toList()) // Update RecyclerView
        }

        view.findViewById<Button>(R.id.btnUploadPrescription).setOnClickListener {
            openGallery()
        }

        return view
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = data?.data
            imageUri?.let {
                viewModel.addPrescription(it.toString())
                Toast.makeText(requireContext(), "Prescription Added", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

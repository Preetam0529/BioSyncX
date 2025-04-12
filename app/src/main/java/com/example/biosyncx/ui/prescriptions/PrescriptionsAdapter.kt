package com.example.biosyncx.ui.prescriptions

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.biosyncx.FirestoreHelper
import com.example.biosyncx.R
import com.google.firebase.firestore.FieldValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrescriptionsAdapter(
    private val viewModel: PrescriptionsViewModel,
    private val firestoreHelper: FirestoreHelper,
    private val username: String // Add username parameter to identify the user
) : RecyclerView.Adapter<PrescriptionsAdapter.PrescriptionViewHolder>() {

    private var prescriptionList: List<String> = listOf()

    fun submitList(list: List<String>) {
        prescriptionList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrescriptionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prescription, parent, false)
        return PrescriptionViewHolder(view)
    }

    override fun onBindViewHolder(holder: PrescriptionViewHolder, position: Int) {
        val uri = prescriptionList[position]
        holder.bind(uri)

        try {
            // Generate unique image name based on timestamp
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val uniqueImageName = "prescription_$timestamp"

            // Save prescription URI to Firestore
            val prescriptionData = mapOf(
                "prescription_name" to uniqueImageName,
                "prescription_image" to uri,
                "timestamp" to FieldValue.serverTimestamp()
            )

            // Using a prescriptions subcollection for the user
            firestoreHelper.insertPrescription(username, uniqueImageName, prescriptionData)
        } catch (e: Exception) {
            Log.e("PrescriptionAdapter", "Error saving image URI to Firestore: ${e.message}")
        }

        // Handle long press for delete
        holder.itemView.setOnLongClickListener {
            showDeleteDialog(holder.itemView.context, uri)
            true
        }

        // Handle click for full-screen view
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, FullScreenImageActivity::class.java)
            intent.putExtra("image_uri", uri)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = prescriptionList.size

    private fun showDeleteDialog(context: Context, uri: String) {
        AlertDialog.Builder(context)
            .setTitle("Delete Prescription")
            .setMessage("Are you sure you want to delete this prescription?")
            .setPositiveButton("Yes") { _, _ ->
                // Remove from ViewModel
                viewModel.removePrescription(uri)

                // Delete from Firestore
                firestoreHelper.deletePrescriptionByUri(username, uri) { success ->
                    if (success) {
                        Log.d("PrescriptionsAdapter", "Prescription deleted successfully")
                    } else {
                        Log.e("PrescriptionsAdapter", "Failed to delete prescription")
                    }
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    class PrescriptionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val imageView: ImageView = view.findViewById(R.id.prescriptionImage)

        fun bind(uri: String) {
            Glide.with(imageView.context)
                .load(uri)
                .into(imageView)
        }
    }
}
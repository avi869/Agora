package com.example.agora.presentation

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageButton
import androidx.fragment.app.DialogFragment
import com.example.agora.R
import com.example.agora.model.CallType

class PreJoinDialogFragment(
    private val onCallSelected: (CallType) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(
        savedInstanceState: Bundle?
    ): Dialog {

        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_pre_join_dialog, null)

        val audioBtn =
            dialogView.findViewById<ImageButton>(
                R.id.btnAudio
            )

        val videoBtn =
            dialogView.findViewById<ImageButton>(
                R.id.btnVideo
            )

        audioBtn.setOnClickListener {

            onCallSelected(
                CallType.AUDIO
            )

            dismiss()
        }

        videoBtn.setOnClickListener {

            onCallSelected(
                CallType.VIDEO
            )

            dismiss()
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialog.setCanceledOnTouchOutside(false)

        return dialog
    }

    override fun onStart() {
        super.onStart()

        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
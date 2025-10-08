package com.sachintha.wellnessv2

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddMoodBottomSheet : BottomSheetDialogFragment() {

    private var selectedEmoji: String? = null
    private var selectedEmojiView: TextView? = null

    // Listener to send the new mood back to the MoodFragment
    var onSave: ((MoodEntry) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emojiHappy = view.findViewById<TextView>(R.id.emoji_happy)
        val emojiCalm = view.findViewById<TextView>(R.id.emoji_calm)
        val emojiNeutral = view.findViewById<TextView>(R.id.emoji_neutral)
        val emojiSad = view.findViewById<TextView>(R.id.emoji_sad)
        val emojiAnxious = view.findViewById<TextView>(R.id.emoji_anxious)
        val noteEditText = view.findViewById<EditText>(R.id.edittext_note)
        val saveButton = view.findViewById<Button>(R.id.button_save_mood)

        emojiHappy.text = "😊"
        emojiCalm.text = "😌"
        emojiNeutral.text = "😐"
        emojiSad.text = "😔"
        emojiAnxious.text = "😟"

        val emojiViews = listOf(emojiHappy, emojiCalm, emojiNeutral, emojiSad, emojiAnxious)

        emojiViews.forEach { emojiView ->
            emojiView.setOnClickListener {
                selectedEmojiView?.setBackgroundColor(Color.TRANSPARENT)
                selectedEmoji = emojiView.text.toString()
                selectedEmojiView = emojiView
                emojiView.setBackgroundColor(Color.LTGRAY)
            }
        }

        saveButton.setOnClickListener {
            if (selectedEmoji == null) {
                Toast.makeText(requireContext(), "Please select a mood", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = noteEditText.text.toString()
            val newEntry = MoodEntry(
                id = System.currentTimeMillis(),
                emoji = selectedEmoji!!,
                timestamp = System.currentTimeMillis(),
                note = note
            )

            // Send the new entry back to the MoodFragment
            onSave?.invoke(newEntry)
            // Close the bottom sheet
            dismiss()
        }
    }
}
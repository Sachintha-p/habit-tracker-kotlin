package com.sachintha.wellnessv2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodEntryAdapter(private var moodEntries: List<MoodEntry>) : RecyclerView.Adapter<MoodEntryAdapter.MoodEntryViewHolder>() {

    /**
     * Inner class to hold the views for a single row.
     */
    class MoodEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emojiTextView: TextView = itemView.findViewById(R.id.textview_emoji)
        val timestampTextView: TextView = itemView.findViewById(R.id.textview_timestamp)
        val noteTextView: TextView = itemView.findViewById(R.id.textview_note)
    }

    /**
     * Creates a new row by inflating the item_mood_entry.xml layout.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodEntryViewHolder(view)
    }

    /**
     * Populates a row with data from a MoodEntry object.
     */
    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        // Get the specific mood entry for this row
        val moodEntry = moodEntries[position]

        holder.emojiTextView.text = moodEntry.emoji

        // Format the timestamp (which is a Long) into a readable date and time string
        val sdf = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
        val date = Date(moodEntry.timestamp)
        holder.timestampTextView.text = sdf.format(date)

        // Only show the note TextView if a note exists
        if (!moodEntry.note.isNullOrBlank()) {
            holder.noteTextView.visibility = View.VISIBLE
            holder.noteTextView.text = moodEntry.note
        } else {
            holder.noteTextView.visibility = View.GONE
        }
    }

    /**
     * Returns the total number of items in the list.
     */
    override fun getItemCount(): Int {
        return moodEntries.size
    }
}
package com.sachintha.wellnessv2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(private var habits: List<Habit>) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    /**
     * This inner class holds the views for a single list item (a single row).
     */
    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewName: TextView = itemView.findViewById(R.id.textview_habit_name)
        val checkBoxCompleted: CheckBox = itemView.findViewById(R.id.checkbox_habit)
        // We will use the options button later.
    }

    /**
     * This function is called by RecyclerView when it needs to create a new row.
     * It inflates our item_habit.xml layout.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    /**
     * This function is called by RecyclerView to display the data at a specific position.
     * It takes the data from the habit object and puts it into the views in the row.
     */
    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.textViewName.text = habit.name
        holder.checkBoxCompleted.isChecked = habit.isCompleted
    }

    /**
     * This function simply returns the total number of items in our list.
     */
    override fun getItemCount(): Int {
        return habits.size
    }
}
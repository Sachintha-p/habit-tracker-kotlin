package com.sachintha.wellnessv2

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// We pass in a mutable list and a lambda function to handle clicks
class HabitAdapter(
    private var habits: MutableList<Habit>,
    private val onHabitUpdated: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewName: TextView = itemView.findViewById(R.id.textview_habit_name)
        val checkBoxCompleted: CheckBox = itemView.findViewById(R.id.checkbox_habit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.textViewName.text = habit.name
        holder.checkBoxCompleted.isChecked = habit.isCompleted

        // Apply or remove strikethrough based on completion status
        if (habit.isCompleted) {
            holder.textViewName.paintFlags = holder.textViewName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.textViewName.paintFlags = holder.textViewName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Set a listener for the checkbox
        holder.checkBoxCompleted.setOnCheckedChangeListener { _, isChecked ->
            habit.isCompleted = isChecked
            onHabitUpdated(habit) // Notify the fragment that an item was updated
            notifyItemChanged(position) // Redraw this item with the strikethrough
        }
    }

    override fun getItemCount(): Int {
        return habits.size
    }

    fun updateHabits(newHabits: List<Habit>) {
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }
}
package com.sachintha.wellnessv2

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(
    private var habits: MutableList<Habit>,
    private val listener: OnHabitActionsListener
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    // Interface to communicate actions back to the Fragment
    interface OnHabitActionsListener {
        fun onHabitChecked(habit: Habit, isChecked: Boolean)
        fun onEditHabit(habit: Habit)
        fun onDeleteHabit(habit: Habit)
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewName: TextView = itemView.findViewById(R.id.textview_habit_name)
        val checkBoxCompleted: CheckBox = itemView.findViewById(R.id.checkbox_habit)
        val optionsButton: ImageButton = itemView.findViewById(R.id.button_options)

        init {
            // Set checkbox listener once when the ViewHolder is created
            checkBoxCompleted.setOnCheckedChangeListener { _, isChecked ->
                // Make sure the position is valid
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    val habit = habits[adapterPosition]
                    // Only trigger update if the state actually changed
                    if (habit.isCompleted != isChecked) {
                        habit.isCompleted = isChecked
                        listener.onHabitChecked(habit, isChecked)
                    }
                }
            }

            // Set options button listener once
            optionsButton.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    showCustomMenu(it, habits[adapterPosition])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.textViewName.text = habit.name

        // Set the checked state without triggering the listener
        holder.checkBoxCompleted.isChecked = habit.isCompleted

        // Apply or remove the strikethrough effect based on the habit's state
        if (habit.isCompleted) {
            holder.textViewName.paintFlags = holder.textViewName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.textViewName.paintFlags = holder.textViewName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }

    override fun getItemCount(): Int = habits.size

    private fun showCustomMenu(view: View, habit: Habit) {
        val customMenuView = LayoutInflater.from(view.context)
            .inflate(R.layout.custom_habit_menu, null)

        val dialog = AlertDialog.Builder(view.context)
            .setView(customMenuView)
            .create()

        // Make the dialog background transparent so our rounded shape is visible
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val editButton = customMenuView.findViewById<TextView>(R.id.menu_edit)
        val deleteButton = customMenuView.findViewById<TextView>(R.id.menu_delete)

        editButton.setOnClickListener {
            listener.onEditHabit(habit)
            dialog.dismiss()
        }

        deleteButton.setOnClickListener {
            listener.onDeleteHabit(habit)
            dialog.dismiss()
        }

        dialog.show()
    }
}
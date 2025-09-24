package com.sachintha.wellnessv2

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitFragment : Fragment() {

    private lateinit var habitAdapter: HabitAdapter
    private val habitList = mutableListOf<Habit>()
    private val gson = Gson()

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateView: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_view_habits)
        emptyStateView = view.findViewById(R.id.empty_state_view)

        loadHabits()
        setupRecyclerView()
        setupFab(view)
        checkEmptyState()
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(habitList) { habitToUpdate ->
            // This code runs when a checkbox is clicked in the adapter
            saveHabits() // Save the updated list
        }
        recyclerView.adapter = habitAdapter
    }

    private fun setupFab(view: View) {
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add_habit)
        fab.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun checkEmptyState() {
        if (habitList.isEmpty()) {
            emptyStateView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyStateView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showAddHabitDialog() {
        val editText = EditText(requireContext())
        editText.hint = "e.g., Drink water"

        AlertDialog.Builder(requireContext())
            .setTitle("New Habit")
            .setView(editText)
            .setPositiveButton("Add") { dialog, _ ->
                val habitName = editText.text.toString()
                if (habitName.isNotBlank()) {
                    val newHabit = Habit(id = System.currentTimeMillis(), name = habitName)
                    habitList.add(newHabit)
                    saveHabits()
                    habitAdapter.notifyItemInserted(habitList.size - 1)
                    checkEmptyState() // Re-check the empty state
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    private fun saveHabits() {
        val sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        val habitsJson = gson.toJson(habitList)
        sharedPreferences.edit().putString("habits_list", habitsJson).apply()
    }

    private fun loadHabits() {
        val sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        val habitsJson = sharedPreferences.getString("habits_list", null)

        if (habitsJson != null) {
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            val savedHabits: MutableList<Habit> = gson.fromJson(habitsJson, type)
            habitList.clear()
            habitList.addAll(savedHabits)
        }
    }
}
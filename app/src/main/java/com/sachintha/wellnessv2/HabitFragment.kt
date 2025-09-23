package com.sachintha.wellnessv2

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load saved habits and set up the RecyclerView and FAB
        loadHabits()
        setupRecyclerView(view)
        setupFab(view)
    }

    private fun setupRecyclerView(view: View) {
        val recyclerViewHabits = view.findViewById<RecyclerView>(R.id.recycler_view_habits)
        // We create the adapter with our (now loaded) habitList
        habitAdapter = HabitAdapter(habitList)
        recyclerViewHabits.adapter = habitAdapter
    }

    private fun setupFab(view: View) {
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add_habit)
        fab.setOnClickListener {
            showAddHabitDialog()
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
                    // Create a new habit with a unique ID based on the current time
                    val newHabit = Habit(id = System.currentTimeMillis(), name = habitName)
                    habitList.add(newHabit)
                    saveHabits()
                    habitAdapter.notifyItemInserted(habitList.size - 1)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    private fun saveHabits() {
        // Get SharedPreferences instance
        val sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        // Convert the list to a JSON string
        val habitsJson = gson.toJson(habitList)
        // Save the JSON string
        sharedPreferences.edit().putString("habits_list", habitsJson).apply()
    }

    private fun loadHabits() {
        val sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        // Retrieve the JSON string, defaulting to null if not found
        val habitsJson = sharedPreferences.getString("habits_list", null)

        if (habitsJson != null) {
            // Define the type of the list we expect to get back from the JSON
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            // Convert the JSON string back to a list of Habit objects
            val savedHabits: MutableList<Habit> = gson.fromJson(habitsJson, type)
            // Clear the current list and add all the loaded habits
            habitList.clear()
            habitList.addAll(savedHabits)
        }
    }
}
package com.sachintha.wellnessv2

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {

    private lateinit var moodEntryAdapter: MoodEntryAdapter
    private val moodEntryList = mutableListOf<MoodEntry>()
    private val gson = Gson()
    private lateinit var moodChart: BarChart

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        moodChart = view.findViewById(R.id.mood_chart)
        loadMoodEntries()
        setupRecyclerView(view)
        setupChart()

        // Set up the new Floating Action Button
        view.findViewById<FloatingActionButton>(R.id.fab_add_mood).setOnClickListener {
            showAddMoodBottomSheet()
        }
    }

    private fun showAddMoodBottomSheet() {
        val bottomSheet = AddMoodBottomSheet()
        // Listen for when a new mood is saved from the bottom sheet
        bottomSheet.onSave = { newEntry ->
            moodEntryList.add(0, newEntry) // Add to top of list
            moodEntryList.sortByDescending { it.timestamp } // Re-sort to be safe
            saveMoodEntries()
            moodEntryAdapter.notifyItemInserted(0)
            setupChart() // Refresh the chart with the new data
        }
        bottomSheet.show(childFragmentManager, "AddMoodBottomSheet")
    }

    private fun setupRecyclerView(view: View) {
        val recyclerViewMoods = view.findViewById<RecyclerView>(R.id.recycler_view_moods)
        moodEntryList.sortByDescending { it.timestamp }
        moodEntryAdapter = MoodEntryAdapter(moodEntryList)
        recyclerViewMoods.adapter = moodEntryAdapter
    }

    // The chart, save, and load functions remain the same as before
    private fun setupChart() {
        val calendar = Calendar.getInstance()
        val sevenDaysAgo = calendar.apply { add(Calendar.DAY_OF_YEAR, -6) }.timeInMillis
        val recentEntries = moodEntryList.filter { it.timestamp >= sevenDaysAgo }

        val entriesByDay = recentEntries.groupBy {
            val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.mapValues { (_, entries) ->
            entries.map {
                when (it.emoji) {
                    "😊" -> 5f; "😌" -> 4f; "😐" -> 3f; "😔" -> 2f; "😟" -> 1f; else -> 0f
                }
            }.average().toFloat()
        }

        val barEntries = ArrayList<BarEntry>()
        val dayLabels = ArrayList<String>()
        val sdf = SimpleDateFormat("EEE", Locale.getDefault())

        for (i in 0..6) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -i) }
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            val dayTimestamp = cal.timeInMillis

            val moodScore = entriesByDay[dayTimestamp] ?: 0f
            barEntries.add(BarEntry(6f - i, moodScore))
            dayLabels.add(sdf.format(cal.time))
        }
        dayLabels.reverse()

        val barDataSet = BarDataSet(barEntries, "Weekly Mood Trend")
        barDataSet.color = ContextCompat.getColor(requireContext(), R.color.matcha_green)
        barDataSet.valueTextColor = ContextCompat.getColor(requireContext(), R.color.charcoal)
        barDataSet.valueTextSize = 12f

        moodChart.data = BarData(barDataSet)
        moodChart.description.isEnabled = false
        moodChart.legend.isEnabled = false
        moodChart.setDrawValueAboveBar(true)
        moodChart.setPinchZoom(false)
        moodChart.setDrawGridBackground(false)

        val xAxis = moodChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = IndexAxisValueFormatter(dayLabels)
        xAxis.granularity = 1f

        moodChart.axisRight.isEnabled = false
        moodChart.axisLeft.axisMinimum = 0f
        moodChart.axisLeft.axisMaximum = 5f
        moodChart.axisLeft.setDrawGridLines(false)

        moodChart.invalidate()
    }

    private fun saveMoodEntries() {
        val sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        val moodEntriesJson = gson.toJson(moodEntryList)
        sharedPreferences.edit().putString("mood_entries_list", moodEntriesJson).apply()
    }

    private fun loadMoodEntries() {
        val sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        val moodEntriesJson = sharedPreferences.getString("mood_entries_list", null)

        if (moodEntriesJson != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            val savedEntries: MutableList<MoodEntry> = gson.fromJson(moodEntriesJson, type)
            moodEntryList.clear()
            moodEntryList.addAll(savedEntries)
        }
    }
}
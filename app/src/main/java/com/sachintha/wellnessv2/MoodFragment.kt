package com.sachintha.wellnessv2

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MoodFragment : Fragment() {

    private lateinit var moodEntryAdapter: MoodEntryAdapter
    private val moodEntryList = mutableListOf<MoodEntry>()
    private val gson = Gson()
    private var selectedEmoji: String? = null
    private var selectedEmojiView: TextView? = null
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
        setupClickListeners(view)
        setupChart() // New function call
    }

    private fun setupChart() {
        // 1. Process data for the last 7 days
        val calendar = Calendar.getInstance()
        val sevenDaysAgo = calendar.apply { add(Calendar.DAY_OF_YEAR, -6) }.timeInMillis
        val recentEntries = moodEntryList.filter { it.timestamp >= sevenDaysAgo }

        // Group entries by day and calculate average mood
        val entriesByDay = recentEntries.groupBy {
            // Normalize timestamp to the start of the day
            val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.mapValues { (_, entries) ->
            // Convert emoji to a score (5=happy, 1=anxious) and average it
            entries.map {
                when (it.emoji) {
                    "😊" -> 5f
                    "😌" -> 4f
                    "😐" -> 3f
                    "😔" -> 2f
                    "😟" -> 1f
                    else -> 0f
                }
            }.average().toFloat()
        }

        // 2. Create BarEntries for the chart
        val barEntries = ArrayList<BarEntry>()
        val dayLabels = ArrayList<String>()
        val sdf = SimpleDateFormat("EEE", Locale.getDefault()) // Format for day of the week (e.g., "Mon")

        for (i in 0..6) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -i) }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val dayTimestamp = cal.timeInMillis

            val moodScore = entriesByDay[dayTimestamp] ?: 0f // Default to 0 if no entry for that day
            barEntries.add(BarEntry(6f - i, moodScore)) // Add entries from left to right (oldest to newest)
            dayLabels.add(sdf.format(cal.time))
        }
        dayLabels.reverse() // Reverse to match chart entry order

        // 3. Configure the DataSet
        val barDataSet = BarDataSet(barEntries, "Weekly Mood Trend")
        barDataSet.color = ContextCompat.getColor(requireContext(), R.color.matcha_green)
        barDataSet.valueTextColor = ContextCompat.getColor(requireContext(), R.color.charcoal)
        barDataSet.valueTextSize = 12f

        // 4. Configure the Chart
        moodChart.data = BarData(barDataSet)
        moodChart.description.isEnabled = false
        moodChart.legend.isEnabled = false
        moodChart.setDrawValueAboveBar(true)
        moodChart.setPinchZoom(false)
        moodChart.setDrawGridBackground(false)

        // Configure X-Axis (Day Labels)
        val xAxis = moodChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = IndexAxisValueFormatter(dayLabels)
        xAxis.granularity = 1f

        // Configure Y-Axis
        moodChart.axisRight.isEnabled = false
        moodChart.axisLeft.axisMinimum = 0f
        moodChart.axisLeft.axisMaximum = 5f
        moodChart.axisLeft.setDrawGridLines(false)

        // Refresh the chart
        moodChart.invalidate()
    }

    private fun setupRecyclerView(view: View) {
        val recyclerViewMoods = view.findViewById<RecyclerView>(R.id.recycler_view_moods)
        moodEntryList.sortByDescending { it.timestamp }
        moodEntryAdapter = MoodEntryAdapter(moodEntryList)
        recyclerViewMoods.adapter = moodEntryAdapter
    }

    private fun setupClickListeners(view: View) {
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

            moodEntryList.add(0, newEntry)
            saveMoodEntries()
            moodEntryAdapter.notifyItemInserted(0)
            setupChart() // Refresh chart after adding a new mood

            noteEditText.text.clear()
            selectedEmojiView?.setBackgroundColor(Color.TRANSPARENT)
            selectedEmoji = null
            selectedEmojiView = null
        }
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
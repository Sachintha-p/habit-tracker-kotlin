package com.sachintha.wellnessv2

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.materialswitch.MaterialSwitch
import java.util.concurrent.TimeUnit

class SettingsFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            val reminderSwitch = view?.findViewById<MaterialSwitch>(R.id.switch_hydration_reminder)
            if (isGranted) {
                scheduleReminder(true)
            } else {
                Toast.makeText(requireContext(), "Notification permission is required for reminders.", Toast.LENGTH_LONG).show()
                reminderSwitch?.isChecked = false
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)

        loadSettings(view)
        setupReminderListeners(view)
        setupThemeSelector(view)
        setupDataManagement(view)
    }

    private fun setupReminderListeners(view: View) {
        val reminderSwitch = view.findViewById<MaterialSwitch>(R.id.switch_hydration_reminder)
        val intervalRadioGroup = view.findViewById<RadioGroup>(R.id.radiogroup_interval)

        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            for (i in 0 until intervalRadioGroup.childCount) {
                intervalRadioGroup.getChildAt(i).isEnabled = isChecked
            }
            if (isChecked) {
                checkAndRequestPermission()
            } else {
                scheduleReminder(false)
            }
            saveSettings(view)
        }

        intervalRadioGroup.setOnCheckedChangeListener { _, _ ->
            if (reminderSwitch.isChecked) {
                scheduleReminder(true)
            }
            saveSettings(view)
        }
    }

    private fun setupThemeSelector(view: View) {
        val themeRadioGroup = view.findViewById<RadioGroup>(R.id.radiogroup_theme)
        val savedTheme = sharedPreferences.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        when (savedTheme) {
            AppCompatDelegate.MODE_NIGHT_NO -> themeRadioGroup.check(R.id.radio_light_theme)
            AppCompatDelegate.MODE_NIGHT_YES -> themeRadioGroup.check(R.id.radio_dark_theme)
            else -> themeRadioGroup.check(R.id.radio_system_theme)
        }
        themeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val newTheme = when (checkedId) {
                R.id.radio_light_theme -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.radio_dark_theme -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(newTheme)
            sharedPreferences.edit().putInt("theme_mode", newTheme).apply()
        }
    }

    private fun setupDataManagement(view: View) {
        val clearHabitsButton = view.findViewById<TextView>(R.id.button_clear_habits)
        val clearMoodsButton = view.findViewById<TextView>(R.id.button_clear_moods)

        clearHabitsButton.setOnClickListener {
            showConfirmationDialog("Clear All Habits?") {
                sharedPreferences.edit().remove("habits_list").apply()
                Toast.makeText(requireContext(), "All habits cleared", Toast.LENGTH_SHORT).show()
            }
        }

        clearMoodsButton.setOnClickListener {
            showConfirmationDialog("Clear All Moods?") {
                sharedPreferences.edit().remove("mood_entries_list").apply()
                Toast.makeText(requireContext(), "All moods cleared", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkAndRequestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> scheduleReminder(true)
                else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleReminder(true)
        }
    }

    private fun scheduleReminder(enable: Boolean) {
        val workManager = WorkManager.getInstance(requireContext())
        val periodicWorkTag = "hydration_reminder_work_periodic" // Tag for hourly work
        val testWorkTag = "hydration_reminder_work_test"         // Tag for seconds/minutes work

        // Always cancel ALL previous reminders when a setting is changed
        workManager.cancelUniqueWork(periodicWorkTag)
        workManager.cancelAllWorkByTag(testWorkTag)

        if (enable) {
            val intervalRadioGroup = view?.findViewById<RadioGroup>(R.id.radiogroup_interval)
            val checkedId = intervalRadioGroup?.checkedRadioButtonId

            when (checkedId) {
                R.id.radio_1_hour, R.id.radio_2_hours -> {
                    val repeatInterval = if (checkedId == R.id.radio_1_hour) 1L else 2L
                    sharedPreferences.edit().remove("test_interval_seconds").apply() // Clear test interval

                    val periodicWorkRequest = PeriodicWorkRequestBuilder<HydrationWorker>(repeatInterval, TimeUnit.HOURS).build()
                    workManager.enqueueUniquePeriodicWork(periodicWorkTag, ExistingPeriodicWorkPolicy.REPLACE, periodicWorkRequest)
                    Toast.makeText(requireContext(), "Repeating reminder set for every $repeatInterval hour(s).", Toast.LENGTH_SHORT).show()
                }

                R.id.radio_15_seconds, R.id.radio_1_minute -> {
                    val delaySeconds = if (checkedId == R.id.radio_15_seconds) 15L else 60L
                    // Save the selected test interval so the worker knows how often to repeat
                    sharedPreferences.edit().putLong("test_interval_seconds", delaySeconds).apply()

                    val oneTimeWorkRequest = OneTimeWorkRequestBuilder<HydrationWorker>()
                        .setInitialDelay(delaySeconds, TimeUnit.SECONDS) // Start the first one after a delay
                        .addTag(testWorkTag)
                        .build()
                    workManager.enqueue(oneTimeWorkRequest)
                    Toast.makeText(requireContext(), "Repeating test reminder set for every $delaySeconds seconds.", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Reminders disabled.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveSettings(view: View) {
        val reminderSwitch = view.findViewById<MaterialSwitch>(R.id.switch_hydration_reminder)
        val intervalRadioGroup = view.findViewById<RadioGroup>(R.id.radiogroup_interval)

        with(sharedPreferences.edit()) {
            putBoolean("reminder_enabled", reminderSwitch.isChecked)
            putInt("reminder_interval_id", intervalRadioGroup.checkedRadioButtonId)
            apply()
        }
    }

    private fun loadSettings(view: View) {
        val reminderSwitch = view.findViewById<MaterialSwitch>(R.id.switch_hydration_reminder)
        val intervalRadioGroup = view.findViewById<RadioGroup>(R.id.radiogroup_interval)
        val isReminderEnabled = sharedPreferences.getBoolean("reminder_enabled", false)
        val intervalId = sharedPreferences.getInt("reminder_interval_id", R.id.radio_1_hour)
        reminderSwitch.isChecked = isReminderEnabled
        intervalRadioGroup.check(intervalId)
        for (i in 0 until intervalRadioGroup.childCount) {
            intervalRadioGroup.getChildAt(i).isEnabled = isReminderEnabled
        }

        val themeRadioGroup = view.findViewById<RadioGroup>(R.id.radiogroup_theme)
        val savedTheme = sharedPreferences.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        when (savedTheme) {
            AppCompatDelegate.MODE_NIGHT_NO -> themeRadioGroup.check(R.id.radio_light_theme)
            AppCompatDelegate.MODE_NIGHT_YES -> themeRadioGroup.check(R.id.radio_dark_theme)
            else -> themeRadioGroup.check(R.id.radio_system_theme)
        }
    }

    private fun showConfirmationDialog(title: String, onConfirm: () -> Unit) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage("This action cannot be undone.")
            .setPositiveButton("Confirm") { _, _ -> onConfirm() }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
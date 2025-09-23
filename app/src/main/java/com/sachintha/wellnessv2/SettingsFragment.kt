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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.materialswitch.MaterialSwitch
import java.util.concurrent.TimeUnit

class SettingsFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var reminderSwitch: MaterialSwitch
    private lateinit var intervalRadioGroup: RadioGroup

    // Launcher for the notification permission request
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission is granted. Schedule the reminder if the switch is on.
                scheduleReminder(true)
            } else {
                // Permission denied. Uncheck the switch and inform the user.
                Toast.makeText(requireContext(), "Notification permission is required for reminders.", Toast.LENGTH_LONG).show()
                reminderSwitch.isChecked = false
                saveSettings()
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

        // Initialize SharedPreferences and UI components
        sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        reminderSwitch = view.findViewById(R.id.switch_hydration_reminder)
        intervalRadioGroup = view.findViewById(R.id.radiogroup_interval)

        loadSettings()
        setupListeners()
    }

    private fun setupListeners() {
        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // If the switch is turned on, check for permission
                checkAndRequestPermission()
            } else {
                // If the switch is turned off, cancel the reminder
                scheduleReminder(false)
            }
            // Save the new state of the switch and radio buttons
            saveSettings()
        }

        intervalRadioGroup.setOnCheckedChangeListener { _, _ ->
            // If the interval changes, reschedule the reminder (if it's on)
            if (reminderSwitch.isChecked) {
                scheduleReminder(true)
            }
            saveSettings()
        }
    }

    private fun checkAndRequestPermission() {
        // Notification permission is only required for Android 13 (API 33) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission is already granted
                    scheduleReminder(true)
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Explain to the user why the permission is needed (optional)
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    // Directly ask for the permission
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // For older Android versions, no permission is needed
            scheduleReminder(true)
        }
    }

    private fun scheduleReminder(enable: Boolean) {
        val workManager = WorkManager.getInstance(requireContext())
        val workTag = "hydration_reminder_work"

        if (enable) {
            val selectedInterval = getSelectedInterval()
            val periodicWorkRequest = PeriodicWorkRequestBuilder<HydrationWorker>(
                selectedInterval, TimeUnit.HOURS
            ).build()

            // Schedule the work, replacing any existing work with the same tag
            workManager.enqueueUniquePeriodicWork(
                workTag,
                ExistingPeriodicWorkPolicy.REPLACE,
                periodicWorkRequest
            )
            Toast.makeText(requireContext(), "Reminders enabled for every $selectedInterval hour(s).", Toast.LENGTH_SHORT).show()
        } else {
            // Cancel the work
            workManager.cancelUniqueWork(workTag)
            Toast.makeText(requireContext(), "Reminders disabled.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getSelectedInterval(): Long {
        return when (intervalRadioGroup.checkedRadioButtonId) {
            R.id.radio_1_hour -> 1
            R.id.radio_2_hours -> 2
            R.id.radio_4_hours -> 4
            else -> 1 // Default to 1 hour
        }
    }

    private fun saveSettings() {
        with(sharedPreferences.edit()) {
            putBoolean("reminder_enabled", reminderSwitch.isChecked)
            putInt("reminder_interval_id", intervalRadioGroup.checkedRadioButtonId)
            apply()
        }
    }

    private fun loadSettings() {
        val isEnabled = sharedPreferences.getBoolean("reminder_enabled", false)
        val intervalId = sharedPreferences.getInt("reminder_interval_id", R.id.radio_1_hour)

        reminderSwitch.isChecked = isEnabled
        intervalRadioGroup.check(intervalId)

        // Disable radio buttons if the switch is off
        for (i in 0 until intervalRadioGroup.childCount) {
            (intervalRadioGroup.getChildAt(i) as RadioButton).isEnabled = isEnabled
        }
    }
}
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
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.materialswitch.MaterialSwitch
import java.util.concurrent.TimeUnit

class SettingsFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var reminderSwitch: MaterialSwitch
    private lateinit var intervalRadioGroup: RadioGroup

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                scheduleReminder(true)
            } else {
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

        sharedPreferences = requireActivity().getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        reminderSwitch = view.findViewById(R.id.switch_hydration_reminder)
        intervalRadioGroup = view.findViewById(R.id.radiogroup_interval)

        loadSettings()
        setupListeners()
    }

    private fun setupListeners() {
        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            for (i in 0 until intervalRadioGroup.childCount) {
                (intervalRadioGroup.getChildAt(i) as RadioButton).isEnabled = isChecked
            }

            if (isChecked) {
                checkAndRequestPermission()
            } else {
                scheduleReminder(false)
            }
            saveSettings()
        }

        intervalRadioGroup.setOnCheckedChangeListener { _, _ ->
            if (reminderSwitch.isChecked) {
                scheduleReminder(true)
            }
            saveSettings()
        }
    }

    private fun checkAndRequestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    scheduleReminder(true)
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            scheduleReminder(true)
        }
    }

    private fun scheduleReminder(enable: Boolean) {
        val workManager = WorkManager.getInstance(requireContext())
        val workTag = "hydration_reminder_work"

        if (enable) {
            // --- TEMPORARY TEST CODE ---
            // This creates a one-time request that will run after 10 seconds.
            val oneTimeWorkRequest = OneTimeWorkRequestBuilder<HydrationWorker>()
                .setInitialDelay(10, TimeUnit.SECONDS)
                .build()

            workManager.enqueue(oneTimeWorkRequest)
            Toast.makeText(requireContext(), "Notification test scheduled in 10 seconds.", Toast.LENGTH_SHORT).show()
            // -------------------------
        } else {
            // This will cancel both periodic and one-time work requests.
            workManager.cancelAllWork()
            Toast.makeText(requireContext(), "Reminders disabled.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getSelectedInterval(): Long {
        return when (intervalRadioGroup.checkedRadioButtonId) {
            R.id.radio_1_hour -> 1
            R.id.radio_2_hours -> 2
            R.id.radio_4_hours -> 4
            else -> 1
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

        for (i in 0 until intervalRadioGroup.childCount) {
            (intervalRadioGroup.getChildAt(i) as RadioButton).isEnabled = isEnabled
        }
    }
}
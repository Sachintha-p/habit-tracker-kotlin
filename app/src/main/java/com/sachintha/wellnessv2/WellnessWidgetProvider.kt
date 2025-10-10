package com.sachintha.wellnessv2

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WellnessWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val sharedPreferences = context.getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val habitsJson = sharedPreferences.getString("habits_list", null)
        val habits: List<Habit> = if (habitsJson != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(habitsJson, type)
        } else {
            emptyList()
        }

        val completedCount = habits.count { it.isCompleted }
        val totalCount = habits.size
        val percentage = if (totalCount > 0) {
            (completedCount * 100 / totalCount)
        } else {
            0
        }

        val views = RemoteViews(context.packageName, R.layout.wellness_widget)
        views.setTextViewText(R.id.widget_textview_percentage, "$percentage%")

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
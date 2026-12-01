package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val goal = UserPreferencesDataStore(appContext).studyGoalFlow.first()
                if (goal.reminderEnabled) {
                    StudyReminderScheduler.showStudyReminderNotification(
                        context = appContext,
                        withSound = goal.reminderSoundEnabled,
                        dailyTargetMinutes = goal.dailyTargetMinutes,
                        todayStudySeconds = goal.todayStudySeconds,
                        isTest = false
                    )
                    StudyReminderScheduler.scheduleDailyReminder(
                        context = appContext,
                        enabled = true,
                        hour = goal.reminderHour,
                        minute = goal.reminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

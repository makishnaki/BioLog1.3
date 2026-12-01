package com.diary.biolog13.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.diary.biolog13.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medId = intent.getIntExtra(NotificationHelper.EXTRA_MED_ID, -1)
        if (medId == -1) return

        if (intent.action == NotificationHelper.ACTION_TAKE_MED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = AppDatabase.getDatabase(context).healthDao()
                    val today = LocalDate.now().toString()
                    dao.markMedicationAsTaken(medId, today)
                    NotificationManagerCompat.from(context).cancel(medId)
                } finally {
                    pendingResult.finish()
                }
            }
        } else {
            val medName = intent.getStringExtra(NotificationHelper.EXTRA_MED_NAME) ?: "Препарат"
            val medDosage = intent.getStringExtra(NotificationHelper.EXTRA_MED_DOSAGE) ?: ""
            val hour = intent.getIntExtra(NotificationHelper.EXTRA_MED_HOUR, -1)
            val minute = intent.getIntExtra(NotificationHelper.EXTRA_MED_MINUTE, -1)

            NotificationHelper.showMedicationNotification(context, medId, medName, medDosage)

            if (hour != -1 && minute != -1) {
                NotificationHelper.scheduleMedicationAlarm(context, medId, medName, medDosage, hour, minute)
            }
        }
    }
}

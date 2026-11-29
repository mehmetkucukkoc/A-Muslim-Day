sed -i '192i\
                // Schedule Kaza and Fasting Debt Reminders\
                val kazaRecord = db.worshipDao().getKazaRecord().firstOrNull() ?: com.example.data.local.KazaEntity()\
                val totalPrayerDebt = kazaRecord.fajrCount + kazaRecord.dhuhrCount + kazaRecord.asrCount + kazaRecord.maghribCount + kazaRecord.ishaCount + kazaRecord.witrCount\
                val fastingDebt = kazaRecord.fastingCount\
                if (totalPrayerDebt > 0) {\
                    scheduleKazaReminder(context, alarmManager, now)\
                } else {\
                    cancelKazaReminder(context, alarmManager)\
                }\
                if (fastingDebt > 0) {\
                    scheduleFastingReminder(context, alarmManager, now)\
                } else {\
                    cancelFastingReminder(context, alarmManager)\
                }' app/src/main/java/com/example/util/PrayerAlarmScheduler.kt

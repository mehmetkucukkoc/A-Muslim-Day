sed -i 's/repository.updateKaza(kaza)/repository.updateKaza(kaza)\n            PrayerAlarmScheduler.scheduleAllAlarms(getApplication())/g' app/src/main/java/com/example/ui/WorshipViewModel.kt

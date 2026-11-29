sed -i 's/private fun updateNotification()/    @android.annotation.SuppressLint("NewApi")\n    private fun updateNotification()/g' app/src/main/java/com/example/service/QuranAudioService.kt

sed -i 's/val notification = Notification.Builder(this, CHANNEL_ID)/val notification = androidx.core.app.NotificationCompat.Builder(this, CHANNEL_ID)/g' app/src/main/java/com/example/service/QuranAudioService.kt

sed -i 's/audioManager?.playSoundEffect(SoundEffectConstants.CLICK, 1.0f)/audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 1.0f)/g' app/src/main/java/com/example/ui/components/InteractiveTasbihModal.kt

sed -i 's/<View/<FrameLayout/g' app/src/main/res/layout/prayer_times_widget_layout.xml
sed -i 's/<\/View>/<\/FrameLayout>/g' app/src/main/res/layout/prayer_times_widget_layout.xml

sed -i 's/                fetchExactTimes(city)/        fetchExactTimes(city)/g' app/src/main/java/com/example/ui/WorshipViewModel.kt


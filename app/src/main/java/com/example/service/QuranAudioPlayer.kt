package com.example.service

import com.example.util.QuranQari
import kotlinx.coroutines.flow.MutableStateFlow

object QuranAudioPlayer {
    val isPlaying = MutableStateFlow(false)
    val isLoading = MutableStateFlow(false)
    val currentSurah = MutableStateFlow<Int?>(null)
    val currentVerse = MutableStateFlow<Int?>(null)
    val qari = MutableStateFlow(QuranQari.ALAFASY)
    
    var playAction: ((Int, Int) -> Unit)? = null
    var pauseAction: (() -> Unit)? = null
    var resumeAction: (() -> Unit)? = null
    var stopAction: (() -> Unit)? = null
    var nextAction: (() -> Unit)? = null
    var prevAction: (() -> Unit)? = null
}

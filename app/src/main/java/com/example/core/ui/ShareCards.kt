package com.example.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.components.ShareCardDialog

/**
 * One place that opens the designed share card (theme picker, image or text) for anything in the app:
 * verse and hadith of the day, the names of Allah, the hadith collection, Cevşen.
 */
object ShareCards {
    data class Request(val title: String, val arabic: String?, val body: String, val source: String)

    var pending by mutableStateOf<Request?>(null)
        private set

    fun show(title: String, arabic: String?, body: String?, source: String) {
        pending = Request(title, arabic?.takeIf { it.isNotBlank() }, body.orEmpty(), source)
    }

    fun dismiss() { pending = null }
}

@Composable
fun ShareCardHost() {
    val r = ShareCards.pending ?: return
    ShareCardDialog(
        content = r.body,
        title = r.title,
        source = r.source,
        arabicText = r.arabic,
        onDismiss = { ShareCards.dismiss() }
    )
}

package com.example.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.content.Hadith
import com.example.core.content.Verse

private val IntroBrush = Brush.verticalGradient(listOf(Color(0xFF0B1226), Color(0xFF14204A), Color(0xFF2B3A6E)))
private const val AUTO_CONTINUE_MS = 9000

/**
 * The opening screen: the app's name, then the verse and hadith of the day in the app's language
 * (the phone's, unless another was chosen). It moves on by itself; touching it stops the timer so
 * the reader can finish.
 */
@Composable
fun IntroScreen(verse: Verse?, hadith: Hadith?, onContinue: () -> Unit) {
    val progress = remember { Animatable(0f) }
    var reading by remember { mutableStateOf(false) }
    LaunchedEffect(reading) {
        if (!reading) {
            progress.animateTo(1f, tween(AUTO_CONTINUE_MS, easing = LinearEasing))
            onContinue()
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(IntroBrush)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    reading = true
                }
            }
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp),
        ) {
            Spacer(Modifier.height(28.dp))
            Text(
                stringResource(R.string.intro_app_name),
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "﷽",
                fontSize = 26.sp,
                color = Sky.Sun,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 18.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                verse?.let { v ->
                    IntroCard(
                        label = stringResource(R.string.verse_of_day),
                        arabic = v.arabic,
                        text = v.translation,
                        reference = stringResource(R.string.src_quran, "${v.surahName} ${v.ref.key}")
                    )
                }
                hadith?.takeIf { it.arabic != null || it.translation != null }?.let { h ->
                    IntroCard(
                        label = stringResource(R.string.hadith_of_day),
                        arabic = h.arabic,
                        text = h.translation,
                        reference = stringResource(R.string.src_bukhari, h.ref.number)
                    )
                }
            }
            if (!reading) {
                LinearProgressIndicator(
                    progress = { progress.value },
                    color = Sky.Sun,
                    trackColor = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth().height(2.dp)
                )
                Spacer(Modifier.height(10.dp))
            }
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Sky.DeepInk),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(stringResource(R.string.intro_continue), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun IntroCard(label: String, arabic: String?, text: String?, reference: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White.copy(alpha = 0.07f), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(label.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = Sky.Sun)
            if (!arabic.isNullOrBlank()) {
                Text(
                    arabic,
                    style = ArabicStyle,
                    fontSize = 22.sp,
                    lineHeight = 40.sp,
                    color = Color.White,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (!text.isNullOrBlank()) {
                Text(text, fontSize = 15.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.86f), maxLines = 8, overflow = TextOverflow.Ellipsis)
            }
            Text(reference, fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f))
        }
    }
}

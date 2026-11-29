package com.example.core.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified

/**
 * One line of text that shrinks a little when it does not fit, instead of being cut off at once.
 * Used for short labels in tight places (header titles, chips, tabs) so they stay readable when the
 * user picks a large text size. Below [minScale] it falls back to an ellipsis.
 */
@Composable
fun FitLineText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    minScale: Float = 0.72f
) {
    var scale by remember(text, fontSize) { mutableFloatStateOf(1f) }
    var ready by remember(text, fontSize) { mutableStateOf(false) }
    Text(
        text = text,
        modifier = modifier.drawWithContent { if (ready) drawContent() },
        color = color,
        fontSize = fontSize * scale,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = if (letterSpacing.isSpecified) letterSpacing * scale else letterSpacing,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { r ->
            val tooLong = r.didOverflowWidth || r.isLineEllipsized(0)
            if (tooLong && scale > minScale) {
                scale = (scale - 0.06f).coerceAtLeast(minScale)
            } else {
                ready = true
            }
        }
    )
}

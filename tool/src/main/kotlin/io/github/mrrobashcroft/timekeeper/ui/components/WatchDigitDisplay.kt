package io.github.mrrobashcroft.timekeeper.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import java.util.Locale

@Composable
fun WatchDigitDisplay(
    millis: Long,
    showHundredths: Boolean = true,
    label: String? = null,
    modifier: Modifier = Modifier
) {
    val totalSec = millis / 1000
    val hours = totalSec / 3600
    val minutes = (totalSec % 3600) / 60
    val seconds = totalSec % 60
    val hundredths = (millis % 1000) / 10

    val timeString = when {
        hours > 0 && showHundredths -> String.format(Locale.US, "%02d:%02d:%02d.%02d", hours, minutes, seconds, hundredths)
        hours > 0 -> String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        showHundredths -> String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, hundredths)
        else -> String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        label?.let {
            LightText(
                text = it,
                variant = LightTextVariant.Detail,
                lighten = true,
                align = TextAlign.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        LightText(
            text = timeString,
            variant = if (hours > 0) LightTextVariant.Subtitle else LightTextVariant.Title,
            monospace = true,
            align = TextAlign.Center
        )
    }
}

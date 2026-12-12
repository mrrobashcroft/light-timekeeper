package io.github.mrrobashcroft.timekeeper.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import io.github.mrrobashcroft.timekeeper.data.model.WatchMode

@Composable
fun ModeHeader(
    mode: WatchMode,
    hourlyChimeEnabled: Boolean = false,
    subStatus: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LightText(
            text = mode.title,
            variant = LightTextVariant.Subheading
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hourlyChimeEnabled) {
                LightText(
                    text = "SIG",
                    variant = LightTextVariant.Micro,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            subStatus?.let {
                LightText(
                    text = it,
                    variant = LightTextVariant.Detail,
                    lighten = true
                )
            }
        }
    }
}

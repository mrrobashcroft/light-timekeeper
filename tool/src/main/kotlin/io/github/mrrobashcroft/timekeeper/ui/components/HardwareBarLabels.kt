package io.github.mrrobashcroft.timekeeper.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar

@Composable
fun HardwareBarLabels(
    leftLabel: String = "MODE",
    onLeftClick: () -> Unit,
    centerLabel: String = "START",
    onCenterClick: () -> Unit,
    rightLabel: String = "LAP",
    onRightClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LightBottomBar(
        modifier = modifier,
        items = listOf(
            LightBarButton.Text(text = leftLabel, onClick = onLeftClick),
            LightBarButton.Text(text = centerLabel, onClick = onCenterClick),
            LightBarButton.Text(text = rightLabel, onClick = onRightClick)
        )
    )
}

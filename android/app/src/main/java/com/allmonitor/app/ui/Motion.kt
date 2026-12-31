package com.allmonitor.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** Muncul bertahap (naik sambil memudar) satu kali; tidak diulang saat digulir. */
fun Modifier.entrance(order: Int): Modifier = composed {
    var shown by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (shown) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!shown) {
            progress.animateTo(
                1f,
                tween(
                    durationMillis = 320,
                    delayMillis = order.coerceAtMost(8) * 45,
                    easing = FastOutSlowInEasing
                )
            )
            shown = true
        }
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 18.dp.toPx()
    }
}

/** Transisi ringan saat berpindah layar, tanpa menahan WebView lama di layar. */
@Composable
fun ScreenEntrance(fromRight: Boolean, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = 0.3f + 0.7f * progress.value
                if (fromRight) {
                    translationX = (1f - progress.value) * size.width * 0.08f
                } else {
                    val s = 0.97f + 0.03f * progress.value
                    scaleX = s
                    scaleY = s
                }
            }
    ) { content() }
}

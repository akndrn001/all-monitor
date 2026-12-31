package com.allmonitor.app.ui

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

internal const val ROW_KEY_PREFIX = "account_row_"

/** Status seret-untuk-mengurutkan pada baris akun di dalam LazyColumn. */
internal class ReorderState(private val listState: LazyListState) {
    var draggingId by mutableStateOf<String?>(null)
        private set
    var offsetY by mutableFloatStateOf(0f)
        private set
    private var liveOrder by mutableStateOf<List<String>?>(null)

    var sourceIds: List<String> = emptyList()
    var onCommit: (List<String>) -> Unit = {}
    val order: List<String> get() = liveOrder ?: sourceIds

    fun start(id: String) {
        draggingId = id
        offsetY = 0f
        liveOrder = sourceIds
    }

    /** Geser baris; true kalau ia bertukar tempat dengan tetangganya. */
    fun drag(delta: Float): Boolean {
        offsetY += delta
        return swapIfNeeded()
    }

    fun swapIfNeeded(): Boolean {
        val id = draggingId ?: return false
        val current = liveOrder ?: return false
        val visible = listState.layoutInfo.visibleItemsInfo
        val me = visible.firstOrNull { it.key == ROW_KEY_PREFIX + id } ?: return false
        val from = current.indexOf(id)
        if (from < 0) return false
        val to = if (offsetY > 0) from + 1 else from - 1
        val otherId = current.getOrNull(to) ?: return false
        val other = visible.firstOrNull { it.key == ROW_KEY_PREFIX + otherId } ?: return false
        // Daftar belum ditata ulang sejak pertukaran sebelumnya
        if ((to > from) != (other.index > me.index)) return false

        val center = me.offset + offsetY + me.size / 2f
        val otherCenter = other.offset + other.size / 2f
        val passed = if (to > from) center > otherCenter else center < otherCenter
        if (!passed) return false

        // Jarak pindah slot baris yang diseret, supaya ia tetap menempel di jari
        val moved = if (to > from) {
            (other.offset + other.size) - (me.offset + me.size)
        } else {
            other.offset - me.offset
        }
        // Cegah daftar ikut tergulir saat baris teratas yang terlihat ikut bertukar
        val firstIndex = listState.firstVisibleItemIndex
        if (me.index == firstIndex || other.index == firstIndex) {
            listState.requestScrollToItem(firstIndex, listState.firstVisibleItemScrollOffset)
        }
        liveOrder = current.toMutableList().apply { add(to, removeAt(from)) }
        offsetY -= moved
        return true
    }

    /** Kecepatan gulir otomatis saat baris dibawa ke tepi atas/bawah layar. */
    fun edgeScroll(edge: Float, bottomInset: Float, speed: Float): Float {
        val id = draggingId ?: return 0f
        val info = listState.layoutInfo
        val me = info.visibleItemsInfo.firstOrNull { it.key == ROW_KEY_PREFIX + id } ?: return 0f
        val top = me.offset + offsetY
        val bottom = top + me.size
        return when {
            offsetY > 0 && bottom > info.viewportEndOffset - bottomInset - edge -> speed
            offsetY < 0 && top < info.viewportStartOffset + edge -> -speed
            else -> 0f
        }
    }

    fun scrolled(consumed: Float) {
        offsetY += consumed
        swapIfNeeded()
    }

    fun end() {
        val result = liveOrder
        if (draggingId != null && result != null && result != sourceIds) {
            sourceIds = result
            onCommit(result)
        }
        draggingId = null
        offsetY = 0f
        liveOrder = null
    }
}

@Composable
internal fun rememberReorderState(
    listState: LazyListState,
    ids: List<String>,
    onCommit: (List<String>) -> Unit
): ReorderState {
    val state = remember(listState) { ReorderState(listState) }
    val latestCommit by rememberUpdatedState(onCommit)
    state.sourceIds = ids
    state.onCommit = { latestCommit(it) }

    val density = LocalDensity.current
    LaunchedEffect(state.draggingId) {
        if (state.draggingId == null) return@LaunchedEffect
        val edge = with(density) { 24.dp.toPx() }
        val bottomInset = with(density) { 96.dp.toPx() }
        val speed = with(density) { 7.dp.toPx() }
        while (true) {
            withFrameNanos { }
            val step = state.edgeScroll(edge, bottomInset, speed)
            if (step != 0f) state.scrolled(listState.scrollBy(step))
        }
    }
    return state
}

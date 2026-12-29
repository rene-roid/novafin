package xyz.yuuki.novafin.ui

import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.page.GlassEmptyState
import xyz.yuuki.glass.page.GlassSection
import xyz.yuuki.novafin.ui.glass.isGlass
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import xyz.yuuki.novafin.ui.glass.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.offline.Download
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.DownloadInfo
import xyz.yuuki.novafin.Item

@Composable
fun DownloadsScreen() {
    val dl = App.it.downloads
    val items by dl.items.collectAsStateWithLifecycle()
    val states by dl.states.collectAsStateWithLifecycle()
    val play = rememberPlay()
    var paused by remember { mutableStateOf(false) }
    val (mine, foreign) = items.values.partition(dl::mine)
    val (episodes, movies) = mine.partition { it.isEpisode }
    val shows = episodes.groupBy { it.seriesName ?: "" }.toSortedMap()
    val active = mine.count { i -> states[i.id]?.let { !it.done && it.state != Download.STATE_FAILED } == true }

    Page("Downloads", actions = { HeaderActions() }, top = { Header("Downloads") }) {
        item {
            Row(Modifier.margins(), verticalAlignment = Alignment.CenterVertically) {
                Text("${formatBytes(dl.bytesUsed())} used · ${formatBytes(dl.freeBytes())} free", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                if (active > 0) TextButton({
                    paused = !paused
                    if (paused) dl.pause() else dl.resume()
                }) { Text(if (paused) "Resume all" else "Pause all") }
            }
        }
        if (mine.isEmpty()) item {
            val how = "Downloaded movies and episodes show up here and play without a connection."
            if (isGlass) GlassEmptyState("No downloads", message = how, icon = GlassIcons.Downloaded) else Empty(how)
        }
        if (movies.isNotEmpty()) item { Heading("Movies") }
        items(movies.sortedBy { it.name }, key = { it.id }) { DownloadRow(it, states[it.id], { play(it, null, null, null) }) { dl.remove(it.id) } }
        for ((show, eps) in shows) {
            item(key = "show-$show") { Heading(show) }
            items(eps.sortedWith(compareBy({ it.parentIndex ?: 0 }, { it.index ?: 0 })), key = { it.id }) {
                DownloadRow(it, states[it.id], { play(it, null, null, null) }) { dl.remove(it.id) }
            }
        }
        if (foreign.isNotEmpty()) item {
            Text(
                if (foreign.size == 1) "1 download from another account" else "${foreign.size} downloads from other accounts",
                Modifier.margins().padding(vertical = 16.dp), style = MaterialTheme.typography.bodySmall, color = Sub,
            )
        }
    }
}

@Composable
private fun Heading(title: String) = if (isGlass) GlassSection(title) else Text(title, Modifier.padding(16.dp, 16.dp, 16.dp, 4.dp), style = MaterialTheme.typography.titleLarge)

@Composable
private fun DownloadRow(item: Item, state: DownloadInfo?, onPlay: () -> Unit, onDelete: () -> Unit) {
    val done = state?.done == true
    Row(
        Modifier.wideRow(onPlay, enabled = done, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(128.dp).aspectRatio(16f / 9).clip(RoundedCornerShape(8.dp))) {
            Picture(item.thumb ?: item.poster, 128.dp, Modifier.fillMaxSize())
            if (done) Icon(Icons.Rounded.PlayArrow, null, Modifier.align(Alignment.Center), tint = Color.White)
            ProgressLine(item, Modifier.align(Alignment.BottomCenter))
        }
        Column(Modifier.weight(1f)) {
            Text(if (item.isEpisode) "${item.episodeLabel} · ${item.name}" else item.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val dl = item.json.optJSONObject("Download")
            val what = if (dl?.optBoolean("original") == true) "Original" else xyz.yuuki.novafin.Quality.of(dl?.optString("quality")).label
            Text(
                when {
                    state == null -> "Waiting"
                    done -> "$what · ${formatBytes(state.bytes)}"
                    state.state == Download.STATE_FAILED -> "Failed, tap delete and try again"
                    state.state == Download.STATE_QUEUED -> "Queued"
                    state.state == Download.STATE_STOPPED -> "Paused"
                    else -> "$what · ${state.percent.toInt().coerceAtLeast(0)} % · ${formatBytes(state.bytes)}"
                },
                style = MaterialTheme.typography.bodySmall,
            )
            if (state != null && !done && state.state == Download.STATE_DOWNLOADING) {
                LinearProgressIndicator({ state.percent / 100f }, Modifier.fillMaxWidth().padding(top = 4.dp), color = Glow)
            }
        }
        IconButton(onDelete) { if (isGlass) Icon(GlassIcons.Trash, "Delete ${item.name}", Modifier.size(20.dp), tint = Sub) else Icon(Icons.Rounded.Delete, "Delete") }
    }
}

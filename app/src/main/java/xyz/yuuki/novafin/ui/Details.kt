package xyz.yuuki.novafin.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import xyz.yuuki.glass.controls.GlassButton
import xyz.yuuki.glass.controls.GlassButtonKind
import xyz.yuuki.glass.controls.GlassProgressBar
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.material.Dim
import xyz.yuuki.glass.material.tap
import xyz.yuuki.glass.overlay.GlassMenuButton
import xyz.yuuki.glass.overlay.GlassMenuItem
import xyz.yuuki.glass.page.GlassBarHeight
import xyz.yuuki.glass.page.GlassCard
import xyz.yuuki.glass.page.GlassCarousel
import xyz.yuuki.glass.page.GlassChoiceRow
import xyz.yuuki.glass.page.GlassPage
import xyz.yuuki.glass.page.GlassPlaceholderRow
import xyz.yuuki.glass.page.GlassSection
import xyz.yuuki.glass.page.GlassSwitchRow
import xyz.yuuki.glass.page.LocalEdges
import xyz.yuuki.glass.page.PageMargin
import xyz.yuuki.glass.page.inPage
import xyz.yuuki.glass.page.isShort
import xyz.yuuki.glass.page.pageWidth
import xyz.yuuki.glass.theme.GlassTheme
import xyz.yuuki.novafin.DownloadInfo
import xyz.yuuki.novafin.ui.glass.isGlass
import xyz.yuuki.novafin.ui.glass.Chip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import android.content.Intent
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalContext
import xyz.yuuki.novafin.AddressKind
import xyz.yuuki.novafin.addressKind
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeUp
import xyz.yuuki.novafin.ui.glass.AlertDialog
import xyz.yuuki.novafin.ui.glass.Checkbox
import xyz.yuuki.novafin.ui.glass.CircularProgressIndicator
import xyz.yuuki.novafin.ui.glass.DropdownMenu
import xyz.yuuki.novafin.ui.glass.DropdownMenuItem
import xyz.yuuki.novafin.ui.glass.FilledTonalIconButton
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import androidx.compose.material3.MaterialTheme
import xyz.yuuki.novafin.ui.glass.OutlinedButton
import xyz.yuuki.novafin.ui.glass.RadioButton
import androidx.compose.material3.Text
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.Item
import xyz.yuuki.novafin.Playback
import xyz.yuuki.novafin.Quality
import xyz.yuuki.novafin.Stream
import xyz.yuuki.novafin.memoryFor
import xyz.yuuki.novafin.pickAudio
import xyz.yuuki.novafin.pickSubtitle

/** Loads an item, falling back to its downloaded copy when the server can't be reached. */
private suspend fun loadItem(id: String): Item = try {
    App.it.api.item(id)
} catch (e: Exception) {
    App.it.downloads.offlineItem(id) ?: throw e
}

@Composable
fun DetailsScreen(id: String) {
    val load = rememberLoad("item:$id") { loadItem(id) }
    if (isGlass) return GlassDetails(load)
    val item = load.data
    when {
        item == null && load.error != null -> Column { BackBar(); ErrorState(load.error, load.refresh) }
        item == null -> Column { BackBar(); LoadingRows() }
        else -> Details(item, load.refresh)
    }
}

@Composable
private fun BackBar(modifier: Modifier = Modifier) {
    val nav = LocalNav.current
    IconButton({ nav.back() }, modifier.windowInsetsPadding(WindowInsets.statusBars).padding(4.dp).background(Bg.copy(alpha = .5f), CircleShape)) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
    }
}

@Composable
private fun rememberSeasons(item: Item): Load<List<Item>>? = if (item.isSeries || item.isEpisode) rememberLoad("seasons:${item.seriesId ?: item.id}") {
    val sid = item.seriesId ?: item.id
    runCatching { App.it.api.seasons(sid) }.getOrElse { App.it.downloads.offlineSeasons(sid).ifEmpty { throw it } }
} else null

@Composable
private fun Details(item: Item, refresh: () -> Unit) {
    val nav = LocalNav.current
    val tablet = widthClass() == Width.Expanded
    val seasons = rememberSeasons(item)

    if (tablet) {
        // Two panes: artwork and actions on the left, everything else on the right.
        Box(Modifier.fillMaxSize()) {
            Picture(item.backdrop ?: item.thumb, 1600.dp, Modifier.fillMaxSize().clip(RoundedCornerShape(0.dp)))
            Box(Modifier.fillMaxSize().background(Bg.copy(alpha = .82f)))
            Row(Modifier.fillMaxSize()) {
                LazyColumn(Modifier.width(360.dp).fillMaxSize(), contentPadding = PaddingValues(24.dp)) {
                    item { BackBar(Modifier.padding(bottom = 12.dp)) }
                    item { Picture(if (item.isEpisode) item.thumb else item.poster ?: item.thumb, 320.dp, Modifier.fillMaxWidth().aspectRatio(if (item.isEpisode) 16f / 9 else 2f / 3).clip(RoundedCornerShape(12.dp))) }
                    item { Gap(16.dp); Actions(item, refresh) }
                }
                LazyColumn(Modifier.weight(1f).fillMaxSize(), contentPadding = PaddingValues(top = 48.dp, end = 24.dp, bottom = 32.dp)) {
                    item { Title(item) }
                    body(item, seasons, nav)
                }
            }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                Box(Modifier.fillMaxWidth().aspectRatio(16f / 10)) {
                    Picture(item.backdrop ?: item.thumb, 800.dp, Modifier.fillMaxSize().scrim())
                    TopScrim()
                    BackBar()
                }
            }
            item { Title(item) }
            item { Actions(item, refresh) }
            body(item, seasons, nav)
        }
    }
}

/** How far down a glass page its picture goes. */
@Composable
private fun stage(): Dp = minOf(pageWidth() * .75f, LocalConfiguration.current.screenHeightDp.dp / 2).coerceAtLeast(LocalEdges.current.top + GlassBarHeight + 100.dp)

@Composable
private fun GlassDetails(load: Load<Item>) {
    val nav = LocalNav.current
    val edges = LocalEdges.current
    val stage = stage()
    val item = load.data ?: return GlassPage(null) {
        item { if (load.error != null) ErrorState(load.error, load.refresh) else Loading(stage - edges.top - GlassBarHeight) }
    }
    val seasons = rememberSeasons(item)
    val acts = rememberActs(item, load.refresh)
    val art = item.backdrop ?: item.thumb
    var lit by remember(art) { mutableStateOf(false) }
    val poster = (if (item.isEpisode) item.thumb else item.poster ?: item.thumb)?.takeIf { pageWidth() - edges.start - edges.end >= 560.dp }
    // The words begin where the picture is nearly gone, and a poster a little above them.
    val lift = if (art == null) 0.dp else (stage - edges.top - GlassBarHeight - 48.dp).coerceIn(0.dp, 120.dp)
    GlassPage(
        item.name, bleed = art != null, lightStatusBarIcons = lit, titleOffset = if (art == null) null else stage - edges.top - 40.dp,
        actions = {
            GlassMenuButton(label = "More about ${item.name}") {
                if (item.playable) GlassMenuItem("Add to playlist", GlassIcons.AddToPlaylist, onClick = acts.addToPlaylist)
                if (acts.target != null) GlassMenuItem("Watch together", GlassIcons.People, onClick = acts.together)
                GlassMenuItem("Share", GlassIcons.Share, onClick = acts.share)
            }
        },
    ) {
        item {
            Box(Modifier.fillMaxWidth()) {
                if (art != null) AsyncImage(imageModel(art, pageWidth()), null, Modifier.fillMaxWidth().height(stage).scrim().background(Raised), onSuccess = { lit = true }, contentScale = ContentScale.Crop)
                Row(Modifier.margins().padding(top = if (art == null) 0.dp else stage - 40.dp - lift), Arrangement.spacedBy(24.dp)) {
                    if (poster != null) {
                        val width = (if (isShort()) 120.dp else 200.dp) * if (item.isEpisode) 1.3f else 1f
                        Picture(poster, width, Modifier.width(width).aspectRatio(if (item.isEpisode) 16f / 9 else 2f / 3).clip(RoundedCornerShape(14.dp)))
                    }
                    Column(Modifier.weight(1f).padding(top = lift)) {
                        Title(item, Modifier, named = art != null)
                        GlassActions(acts)
                    }
                }
            }
        }
        body(item, seasons, nav)
    }
}

/** What stands in for a page's head, [top] tall down to the title, and its first rows. */
@Composable
private fun Loading(top: Dp) = Column(Modifier.semantics { contentDescription = "Loading" }) {
    val bar = LocalEdges.current.top + GlassBarHeight
    val grey = Raised
    Box(Modifier.fillMaxWidth().height(top).drawBehind {
        drawRect(Brush.verticalGradient(listOf(grey, grey.copy(alpha = 0f)), -bar.toPx(), size.height), Offset(0f, -bar.toPx()), Size(size.width, size.height + bar.toPx()))
    })
    Column(Modifier.margins().padding(bottom = 20.dp), Arrangement.spacedBy(14.dp)) {
        val line = Modifier.clip(CircleShape).background(Raised2)
        Box(Modifier.width(220.dp).height(28.dp).then(line))
        Box(Modifier.width(150.dp).height(16.dp).then(line))
        Box(Modifier.widthIn(max = 480.dp).fillMaxWidth().height(50.dp).then(line))
    }
    repeat(3) { GlassPlaceholderRow(leading = 72.dp, minHeight = 88.dp) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Title(item: Item, modifier: Modifier = Modifier.padding(horizontal = 16.dp), named: Boolean = true) {
    val nav = LocalNav.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (item.isEpisode) Text(item.seriesName ?: "", style = MaterialTheme.typography.titleMedium, color = if (isGlass) Sub else Dusk)
        // Logos are drawn for a dark page.
        val logo = item.logo?.takeIf { !item.isEpisode && (!isGlass || GlassTheme.palette.dark) }
        if (named) {
            if (logo != null) AsyncImage(imageModel(logo, 320.dp), item.name, Modifier.height(80.dp).widthIn(max = 320.dp), contentScale = ContentScale.Fit, alignment = Alignment.CenterStart)
            else Text(item.name, if (isGlass) Modifier.semantics { heading() } else Modifier, style = MaterialTheme.typography.headlineMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(if (isGlass) 6.dp else 10.dp), verticalAlignment = Alignment.CenterVertically) {
            val bits = listOfNotNull(
                item.episodeLabel, item.year?.toString(), item.officialRating,
                item.runTimeMs.takeIf { it > 0 }?.let(::formatRuntime),
                item.childCount.takeIf { item.isSeries && it > 0 }?.let { if (it == 1) "1 season" else "$it seasons" },
            )
            Text(bits.joinToString(" · "), if (isGlass) Modifier.weight(1f, fill = false) else Modifier, style = MaterialTheme.typography.bodyMedium, color = Sub)
            item.communityRating?.let {
                Icon(Icons.Rounded.Star, null, Modifier.size(16.dp), tint = Glow)
                Text("%.1f".format(it), style = MaterialTheme.typography.bodyMedium, color = Sub)
            }
        }
        val genres = item.genres.take(4)
        val genre = @Composable { g: String -> Chip(g, { nav.go(Route.Browse(g, genre = g)) }) }
        if (genres.isNotEmpty()) {
            if (isGlass) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { genres.forEach { genre(it) } }
            else LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(genres) { genre(it) } }
        }
        Gap(8.dp)
    }
}

/** Where [item] stands and what can be done with it, for the buttons of either style. [resumeAt] is null for a show, whose [target] is its next episode. */
private class Acts(
    val item: Item, val target: Item?, val waiting: Boolean, val resumeAt: Long?, val play: (Long?) -> Unit,
    val played: Boolean, val watch: () -> Unit, val fav: Boolean, val like: () -> Unit, val state: DownloadInfo?, val download: () -> Unit,
    val addToPlaylist: () -> Unit, val together: () -> Unit, val share: () -> Unit,
    val streams: List<Stream>, val audio: Int?, val onAudio: (Int?) -> Unit, val sub: Int?, val onSub: (Int?) -> Unit,
) {
    val downloadable get() = item.playable || item.isSeries || item.isSeason
    val downloading get() = state != null && !state.done && state.state != androidx.media3.exoplayer.offline.Download.STATE_FAILED
    val label get() = if (item.isSeries) "Play ${target?.episodeLabel ?: ""}".trim() else if (resumeAt != null) "Resume" else "Play"
}

/** [Acts], and the dialogs they open. */
@Composable
private fun rememberActs(item: Item, refresh: () -> Unit): Acts {
    val app = App.it
    val scope = rememberCoroutineScope()
    val play = rememberPlay()
    var played by remember(item) { mutableStateOf(item.userData.played) }
    var fav by remember(item) { mutableStateOf(item.userData.favorite) }
    var downloading by remember { mutableStateOf(false) }
    var addToPlaylist by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val nav = LocalNav.current
    val dl by app.downloads.states.collectAsStateWithLifecycle()
    val streams = item.streams
    val mem = app.prefs.memory(item.memoryKey)
    val defaults = Playback.defaults(app.prefs)
    var audio by remember(item) { mutableStateOf(pickAudio(streams, mem, defaults)) }
    var sub by remember(item) { mutableStateOf(pickSubtitle(streams, mem, defaults, streams.firstOrNull { it.index == audio }?.language)) }
    // Shows play their next episode.
    val nextUp = if (item.isSeries) rememberLoad("nextup:${item.id}") {
        // Specials (season 0) come first in the list but shouldn't be where a new show starts.
        app.api.episodes(item.id).sortedBy { it.parentIndex == 0 }.let { eps -> eps.firstOrNull { !it.userData.played } ?: eps.firstOrNull() }
    } else null
    val target = if (item.isSeries) nextUp?.data else item.takeIf { it.playable }
    val state = dl[item.id]

    if (downloading) DownloadDialog(item) { downloading = false }
    if (addToPlaylist) AddToPlaylistDialog(item) { addToPlaylist = false }
    return Acts(
        item, target, waiting = nextUp?.loading == true && target == null,
        resumeAt = target?.userData?.positionMs?.takeIf { it > 0 && !target.userData.played && !item.isSeries },
        play = { start -> target?.let { play(it, start, audio.takeIf { target == item }, sub.takeIf { target == item }) } },
        played = played,
        watch = {
            played = !played
            scope.launch { runCatching { app.api.setPlayed(item.id, played) }.onFailure { played = !played }; forgetUi("home"); refresh() }
        },
        fav = fav,
        like = {
            fav = !fav
            scope.launch { runCatching { app.api.setFavorite(item.id, fav) }.onFailure { fav = !fav } }
        },
        state = state,
        download = { if (state?.done == true) app.downloads.remove(item.id) else downloading = true },
        addToPlaylist = { addToPlaylist = true },
        together = { target?.let { nav.go(Route.WatchTogether(it.id)) } },
        share = {
            val prefs = app.prefs
            val address = prefs.addresses.firstOrNull { addressKind(it.url) == AddressKind.Public }?.url ?: app.api.active
            val title = item.name + (item.year?.let { " ($it)" } ?: "")
            val text = "$title\n$address/web/#/details?id=${item.id}&serverId=${prefs.serverId}\n(You need an account on this server to open it.)"
            ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))
        },
        streams = if (item.playable) streams else emptyList(),
        audio = audio,
        onAudio = {
            audio = it
            app.prefs.remember(item.memoryKey, memoryFor(streams, audio, sub))
        },
        sub = sub,
        onSub = {
            sub = it ?: -1
            app.prefs.remember(item.memoryKey, memoryFor(streams, audio, sub))
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Actions(item: Item, refresh: () -> Unit) {
    val a = rememberActs(item, refresh)
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (a.target != null) {
                AuroraButton({ a.play(null) }) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (a.resumeAt != null) "${a.label} ${formatTime(a.resumeAt)}" else a.label)
                }
                if (a.resumeAt != null) OutlinedButton({ a.play(0) }) {
                    Icon(Icons.Rounded.Replay, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Start over")
                }
            }
            WatchedButton(a)
            FavouriteButton(a)
            if (item.playable) FilledTonalIconButton(a.addToPlaylist) { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, "Add to playlist") }
            if (a.target != null) FilledTonalIconButton(a.together) { Icon(Icons.Rounded.Groups, "Watch together") }
            FilledTonalIconButton(a.share) { Icon(Icons.Rounded.Share, "Share") }
            if (a.downloadable) DownloadButton(a)
        }
        Tracks(a)
    }
}

/** Play across the page, then what's done most in round buttons. The rest is in the bar's menu. */
@Composable
private fun GlassActions(a: Acts) = Column(Modifier.widthIn(max = 480.dp).padding(top = 6.dp), Arrangement.spacedBy(16.dp)) {
    if (a.target != null || a.waiting) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassButton(a.label, { a.play(null) }, Modifier.weight(1f), icon = GlassIcons.Play, enabled = a.target != null)
        if (a.resumeAt != null) GlassButton("Start over", { a.play(0) }, Modifier.weight(1f), GlassButtonKind.Tinted)
    }
    val length = a.item.runTimeMs
    if (a.resumeAt != null && length > a.resumeAt) Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        GlassProgressBar({ a.resumeAt.toFloat() / length }, Modifier.weight(1f))
        Text("${formatRuntime(length - a.resumeAt)} left", style = MaterialTheme.typography.bodySmall)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        val round = Modifier.size(50.dp)
        Named("Watched") { WatchedButton(a, round) }
        Named("Favourite") { FavouriteButton(a, round) }
        if (a.downloadable) Named(if (a.state?.done == true) "Downloaded" else if (a.downloading) "${a.state?.percent?.toInt()?.coerceAtLeast(0)} %" else "Download") { DownloadButton(a, round) }
    }
    Tracks(a)
}

/** A round button with its [name] under it: the button says it better to a screen reader. */
@Composable
private fun Named(name: String, button: @Composable () -> Unit) = Column(Modifier.widthIn(min = 72.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
    button()
    Text(name, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelMedium, color = Sub)
}

@Composable
private fun WatchedButton(a: Acts, modifier: Modifier = Modifier) = FilledTonalIconButton(a.watch, modifier) {
    Icon(if (a.played) Icons.Rounded.CheckCircle else Icons.Rounded.Check, if (a.played) "Mark unwatched" else "Mark watched", tint = if (a.played) Violet else Ink)
}

@Composable
private fun FavouriteButton(a: Acts, modifier: Modifier = Modifier) = FilledTonalIconButton(a.like, if (isGlass) modifier.semantics { selected = a.fav } else modifier) {
    Icon(if (a.fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Favourite", tint = if (!a.fav) Ink else if (isGlass) Glow else Dusk)
}

@Composable
private fun DownloadButton(a: Acts, modifier: Modifier = Modifier) = FilledTonalIconButton(a.download, if (isGlass && a.downloading) modifier.semantics { contentDescription = "Downloading" } else modifier) {
    when {
        a.state?.done == true -> Icon(if (isGlass) GlassIcons.Downloaded else Icons.Rounded.DownloadDone, "Remove download", tint = Glow)
        a.downloading -> CircularProgressIndicator({ (a.state?.percent ?: 0f) / 100f }, Modifier.size(22.dp), strokeWidth = 2.dp)
        else -> Icon(if (isGlass) GlassIcons.Download else Icons.Rounded.Download, "Download")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tracks(a: Acts) {
    if (a.streams.any { it.isAudio || it.isSub }) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TrackPicker(Icons.Rounded.VolumeUp, "Audio", a.streams.filter { it.isAudio }, a.audio, allowOff = false, a.onAudio)
        TrackPicker(Icons.Rounded.Subtitles, "Subtitles", a.streams.filter { it.isSub }, a.sub, allowOff = true, a.onSub)
    }
}

@Composable
private fun TrackPicker(icon: androidx.compose.ui.graphics.vector.ImageVector, name: String, streams: List<Stream>, selected: Int?, allowOff: Boolean, onPick: (Int?) -> Unit) {
    if (streams.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, contentPadding = PaddingValues(horizontal = 12.dp)) {
            Icon(icon, name.takeIf { isGlass }, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(streams.firstOrNull { it.index == selected }?.displayTitle ?: "Off", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 220.dp))
        }
        DropdownMenu(open, { open = false }) {
            val pick = @Composable { title: String, index: Int?, on: Boolean ->
                if (isGlass) GlassMenuItem(title, checked = on) { onPick(index) }
                else DropdownMenuItem({ Text(title) }, { onPick(index); open = false }, trailingIcon = { if (on) Icon(Icons.Rounded.Check, null) })
            }
            if (allowOff) pick("Off", null, selected == null || selected < 0)
            streams.forEach { s -> pick(s.displayTitle, s.index, s.index == selected) }
        }
    }
}

private fun LazyListScope.body(item: Item, seasons: Load<List<Item>>?, nav: Nav) {
    item.overview?.let { o ->
        item {
            if (isGlass) Overview(o)
            else Text(o, Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp), style = MaterialTheme.typography.bodyMedium, color = Sub)
        }
    }
    if (seasons != null) item { Seasons(item, seasons) }
    val people = item.people
    if (people.isNotEmpty()) item {
        Section("Cast") {
            if (isGlass) GlassCarousel(people.take(30), key = { it.id + it.role }) { p ->
                GlassCard(p.name, { nav.go(Route.Browse(p.name, personId = p.id)) }, subtitle = p.role, width = 100.dp, shape = CircleShape) {
                    if (p.imageTag != null) AsyncImage(App.it.api.personImageUrl(p.id, 300), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(Icons.Rounded.Person, null, Modifier.align(Alignment.Center).size(36.dp), tint = Faint)
                }
            } else LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(people.take(30), key = { it.id + it.role }) { p ->
                    Column(Modifier.width(88.dp).clip(RoundedCornerShape(8.dp)).clickable { nav.go(Route.Browse(p.name, personId = p.id)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(80.dp).clip(CircleShape).background(Raised)) {
                            if (p.imageTag != null) AsyncImage(App.it.api.personImageUrl(p.id, 200), p.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                        Text(p.name, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        p.role?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
    }
    if (item.isSeries || item.isEpisode || item.type == "Movie") item {
        val similar = rememberLoad("similar:${item.seriesId ?: item.id}") { App.it.api.similar(item.seriesId ?: item.id) }
        ItemRow("More like this", similar.data.orEmpty())
    }
    if (item.type == "BoxSet") item {
        var order by remember(item.id) { mutableStateOf("PremiereDate,Ascending") }
        val children = rememberLoad("children:${item.id}:$order") { App.it.api.items(parentId = item.id, recursive = false, sort = order).items }
        val tablet = isTablet()
        Section("In this collection") {
            LazyRow(contentPadding = marginValues(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Release date" to "PremiereDate,Ascending", "Name" to "SortName,Ascending", "Recently added" to "DateCreated,Descending")) { (label, v) ->
                    Chip(label, { order = v }, selected = order == v, shape = RoundedCornerShape(20.dp))
                }
            }
            Gap(8.dp)
            LazyRow(contentPadding = marginValues(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(children.data.orEmpty(), key = { it.id }) { c -> PosterCard(c, if (tablet) 150.dp else 120.dp) { nav.open(c) } }
            }
        }
    }
}

/** A few lines of [text], and the rest at a tap. */
@Composable
private fun Overview(text: String) {
    var open by rememberSaveable { mutableStateOf(false) }
    var cut by remember { mutableStateOf(false) }
    Column(Modifier.margins().padding(top = 20.dp).widthIn(max = 760.dp).then(if (cut || open) Modifier.tap(mark = Dim) { open = !open } else Modifier).animateContentSize()) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Sub, maxLines = if (open) Int.MAX_VALUE else 4, overflow = TextOverflow.Ellipsis, onTextLayout = { if (!open) cut = it.hasVisualOverflow })
        if (cut || open) Text(if (open) "Less" else "More", Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleSmall, color = Glow)
    }
}

@Composable
private fun Seasons(item: Item, seasons: Load<List<Item>>) {
    val app = App.it
    val list = seasons.data.orEmpty()
    val seriesId = item.seriesId ?: item.id
    var selected by rememberSaveable(seriesId) { mutableStateOf(item.seasonId) }
    val season = list.firstOrNull { it.id == selected }
        ?: list.firstOrNull { s -> s.userData.unplayed > 0 && (s.index ?: 0) > 0 } ?: list.firstOrNull()
    val nav = LocalNav.current
    val play = rememberPlay()
    var downloadSeason by remember { mutableStateOf<Item?>(null) }

    Column(Modifier.padding(top = 8.dp)) {
        if (isGlass) GlassSection("Episodes")
        if (seasons.error != null && list.isEmpty()) ErrorState(seasons.error, seasons.refresh)
        val chips = androidx.compose.foundation.lazy.rememberLazyListState()
        LaunchedEffect(list.size) { list.indexOfFirst { it.id == season?.id }.takeIf { it > 0 }?.let { chips.scrollToItem(it) } }
        LazyRow(state = chips, contentPadding = marginValues(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { s -> Chip(s.name, { selected = s.id }, selected = s.id == season?.id) }
        }
        if (season != null) {
            val eps = rememberLoad("episodes:${season.id}") {
                runCatching { app.api.episodes(seriesId, season.id) }.getOrElse { app.downloads.offlineEpisodes(season.id).ifEmpty { throw it } }
            }
            Row(Modifier.fillMaxWidth().margins().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (isGlass && eps.data == null) "" else "${eps.data?.size ?: 0} episodes", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                TextButton({ downloadSeason = season }) {
                    Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Download season")
                }
            }
            eps.data?.forEach { ep ->
                EpisodeRow(ep, current = ep.id == item.id, onOpen = { if (ep.id != item.id) nav.go(Route.Details(ep.id)) }) { play(ep, null, null, null) }
            }
            if (eps.data == null && eps.error != null) ErrorState(eps.error, eps.refresh)
            else if (eps.data == null && isGlass) repeat(4) { GlassPlaceholderRow(leading = 72.dp, minHeight = 88.dp) }
        }
    }
    downloadSeason?.let { DownloadDialog(it) { downloadSeason = null } }
}

/** A row across the page: from side to side in Classic; in glass inside its margins, with a rounded mark when held or [marked]. */
@Composable
internal fun Modifier.wideRow(onClick: () -> Unit, enabled: Boolean = true, marked: Boolean = false, vertical: Dp = 8.dp): Modifier =
    then(if (isGlass) Modifier.inPage(PageMargin - 8.dp, PageMargin - 8.dp).clip(RoundedCornerShape(18.dp)) else Modifier)
        .fillMaxWidth().background(if (marked) Raised else Color.Transparent).clickable(enabled, onClick = onClick).padding(horizontal = if (isGlass) 8.dp else 16.dp, vertical = vertical)

@Composable
private fun EpisodeRow(ep: Item, current: Boolean, onOpen: () -> Unit, onPlay: () -> Unit) {
    Row(
        Modifier.semantics { watchState(ep)?.let { stateDescription = it } }.wideRow(onOpen, marked = current),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.width(150.dp).aspectRatio(16f / 9).clip(RoundedCornerShape(8.dp)).clickable(onClick = onPlay)) {
            Picture(ep.thumb, 150.dp, Modifier.fillMaxSize())
            Icon(Icons.Rounded.PlayArrow, "Play", Modifier.align(Alignment.Center).size(36.dp).background(Bg.copy(alpha = .55f), CircleShape).padding(4.dp))
            Badges(ep, Modifier.align(Alignment.TopEnd))
            ProgressLine(ep, Modifier.align(Alignment.BottomCenter))
        }
        Column(Modifier.weight(1f)) {
            Text("${ep.index ?: ""}. ${ep.name}", style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(ep.runTimeMs.takeIf { it > 0 }?.let(::formatRuntime) ?: "", style = MaterialTheme.typography.bodySmall)
            ep.overview?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
    }
}

/** Download a movie, an episode, a season or a whole show at a chosen quality, showing the estimated size. */
@Composable
fun DownloadDialog(item: Item, onDismiss: () -> Unit) {
    val app = App.it
    var quality by remember { mutableStateOf(Quality.of(app.prefs.downloadQuality, Quality.Medium)) }
    var unwatchedOnly by remember { mutableStateOf(true) }
    var keepNext by remember { mutableStateOf(item.isSeries && item.id in app.prefs.smartShows) }
    val group = item.isSeries || item.isSeason
    val episodes = if (group) rememberLoad("dl-eps:${item.id}") {
        if (item.isSeries) app.api.episodes(item.id) else app.api.episodes(item.seriesId ?: "", item.id)
    } else null
    val targets = if (group) episodes?.data.orEmpty().filter { !unwatchedOnly || !it.userData.played } else listOf(item)
    val plan = remember(targets, quality) { if (targets.isEmpty()) null else app.downloads.estimate(targets, quality) }

    AlertDialog(
        onDismiss,
        title = { Text("Download ${if (group) item.name else "“${item.name}”"}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val qualities = Quality.entries.filter { it != Quality.Auto }
                val keep = "Keep the next ${app.prefs.smartEpisodes} unwatched episodes downloaded"
                if (isGlass) {
                    val card = Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Raised2)
                    Column(card) { qualities.forEach { q -> GlassChoiceRow(q.label, quality == q, { quality = q }) } }
                    if (group) Column(card) {
                        GlassSwitchRow("Unwatched only", unwatchedOnly, { unwatchedOnly = it })
                        if (item.isSeries) GlassSwitchRow(keep, keepNext, { keepNext = it })
                    }
                } else {
                    qualities.forEach { q ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { quality = q }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(quality == q, { quality = q })
                            Text(q.label)
                        }
                    }
                    if (group) Row(Modifier.clickable { unwatchedOnly = !unwatchedOnly }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(unwatchedOnly, { unwatchedOnly = it })
                        Text("Unwatched only")
                    }
                    if (item.isSeries) Row(Modifier.clickable { keepNext = !keepNext }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(keepNext, { keepNext = it })
                        Text(keep)
                    }
                }
                Gap(8.dp)
                when {
                    episodes?.loading == true && episodes.data == null -> Text("Counting episodes…", style = MaterialTheme.typography.bodySmall)
                    plan != null -> {
                        Text(
                            "${targets.size} ${if (targets.size == 1) "item" else "items"} · about ${formatBytes(plan.bytes)}" +
                                (if (plan.original) " (original files)" else ""),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text("${formatBytes(app.downloads.freeBytes())} free", style = MaterialTheme.typography.bodySmall)
                        plan.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                    else -> Text("Nothing to download", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                {
                    if (item.isSeries) app.prefs.smartShows = if (keepNext) app.prefs.smartShows + item.id else app.prefs.smartShows - item.id
                    app.downloads.download(if (keepNext) targets.take(app.prefs.smartEpisodes) else targets, quality)
                    app.downloads.resume()
                    onDismiss()
                },
                enabled = plan != null && plan.error == null,
            ) { Text("Download") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

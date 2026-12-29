package xyz.yuuki.novafin.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import xyz.yuuki.glass.controls.GlassButton
import xyz.yuuki.glass.controls.GlassButtonKind
import xyz.yuuki.glass.controls.GlassIconButton
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.material.LocalBehind
import xyz.yuuki.glass.material.behindControls
import xyz.yuuki.glass.material.glass
import xyz.yuuki.glass.material3.GlassMaterialPalette
import xyz.yuuki.glass.overlay.GlassSheet
import xyz.yuuki.glass.page.GlassChoiceRow
import xyz.yuuki.glass.page.GlassGroupRow
import xyz.yuuki.glass.theme.GlassTheme
import xyz.yuuki.glass.theme.LightBars
import xyz.yuuki.glass.theme.Palette
import xyz.yuuki.novafin.ui.glass.isGlass
import xyz.yuuki.novafin.ui.glass.Chip
import android.graphics.Typeface
import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeDown
import xyz.yuuki.novafin.ui.glass.FilledTonalButton
import xyz.yuuki.novafin.ui.glass.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeUp
import xyz.yuuki.novafin.ui.glass.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import androidx.compose.material3.MaterialTheme
import xyz.yuuki.novafin.ui.glass.ModalBottomSheet
import xyz.yuuki.novafin.ui.glass.OutlinedButton
import androidx.compose.material3.Text
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.cast.MediaRouteButton
import androidx.media3.common.Player
import androidx.media3.common.text.CueGroup
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.SubtitleView
import androidx.media3.ui.compose.ContentFrame
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.GroupState
import xyz.yuuki.novafin.Method
import xyz.yuuki.novafin.NowPlaying
import xyz.yuuki.novafin.PlayerActivity
import xyz.yuuki.novafin.Quality
import xyz.yuuki.novafin.SyncState
import xyz.yuuki.novafin.trickplay
import kotlin.math.abs
import kotlin.math.roundToInt

/** The picture alone; [PlayerScreen] goes over it. */
@Composable
fun PlayerVideo(fill: Boolean) {
    val casting by App.it.playback.casting.collectAsStateWithLifecycle()
    if (!casting) ContentFrame(App.it.playback.exo, Modifier.fillMaxSize(), contentScale = if (fill) ContentScale.Crop else ContentScale.Fit)
}

/** Everything over the picture. In glass it's dark whatever the app's theme. */
@Composable
fun PlayerScreen(activity: PlayerActivity, inPip: Boolean, onClose: () -> Unit) {
    if (!isGlass) return PlayerContent(activity, inPip, onClose)
    LightBars()
    GlassMaterialPalette(Palette.overPicture(GlassTheme.style.accent)) {
        // The video is on a surface of its own, which glass can't refract: panes over it dim it instead, so white reads on a bright scene.
        CompositionLocalProvider(LocalBehind provides rememberCanvasBackdrop { drawRect(Color.Black.copy(alpha = .5f)) }) {
            PlayerContent(activity, inPip, onClose)
        }
    }
}

/** What floats over the picture: on a pane of glass, or on Classic's night blue at [alpha]. */
@Composable
private fun Modifier.floating(alpha: Float, shape: CornerBasedShape) = if (isGlass) glass(behindControls(), shape) else background(Bg.copy(alpha = alpha), shape)

@Composable
private fun PlayerContent(activity: PlayerActivity, inPip: Boolean, onClose: () -> Unit) {
    val playback = App.it.playback
    val player = playback.player
    val now by playback.now.collectAsStateWithLifecycle()
    val loading by playback.loading.collectAsStateWithLifecycle()
    val error by playback.error.collectAsStateWithLifecycle()
    val casting by playback.casting.collectAsStateWithLifecycle()
    val searching by App.it.api.searching.collectAsStateWithLifecycle()
    val syncState by playback.syncPlay.state.collectAsStateWithLifecycle()
    val group = syncState as? SyncState.InGroup

    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var buffered by remember { mutableLongStateOf(0L) }
    var playing by remember { mutableStateOf(player.isPlaying) }
    var buffering by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            position = player.currentPosition
            duration = player.duration.takeIf { it > 0 } ?: now?.item?.runTimeMs ?: 0
            buffered = player.bufferedPosition
            playing = player.isPlaying
            buffering = player.playbackState == Player.STATE_BUFFERING
            delay(250)
        }
    }

    var controls by remember { mutableStateOf(true) }
    var interacted by remember { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<String?>(null) }
    var seekPreview by remember { mutableStateOf<Long?>(null) }
    var gestureLabel by remember { mutableStateOf<Pair<ImageVector?, String>?>(null) }
    // Auto-hide after 3 s of no interaction while playing.
    LaunchedEffect(controls, interacted, playing, sheet) {
        if (controls && playing && sheet == null) {
            delay(3_000)
            controls = false
        }
    }
    LaunchedEffect(gestureLabel) { if (gestureLabel != null) { delay(900); gestureLabel = null } }

    val n0 = now
    if (casting && !inPip && n0 != null) {
        RemoteScreen(
            n0, position, duration, buffered, playing, loading || buffering, seekPreview,
            onSeek = { seekPreview = it },
            onSeekDone = { seekPreview?.let(player::seekTo); seekPreview = null },
            onClose = onClose, onSheet = { sheet = it },
        )
        when (sheet) {
            "tracks" -> TracksSheet(n0) { sheet = null }
        }
        return
    }

    val wide = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } >= 600.dp
    val barHeight = if (!isGlass) 110.dp else if (wide) 84.dp else 104.dp
    val topHeight = if (isGlass && !wide) 124.dp else 72.dp
    Box(Modifier.fillMaxSize()) {
        val n = now
        // Lifted above the controls while they show.
        if (casting) CastingBackdrop(n) else Subtitles(inPip, raised = controls && !locked && !inPip)

        if (!inPip) {
            Gestures(
                activity, locked,
                onTap = { controls = !controls; interacted++ },
                onSeekPreview = { seekPreview = it; if (it != null) { controls = true; interacted++ } },
                onLabel = { gestureLabel = it },
                onPinch = activity::zoomFill,
            )
        }

        // In glass the play button turns into it.
        val busy = loading || buffering
        if (busy && !(isGlass && controls && !locked && !inPip && n != null)) CircularProgressIndicator(Modifier.align(Alignment.Center).size(56.dp), color = Glow)

        gestureLabel?.let { (icon, text) ->
            // In glass it stands above the play button while that shows.
            Row(Modifier.align(Alignment.Center).offset(y = if (isGlass && controls && !locked) (-78).dp else 0.dp).floating(.75f, RoundedCornerShape(24.dp)).padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                icon?.let { Icon(it, null, Modifier.padding(end = 8.dp)) }
                Text(text, style = MaterialTheme.typography.titleMedium)
            }
        }

        if (!inPip && n != null) {
            AnimatedVisibility(controls && !locked, Modifier.fillMaxSize(), enter = fadeIn(), exit = fadeOut()) {
                Controls(
                    activity, n, group, position, duration, buffered, playing, busy, wide, seekPreview,
                    onSeek = { seekPreview = it; interacted++ },
                    onSeekDone = { seekPreview?.let(player::seekTo); seekPreview = null },
                    onClose = onClose, onSheet = { sheet = it }, onLock = { locked = true; interacted++ }, onInteract = { interacted++ },
                    fill = activity.fill, onFill = { activity.zoomFill(!activity.fill) },
                )
            }
            AnimatedVisibility(controls && locked, Modifier.align(Alignment.CenterStart), enter = fadeIn(), exit = fadeOut()) {
                IconButton(
                    { locked = false; controls = true; interacted++ },
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp).floating(.6f, CircleShape),
                ) { Icon(Icons.Rounded.Lock, "Unlock") }
            }

            SegmentButton(n, position, Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 24.dp, bottom = if (controls) barHeight else 32.dp))
            UpNext(n, position, duration, Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 24.dp, bottom = if (controls) barHeight else 32.dp))
            (if (searching > 0) "Lost the server · trying other addresses…" else n.note)?.let { Note(it, Modifier.align(Alignment.TopCenter).padding(top = topHeight)) }
            if (group?.state == GroupState.Waiting) Pill("Waiting for others…", Modifier.align(Alignment.TopCenter).padding(top = topHeight + 44.dp))
        }
        // Opened for a group that hasn't sent what it's watching yet.
        if (!inPip && n == null && group != null && error == null) Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Waiting for the group…", style = MaterialTheme.typography.bodyLarge)
            TextButton(onClose) { Text("Close") }
        }

        error?.let { e ->
            Column(Modifier.align(Alignment.Center).floating(.9f, RoundedCornerShape(if (isGlass) 28.dp else 16.dp)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(e, style = MaterialTheme.typography.bodyLarge)
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClose) { Text("Close") }
                    AuroraButton({ playback.retry(position) }) { Text("Retry") }
                }
            }
        }
    }

    // A glass sheet is in this window, so it would show in picture-in-picture.
    if (!isGlass || !inPip) when (sheet) {
        "tracks" -> now?.let { TracksSheet(it) { sheet = null } }
        "settings" -> now?.let { SettingsSheet(it) { sheet = null } }
        "group" -> group?.let { g -> GroupSheet(g, onLeave = { playback.syncPlay.leave(); sheet = null }) { sheet = null } }
    }
}

fun watchingWith(g: SyncState.InGroup) = (g.participants.size - 1).let { if (it > 0) "Watching with $it" else "Watching together · just you" }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupSheet(g: SyncState.InGroup, onLeave: () -> Unit, onDismiss: () -> Unit) {
    val hint = "Play, pause and seek apply to everyone."
    if (isGlass) return GlassSheet(onDismiss, g.name) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 6.dp).padding(bottom = 16.dp)) {
            SheetTitle(groupStateLabel(g.state))
            for (p in g.participants) GlassGroupRow(p, icon = GlassIcons.Person)
            Text(hint, Modifier.padding(horizontal = 16.dp, vertical = 12.dp), style = MaterialTheme.typography.bodySmall)
            GlassButton("Leave", onLeave, Modifier.fillMaxWidth().padding(horizontal = 16.dp), GlassButtonKind.Tinted, danger = true)
        }
    }
    ModalBottomSheet(onDismiss, containerColor = Raised) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp)) {
            Text(g.name, style = MaterialTheme.typography.titleMedium, color = Violet)
            Text(groupStateLabel(g.state), Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.bodySmall, color = Sub)
            for (p in g.participants) Text(p, Modifier.padding(vertical = 6.dp), style = MaterialTheme.typography.bodyLarge)
            Text(hint, Modifier.padding(vertical = 8.dp), style = MaterialTheme.typography.bodySmall, color = Faint)
            OutlinedButton(onLeave) { Text("Leave") }
        }
    }
}

fun groupStateLabel(s: GroupState) = when (s) {
    GroupState.Idle -> "Nothing playing"
    GroupState.Waiting -> "Waiting for others…"
    GroupState.Paused -> "Paused"
    GroupState.Playing -> "Playing"
}

@Composable
private fun CastingBackdrop(n: NowPlaying?) {
    Box(Modifier.fillMaxSize()) {
        Picture(n?.item?.backdrop ?: n?.item?.thumb, 1280.dp, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Bg.copy(alpha = .75f)))
        Text("Playing on your TV", Modifier.align(Alignment.Center), style = MaterialTheme.typography.headlineSmall, color = Glow)
    }
}

/**
 * While casting the phone is a remote, not a screen: the artwork over the night sky, the TV's name,
 * the timeline, playback buttons, the TV's volume, tracks, and moving playback back to the phone.
 * Works in any orientation; the TV keeps playing when this screen closes or the phone sleeps.
 */
@Composable
private fun RemoteScreen(
    n: NowPlaying,
    position: Long,
    duration: Long,
    buffered: Long,
    playing: Boolean,
    busy: Boolean,
    seekPreview: Long?,
    onSeek: (Long) -> Unit,
    onSeekDone: () -> Unit,
    onClose: () -> Unit,
    onSheet: (String) -> Unit,
) {
    val playback = App.it.playback
    val player = playback.player
    val device = remember(n.item.id) { playback.castDeviceName() ?: "your TV" }
    val canVolume = player.isCommandAvailable(Player.COMMAND_SET_DEVICE_VOLUME_WITH_FLAGS)
    val maxVolume = player.deviceInfo.maxVolume.takeIf { it > 0 } ?: 20
    var volume by remember { mutableFloatStateOf(player.deviceVolume.toFloat()) }
    var adjusting by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            if (!adjusting) volume = player.deviceVolume.toFloat()
            delay(500)
        }
    }

    val behind = rememberLayerBackdrop()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (isGlass) Box(Modifier.fillMaxSize().layerBackdrop(behind)) {
            Picture(n.item.backdrop ?: n.item.thumb ?: n.item.poster, 360.dp, Modifier.fillMaxSize().blur(48.dp))
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .55f)))
        } else Cosmos(Modifier.fillMaxSize())
        val wide = maxWidth > maxHeight
        val art: @Composable (Modifier) -> Unit = { m ->
            val landscape = n.item.isEpisode || n.item.poster == null
            Picture(
                if (landscape) n.item.thumb ?: n.item.backdrop else n.item.poster, 360.dp,
                m.aspectRatio(if (landscape) 16f / 9 else 2f / 3).clip(RoundedCornerShape(16.dp)),
            )
        }
        val info: @Composable ColumnScope.() -> Unit = {
            Text(n.item.seriesName ?: n.item.name, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (n.item.isEpisode) Text("${n.item.episodeLabel} · ${n.item.name}", style = MaterialTheme.typography.bodyLarge, color = Sub, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        val controls: @Composable ColumnScope.() -> Unit = {
            SeekBar(n, position, duration, buffered, seekPreview, onSeek, onSeekDone, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth()) {
                Text(formatTime(seekPreview ?: position), style = MaterialTheme.typography.labelLarge, color = Sub)
                Spacer(Modifier.weight(1f))
                Text("-" + formatTime((duration - (seekPreview ?: position)).coerceAtLeast(0)), style = MaterialTheme.typography.labelLarge, color = Sub)
            }
            if (isGlass) GlassTransport(n, playing, busy, behind, true, Arrangement.SpaceEvenly, Modifier.fillMaxWidth().padding(vertical = 12.dp))
            else Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                IconButton({ player.seekTo(0) }) { Icon(Icons.Rounded.SkipPrevious, "Start over", Modifier.size(30.dp)) }
                IconButton({ player.seekBack() }, Modifier.size(56.dp)) { Icon(Icons.Rounded.Replay10, "Back 10 seconds", Modifier.size(36.dp)) }
                Box(
                    Modifier.size(80.dp).clip(CircleShape).background(AuroraBrush).clickable { if (playing) player.pause() else player.play() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (busy && !playing) CircularProgressIndicator(Modifier.size(36.dp), color = Bg, strokeWidth = 3.dp)
                    else Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (playing) "Pause" else "Play", Modifier.size(46.dp), tint = Bg)
                }
                IconButton({ player.seekForward() }, Modifier.size(56.dp)) { Icon(Icons.Rounded.Forward10, "Forward 10 seconds", Modifier.size(36.dp)) }
                IconButton({ playback.playNext() }, enabled = n.next != null) { Icon(Icons.Rounded.SkipNext, "Next episode", Modifier.size(30.dp)) }
            }
            if (canVolume) Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VolumeDown, null, tint = Sub)
                Slider(
                    volume, { adjusting = true; volume = it; player.setDeviceVolume(it.roundToInt(), 0) },
                    Modifier.weight(1f).padding(horizontal = 8.dp), valueRange = 0f..maxVolume.toFloat(),
                    onValueChangeFinished = { adjusting = false },
                    colors = SliderDefaults.colors(thumbColor = Glow, activeTrackColor = Glow, inactiveTrackColor = Color.White.copy(alpha = .18f)),
                )
                Icon(Icons.Rounded.VolumeUp, "TV volume", tint = Sub)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                FilledTonalButton({ onSheet("tracks") }) {
                    Icon(Icons.Rounded.Subtitles, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Audio & subtitles")
                }
                FilledTonalButton({ playback.playHere() }) {
                    Icon(Icons.Rounded.PhoneAndroid, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play here")
                }
                IconButton({ playback.stop(); onClose() }) { Icon(Icons.Rounded.Stop, "Stop playing on the TV") }
            }
        }

        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val back = "Back to the app; the TV keeps playing"
                if (isGlass) GlassIconButton(GlassIcons.Back, back, behind, onClose, size = 48.dp) else IconButton(onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, back) }
                Icon(Icons.Rounded.Cast, null, Modifier.padding(start = 8.dp).size(18.dp), tint = Glow)
                Text("Playing on $device", Modifier.padding(start = 8.dp).weight(1f), style = MaterialTheme.typography.titleSmall, color = Glow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                MediaRouteButton((if (isGlass) Modifier.glass(behind) else Modifier).size(48.dp))
            }
            if (wide) Row(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                art(Modifier.weight(1f).fillMaxHeight(.8f))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    info()
                    Spacer(Modifier.height(16.dp))
                    controls()
                }
            } else Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Spacer(Modifier.height(16.dp))
                art(Modifier.fillMaxWidth(if (n.item.isEpisode) 1f else .62f))
                Spacer(Modifier.height(20.dp))
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) { info() }
                Spacer(Modifier.height(20.dp))
                controls()
            }
        }
    }
}

/** Text and image (PGS) subtitles, styled from settings; ASS keeps its own styling. */
@Composable
private fun Subtitles(inPip: Boolean, raised: Boolean) {
    val playback = App.it.playback
    val p = App.it.prefs
    var cues by remember { mutableStateOf(CueGroup.EMPTY_TIME_ZERO) }
    DisposableEffect(Unit) {
        val l = object : Player.Listener {
            override fun onCues(cueGroup: CueGroup) {
                cues = cueGroup
            }
        }
        playback.exo.addListener(l)
        onDispose { playback.exo.removeListener(l) }
    }
    AndroidView(
        { SubtitleView(it) },
        Modifier.fillMaxSize(),
        update = { v ->
            v.setStyle(
                CaptionStyleCompat(
                    p.subColor, if (p.subBackground) 0xAA000000.toInt() else 0, 0,
                    CaptionStyleCompat.EDGE_TYPE_OUTLINE, android.graphics.Color.BLACK, Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD),
                ),
            )
            v.setFractionalTextSize(SubtitleView.DEFAULT_TEXT_SIZE_FRACTION * p.subSize * if (inPip) 1.4f else 1f)
            v.setBottomPaddingFraction(p.subBottom + if (raised) .2f else 0f)
            v.setApplyEmbeddedStyles(true)
            v.setCues(cues.cues)
        },
    )
}

/**
 * Double-tap the sides to skip 10 s (taps add up), swipe up/down on the left for brightness and on
 * the right for volume, swipe sideways to scrub, pinch to fill or fit.
 */
@Composable
private fun Gestures(
    activity: PlayerActivity,
    locked: Boolean,
    onTap: () -> Unit,
    onSeekPreview: (Long?) -> Unit,
    onLabel: (Pair<ImageVector?, String>?) -> Unit,
    onPinch: (Boolean) -> Unit,
) {
    val player = App.it.playback.player
    val audio = remember { activity.getSystemService(AudioManager::class.java) }
    var pinching by remember { mutableStateOf(false) }
    var skipTotal by remember { mutableIntStateOf(0) }
    var skipAt by remember { mutableLongStateOf(0L) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        Box(
            Modifier.fillMaxSize()
                .pointerInput(locked) {
                    detectTapGestures(
                        onTap = { onTap() },
                        onDoubleTap = { o ->
                            if (locked) return@detectTapGestures
                            val forward = o.x > width / 2
                            val t = System.currentTimeMillis()
                            skipTotal = if (t - skipAt < 1_500 && (skipTotal > 0) == forward) skipTotal + (if (forward) 10 else -10) else if (forward) 10 else -10
                            skipAt = t
                            player.seekTo((player.currentPosition + if (forward) 10_000 else -10_000).coerceAtLeast(0))
                            onLabel((if (forward) Icons.Rounded.Forward10 else Icons.Rounded.Replay10) to "${if (skipTotal > 0) "+" else ""}$skipTotal s")
                        },
                    )
                }
                .pointerInput(locked) {
                    if (locked) return@pointerInput
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var zoom = 1f
                        do {
                            val e = awaitPointerEvent()
                            if (e.changes.size >= 2) {
                                pinching = true
                                zoom *= e.calculateZoom()
                            }
                        } while (e.changes.any { it.pressed })
                        if (pinching && abs(zoom - 1f) > .15f) onPinch(zoom > 1f)
                        pinching = false
                    }
                }
                .pointerInput(locked) {
                    if (locked) return@pointerInput
                    var axis = 0 // 1 horizontal, 2 vertical
                    var startX = 0f
                    var total = Offset.Zero
                    var startPos = 0L
                    var startLevel = 0f
                    detectDragGestures(
                        onDragStart = { o ->
                            axis = 0
                            startX = o.x
                            total = Offset.Zero
                            startPos = player.currentPosition
                        },
                        onDragEnd = {
                            if (axis == 1) {
                                onSeekPreview(null)
                                player.seekTo((startPos + (total.x / width * 120_000).toLong()).coerceAtLeast(0))
                            }
                        },
                        onDragCancel = { if (axis == 1) onSeekPreview(null) },
                    ) { _, drag ->
                        if (pinching) return@detectDragGestures
                        total += drag
                        if (axis == 0 && total.getDistance() > 24f) {
                            axis = if (abs(total.x) > abs(total.y)) 1 else 2
                            startLevel = if (startX < width / 2) activity.brightness.takeIf { it >= 0 } ?: .5f
                            else audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                        }
                        when (axis) {
                            // A full-width swipe moves two minutes.
                            1 -> {
                                val target = (startPos + (total.x / width * 120_000).toLong()).coerceAtLeast(0)
                                onSeekPreview(target)
                                onLabel(null to "${formatTime(target)} (${if (target >= startPos) "+" else "-"}${formatTime(abs(target - startPos))})")
                            }
                            2 -> {
                                val level = (startLevel - total.y / (height * .8f)).coerceIn(0f, 1f)
                                if (startX < width / 2) {
                                    activity.setBrightness(level.coerceAtLeast(.01f))
                                    onLabel(Icons.Rounded.Brightness6 to "${(level * 100).roundToInt()} %")
                                } else {
                                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, (level * max).roundToInt(), 0)
                                    onLabel(Icons.Rounded.VolumeUp to "${(level * 100).roundToInt()} %")
                                }
                            }
                        }
                    }
                },
        )
    }
}

@Composable
private fun Controls(
    activity: PlayerActivity,
    n: NowPlaying,
    group: SyncState.InGroup?,
    position: Long,
    duration: Long,
    buffered: Long,
    playing: Boolean,
    busy: Boolean,
    wide: Boolean,
    seekPreview: Long?,
    onSeek: (Long) -> Unit,
    onSeekDone: () -> Unit,
    onClose: () -> Unit,
    onSheet: (String) -> Unit,
    onLock: () -> Unit,
    onInteract: () -> Unit,
    fill: Boolean,
    onFill: () -> Unit,
) {
    val playback = App.it.playback
    val player = playback.player
    val title: @Composable RowScope.() -> Unit = {
        Column(Modifier.weight(1f).padding(horizontal = if (isGlass) 12.dp else 8.dp)) {
            Text(n.item.seriesName ?: n.item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (n.item.isEpisode) Text("${n.item.episodeLabel} · ${n.item.name}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    val media: @Composable () -> Unit = {
        // A TV can't follow the group's commands, so casting is off while watching together.
        if (group != null) Chip(watchingWith(group), { onSheet("group") }, icon = Icons.Rounded.Groups)
        else MediaRouteButton(Modifier.size(48.dp))
        IconButton({ onSheet("tracks") }) { Icon(Icons.Rounded.Subtitles, "Audio and subtitles") }
        IconButton({ onSheet("settings") }) { Icon(Icons.Rounded.Settings, "Quality and speed") }
    }
    val tools: @Composable () -> Unit = {
        IconButton(onLock) { Icon(Icons.Rounded.LockOpen, "Lock controls") }
        IconButton({ activity.toggleRotationLock(); onInteract() }) {
            Icon(if (activity.rotationLocked) Icons.Rounded.ScreenLockRotation else Icons.Rounded.ScreenRotation, "Rotation lock")
        }
        IconButton(onFill) { Icon(Icons.Rounded.AspectRatio, if (fill) "Fit to screen" else "Fill screen", tint = if (fill) Glow else Color.White) }
        IconButton({ activity.enterPip() }) { Icon(Icons.Rounded.PictureInPictureAlt, "Picture in picture") }
    }
    val elapsed = formatTime(seekPreview ?: position)
    val left = "-" + formatTime((duration - (seekPreview ?: position)).coerceAtLeast(0))
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .45f))) {
        if (isGlass) {
            val behind = behindControls()
            val buttons: @Composable (Modifier) -> Unit = { m ->
                Row(m.glass(behind).horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) { media(); tools() }
            }
            Column(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassIconButton(GlassIcons.Close, "Close player", behind, onClose, size = 48.dp)
                    title()
                    if (wide) buttons(Modifier)
                }
                if (!wide) buttons(Modifier.align(Alignment.End))
            }
            GlassTransport(n, playing, busy, behind, !wide, Arrangement.spacedBy(if (wide) 24.dp else 8.dp), Modifier.align(Alignment.Center), onInteract)
            Box(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp, vertical = 8.dp)) {
                // Beside the bar and not around it: glass clips what's in it, and the preview stands above.
                Box(Modifier.matchParentSize().glass(behind, RoundedCornerShape(28.dp)))
                val time = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
                val bar: @Composable (Modifier) -> Unit = { SeekBar(n, position, duration, buffered, seekPreview, onSeek, onSeekDone, it) }
                if (wide) Row(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(elapsed, style = time, maxLines = 1)
                    bar(Modifier.weight(1f).padding(horizontal = 16.dp))
                    Text(left, style = time, maxLines = 1)
                } else Column(Modifier.padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 12.dp)) {
                    bar(Modifier.fillMaxWidth())
                    Row {
                        Text(elapsed, Modifier.weight(1f), style = time)
                        Text(left, style = time)
                    }
                }
            }
            return@Box
        }

        // Top: back, title, cast, tracks, settings.
        Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Close player") }
            title()
            media()
        }

        Row(Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(40.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ player.seekBack(); onInteract() }, Modifier.size(64.dp)) { Icon(Icons.Rounded.Replay10, "Back 10 seconds", Modifier.size(40.dp)) }
            IconButton(
                { if (playing) player.pause() else player.play(); onInteract() },
                Modifier.size(80.dp).background(Color.White.copy(alpha = .14f), CircleShape),
            ) { Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (playing) "Pause" else "Play", Modifier.size(52.dp)) }
            IconButton({ player.seekForward(); onInteract() }, Modifier.size(64.dp)) { Icon(Icons.Rounded.Forward10, "Forward 10 seconds", Modifier.size(40.dp)) }
        }

        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(elapsed, Modifier.width(64.dp), style = MaterialTheme.typography.labelLarge)
                SeekBar(n, position, duration, buffered, seekPreview, onSeek, onSeekDone, Modifier.weight(1f).padding(horizontal = 8.dp))
                Text(
                    left, Modifier.width(64.dp),
                    style = MaterialTheme.typography.labelLarge, textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                tools()
                if (n.next != null) IconButton({ playback.playNext() }) { Icon(Icons.Rounded.SkipNext, if (n.next.isEpisode) "Next episode" else "Next") }
            }
        }
    }
}

/** Start over, 10 s back, play or pause (a spinner while it loads), 10 s on and what's next, each a round pane over [behind]. */
@Composable
private fun GlassTransport(
    n: NowPlaying, playing: Boolean, busy: Boolean, behind: Backdrop, small: Boolean, arrangement: Arrangement.Horizontal, modifier: Modifier = Modifier, onInteract: () -> Unit = {},
) {
    val playback = App.it.playback
    val player = playback.player
    val side = if (small) 44.dp else 48.dp
    val jump = if (small) 48.dp else 60.dp
    val main = if (small) 68.dp else 84.dp
    Row(modifier, arrangement, Alignment.CenterVertically) {
        GlassIconButton(GlassIcons.Previous, "Start over", behind, { player.seekTo(0); onInteract() }, size = side, glyph = side * .45f)
        GlassIconButton(Icons.Rounded.Replay10, "Back 10 seconds", behind, { player.seekBack(); onInteract() }, size = jump, glyph = jump * .55f)
        Box(contentAlignment = Alignment.Center) {
            val waiting = busy && !playing
            GlassIconButton(
                if (playing) GlassIcons.Pause else GlassIcons.Play, if (playing) "Pause" else "Play", behind, { if (playing) player.pause() else player.play(); onInteract() },
                size = main, glyph = main * .5f, color = if (waiting) Color.Transparent else Ink,
            )
            if (waiting) CircularProgressIndicator(Modifier.size(main * .45f), color = Ink)
        }
        GlassIconButton(Icons.Rounded.Forward10, "Forward 10 seconds", behind, { player.seekForward(); onInteract() }, size = jump, glyph = jump * .55f)
        GlassIconButton(
            GlassIcons.Next, if (n.next?.isEpisode != false) "Next episode" else "Next", behind, { playback.playNext() },
            size = side, glyph = side * .45f, enabled = n.next != null,
        )
    }
}

/**
 * Timeline: thin track with the buffered range, chapters as small gaps, and a thumb that grows while
 * dragging, with a trickplay thumbnail above it. Tap to jump, drag to scrub; the seek happens on release.
 */
@Composable
private fun SeekBar(
    n: NowPlaying,
    position: Long,
    duration: Long,
    buffered: Long,
    preview: Long?,
    onSeek: (Long) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val d = duration.coerceAtLeast(1)
    var dragging by remember { mutableStateOf(false) }
    val chapters = remember(n.item.id) { n.item.chapters.filter { it > 0 } }
    BoxWithConstraints(modifier.height(44.dp)) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        fun at(x: Float) = ((x / widthPx).coerceIn(0f, 1f) * d).toLong()
        val shown = preview ?: position
        if (preview != null) {
            val room = (maxWidth - 160.dp).coerceAtLeast(0.dp)
            Trickplay(n, preview, Modifier.align(Alignment.BottomStart).offset(x = (room * (preview.toFloat() / d)).coerceIn(0.dp, room), y = (-48).dp))
        }
        val track = if (isGlass) listOf(Glow, Glow) else listOf(Aurora.Glow, Aurora.Sky, Aurora.Violet)
        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(d) { detectTapGestures { onSeek(at(it.x)); onDone() } }
                .pointerInput(d) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true; onSeek(at(it.x)) },
                        onDragEnd = { dragging = false; onDone() },
                        onDragCancel = { dragging = false; onDone() },
                    ) { change, _ ->
                        change.consume()
                        onSeek(at(change.position.x))
                    }
                },
        ) {
            val h = (if (dragging) 6 else 4).dp.toPx()
            val y = size.height / 2
            val top = y - h / 2
            val r = CornerRadius(h / 2)
            fun bar(to: Float, color: Color) = drawRoundRect(color, Offset(0f, top), Size(size.width * to.coerceIn(0f, 1f), h), r)
            bar(1f, Color.White.copy(alpha = .22f))
            bar(buffered.toFloat() / d, Color.White.copy(alpha = .4f))
            val played = (shown.toFloat() / d).coerceIn(0f, 1f)
            drawRoundRect(Brush.horizontalGradient(track, endX = size.width.coerceAtLeast(1f)), Offset(0f, top), Size(size.width * played, h), r)
            // Chapter boundaries cut small gaps into the track.
            for (c in chapters) {
                val cx = size.width * c / d
                drawRect(Color.Black.copy(alpha = .7f), Offset(cx - 1.dp.toPx(), top), Size(2.dp.toPx(), h))
            }
            drawCircle(track[0], (if (dragging) 9 else 7).dp.toPx(), Offset(size.width * (shown.toFloat() / d).coerceIn(0f, 1f), y))
        }
    }
}

@Composable
private fun Trickplay(n: NowPlaying, at: Long, modifier: Modifier) {
    val info = remember(n.item.id) { n.item.trickplay() }
    Column(modifier.width(160.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (info != null && info.intervalMs > 0) {
            val index = (at / info.intervalMs).toInt().coerceAtMost(info.count - 1)
            val perTile = info.tileWidth * info.tileHeight
            val tile = index / perTile
            val x = index % perTile % info.tileWidth
            val y = index % perTile / info.tileWidth
            // One thumbnail is 160 dp wide; the tile image holds a grid of them.
            val thumbH = 160.dp * info.height / info.width
            Box(Modifier.width(160.dp).height(thumbH).clip(RoundedCornerShape(if (isGlass) 12.dp else 6.dp)).background(Bg)) {
                AsyncImage(
                    App.it.api.trickplayUrl(n.item.id, info.width, tile), null,
                    Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                        .requiredSize(160.dp * info.tileWidth, thumbH * info.tileHeight)
                        .offset(x = -(160.dp * x), y = -(thumbH * y)),
                    contentScale = ContentScale.FillBounds,
                )
            }
        }
        Text(formatTime(at), Modifier.padding(top = 2.dp).background(Bg.copy(alpha = .7f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp), style = MaterialTheme.typography.labelMedium)
    }
}

/** "Skip intro" / "Skip recap" while inside one, unless skipped automatically. */
@Composable
private fun SegmentButton(n: NowPlaying, position: Long, modifier: Modifier) {
    val seg = n.segments.firstOrNull { it.type in setOf("Intro", "Recap") && position in it.startMs until it.endMs - 1_000 } ?: return
    if (App.it.prefs.autoSkipIntro) return
    val label = if (seg.type == "Recap") "Skip recap" else "Skip intro"
    if (isGlass) GlassButton(label, { App.it.playback.skip(seg) }, modifier, GlassButtonKind.Glass)
    else OutlinedButton({ App.it.playback.skip(seg) }, modifier, colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = Bg.copy(alpha = .7f))) { Text(label) }
}

/** Next episode (or a suggestion when there is none) at the outro or in the last 30 s, with a countdown when autoplay is on. */
@Composable
private fun UpNext(n: NowPlaying, position: Long, duration: Long, modifier: Modifier) {
    val next = n.next ?: n.related ?: return
    val outro = n.segments.firstOrNull { it.type == "Outro" }
    val show = duration > 0 && (outro != null && position >= outro.startMs || duration - position < 30_000)
    var dismissed by remember(n.item.id) { mutableStateOf(false) }
    var cancelled by remember(n.item.id) { mutableStateOf(false) }
    if (!show || dismissed) return
    val playback = App.it.playback
    val autoplay = App.it.prefs.autoplayNext && n.next != null && !cancelled
    var left by remember(n.item.id) { mutableIntStateOf(10) }
    LaunchedEffect(n.item.id, autoplay) {
        if (!autoplay) return@LaunchedEffect
        while (left > 0) {
            delay(1_000)
            if (playback.player.isPlaying) left--
        }
        playback.playNext()
    }
    Row(
        modifier.widthIn(max = 380.dp).fillMaxWidth(.9f).floating(.92f, RoundedCornerShape(if (isGlass) 26.dp else 12.dp)).padding(if (isGlass) 12.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Picture(next.thumb ?: next.poster, 112.dp, Modifier.width(112.dp).aspectRatio(16f / 9).clip(RoundedCornerShape(if (isGlass) 14.dp else 8.dp)))
        Column(Modifier.weight(1f)) {
            val label = if (next.isEpisode) "Next episode" else "Up next"
            Text(
                when {
                    n.next == null -> "Watch next"
                    autoplay -> "$label in $left"
                    else -> label
                },
                style = MaterialTheme.typography.labelMedium, color = Glow,
            )
            Text(
                when {
                    !next.isEpisode -> next.name
                    n.next == null -> "${next.seriesName} · ${next.episodeLabel}"
                    else -> "${next.episodeLabel} · ${next.name}"
                },
                style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton({ playback.playNext() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text(if (autoplay) "Play now" else "Play") }
                if (autoplay) TextButton({ cancelled = true; playback.cancelAutoplay() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Cancel") }
                else TextButton({ dismissed = true; playback.cancelAutoplay() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Hide") }
            }
        }
    }
}

@Composable
private fun Note(text: String, modifier: Modifier) {
    var visible by remember(text) { mutableStateOf(true) }
    LaunchedEffect(text) { delay(4_000); visible = false }
    AnimatedVisibility(visible, modifier, enter = fadeIn(), exit = fadeOut()) { Pill(text) }
}

@Composable
private fun Pill(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.floating(.85f, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TracksSheet(n: NowPlaying, onDismiss: () -> Unit) {
    val playback = App.it.playback
    val audio: LazyListScope.() -> Unit = {
        item { SheetTitle("Audio") }
        items(n.streams.filter { it.isAudio }, key = { "a${it.index}" }) { s ->
            Choice(s.displayTitle, s.index == n.audio) { playback.selectAudio(s.index); onDismiss() }
        }
    }
    val subtitles: LazyListScope.() -> Unit = {
        item { SheetTitle("Subtitles") }
        item { Choice("Off", n.sub < 0) { playback.selectSubtitle(-1); onDismiss() } }
        items(n.streams.filter { it.isSub }, key = { "s${it.index}" }) { s ->
            Choice(s.displayTitle + if (s.isExternal) " · external" else "", s.index == n.sub) { playback.selectSubtitle(s.index); onDismiss() }
        }
    }
    if (isGlass) return GlassSheet(onDismiss, "Audio & subtitles") {
        LazyColumn(Modifier.padding(horizontal = 6.dp), contentPadding = PaddingValues(bottom = 16.dp)) { audio(); subtitles() }
    }
    ModalBottomSheet(onDismiss, containerColor = Raised) {
        Row(Modifier.fillMaxWidth().fillMaxHeight(.8f).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LazyColumn(Modifier.weight(1f)) { audio() }
            LazyColumn(Modifier.weight(1f)) { subtitles() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(n: NowPlaying, onDismiss: () -> Unit) {
    val playback = App.it.playback
    var speed by remember { mutableFloatStateOf(playback.player.playbackParameters.speed) }
    val inset = Modifier.padding(horizontal = if (isGlass) 16.dp else 0.dp)
    val rows: LazyListScope.() -> Unit = {
        item {
            // A group plays at one speed.
            if (!playback.syncPlay.following) {
                SheetTitle("Speed")
                val speeds: @Composable () -> Unit = {
                    for (s in listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f)) Chip("${s}×", { speed = s; playback.player.setPlaybackSpeed(s) }, selected = speed == s)
                }
                if (isGlass) FlowRow(inset, horizontalArrangement = Arrangement.spacedBy(6.dp)) { speeds() } else Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { speeds() }
            }
            SheetTitle("Quality", PaddingValues(top = 16.dp, bottom = 4.dp))
            Text(
                listOfNotNull(n.method.label, n.transcodeInfo, n.effective.label.takeIf { n.quality == Quality.Auto }?.let { "Auto: $it" }).joinToString(" · "),
                inset, style = MaterialTheme.typography.bodySmall,
            )
        }
        if (n.method != Method.Offline) items(Quality.entries) { q ->
            Choice(q.label, q == n.quality) { playback.setQuality(q); onDismiss() }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
    if (isGlass) return GlassSheet(onDismiss, "Quality & speed") { LazyColumn(Modifier.padding(horizontal = 6.dp), content = rows) }
    ModalBottomSheet(onDismiss, containerColor = Raised) { LazyColumn(Modifier.fillMaxWidth().padding(horizontal = 16.dp), content = rows) }
}

@Composable
private fun SheetTitle(text: String, padding: PaddingValues = PaddingValues(vertical = 8.dp)) {
    if (isGlass) Text(text, Modifier.padding(horizontal = 16.dp).padding(padding).semantics { heading() }, style = MaterialTheme.typography.titleSmall, color = Sub)
    else Text(text, Modifier.padding(padding), style = MaterialTheme.typography.titleMedium, color = Violet)
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    if (isGlass) return GlassChoiceRow(label, selected, onClick)
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = if (selected) Glow else Color.White, style = MaterialTheme.typography.bodyLarge)
        if (selected) Icon(Icons.Rounded.Check, null, tint = Glow)
    }
}

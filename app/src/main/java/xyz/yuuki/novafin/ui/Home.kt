package xyz.yuuki.novafin.ui

import xyz.yuuki.glass.material.behindControls
import xyz.yuuki.glass.material.glass
import xyz.yuuki.glass.page.GlassCard
import xyz.yuuki.novafin.ui.glass.isGlass
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.media3.cast.MediaRouteButton
import coil3.compose.AsyncImage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.HomeSection
import xyz.yuuki.novafin.Item
import xyz.yuuki.novafin.Recommendation
import xyz.yuuki.novafin.Session

data class HomeData(val resume: List<Item>, val nextUp: List<Item>, val views: List<Item>, val latest: List<Pair<Item, List<Item>>>, val top: List<Item>, val recs: List<Recommendation> = emptyList())

/** Page title with the cast button, and on phones the account button that opens settings. */
@Composable
fun Header(title: String, modifier: Modifier = Modifier, inGrid: Boolean = false) {
    // Grids already pad their content by 16 dp.
    Row(modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(start = if (inGrid) 0.dp else 16.dp, end = if (inGrid) 0.dp else 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
        HeaderActions()
    }
}

/** The cast button and, on phones, the account button: a [Header]'s end, or the actions of a tab's glass page. */
@Composable
fun HeaderActions() = Row(verticalAlignment = Alignment.CenterVertically) {
    val nav = LocalNav.current
    if (isGlass) Box(Modifier.size(44.dp).glass(behindControls(), CircleShape), Alignment.Center) { MediaRouteButton(Modifier.size(44.dp)) } else MediaRouteButton(Modifier.size(48.dp))
    if (!isTablet()) Box(
        Modifier.padding(start = if (isGlass) 8.dp else 4.dp).size(if (isGlass) 44.dp else 36.dp).clip(CircleShape).background(Violet).clickable(onClickLabel = "Open settings") { nav.go(Route.Settings) }.semantics { contentDescription = "Settings" },
        contentAlignment = Alignment.Center,
    ) {
        Text(App.it.prefs.userName?.take(1)?.uppercase() ?: "?", style = MaterialTheme.typography.titleMedium)
        // Users without a Jellyfin picture 404 here, leaving the initial visible.
        AsyncImage(App.it.api.userImageUrl(108), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
fun HomeScreen() {
    val api = App.it.api
    val nav = LocalNav.current
    val sections = App.it.prefs.homeSections
    val load = rememberLoad("home:${sections.joinToString(",") { it.name }}") {
        coroutineScope {
            val resume = if (HomeSection.Resume in sections) async { api.resume() } else null
            val next = if (HomeSection.NextUp in sections) async { api.nextUp() } else null
            val top = if (HomeSection.TopUnwatched in sections) async {
                // The server lets fully watched series through IsUnplayed, so drop them here.
                runCatching { api.items(types = "Movie,Series", filters = "IsUnplayed", sort = "CommunityRating,Descending", limit = 30, extra = listOf("minCommunityRating" to 7)).items.filterNot { it.userData.played }.take(20) }.getOrDefault(emptyList())
            } else null
            // The libraries row needs the views too.
            val views = if (HomeSection.Latest in sections || HomeSection.Libraries in sections) api.views() else emptyList()
            val latest = if (HomeSection.Latest in sections) views.map { v -> async { v to runCatching { api.latest(v.id) }.getOrDefault(emptyList()) } } else emptyList()
            val recs = if (HomeSection.Recommended in sections) async { runCatching { api.recommendations(null, categories = 2) }.getOrDefault(emptyList()) } else null
            val resumed = resume?.await().orEmpty()
            val upNext = next?.await().orEmpty()
            val topRated = top?.await().orEmpty()
            val shown = (resumed + upNext + topRated).mapTo(HashSet()) { it.id }
            // Small libraries get the same few movies in every category; each title is shown once, unwatched, never the movie it's based on.
            val picks = recs?.await().orEmpty().map { r -> r.copy(items = r.items.filter { i -> !i.userData.played && i.name != r.baseline && shown.add(i.id) }) }.filter { it.items.isNotEmpty() }
            HomeData(resumed, upNext, views, latest.awaitAll(), topRated, picks)
        }
    }
    // Never blocks or fails Home.
    val other = rememberLoad("home:other-device") { runCatching { api.sessions().firstOrNull { it.userName == App.it.prefs.userName && it.nowPlaying != null } }.getOrNull() }
    val list = rememberLazyListState()
    LaunchedEffect(nav.retap) { if (nav.retap > 0) list.animateScrollToItem(0) }
    val tablet = isTablet()
    val play = rememberPlay()

    val d = load.data
    val hero = if (tablet) d?.resume?.firstOrNull() ?: d?.nextUp?.firstOrNull() else null
    val showHero = @Composable { hero?.let { Hero(it) { play(it, null, null, null) } } ?: Header("Home") }
    Page("Home", list, load.loading && load.data != null, load.refresh, { HeaderActions() }, showHero, bleed = hero != null) {
        if (isGlass && hero != null) item { showHero() }
        other.data?.takeIf { it.id !in dismissedSessions }?.let { s -> item(key = "other-device") { OtherDevice(s, { play(s.nowPlaying!!, s.positionMs, null, null) }) { dismissedSessions.add(s.id) } } }
        when {
            d != null -> {
                for (section in sections) when (section) {
                    HomeSection.Resume -> item(key = "resume") { ItemRow("Continue watching", d.resume, thumbs = true) }
                    HomeSection.NextUp -> item(key = "nextup") { ItemRow("Next up", d.nextUp, thumbs = true) }
                    HomeSection.Latest -> for ((view, items) in d.latest) item(key = "latest-${view.id}") { ItemRow("Latest in ${view.name}", items) }
                    HomeSection.TopUnwatched -> item(key = "top") { ItemRow("Top rated, not watched yet", d.top) }
                    HomeSection.Libraries -> item(key = "libraries") { Libraries(d.views) }
                    HomeSection.Recommended -> for (rec in d.recs) item(key = "rec-${rec.type}-${rec.baseline}") { ItemRow(rec.title, rec.items) }
                }
            }
            load.error != null -> item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    ErrorState(load.error, load.refresh)
                    AuroraButton({ nav.tab(Route.Downloads) }) { Text("Watch downloads") }
                }
            }
            else -> item { LoadingRows() }
        }
    }
}

// Until the app restarts.
private val dismissedSessions = mutableStateListOf<String>()

/** Playback of this user on another device, with a shortcut to carry on here. */
@Composable
private fun OtherDevice(session: Session, onContinue: () -> Unit, onClose: () -> Unit) {
    val item = session.nowPlaying ?: return
    val title = if (item.isEpisode) listOfNotNull(item.seriesName, item.episodeLabel, item.name).joinToString(" · ") else item.name
    Row(
        Modifier.margins().padding(vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(if (isGlass) 26.dp else 12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Playing on ${session.deviceName}", style = MaterialTheme.typography.labelMedium, color = Sub)
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        TextButton(onContinue) { Text("Continue here") }
        IconButton(onClose) { Icon(Icons.Rounded.Close, "Dismiss") }
    }
}

/** Tablet home: a large backdrop for what to resume. */
@Composable
private fun Hero(item: Item, onPlay: () -> Unit) {
    val nav = LocalNav.current
    // On a phone on its side the whole of it still fits.
    val height = if (isGlass) minOf(460.dp, LocalConfiguration.current.screenHeightDp.dp * .75f) else 460.dp
    val quiet = if (isGlass) Ink else Sub
    Box(Modifier.fillMaxWidth().height(height).clickable { nav.open(item) }) {
        Picture(item.backdrop ?: item.thumb, 1600.dp, Modifier.fillMaxSize().scrim())
        if (!isGlass) {
            TopScrim()
            Header("", Modifier.align(Alignment.TopStart))
        }
        Column(Modifier.align(Alignment.BottomStart).then(if (isGlass) Modifier.margins().padding(vertical = 20.dp) else Modifier.padding(32.dp)).widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val logo = item.logo
            if (logo != null) AsyncImage(imageModel(logo, 360.dp), item.seriesName ?: item.name, Modifier.height(96.dp).widthIn(max = 360.dp), contentScale = ContentScale.Fit, alignment = Alignment.BottomStart)
            else Text(item.seriesName ?: item.name, style = MaterialTheme.typography.displaySmall)
            Text(listOfNotNull(item.episodeLabel, item.name.takeIf { item.isEpisode }).joinToString(" · "), style = MaterialTheme.typography.titleMedium, color = quiet)
            item.overview?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = quiet, maxLines = 3, overflow = TextOverflow.Ellipsis) }
            AuroraButton(onPlay) {
                Icon(Icons.Rounded.PlayArrow, null)
                Spacer(Modifier.width(6.dp))
                Text(if (item.userData.positionMs > 0) "Resume ${formatTime(item.userData.positionMs)}" else "Play")
            }
            ProgressLine(item, Modifier.width(240.dp).clip(RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
private fun Libraries(views: List<Item>) {
    val nav = LocalNav.current
    Section("Libraries") {
        LazyRow(contentPadding = marginValues(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(views, key = { it.id }) { v ->
                val open = {
                    LibraryState.selected = v.id
                    nav.tab(Route.Library)
                }
                if (isGlass) GlassCard(v.name, open, width = 220.dp, aspectRatio = 16f / 9) { Picture(v.poster, 220.dp, Modifier.fillMaxSize()) }
                else Column(Modifier.width(220.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = open)) {
                    Picture(v.poster, 220.dp, Modifier.fillMaxWidth().height(124.dp).clip(RoundedCornerShape(8.dp)))
                    Text(v.name, Modifier.padding(top = 6.dp, start = 2.dp), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

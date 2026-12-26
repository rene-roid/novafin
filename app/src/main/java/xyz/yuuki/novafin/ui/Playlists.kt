package xyz.yuuki.novafin.ui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import xyz.yuuki.glass.controls.GlassButton
import xyz.yuuki.glass.controls.GlassButtonKind
import xyz.yuuki.glass.controls.GlassSegments
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.material.Glyph
import xyz.yuuki.glass.nav.GlassBarButton
import xyz.yuuki.glass.overlay.GlassMenuButton
import xyz.yuuki.glass.overlay.GlassMenuItem
import xyz.yuuki.glass.overlay.GlassSheet
import xyz.yuuki.glass.page.GlassGroupRow
import xyz.yuuki.glass.page.GlassLoading
import xyz.yuuki.glass.page.GlassPage
import xyz.yuuki.glass.page.GlassPlaceholderRow
import xyz.yuuki.glass.page.GlassRow
import xyz.yuuki.glass.theme.GlassText
import xyz.yuuki.novafin.ui.glass.isGlass
import xyz.yuuki.novafin.ui.glass.Chip
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import xyz.yuuki.novafin.ui.glass.AlertDialog
import xyz.yuuki.novafin.ui.glass.DropdownMenu
import xyz.yuuki.novafin.ui.glass.DropdownMenuItem
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import androidx.compose.material3.MaterialTheme
import xyz.yuuki.novafin.ui.glass.OutlinedButton
import xyz.yuuki.novafin.ui.glass.OutlinedTextField
import androidx.compose.material3.Text
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import xyz.yuuki.novafin.ApiException
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.Item
import xyz.yuuki.novafin.PlayerActivity

private val entryId = { it: Item -> it.json.optString("PlaylistItemId") }

private fun playQueue(ctx: Context, items: List<Item>, index: Int) {
    if (items.isEmpty()) return
    App.it.playback.playQueue(items, index)
    ctx.startActivity(Intent(ctx, PlayerActivity::class.java))
}

private fun forgetPlaylists(id: String? = null) {
    forgetUi("playlists")
    id?.let { forgetUi("playlist:$it") }
}

private val Item.rowTitle get() = if (isEpisode) seriesName ?: name else name
private val Item.rowText get() = listOfNotNull(if (isEpisode) "$episodeLabel · $name" else year?.toString(), runTimeMs.takeIf { it > 0 }?.let(::formatRuntime)).joinToString(" · ")

/** A 16:9 picture at the start of a glass row, with how far it's been watched. */
@Composable
private fun RowThumb(item: Item) = Box(Modifier.width(100.dp).aspectRatio(16f / 9).clip(RoundedCornerShape(8.dp))) {
    Picture(item.thumb ?: item.poster, 100.dp, Modifier.fillMaxSize())
    ProgressLine(item, Modifier.align(Alignment.BottomCenter))
}

/** Stands in for rows with a [RowThumb] while they load. */
private fun LazyListScope.rowPlaceholders() = items(6) { GlassPlaceholderRow(leading = 56.dp, minHeight = 72.dp) }

@Composable
private fun NewPlaylistDialog(error: String?, onCreate: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismiss, title = { Text("New playlist") },
        text = {
            OutlinedTextField(
                name, { name = it }, singleLine = true, label = { Text("Name") }, isError = error != null,
                supportingText = error?.let { { Text(it) } },
            )
        },
        confirmButton = {
            if (isGlass) AuroraButton({ onCreate(name.trim()) }, enabled = name.isNotBlank()) { Text("Create") }
            else TextButton({ onCreate(name.trim()) }, enabled = name.isNotBlank()) { Text("Create") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun PlaylistsScreen() {
    val api = App.it.api
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    val load = rememberLoad("playlists") { api.playlists() }
    var creating by remember { mutableStateOf(false) }
    var createError by remember { mutableStateOf<String?>(null) }
    val list = load.data
    fun new() {
        createError = null
        creating = true
    }

    if (isGlass) GlassPage("Playlists", actions = { GlassBarButton(GlassIcons.Add, "New playlist", onClick = ::new) }) {
        items(list.orEmpty(), key = { it.id }) { p ->
            GlassRow(
                p.name, subtitle = p.childCount.takeIf { it > 0 }?.let(::titleCount), onClick = { nav.go(Route.Playlist(p.id, p.name)) }, minHeight = 72.dp,
                divider = p != list?.last(), leading = { RowThumb(p) }, trailing = { Glyph(GlassIcons.Forward, size = 14.dp, color = Faint) },
            )
        }
        when {
            list == null && load.error != null -> item { ErrorState(load.error, load.refresh) }
            list == null -> rowPlaceholders()
            list.isEmpty() -> item { Empty("No playlists yet. Add titles from their page with Add to playlist.", "New playlist", ::new) }
        }
    } else LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column {
                PageTop("Playlists")
                OutlinedButton(::new, Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                    Text("New playlist", Modifier.padding(start = 8.dp))
                }
            }
        }
        if (list != null) items(list.size, key = { list[it].id }) { i ->
            val p = list[i]
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { nav.go(Route.Playlist(p.id, p.name)) },
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Picture(p.thumb ?: p.poster, 150.dp, Modifier.width(150.dp).aspectRatio(16f / 9).clip(RoundedCornerShape(8.dp)))
                Column(Modifier.weight(1f)) {
                    Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    p.childCount.takeIf { it > 0 }?.let { Text(titleCount(it), style = MaterialTheme.typography.bodySmall, color = Sub) }
                }
            }
        }
        when {
            list == null && load.error != null -> item { ErrorState(load.error, load.refresh) }
            list == null -> item { LoadingRows() }
            list.isEmpty() -> item { Empty("No playlists yet. Add titles from their page with Add to playlist.") }
        }
    }
    if (creating) NewPlaylistDialog(createError, { name ->
        scope.launch {
            try {
                val id = api.withFailover { api.createPlaylist(name, emptyList()) }
                forgetPlaylists()
                creating = false
                nav.go(Route.Playlist(id, name))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                createError = loadError(e)
            }
        }
    }, { creating = false })
}

@Composable
fun PlaylistScreen(id: String, name: String) {
    val api = App.it.api
    val nav = LocalNav.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val load = rememberLoad("playlist:$id") { api.playlistItems(id) }
    val items = load.data.orEmpty()
    var edit by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    val list = rememberLazyListState()

    fun change(block: suspend () -> Unit) = scope.launch {
        try {
            api.withFailover { block() }
            forgetPlaylists()
            load.refresh()
            note = null
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            if (e is ApiException && e.code == 403) { note = "Only the owner can change this playlist"; edit = false } else note = loadError(e)
            if (isGlass) list.animateScrollToItem(0)
        }
    }

    val total = items.sumOf { it.runTimeMs }
    val summary = titleCount(items.size) + if (total > 0) " · ${formatRuntime(total)}" else ""

    if (isGlass) return GlassPage(name, state = list, actions = if (items.isEmpty()) null else ({
        GlassBarButton(if (edit) GlassIcons.Check else GlassIcons.Edit, if (edit) "Done" else "Edit", color = if (edit) Glow else Ink) { edit = !edit }
    })) {
        item(key = "top") {
            Column(Modifier.margins().padding(bottom = 10.dp)) {
                if (load.data != null) Text(summary, style = MaterialTheme.typography.bodyMedium, color = Sub)
                if (items.isNotEmpty()) Row(Modifier.padding(top = 14.dp).widthIn(max = 480.dp), Arrangement.spacedBy(10.dp)) {
                    GlassButton("Play all", { playQueue(ctx, items, 0) }, Modifier.weight(1f), icon = GlassIcons.Play)
                    GlassButton("Shuffle", { playQueue(ctx, items.shuffled(), 0) }, Modifier.weight(1f), GlassButtonKind.Tinted, GlassIcons.Shuffle)
                }
                note?.let { Text(it, Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodyMedium, color = Dusk) }
            }
        }
        itemsIndexed(items, key = { i, it -> entryId(it).ifEmpty { it.id + i } }) { i, it ->
            // While editing, the picture's place is the remove button's, to leave the title its room.
            GlassRow(
                it.rowTitle, Modifier.animateItem(), it.rowText, onClick = if (edit) null else ({ nav.open(it) }), minHeight = 72.dp, divider = i < items.lastIndex,
                leading = {
                    if (edit) IconButton({ change { api.removeFromPlaylist(id, listOf(entryId(it))) } }) { Icon(GlassIcons.Minus, "Remove ${it.rowTitle}", tint = Dusk) }
                    else RowThumb(it)
                },
                trailing = {
                    if (edit) Row {
                        IconButton({ change { api.movePlaylistItem(id, entryId(it), i - 1) } }, enabled = i > 0) { Icon(GlassIcons.Up, "Move up", Modifier.size(20.dp)) }
                        IconButton({ change { api.movePlaylistItem(id, entryId(it), i + 1) } }, enabled = i < items.lastIndex) { Icon(GlassIcons.Down, "Move down", Modifier.size(20.dp)) }
                    } else IconButton({ playQueue(ctx, items, i) }) { Icon(GlassIcons.Play, "Play from here", Modifier.size(20.dp)) }
                },
            )
        }
        when {
            load.data == null && load.error != null -> item { ErrorState(load.error, load.refresh) }
            load.data == null -> rowPlaceholders()
            items.isEmpty() -> item { Empty("This playlist is empty") }
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.padding(end = 16.dp)) {
                PageTop(name)
                if (load.data != null) {
                    Text(summary, Modifier.padding(start = 16.dp), style = MaterialTheme.typography.bodySmall, color = Sub)
                    Row(Modifier.padding(start = 16.dp, top = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (items.isNotEmpty()) {
                            AuroraButton({ playQueue(ctx, items, 0) }) { Icon(Icons.Rounded.PlayArrow, null); Text("Play all", Modifier.padding(start = 6.dp)) }
                            OutlinedButton({ playQueue(ctx, items.shuffled(), 0) }, Modifier.heightIn(min = 48.dp)) { Icon(Icons.Rounded.Shuffle, null, Modifier.size(18.dp)); Text("Shuffle", Modifier.padding(start = 6.dp)) }
                        }
                        Chip("Edit", { edit = !edit }, selected = edit, shape = RoundedCornerShape(20.dp))
                    }
                }
                note?.let { Text(it, Modifier.padding(start = 16.dp, top = 8.dp), style = MaterialTheme.typography.bodySmall, color = Sub) }
            }
        }
        itemsIndexed(items, key = { i, it -> entryId(it).ifEmpty { it.id + i } }) { i, it ->
            Row(
                Modifier.fillMaxWidth().clickable { nav.open(it) }.padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(130.dp).aspectRatio(16f / 9).clip(RoundedCornerShape(8.dp))) {
                    Picture(it.thumb ?: it.poster, 130.dp, Modifier.fillMaxSize())
                    ProgressLine(it, Modifier.align(Alignment.BottomCenter))
                }
                Column(Modifier.weight(1f)) {
                    Text(it.rowTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(it.rowText, style = MaterialTheme.typography.bodySmall, color = Sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (edit) {
                    IconButton({ change { api.movePlaylistItem(id, entryId(it), i - 1) } }, enabled = i > 0) { Icon(Icons.Rounded.ArrowUpward, "Move up") }
                    IconButton({ change { api.movePlaylistItem(id, entryId(it), i + 1) } }, enabled = i < items.lastIndex) { Icon(Icons.Rounded.ArrowDownward, "Move down") }
                    IconButton({ change { api.removeFromPlaylist(id, listOf(entryId(it))) } }) { Icon(Icons.Rounded.Close, "Remove") }
                } else IconButton({ playQueue(ctx, items, i) }) { Icon(Icons.Rounded.PlayArrow, "Play from here") }
            }
        }
        when {
            load.data == null && load.error != null -> item { ErrorState(load.error, load.refresh) }
            load.data == null -> item { LoadingRows() }
            items.isEmpty() -> item { Empty("This playlist is empty") }
        }
    }
}

@Composable
fun AddToPlaylistDialog(item: Item, onDismiss: () -> Unit) {
    val app = App.it
    val api = app.api
    val scope = rememberCoroutineScope()
    val load = rememberLoad("playlists") { api.playlists() }
    var top by remember { mutableStateOf(app.prefs.playlistAddToTop) }
    var message by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun add(pick: Item?, newName: String? = null) = scope.launch {
        busy = true
        try {
            val target = api.withFailover {
                if (pick == null) return@withFailover api.createPlaylist(newName!!, listOf(item.id)) to newName
                api.addToPlaylist(pick.id, listOf(item.id))
                if (top) {
                    // The new entry has no id until the list is read again.
                    val entry = api.playlistItems(pick.id).lastOrNull { it.id == item.id }?.let(entryId)
                    if (!entry.isNullOrEmpty()) api.movePlaylistItem(pick.id, entry, 0)
                }
                pick.id to pick.name
            }
            forgetPlaylists(target.first)
            failed = false
            message = "Added to ${target.second}"
            creating = false
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            failed = true
            message = if (e is ApiException && e.code == 403) "Only the owner can change this playlist" else loadError(e)
        }
        busy = false
    }

    fun pickTop(v: Boolean) {
        top = v
        app.prefs.playlistAddToTop = v
    }
    val close = if (message != null && !failed) "Done" else "Cancel"
    if (isGlass) GlassSheet(onDismiss, "Add to playlist") {
        if (message != null) {
            GlassText(message!!, Modifier.padding(horizontal = 22.dp, vertical = 8.dp), color = if (failed) Dusk else Ink)
            GlassButton(close, onDismiss, Modifier.padding(horizontal = 22.dp).padding(top = 8.dp, bottom = 20.dp).fillMaxWidth(), if (failed) GlassButtonKind.Tinted else GlassButtonKind.Filled)
        } else {
            GlassSegments(listOf("At the end", "At the start"), if (top) 1 else 0, { pickTop(it == 1) }, Modifier.padding(horizontal = 22.dp).padding(bottom = 8.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 6.dp).padding(bottom = 16.dp)) {
                GlassGroupRow("New playlist…", icon = GlassIcons.Add, onClick = { creating = true }, enabled = !busy, chevron = false)
                load.data?.forEach { p -> GlassGroupRow(p.name, icon = GlassIcons.Playlist, onClick = { add(p) }, enabled = !busy, chevron = false) }
                if (load.data == null) { if (load.error != null) ErrorState(load.error, load.refresh) else GlassLoading() }
            }
        }
    } else AlertDialog(
        onDismiss, title = { Text("Add to playlist") },
        text = {
            Column {
                if (message != null) Text(message!!, color = if (failed) MaterialTheme.colorScheme.error else Glow, style = MaterialTheme.typography.bodyMedium)
                else {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(false to "Add to the end", true to "Add to the start").forEach { (v, label) ->
                            Chip(label, { pickTop(v) }, selected = top == v, shape = RoundedCornerShape(20.dp))
                        }
                    }
                    Gap(8.dp)
                    val list = load.data
                    Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                        TextButton({ creating = true }, enabled = !busy) { Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Text("New playlist…", Modifier.padding(start = 8.dp)) }
                        list?.forEach { p -> TextButton({ add(p) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(p.name, Modifier.fillMaxWidth(), maxLines = 1, overflow = TextOverflow.Ellipsis) } }
                        when {
                            list == null && load.error != null -> ErrorState(load.error, load.refresh)
                            list == null -> Text("Loading…", style = MaterialTheme.typography.bodySmall, color = Sub)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text(close) } },
    )
    if (creating) NewPlaylistDialog(if (failed) message else null, { add(null, it) }, { creating = false })
}

private enum class FavType(val label: String, val types: String) {
    All("All", "Movie,Series,Episode"), Movies("Movies", "Movie"), Shows("Shows", "Series"), Episodes("Episodes", "Episode")
}

private val favSorts = listOf("Name" to "SortName,Ascending", "Date added" to "DateCreated,Descending", "Release date" to "PremiereDate,Descending", "Recently watched" to "DatePlayed,Descending")

@Composable
fun FavoritesScreen() {
    val api = App.it.api
    val prefs = App.it.prefs
    val nav = LocalNav.current
    var type by rememberSaveable { mutableStateOf(FavType.All) }
    var sort by remember { mutableStateOf(prefs.sort("favorites")) }
    var menu by remember { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    val list = rememberLazyListState()
    val episodes = type == FavType.Episodes
    val across = if (!isGlass) 1 else if (episodes) thumbColumns() else posterColumns()
    val paged = rememberPaged(
        type, sort, lastVisible = { if (isGlass) list.lastVisible * across else grid.lastVisible },
        toTop = { if (isGlass) list.scrollToItem(0) else grid.scrollToItem(0) },
    ) { start -> api.items(types = type.types, sort = sort, filters = "IsFavorite", start = start) }
    fun pickSort(s: String) {
        sort = s
        prefs.setSort("favorites", s)
    }

    val poster = posterWidth()
    val thumb = if (isTablet()) 340.dp else 230.dp
    if (isGlass) return GlassPage("Favourites", state = list, actions = {
        GlassMenuButton(icon = GlassIcons.Sort, label = "Sort") {
            favSorts.forEach { (label, v) -> GlassMenuItem(label, checked = v == sort) { pickSort(v) } }
        }
    }) {
        item(key = "types") {
            Row(Modifier.horizontalScroll(rememberScrollState()).margins().padding(top = 8.dp), Arrangement.spacedBy(8.dp)) {
                FavType.entries.forEach { t -> Chip(t.label, { type = t }, selected = type == t) }
            }
            if (paged.total >= 0) Text(titleCount(paged.total), Modifier.margins().padding(top = 4.dp), style = MaterialTheme.typography.bodySmall, color = Sub)
        }
        if (episodes) thumbGrid(paged.items, across, thumb, nav::open) else posterGrid(paged.items, across, poster, nav::open)
        if (paged.total < 0 && paged.error == null) gridPlaceholders(across, if (episodes) 16f / 9 else 2f / 3)
        paged.error?.let { item { ErrorState(it, paged::retry) } }
        if (paged.total == 0) item { Empty("No favourites yet. Tap the heart on a title's page.") }
    }
    LazyVerticalGrid(
        GridCells.Adaptive(poster), Modifier.fillMaxSize(), grid,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                PageTop("Favourites")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FavType.entries.forEach { t -> Chip(t.label, { type = t }, selected = type == t, shape = RoundedCornerShape(20.dp)) }
                    Box {
                        OutlinedButton({ menu = true }, Modifier.heightIn(min = 48.dp)) {
                            Text("Sort: ${favSorts.firstOrNull { it.second == sort }?.first ?: "Name"}")
                            Icon(Icons.Rounded.ArrowDropDown, null)
                        }
                        DropdownMenu(menu, { menu = false }) {
                            favSorts.forEach { (label, v) ->
                                DropdownMenuItem({ Text(label, color = if (v == sort) Glow else Color.Unspecified) }, { menu = false; pickSort(v) })
                            }
                        }
                    }
                }
                if (paged.total >= 0) Text(titleCount(paged.total), Modifier.padding(vertical = 4.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
        items(paged.items, key = { it.id }, span = { GridItemSpan(if (it.isEpisode) minOf(2, maxLineSpan) else 1) }) { item ->
            if (item.isEpisode) ThumbCard(item, thumb, Modifier.fillMaxWidth()) { nav.open(item) }
            else PosterCard(item, poster, Modifier.fillMaxWidth()) { nav.open(item) }
        }
        if (paged.total < 0 && paged.error == null) item(span = { GridItemSpan(maxLineSpan) }) { LoadingRows() }
        paged.error?.let { item(span = { GridItemSpan(maxLineSpan) }) { ErrorState(it, paged::retry) } }
        if (paged.total == 0) item(span = { GridItemSpan(maxLineSpan) }) { Empty("No favourites yet. Tap the heart on a title's page.") }
    }
}

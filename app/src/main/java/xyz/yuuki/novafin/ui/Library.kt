package xyz.yuuki.novafin.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import xyz.yuuki.glass.controls.GlassButton
import xyz.yuuki.glass.controls.GlassButtonKind
import xyz.yuuki.glass.controls.GlassSearchField
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.material.Glyph
import xyz.yuuki.glass.nav.GlassBarButton
import xyz.yuuki.glass.nav.GlassBarButtons
import xyz.yuuki.glass.overlay.GlassMenuButton
import xyz.yuuki.glass.overlay.GlassMenuDivider
import xyz.yuuki.glass.overlay.GlassMenuItem
import xyz.yuuki.glass.overlay.GlassSheet
import xyz.yuuki.glass.page.GlassCard
import xyz.yuuki.glass.page.GlassPage
import xyz.yuuki.glass.page.GlassPlaceholderCard
import xyz.yuuki.glass.page.GlassRow
import xyz.yuuki.glass.page.GlassSection
import xyz.yuuki.glass.page.columns
import xyz.yuuki.glass.page.glassGrid
import xyz.yuuki.glass.theme.GlassText
import xyz.yuuki.glass.theme.GlassType
import xyz.yuuki.novafin.Api
import xyz.yuuki.novafin.ui.glass.isGlass
import xyz.yuuki.novafin.ui.glass.Chip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import androidx.compose.material3.MaterialTheme
import xyz.yuuki.novafin.ui.glass.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.Item
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import xyz.yuuki.novafin.ui.glass.CircularProgressIndicator
import xyz.yuuki.novafin.ui.glass.DropdownMenu
import xyz.yuuki.novafin.ui.glass.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import xyz.yuuki.novafin.ui.glass.HorizontalDivider
import xyz.yuuki.novafin.ui.glass.ModalBottomSheet
import xyz.yuuki.novafin.ui.glass.OutlinedButton
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
import xyz.yuuki.novafin.LibraryFilter
import xyz.yuuki.novafin.QueryFilters
import xyz.yuuki.novafin.Resolution
import xyz.yuuki.novafin.Watched
import xyz.yuuki.novafin.toggle

object LibraryState {
    var selected by mutableStateOf<String?>(null)
    // Per library, for the app session only.
    val filters = mutableStateMapOf<String, LibraryFilter>()
}

private val sorts = listOf(
    "Name" to "SortName,Ascending",
    "Recently added" to "DateCreated,Descending",
    "Release date" to "PremiereDate,Descending",
    "Rating" to "CommunityRating,Descending",
    "Recently watched" to "DatePlayed,Descending",
    "New episodes" to "DateLastContentAdded,Descending",
    "Random" to "Random,Ascending",
)

// New episodes are for series only; movies don't have them.
private fun sortsFor(view: Item?) = sorts.filter { it.second != "DateLastContentAdded,Descending" || view?.collectionType !in setOf("movies", "boxsets", "musicvideos") }

private fun typesFor(view: Item) = when (view.collectionType) {
    "movies" -> "Movie"
    "tvshows" -> "Series"
    "boxsets" -> "BoxSet"
    "musicvideos" -> "MusicVideo"
    else -> "Movie,Series,Video"
}

/** Titles loaded 100 at a time. [total] is -1 until the first are in. */
class Paged {
    var items by mutableStateOf(listOf<Item>())
    var total by mutableStateOf(-1)
    var error by mutableStateOf<String?>(null)
    var retries by mutableStateOf(0)
        private set

    fun retry() {
        error = null
        retries++
    }
}

/** Starts again when [keys] change, and loads the next page when [lastVisible], the index of an item, comes near the end. A null [load] waits. */
@Composable
fun rememberPaged(vararg keys: Any?, lastVisible: () -> Int, toTop: suspend () -> Unit = {}, load: (suspend (start: Int) -> Api.Page)?): Paged {
    val paged = remember(*keys) { Paged() }
    val seen by rememberUpdatedState(lastVisible)
    LaunchedEffect(paged, paged.retries) {
        load ?: return@LaunchedEffect
        // In glass a retry stays where it failed.
        if (!isGlass || paged.items.isEmpty()) toTop()
        snapshotFlow { seen() }.distinctUntilChanged().collect { last ->
            val have = paged.items.size
            if ((paged.total < 0 || have < paged.total) && last >= have - 20) {
                try {
                    val page = App.it.api.withFailover { load(have) }
                    if (paged.items.size == have) {
                        paged.items += page.items
                        paged.total = page.total
                    }
                    paged.error = null
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    paged.error = loadError(e)
                }
            }
        }
    }
    return paged
}

val LazyGridState.lastVisible get() = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
/** The last row: times the columns it's near enough an item's index, a few rows ahead for what's over the grid. */
val LazyListState.lastVisible get() = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

fun titleCount(n: Int) = if (n == 1) "1 title" else "$n titles"

/** [margins] for what's over a grid: Classic's grids pad their own content. */
@Composable
fun Modifier.gridMargins(): Modifier = if (isGlass) margins() else this

@Composable
fun posterWidth() = if (isTablet()) 160.dp else 100.dp

/** How many posters fit across a glass page: three on a phone. */
@Composable
fun posterColumns() = columns(if (isTablet()) 140.dp else 96.dp, 12.dp)

@Composable
fun thumbColumns() = columns(if (isTablet()) 240.dp else 150.dp, 12.dp)

fun LazyListScope.posterGrid(items: List<Item>, across: Int, width: Dp, onOpen: (Item) -> Unit) =
    glassGrid(items, across, { it.id }, gap = 12.dp) { item, cell -> PosterCard(item, width, cell) { onOpen(item) } }

fun LazyListScope.thumbGrid(items: List<Item>, across: Int, width: Dp, onOpen: (Item) -> Unit) =
    glassGrid(items, across, { it.id }, gap = 12.dp) { item, cell -> ThumbCard(item, width, cell) { onOpen(item) } }

/** Stands in for a grid while it loads. */
fun LazyListScope.gridPlaceholders(across: Int, aspectRatio: Float = 2f / 3) =
    glassGrid(List(across * 4) { it }, across, { "loading:$it" }, gap = 12.dp) { _, cell -> GlassPlaceholderCard(cell, null, aspectRatio) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen() {
    val api = App.it.api
    val prefs = App.it.prefs
    val views = rememberLoad("views") { api.views() }
    val all = views.data.orEmpty()
    val view = all.firstOrNull { it.id == LibraryState.selected } ?: all.firstOrNull()
    var sort by remember(view?.id) { mutableStateOf(view?.let { prefs.sort(it.id) } ?: "SortName,Ascending") }
    val filter = view?.let { LibraryState.filters[it.id] } ?: LibraryFilter()
    fun setFilter(f: LibraryFilter) = view?.let { LibraryState.filters[it.id] = f }
    var sheet by remember { mutableStateOf(false) }
    var surprise by remember(view?.id, filter) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val grid = rememberLazyGridState()
    val list = rememberLazyListState()
    val across = if (isGlass) posterColumns() else 1
    val nav = LocalNav.current
    LaunchedEffect(nav.retap) { if (nav.retap > 0) grid.animateScrollToItem(0) }
    val paged = rememberPaged(
        view?.id, sort, filter, lastVisible = { if (isGlass) list.lastVisible * across else grid.lastVisible },
        toTop = { if (isGlass) list.scrollToItem(0) else grid.scrollToItem(0) },
        load = view?.let { v -> { start -> filter.query.let { q -> api.items(parentId = v.id, types = typesFor(v), sort = sort, filters = q.filters, start = start, extra = q.extra) } } },
    )

    fun pickSort(s: String) {
        sort = s
        view?.let { prefs.setSort(it.id, s) }
    }
    fun surpriseMe() {
        val v = view ?: return
        scope.launch {
            // Only unwatched, whatever the watched filter says.
            val q = filter.copy(watched = Watched.Unwatched).query
            surprise = try {
                val pick = api.withFailover { api.items(parentId = v.id, types = typesFor(v), sort = "Random,Ascending", filters = q.filters, limit = 1, extra = q.extra) }.items.firstOrNull()
                if (pick != null) nav.open(pick)
                if (pick == null) "No unwatched titles to pick from" else null
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                loadError(e)
            }
            if (isGlass && surprise != null) list.animateScrollToItem(0)
        }
    }

    val poster = posterWidth()
    val top: @Composable () -> Unit = {
        Column {
            if (!isGlass) Header("Library", inGrid = true)
            if (views.error != null && all.isEmpty()) ErrorState(views.error, views.refresh)
            LazyRow(Modifier.padding(top = 8.dp), contentPadding = if (isGlass) marginValues() else PaddingValues(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Chip("Favourites", { nav.go(Route.Favorites) }, icon = if (isGlass) GlassIcons.HeartFill else Icons.Rounded.Favorite, shape = RoundedCornerShape(20.dp)) }
                item { Chip("Playlists", { nav.go(Route.Playlists) }, icon = if (isGlass) GlassIcons.Playlist else Icons.AutoMirrored.Rounded.PlaylistPlay, shape = RoundedCornerShape(20.dp)) }
                items(all, key = { it.id }) { v ->
                    Chip(v.name, { LibraryState.selected = v.id }, selected = v.id == view?.id, shape = RoundedCornerShape(20.dp))
                }
            }
            if (!isGlass) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SortMenu(sort, sortsFor(view), ::pickSort)
                OutlinedButton({ sheet = true }, Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Tune, null, Modifier.size(18.dp))
                    Text(if (filter.chips.isEmpty()) "Filters" else "Filters (${filter.chips.size})", Modifier.padding(start = 8.dp))
                }
                IconButton(::surpriseMe) { Icon(Icons.Rounded.Shuffle, "Surprise me") }
            }
            surprise?.let { Text(it, Modifier.gridMargins().padding(top = 4.dp), style = MaterialTheme.typography.bodySmall, color = Sub) }
            if (!filter.isEmpty) Row(Modifier.horizontalScroll(rememberScrollState()).gridMargins(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                filter.chips.forEach { c ->
                    Chip(c.label, { setFilter(c.without) }, selected = true, remove = "Remove ${c.label}")
                }
                TextButton({ setFilter(LibraryFilter()) }) { Text("Clear all") }
            }
            if (paged.total >= 0) Text(titleCount(paged.total), Modifier.gridMargins().padding(vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = Sub)
        }
    }
    val nothing: @Composable () -> Unit = {
        if (filter.isEmpty) Empty("Nothing here") else Empty("No titles match these filters", "Clear filters") { setFilter(LibraryFilter()) }
    }

    if (isGlass) GlassPage("Library", state = list, actions = {
        GlassBarButtons {
            GlassBarButton(GlassIcons.Filter, "Filters", color = if (filter.isEmpty) Ink else Glow) { sheet = true }
            GlassMenuButton(label = "Sort and more") {
                val (by, order) = sort.split(',').let { it[0] to it.getOrElse(1) { "Ascending" } }
                sortsFor(view).forEach { (label, value) -> GlassMenuItem(label, checked = value.substringBefore(',') == by) { pickSort(value) } }
                GlassMenuDivider()
                listOf("Ascending", "Descending").forEach { GlassMenuItem(it, checked = it == order) { pickSort("$by,$it") } }
                GlassMenuDivider()
                GlassMenuItem("Surprise me", GlassIcons.Shuffle, onClick = ::surpriseMe)
            }
        }
        Spacer(Modifier.width(8.dp))
        HeaderActions()
    }) {
        item(key = "top") { top() }
        posterGrid(paged.items, across, poster, nav::open)
        if (paged.total < 0 && paged.error == null && (view != null || views.data == null && views.error == null)) gridPlaceholders(across)
        paged.error?.let { item { ErrorState(it, paged::retry) } }
        if (paged.total == 0) item { nothing() }
    } else LazyVerticalGrid(
        GridCells.Adaptive(poster), Modifier.fillMaxSize(), grid,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { top() }
        items(paged.items, key = { it.id }) { item -> PosterCard(item, poster, Modifier.fillMaxWidth()) { nav.open(item) } }
        paged.error?.let { item(span = { GridItemSpan(maxLineSpan) }) { ErrorState(it, null) } }
        if (paged.total == 0) item(span = { GridItemSpan(maxLineSpan) }) { nothing() }
    }
    if (sheet && view != null) FilterSheet(view, filter, ::setFilter) { sheet = false }
}

@Composable
private fun SortMenu(sort: String, choices: List<Pair<String, String>>, onSort: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val (by, order) = sort.split(',').let { it[0] to it.getOrElse(1) { "Ascending" } }
    val desc = order == "Descending"
    Box {
        OutlinedButton({ open = true }, Modifier.heightIn(min = 48.dp)) {
            Text("Sort: ${sorts.firstOrNull { it.second.substringBefore(',') == by }?.first ?: by}")
            Icon(if (desc) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward, if (desc) "Descending" else "Ascending", Modifier.padding(start = 6.dp).size(18.dp))
        }
        DropdownMenu(open, { open = false }) {
            choices.forEach { (label, value) ->
                DropdownMenuItem({ Text(label, color = if (value.substringBefore(',') == by) Glow else Color.Unspecified) }, { open = false; onSort(value) })
            }
            HorizontalDivider()
            DropdownMenuItem(
                { Text(if (desc) "Descending" else "Ascending") }, { onSort("$by,${if (desc) "Ascending" else "Descending"}") },
                trailingIcon = { Icon(if (desc) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward, null) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(view: Item, f: LibraryFilter, onChange: (LibraryFilter) -> Unit, onDismiss: () -> Unit) {
    val facets = rememberLoad("filters:${view.id}") {
        val api = App.it.api
        runCatching { api.queryFilters(view.id, typesFor(view)) }.getOrElse { QueryFilters(api.genres(view.id, typesFor(view)), emptyList(), emptyList()) }
    }
    val decades = remember { (1950..java.time.Year.now().value step 10).map { it / 10 * 10 }.distinct() }
    @Composable fun Title(t: String) =
        if (isGlass) GlassText(t, Modifier.padding(top = 18.dp, bottom = 2.dp).semantics { heading() }, GlassType.Headline)
        else Text(t, Modifier.padding(top = 16.dp, bottom = 4.dp), style = MaterialTheme.typography.titleSmall)
    val choices: @Composable () -> Unit = {
        Title("Watched")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Watched.entries.forEach { w -> Chip(w.label, { onChange(f.copy(watched = w)) }, selected = f.watched == w) }
        }
        Title("Favourites")
        Chip("Favourites only", { onChange(f.copy(favourites = !f.favourites)) }, selected = f.favourites)
        Title("Genres")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            facets.data?.genres.orEmpty().forEach { g -> Chip(g, { onChange(f.copy(genres = f.genres.toggle(g))) }, selected = g in f.genres) }
        }
        if (facets.data == null) {
            if (facets.error != null) ErrorState(facets.error, facets.refresh) else CircularProgressIndicator(Modifier.padding(8.dp).size(24.dp), strokeWidth = 2.dp)
        }
        if (facets.data?.ratings?.isNotEmpty() == true) {
            Title("Rating")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                facets.data.ratings.forEach { g -> Chip(g, { onChange(f.copy(ratings = f.ratings.toggle(g))) }, selected = g in f.ratings) }
            }
        }
        Title("Decades")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            decades.forEach { d -> Chip("${d}s", { onChange(f.copy(decades = f.decades.toggle(d))) }, selected = d in f.decades) }
        }
        Title("Resolution")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Resolution.entries.forEach { r -> Chip(r.label, { onChange(f.copy(resolution = r.takeIf { f.resolution != r })) }, selected = f.resolution == r) }
        }
    }
    if (isGlass) GlassSheet(onDismiss, "Filters") {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 12.dp)) { choices() }
        GlassButton("Clear all", { onChange(LibraryFilter()) }, Modifier.padding(horizontal = 22.dp).padding(top = 8.dp, bottom = 20.dp).fillMaxWidth(), GlassButtonKind.Tinted, enabled = !f.isEmpty)
    } else ModalBottomSheet(onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Filters", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton({ onChange(LibraryFilter()) }, enabled = !f.isEmpty) { Text("Clear all") }
            }
            choices()
        }
    }
}

private enum class SearchType(val label: String, val types: String?) {
    All("All", "Movie,Series,Episode"), Movies("Movies", "Movie"), Shows("Shows", "Series"), Episodes("Episodes", "Episode"), People("People", null)
}

@Composable
fun SearchScreen() {
    val api = App.it.api
    val prefs = App.it.prefs
    val nav = LocalNav.current
    val keyboard = LocalSoftwareKeyboardController.current
    var query by rememberSaveable { mutableStateOf("") }
    var debounced by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(SearchType.All) }
    var recents by remember { mutableStateOf(prefs.recentSearches) }
    fun save(q: String) {
        if (q.isEmpty()) return
        recents = (listOf(q) + recents.filterNot { it.equals(q, true) }).take(8)
        prefs.recentSearches = recents
    }
    LaunchedEffect(query) {
        delay(300)
        debounced = query.trim()
    }
    val focus = remember { FocusRequester() }
    // Glass waits for a tap: the keyboard would take the dock away.
    LaunchedEffect(Unit) { if (!isGlass && query.isEmpty()) runCatching { focus.requestFocus() } }
    val searching = debounced.length >= 2
    val titles = if (searching && type.types != null) rememberLoad("search:$debounced:${type.name}") { api.items(search = debounced, types = type.types, sort = "SortName,Ascending", limit = 60).items } else null
    val people = if (searching && (type == SearchType.All || type == SearchType.People)) rememberLoad("people:$debounced") { api.people(debounced) } else null
    val thumb = if (isTablet()) 340.dp else 230.dp
    val poster = posterWidth()
    fun open(item: Item) {
        save(debounced)
        nav.open(item)
    }
    fun searchNow() {
        debounced = query.trim()
        save(debounced)
    }
    fun again(recent: String) {
        query = recent
        debounced = recent
        save(recent)
    }
    fun clearRecents() {
        recents = emptyList()
        prefs.recentSearches = emptyList()
    }
    val found = titles?.data.orEmpty()
    val folks = people?.data.orEmpty()
    val loaders = listOfNotNull(titles, people)
    val all = type == SearchType.All
    val movies = found.filter { !it.isEpisode && !it.isSeries }
    val shows = found.filter { it.isSeries }
    val episodes = found.filter { it.isEpisode }
    val failed = loaders.firstOrNull { it.error != null }
    val loading = failed == null && loaders.any { it.loading }
    val types: @Composable () -> Unit = {
        Row(Modifier.horizontalScroll(rememberScrollState()).gridMargins(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SearchType.entries.forEach { t -> Chip(t.label, { type = t }, selected = type == t, shape = RoundedCornerShape(20.dp)) }
        }
    }
    val nothing: @Composable () -> Unit = {
        if (failed != null) ErrorState(failed.error!!, { loaders.forEach { it.refresh() } })
        else Empty("No results for “$debounced”" + if (all) "" else " in ${type.label}")
    }

    if (isGlass) {
        val across = posterColumns()
        val thumbs = thumbColumns()
        return GlassPage("Search", actions = { HeaderActions() }) {
            item(key = "field") {
                GlassSearchField(
                    query, { query = it }, Modifier.margins().padding(top = 10.dp, bottom = 8.dp).fillMaxWidth().heightIn(min = 50.dp),
                    "Movies, shows, episodes, people", busy = searching && loading, onSearch = ::searchNow,
                )
            }
            item(key = "types") { types() }
            if (!searching) {
                if (recents.isEmpty()) item { Empty("Search your libraries by title or person") }
                else {
                    item(key = "recents") { GlassSection("Recent searches") { TextButton(::clearRecents) { Text("Clear") } } }
                    items(recents, key = { "r:$it" }) { r -> GlassRow(r, onClick = { again(r) }, divider = r != recents.last(), minHeight = 50.dp, leading = { Glyph(GlassIcons.History, color = Sub) }) }
                }
                return@GlassPage
            }
            fun section(title: String, any: Boolean, grid: () -> Unit) {
                if (!any) return
                if (all) item(key = title) { GlassSection(title) }
                grid()
            }
            section("Movies", movies.isNotEmpty()) { posterGrid(movies, across, poster, ::open) }
            section("Shows", shows.isNotEmpty()) { posterGrid(shows, across, poster, ::open) }
            section("Episodes", episodes.isNotEmpty()) { thumbGrid(episodes, thumbs, thumb, ::open) }
            section("People", folks.isNotEmpty()) {
                glassGrid(folks, across, { "p:${it.id}" }) { p, cell ->
                    GlassCard(p.name, { open(p) }, cell, width = null, shape = CircleShape) { Picture(p.poster, poster, Modifier.fillMaxSize()) }
                }
            }
            if (found.isEmpty() && folks.isEmpty()) {
                if (loading) { if (type == SearchType.Episodes) gridPlaceholders(thumbs, 16f / 9) else gridPlaceholders(across) }
                else item { nothing() }
            }
        }
    }

    LazyVerticalGrid(
        GridCells.Adaptive(poster), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Header("Search", inGrid = true)
                OutlinedTextField(
                    query, { query = it }, Modifier.fillMaxWidth().padding(vertical = 8.dp).focusRequester(focus),
                    placeholder = { Text("Movies, shows, episodes, people") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Rounded.Close, "Clear") } },
                    shape = RoundedCornerShape(28.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        searchNow()
                        keyboard?.hide()
                    }),
                )
                types()
            }
        }
        if (!searching) {
            if (recents.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { Empty("Search your libraries by title or person") }
            else {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent searches", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        TextButton(::clearRecents) { Text("Clear") }
                    }
                }
                items(recents, key = { "r:$it" }, span = { GridItemSpan(maxLineSpan) }) { r ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp)).clickable { again(r) },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.History, null, tint = Sub)
                        Text(r, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            return@LazyVerticalGrid
        }
        fun header(text: String) = if (all) item(span = { GridItemSpan(maxLineSpan) }) { Text(text, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleLarge) } else Unit
        if (movies.isNotEmpty()) {
            header("Movies")
            items(movies, key = { it.id }) { item -> PosterCard(item, poster, Modifier.fillMaxWidth()) { open(item) } }
        }
        if (shows.isNotEmpty()) {
            header("Shows")
            items(shows, key = { it.id }) { item -> PosterCard(item, poster, Modifier.fillMaxWidth()) { open(item) } }
        }
        if (episodes.isNotEmpty()) {
            header("Episodes")
            items(episodes, key = { it.id }, span = { GridItemSpan(minOf(2, maxLineSpan)) }) { item -> ThumbCard(item, thumb, Modifier.fillMaxWidth()) { open(item) } }
        }
        if (folks.isNotEmpty()) {
            header("People")
            items(folks, key = { "p:${it.id}" }) { p ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { open(p) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Picture(p.poster, poster, Modifier.fillMaxWidth(.8f).aspectRatio(1f).clip(CircleShape))
                    Text(p.name, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
        }
        if (found.isEmpty() && folks.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            if (loading) Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) { CircularProgressIndicator() } else nothing()
        }
    }
}

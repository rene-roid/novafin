package xyz.yuuki.novafin.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import xyz.yuuki.glass.page.GlassPage
import xyz.yuuki.novafin.ui.glass.isGlass
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import xyz.yuuki.novafin.App

/** Titles across every library for one genre or one person. */
@Composable
fun BrowseScreen(route: Route.Browse) {
    val api = App.it.api
    val nav = LocalNav.current
    val person = route.personId?.let { id -> rememberLoad("person:$id") { api.item(id) }.data }
    val grid = rememberLazyGridState()
    val list = rememberLazyListState()
    val across = if (isGlass) posterColumns() else 1
    val paged = rememberPaged(route, lastVisible = { if (isGlass) list.lastVisible * across else grid.lastVisible }) { start ->
        if (route.personId != null) api.items(types = "Movie,Series", sort = "PremiereDate,Descending", start = start, extra = listOf("personIds" to route.personId))
        else api.items(types = "Movie,Series", sort = "CommunityRating,Descending", start = start, extra = listOf("genres" to route.genre))
    }

    val poster = posterWidth()
    val top: @Composable () -> Unit = {
        Column(Modifier.gridMargins()) {
            if (!isGlass) PageTop(route.title)
            if (route.personId != null) Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = if (isGlass) Alignment.CenterVertically else Alignment.Top) {
                Box(Modifier.size(if (isGlass) 104.dp else 88.dp).clip(CircleShape).background(Raised)) {
                    AsyncImage(api.personImageUrl(route.personId, if (isGlass) 320 else 240), route.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                person?.overview?.let { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Sub, maxLines = 6, overflow = TextOverflow.Ellipsis) }
            }
            if (paged.total >= 0) Text(titleCount(paged.total), Modifier.padding(vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = Sub)
        }
    }
    if (isGlass) return GlassPage(route.title, state = list) {
        item(key = "top") { top() }
        posterGrid(paged.items, across, poster, nav::open)
        if (paged.total < 0 && paged.error == null) gridPlaceholders(across)
        paged.error?.let { item { ErrorState(it, paged::retry) } }
        if (paged.total == 0) item { Empty("Nothing here") }
    }
    LazyVerticalGrid(
        GridCells.Adaptive(poster), Modifier.fillMaxSize(), grid,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { top() }
        items(paged.items, key = { it.id }) { item -> PosterCard(item, poster, Modifier.fillMaxWidth()) { nav.open(item) } }
        if (paged.total < 0 && paged.error == null) item(span = { GridItemSpan(maxLineSpan) }) { LoadingRows() }
        paged.error?.let { item(span = { GridItemSpan(maxLineSpan) }) { ErrorState(it, paged::retry) } }
        if (paged.total == 0) item(span = { GridItemSpan(maxLineSpan) }) { Empty("Nothing here") }
    }
}

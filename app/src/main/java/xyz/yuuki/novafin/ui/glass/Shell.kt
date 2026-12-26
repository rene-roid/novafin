package xyz.yuuki.novafin.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.material.glass
import xyz.yuuki.glass.nav.GlassScaffold
import xyz.yuuki.glass.nav.GlassStack
import xyz.yuuki.glass.nav.GlassTab
import xyz.yuuki.glass.nav.rememberGlassDockState
import xyz.yuuki.glass.page.GlassEmptyState
import xyz.yuuki.glass.theme.GlassText
import xyz.yuuki.glass.theme.GlassType
import xyz.yuuki.novafin.ui.LocalNav
import xyz.yuuki.novafin.ui.Route
import xyz.yuuki.novafin.ui.castAccessory

private val tabs = listOf(
    GlassTab("Home", GlassIcons.Home),
    GlassTab("Library", GlassIcons.Library),
    GlassTab("Search", GlassIcons.Search),
    GlassTab("Downloads", GlassIcons.Downloaded),
)
private val sidebar = listOf(GlassTab("Settings", GlassIcons.Settings))
private val roots = listOf(Route.Home, Route.Library, Route.Search, Route.Downloads, Route.Settings)

/** The app's frame in Liquid Glass. [banner] is what's wrong with the connection, null when nothing; [bannerText] keeps it while it leaves. */
@Composable
fun GlassShell(banner: String?, bannerText: String, page: @Composable (Route) -> Unit) {
    val nav = LocalNav.current
    val dock = rememberGlassDockState()
    GlassScaffold(
        tabs, roots.indexOf(nav.stack.first()), { nav.tab(roots[it]) }, state = dock, sidebarItems = sidebar, accessory = castAccessory(),
        onReselect = { if (nav.stack.size > 1) nav.tab(roots[it]) else dock.scrollToTop() },
        overlay = { behind ->
            AnimatedVisibility(
                banner != null, Modifier.align(Alignment.BottomCenter).offset { IntOffset(0, -dock.heightPx.toInt()) }.padding(horizontal = 20.dp, vertical = 12.dp),
                enter = fadeIn(), exit = fadeOut(),
            ) {
                GlassText(
                    bannerText, Modifier.glass(behind).semantics { liveRegion = LiveRegionMode.Polite }.padding(horizontal = 18.dp, vertical = 10.dp),
                    GlassType.SubheadBold, textAlign = TextAlign.Center,
                )
            }
        },
    ) {
        // Where there's room, Settings stays at the left and its pages open beside it.
        GlassStack(nav.stack, nav::back, listKey = Route.Settings, emptyDetail = { GlassEmptyState("Choose a setting", icon = GlassIcons.Settings) }) { page(it) }
    }
}

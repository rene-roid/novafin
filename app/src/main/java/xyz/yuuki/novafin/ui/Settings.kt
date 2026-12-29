package xyz.yuuki.novafin.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import xyz.yuuki.glass.controls.GlassSegments
import xyz.yuuki.glass.controls.GlassSlider
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.material.Glyph
import xyz.yuuki.glass.overlay.GlassMenuButton
import xyz.yuuki.glass.overlay.GlassMenuItem
import xyz.yuuki.glass.page.GlassChoiceRow
import xyz.yuuki.glass.page.GlassGroup
import xyz.yuuki.glass.page.GlassGroupContent
import xyz.yuuki.glass.page.GlassGroupFooter
import xyz.yuuki.glass.page.GlassGroupRow
import xyz.yuuki.glass.page.GlassMenuRow
import xyz.yuuki.glass.page.GlassPage
import xyz.yuuki.glass.page.GlassSwitchRow
import xyz.yuuki.glass.page.LocalPane
import xyz.yuuki.glass.theme.Appearance
import xyz.yuuki.glass.theme.GlassStyle
import xyz.yuuki.glass.theme.GlassTheme
import xyz.yuuki.glass.theme.glassSupported
import xyz.yuuki.novafin.ui.glass.isGlass
import xyz.yuuki.novafin.ui.glass.pickGlass
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import xyz.yuuki.novafin.HomeSection
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.PushPin
import xyz.yuuki.novafin.ui.glass.AlertDialog
import xyz.yuuki.novafin.ui.glass.HorizontalDivider
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import androidx.compose.material3.MaterialTheme
import xyz.yuuki.novafin.ui.glass.OutlinedTextField
import xyz.yuuki.novafin.ui.glass.RadioButton
import xyz.yuuki.novafin.ui.glass.Slider
import xyz.yuuki.novafin.ui.glass.Switch
import androidx.compose.material3.Text
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import xyz.yuuki.novafin.Account
import xyz.yuuki.novafin.Address
import xyz.yuuki.novafin.ApiException
import xyz.yuuki.novafin.Playback
import xyz.yuuki.novafin.AddressKind
import xyz.yuuki.novafin.Api
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.BuildConfig
import xyz.yuuki.novafin.Quality
import xyz.yuuki.novafin.addressKind
import xyz.yuuki.novafin.normalizeAddress
import xyz.yuuki.novafin.sameLang

/** Every language Java knows, as (ISO 639-2 code, English name), the common ones first. */
private val allLanguages: List<Pair<String, String>> by lazy {
    val common = listOf("eng", "jpn", "spa", "fra", "deu", "ita", "por", "kor", "zho", "rus")
    val all = java.util.Locale.getISOLanguages().mapNotNull { code ->
        val l = java.util.Locale.forLanguageTag(code)
        val iso3 = runCatching { l.isO3Language }.getOrNull()?.ifEmpty { null } ?: return@mapNotNull null
        iso3 to l.getDisplayLanguage(java.util.Locale.ENGLISH)
    }.distinctBy { it.first }.sortedBy { it.second }
    all.filter { it.first in common }.sortedBy { common.indexOf(it.first) } + all.filter { it.first !in common }
}

fun languageName(code: String) = allLanguages.firstOrNull { sameLang(it.first, code) }?.second ?: code
private val subModes = listOf(null to "Automatic", "Default" to "Default tracks", "Smart" to "When audio is foreign", "Always" to "Always", "OnlyForced" to "Only forced / signs", "None" to "Never")
private val colors = listOf(0xFFFFFFFF.toInt() to "White", 0xFFFFE9D2.toInt() to "Cream", 0xFFFFEB3B.toInt() to "Yellow", 0xFF8FE3FF.toInt() to "Cyan")

enum class SettingsSection(val title: String, val icon: ImageVector) {
    Account("Account & servers", Icons.Rounded.Person),
    Appearance("Appearance", Icons.Rounded.Palette),
    Home("Home screen", Icons.Rounded.Home),
    Playback("Playback", Icons.Rounded.PlayArrow),
    Languages("Languages & subtitles", Icons.Rounded.Translate),
    Quality("Streaming quality", Icons.Rounded.HighQuality),
    Downloads("Downloads & storage", Icons.Rounded.Download),
    About("About", Icons.Rounded.Info),
}

private fun onOff(b: Boolean) = if (b) "on" else "off"

private fun summary(s: SettingsSection): String {
    val app = App.it
    val p = app.prefs
    fun q(v: String?) = Quality.of(v).label.substringBefore(" ·")
    return when (s) {
        SettingsSection.Account -> "${p.serverName ?: "Jellyfin"} · ${p.addresses.size} ${if (p.addresses.size == 1) "address" else "addresses"}"
        SettingsSection.Appearance -> if (isGlass) "Liquid Glass" else "Classic"
        SettingsSection.Home -> "${p.homeSections.size} of ${HomeSection.entries.size} rows shown"
        SettingsSection.Playback -> "${if (p.autoplayNext) "Autoplay next" else "No autoplay"} · Skip intros ${onOff(p.autoSkipIntro)}"
        SettingsSection.Languages -> "Audio: ${p.audioLangs.joinToString(", ") { languageName(it) }.ifEmpty { "server default" }} · Subtitles: ${p.subLangs.joinToString(", ") { languageName(it) }.ifEmpty { "server default" }}"
        SettingsSection.Quality -> "Wi-Fi ${q(p.qualityWifi)} · Mobile ${q(p.qualityMobile)}"
        SettingsSection.Downloads -> "${q(p.downloadQuality)}${if (p.wifiOnlyDownloads) " · Wi-Fi only" else ""} · ${formatBytes(app.downloads.bytesUsed())} used"
        SettingsSection.About -> "Novafin ${BuildConfig.VERSION_NAME}"
    }
}

@Composable
fun SettingsPageScreen(section: SettingsSection) {
    Page(section.title) { item { Column(if (isGlass) Modifier else Modifier.widthIn(max = 720.dp)) { SettingsContent(section) } } }
}

@Composable
fun PageTop(title: String) {
    val nav = LocalNav.current
    Row(Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (nav.stack.size > 1) IconButton({ nav.back() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
        Text(title, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.headlineSmall)
    }
}

/** Rows that belong together: a card in glass, just the rows in Classic, under [title] if they have one. */
@Composable
fun Group(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    if (isGlass) return GlassGroup(title = title, content = content)
    Column {
        if (title != null) {
            HorizontalDivider(Modifier.padding(top = 16.dp), color = Ink.copy(alpha = .08f))
            Text(title, Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp), style = MaterialTheme.typography.labelLarge, color = Violet)
        }
        content()
    }
}

@Composable
fun Note(text: String) =
    if (isGlass) GlassGroupFooter(text) else Text(text, Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall, color = Sub)

/** One line of a [Group]. [opens] is for what leads to another page, [danger] for what signs out or deletes. */
@Composable
fun Row2(title: String, subtitle: String? = null, onClick: (() -> Unit)? = null, opens: Boolean = false, danger: Boolean = false, trailing: @Composable () -> Unit = {}) {
    if (isGlass) return GlassGroupRow(title, subtitle = subtitle, onClick = onClick, danger = danger, chevron = opens, trailing = trailing)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Sub) }
        }
        trailing()
        if (opens) Icon(Icons.Rounded.ChevronRight, null, tint = Faint)
    }
}

@Composable
private fun Toggle(title: String, subtitle: String? = null, get: () -> Boolean, set: (Boolean) -> Unit) {
    var on by remember { mutableStateOf(get()) }
    if (isGlass) GlassSwitchRow(title, on, { on = it; set(it) }, subtitle = subtitle)
    else Row2(title, subtitle, { on = !on; set(on) }) { Switch(on, { on = it; set(it) }) }
}

@Composable
private fun <T> Choice(title: String, options: List<Pair<T, String>>, get: () -> T, set: (T) -> Unit) {
    var value by remember { mutableStateOf(get()) }
    var open by remember { mutableStateOf(false) }
    val label = options.firstOrNull { it.first == value }?.second
    if (isGlass) return GlassMenuRow(title, label ?: "") { options.forEach { (v, l) -> GlassMenuItem(l, checked = v == value) { value = v; set(v) } } }
    Row2(title, label, { open = true })
    if (open) AlertDialog(
        { open = false },
        title = { Text(title) },
        text = {
            LazyColumn {
                itemsIndexed(options) { _, (v, label) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { value = v; set(v); open = false }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(value == v, { value = v; set(v); open = false })
                        Text(label)
                    }
                }
            }
        },
        confirmButton = { TextButton({ open = false }) { Text("Close") } },
    )
}

@Composable
private fun SliderRow(title: String, range: ClosedFloatingPointRange<Float>, label: (Float) -> String, get: () -> Float, set: (Float) -> Unit) {
    var v by remember { mutableStateOf(get()) }
    val body: @Composable ColumnScope.() -> Unit = {
        Row {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(label(v), style = MaterialTheme.typography.bodyMedium, color = Sub)
        }
        Slider(v, { v = it }, Modifier.semantics { contentDescription = title }, valueRange = range, onValueChangeFinished = { set(v) })
    }
    if (isGlass) GlassGroupContent(content = body) else Column(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp), content = body)
}

/** How the app looks: the style, and what only the glass lets you choose. */
@Composable
private fun AppearanceSettings() {
    val nav = LocalNav.current
    fun pick(glass: Boolean) {
        // Classic shows this page beside the list on a tablet, without a page of its own to stay on.
        if (glass && nav.stack.last() == Route.Settings) nav.go(Route.SettingsPage(SettingsSection.Appearance))
        pickGlass(glass)
    }
    val styles = listOf(Triple(true, "Liquid Glass", "Clear glass that bends what's under it, light or dark"), Triple(false, "Classic", "The aurora sky, always dark"))
    Group("Style") {
        for ((glass, name, about) in styles) {
            if (isGlass) GlassChoiceRow(name, glass, { pick(glass) }, subtitle = about)
            else Row2(name, about, { pick(glass) }.takeIf { !glass || glassSupported }) { RadioButton(!glass, { pick(glass) }, enabled = !glass || glassSupported) }
        }
    }
    if (!glassSupported) Note("Liquid Glass needs Android 13 or later.")
    AppIconPicker()
    if (!isGlass) return

    val style = GlassTheme.style
    GlassGroup(title = "Light or dark", footer = "Automatic follows the system.") {
        GlassGroupContent { GlassSegments(listOf("Automatic", "Light", "Dark"), style.appearance.ordinal, { style.appearance = Appearance.entries[it] }) }
    }
    GlassGroup(title = "Colour") {
        GlassGroupContent {
            FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(14.dp), Arrangement.spacedBy(12.dp)) {
                for ((color, name) in accents) {
                    val picked = style.accent == color
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(color).selectable(picked, role = Role.RadioButton) { style.accent = color }.semantics { contentDescription = name },
                        contentAlignment = Alignment.Center,
                    ) { if (picked) Glyph(GlassIcons.Check, size = 20.dp, color = Color.Black) }
                }
            }
        }
    }
    GlassGroup(title = "Glass", action = { if (style.tint != GlassStyle.DefaultTint) TextButton({ style.tint = GlassStyle.DefaultTint }) { Text("Reset") } }) {
        GlassGroupContent {
            GlassSlider(style.tint, { style.tint = it }, label = "Glass, from clear to tinted")
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}, Arrangement.SpaceBetween) {
                for (end in listOf("Clear", "Tinted")) Text(end, style = MaterialTheme.typography.bodySmall)
            }
        }
        GlassSwitchRow("Haptics", style.haptics, { style.haptics = it }, subtitle = "Short vibrations as you tap, hold and drag")
    }
}

private val accents = listOf(
    Aurora.Violet to "Violet", Aurora.Sky to "Sky", Aurora.Glow to "Teal",
    Color(0xFFFFB340) to "Amber", Color(0xFFFF6B5E) to "Coral", Aurora.Dusk to "Pink",
)

@Composable
private fun SettingsContent(section: SettingsSection) {
    val app = App.it
    val p = app.prefs
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var cacheCleared by remember { mutableStateOf(false) }
    var advanced by remember { mutableStateOf(false) }
    val streamPresets = Quality.entries.map { it to it.label }
    val downloadPresets = Quality.entries.filter { it != Quality.Auto }.map { it to it.label }

    when (section) {
        SettingsSection.Account -> {
            var others by remember { mutableStateOf(p.otherAccounts) }
            var switchTo by remember { mutableStateOf<Account?>(null) }
            var remove by remember { mutableStateOf<Account?>(null) }
            var quick by remember { mutableStateOf(false) }
            var busy by remember { mutableStateOf(false) }
            // In the app's scope: it has to finish even if this page goes away meanwhile.
            fun use(a: Account) {
                busy = true
                app.scope.launch(Dispatchers.Main) {
                    app.useAccount(a)
                    nav.tab(Route.Home)
                }
            }
            fun line(server: String?, address: String?, inUse: Boolean = false) =
                listOfNotNull(server ?: "Jellyfin", address?.let { addressKind(it).name }, "In use".takeIf { inUse }).joinToString(" · ")
            Group {
                Row2(p.userName ?: "", line(p.serverName, app.api.active, true))
                others.forEach { a ->
                    Row2(a.userName ?: "", line(a.serverName, a.active ?: a.addresses.firstOrNull()?.url), { if (!busy) { if (Playback.active) switchTo = a else use(a) } }) {
                        IconButton({ remove = a }, enabled = !busy) { Icon(Icons.Rounded.Delete, "Remove account") }
                    }
                }
                Row2("Add account", "Another server, or another user on this one", { nav.go(Route.AddAccount) }, opens = true)
                Row2("Approve a Quick Connect code", "Signs in another device as ${p.userName ?: "you"}", { quick = true })
            }
            switchTo?.let { a ->
                AlertDialog(
                    { switchTo = null },
                    title = { Text("Switch to ${a.userName ?: "this account"}?") },
                    text = { Text("This stops what's playing.") },
                    confirmButton = { TextButton({ switchTo = null; use(a) }) { Text("Switch") } },
                    dismissButton = { TextButton({ switchTo = null }) { Text("Cancel") } },
                )
            }
            remove?.let { a ->
                AlertDialog(
                    { remove = null },
                    title = { Text("Remove ${a.userName ?: "this account"} on ${a.serverName ?: "Jellyfin"}?") },
                    text = { Text("This device is signed out of that account. Its downloads stay on this device.") },
                    confirmButton = {
                        TextButton({
                            remove = null
                            others = p.otherAccounts.filterNot { it.same(a) }
                            p.otherAccounts = others
                            app.revoke(a)
                        }) { Text("Remove") }
                    },
                    dismissButton = { TextButton({ remove = null }) { Text("Cancel") } },
                )
            }
            if (quick) QuickConnectDialog { quick = false }
            Group {
                Row2("Server addresses", "${p.addresses.size} ways to reach this server · automatic switching", { nav.go(Route.Addresses) }, opens = true)
                Row2("Your devices", "See what your other devices are playing and continue here", { nav.go(Route.Devices) }, opens = true)
                Row2("Sign out", if (others.isEmpty()) "Downloads stay on this device" else "Continues with ${others[0].userName ?: "the next account"} on ${others[0].serverName ?: "Jellyfin"}", { confirmLogout = true }, danger = true)
            }
        }
        SettingsSection.Appearance -> AppearanceSettings()
        SettingsSection.Home -> {
            var enabled by remember { mutableStateOf(p.homeSections) }
            fun save(l: List<HomeSection>) {
                enabled = l
                p.homeSections = l
            }
            Note("Choose the rows on the home screen and their order. Home reloads with the new layout.")
            Group {
                (enabled + HomeSection.entries.filter { it !in enabled }).forEach { s ->
                    val i = enabled.indexOf(s)
                    Row2(s.label) {
                        if (i > 0) IconButton({ save(enabled.toMutableList().also { it.add(i - 1, it.removeAt(i)) }) }) { Icon(Icons.Rounded.ArrowUpward, "Move up") }
                        if (i >= 0 && i < enabled.lastIndex) IconButton({ save(enabled.toMutableList().also { it.add(i + 1, it.removeAt(i)) }) }) { Icon(Icons.Rounded.ArrowDownward, "Move down") }
                        Switch(i >= 0, { on -> save(if (on) enabled + s else enabled - s) })
                    }
                }
            }
        }
        SettingsSection.Playback -> Group {
            Toggle("Autoplay next episode", "Starts the next episode when one ends", { p.autoplayNext }) { p.autoplayNext = it }
            Toggle("Suggest a movie when one ends", "Shown in the last seconds; never plays on its own", { p.suggestRelated }) { p.suggestRelated = it }
            Toggle("Skip intros automatically", "Also recaps, when the server has detected them", { p.autoSkipIntro }) { p.autoSkipIntro = it }
            Toggle("Picture-in-picture when leaving", "Keeps the video in a small window", { p.autoPip }) { p.autoPip = it }
            Toggle("Keep audio playing in the background", "When picture-in-picture is off", { p.backgroundAudio }) { p.backgroundAudio = it }
            Toggle("Fill the screen by default", "Crops the edges instead of black bars", { p.zoomFill }) { p.zoomFill = it }
        }
        SettingsSection.Languages -> {
            Group("Languages") {
                LanguageList("Audio languages", p.serverAudioLang, { p.audioLangs }) { p.audioLangs = it }
                LanguageList("Subtitle languages", p.serverSubLang, { p.subLangs }) { p.subLangs = it }
                Choice("Show subtitles", subModes, { p.subMode }) { p.subMode = it }
            }
            Note("Automatic shows your subtitle languages when the audio isn't in one of them, or follows the server when none are set.")
            Note("The first language a video has is used. Changing tracks in a show or movie is remembered for it and wins over these.")
            Group("Subtitle style") {
                SliderRow("Size", .5f..2f, { "${(it * 100).toInt()} %" }, { p.subSize }) { p.subSize = it }
                Choice("Colour", colors, { p.subColor }) { p.subColor = it }
                Toggle("Background box", "A dark box behind the text", { p.subBackground }) { p.subBackground = it }
                SliderRow("Position from bottom", 0f..0.3f, { "${(it * 100).toInt()} %" }, { p.subBottom }) { p.subBottom = it }
            }
        }
        SettingsSection.Quality -> {
            Group {
                Choice("On Wi-Fi", streamPresets, { Quality.of(p.qualityWifi) }) { p.qualityWifi = it.name }
                Choice("On mobile data", streamPresets, { Quality.of(p.qualityMobile) }) { p.qualityMobile = it.name }
            }
            if (!isGlass) HorizontalDivider(Modifier.padding(top = 16.dp), color = Ink.copy(alpha = .08f))
            Group {
                Row2("Advanced", "Conversion and data saving", { advanced = !advanced }) { Icon(if (advanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, if (advanced) "Collapse" else "Expand", tint = Faint) }
                if (advanced) {
                    Toggle("Smart original", "Play the original file when it's already smaller than the preset", { p.smartOriginal }) { p.smartOriginal = it }
                    Toggle("Stereo downmix", "Converted streams use 2 channels; saves data on phones", { p.downmix }) { p.downmix = it }
                    Toggle("Smaller images on mobile data", "Loads lower resolution posters", { p.smallImagesOnMobile }) { p.smallImagesOnMobile = it }
                    Toggle("Convert AV1 on the server", "For phones that stutter on AV1", { p.preferTranscodeAv1 }) { p.preferTranscodeAv1 = it }
                }
            }
            if (advanced) Note("This server converts video with the CPU in H.264. Turning on hardware acceleration and HEVC encoding in the Jellyfin dashboard makes converted streams and downloads about half the size.")
        }
        SettingsSection.Downloads -> {
            Group {
                Choice("Download quality", downloadPresets, { Quality.of(p.downloadQuality, Quality.Medium) }) { p.downloadQuality = it.name }
                Toggle("Keep all audio languages", "Downloads the original file when the phone can play it", { p.keepBothAudio }) { p.keepBothAudio = it }
                Toggle("Wi-Fi only", "Pauses downloads on mobile data", { p.wifiOnlyDownloads }) { app.downloads.setWifiOnly(it) }
                Choice("Storage limit", listOf(0 to "Unlimited", 10 to "10 GB", 25 to "25 GB", 50 to "50 GB", 100 to "100 GB"), { p.storageLimitGb }) { p.storageLimitGb = it }
                if (app.getExternalFilesDirs(null).size > 1) Toggle(
                    "Save to SD card", "Applies after restarting the app; existing downloads stay where they are", { p.storageSd },
                ) { p.storageSd = it }
                Choice("Delete watched downloads", listOf(-1 to "Never", 0 to "Right away", 1 to "After a day", 7 to "After a week"), { p.autoDeleteDays }) { p.autoDeleteDays = it }
                Choice("Episodes to keep ahead", listOf(1 to "1", 2 to "2", 3 to "3", 5 to "5", 10 to "10"), { p.smartEpisodes }) { p.smartEpisodes = it }
            }
            Group("Storage") {
                Row2("Storage used", "${formatBytes(app.downloads.bytesUsed())} of downloads · ${formatBytes(app.downloads.freeBytes())} free")
                Row2("Delete all downloads", "Removes every downloaded video from this device", { confirmDeleteAll = true }, danger = true)
                Choice("Image cache", listOf(128 to "128 MB", 256 to "256 MB", 512 to "512 MB", 1024 to "1 GB"), { p.imageCacheMb }) { p.imageCacheMb = it }
                Row2("Clear image cache", if (cacheCleared) "Cleared" else "Posters and backdrops load again when needed", {
                    scope.launch(Dispatchers.IO) {
                        SingletonImageLoader.get(app).diskCache?.clear()
                        SingletonImageLoader.get(app).memoryCache?.clear()
                        cacheCleared = true
                    }
                })
            }
        }
        SettingsSection.About -> Group { Row2("Novafin ${BuildConfig.VERSION_NAME}", "Jellyfin ${p.serverVersion ?: "?"}") }
    }

    if (confirmLogout) AlertDialog(
        { confirmLogout = false },
        title = { Text("Sign out?") },
        text = { Text("Downloads stay on this device.") },
        confirmButton = {
            TextButton({
                confirmLogout = false
                app.playback.stop()
                scope.launch {
                    app.api.logout()
                    app.signOut()?.let { it.join(); nav.tab(Route.Home) }
                }
            }) { Text("Sign out") }
        },
        dismissButton = { TextButton({ confirmLogout = false }) { Text("Cancel") } },
    )
    if (confirmDeleteAll) AlertDialog(
        { confirmDeleteAll = false },
        title = { Text("Delete all downloads?") },
        confirmButton = { TextButton({ app.downloads.removeAll(); confirmDeleteAll = false }) { Text("Delete") } },
        dismissButton = { TextButton({ confirmDeleteAll = false }) { Text("Cancel") } },
    )
}

@Composable
private fun QuickConnectDialog(onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismiss,
        title = { Text("Approve a Quick Connect code") },
        text = {
            if (done) Text("Signed in on the other device") else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Type the code the other device shows. It signs in as you, on this server.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    code, { v -> code = v.filter { it.isDigit() }; error = null }, label = { Text("Code") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            if (done) TextButton(onDismiss) { Text("Close") } else TextButton(
                {
                    busy = true
                    scope.launch {
                        try {
                            App.it.api.quickConnectAuthorize(code)
                            done = true
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            error = when ((e as? ApiException)?.code) {
                                404 -> "That code isn't valid or has expired. Check it on the other device."
                                401, 403 -> "Quick Connect is turned off on this server"
                                else -> loadError(e)
                            }
                        }
                        busy = false
                    }
                },
                enabled = code.isNotBlank() && !busy,
            ) { Text(if (busy) "Checking…" else "Approve") }
        },
        dismissButton = { if (!done) TextButton(onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AccountCard() {
    val app = App.it
    val p = app.prefs
    val active = app.api.active
    Row(
        if (isGlass) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(16.dp)).background(Raised).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(Violet), contentAlignment = Alignment.Center) {
            Text(p.userName?.take(1)?.uppercase() ?: "?", style = MaterialTheme.typography.headlineSmall)
            AsyncImage(app.api.userImageUrl(168), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(p.userName ?: "", style = MaterialTheme.typography.titleMedium)
            Text(p.serverName ?: "Jellyfin", style = MaterialTheme.typography.bodyMedium, color = Sub)
            if (active != null) Text("${addressKind(active).name} · $active", style = MaterialTheme.typography.bodySmall, color = Sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CategoryRow(s: SettingsSection, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 8.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) Raised2 else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(s.icon, null, Modifier.padding(horizontal = 8.dp), tint = if (selected) Glow else Violet)
        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(s.title, style = MaterialTheme.typography.bodyLarge)
            Text(summary(s), style = MaterialTheme.typography.bodySmall, color = Sub, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (!selected) Icon(Icons.Rounded.ChevronRight, null, tint = Faint)
    }
}

@Composable
fun SettingsScreen() {
    val nav = LocalNav.current
    if (isGlass) {
        val beside = LocalPane.current != null
        return GlassPage("Settings") {
            item { GlassGroup { GlassGroupContent { AccountCard() } } }
            item {
                GlassGroup {
                    for (s in SettingsSection.entries) GlassGroupRow(
                        s.title, subtitle = summary(s), icon = GlassIcons.forMaterial(s.icon.name.substringAfterLast('.')) ?: s.icon, chevron = true,
                        selected = if (beside) Route.SettingsPage(s) in nav.stack else null,
                        // Beside the list, another category replaces the open one.
                        onClick = { while (nav.stack.last() != Route.Settings) nav.back(); nav.go(Route.SettingsPage(s)) },
                    )
                }
            }
        }
    }
    if (widthClass() == Width.Expanded) {
        var selected by remember { mutableStateOf(SettingsSection.Account) }
        Row(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.width(340.dp).fillMaxHeight(), contentPadding = PaddingValues(bottom = 32.dp)) {
                item { PageTop("Settings") }
                item { AccountCard() }
                items(SettingsSection.entries) { s -> CategoryRow(s, s == selected) { selected = s } }
            }
            // Keyed so each page starts with fresh dialog and toggle state.
            key(selected) { SettingsPageScreen(selected) }
        }
    } else LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { PageTop("Settings") }
        item { Column(Modifier.widthIn(max = 720.dp)) { AccountCard() } }
        items(SettingsSection.entries) { s -> Column(Modifier.widthIn(max = 720.dp)) { CategoryRow(s, false) { nav.go(Route.SettingsPage(s)) } } }
    }
}

/** The server's addresses: live status, order, pinning and which one a Chromecast can use. */
@Composable
fun AddressesScreen() {
    val app = App.it
    val p = app.prefs
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf(p.addresses) }
    var pinned by remember { mutableStateOf(p.pinned) }
    val latency by app.api.latency.collectAsStateWithLifecycle()
    val active by app.api.activeFlow.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }
    var suggestion by remember { mutableStateOf<String?>(null) }

    fun save(l: List<Address>) {
        list = l
        p.addresses = l
        scope.launch { app.api.pickBest() }
    }

    val lanAllowed by app.lanAllowed.collectAsStateWithLifecycle()
    // The app can have found the server at a new address (see App.findLan).
    LaunchedEffect(active) { list = p.addresses }
    LaunchedEffect(Unit) {
        app.api.pickBest()
        suggestion = withContext(Dispatchers.IO) { runCatching { Api.publicInfo(active ?: "").localAddress?.let(::normalizeAddress) }.getOrNull() }
    }

    fun pin(url: String?) {
        pinned = url
        p.pinned = url
        scope.launch { app.api.pickBest() }
    }
    fun move(i: Int, by: Int) = save(list.toMutableList().also { it.add(i + by, it.removeAt(i)) })
    fun status(a: Address): String {
        val ms = latency[a.url]
        return when { a.url !in latency -> "Checking…"; ms == null -> "Not reachable"; else -> "$ms ms" } + if (a.tv) " · reachable from TV" else ""
    }
    val about = "Novafin checks every address and uses the best one that answers, earlier ones first when they're nearly as fast. It re-checks when the network changes, when a request fails and every few minutes, and finds the server again if its local address changes."

    Page("Server addresses") {
        if (!lanAllowed) item { Box(Modifier.margins().padding(vertical = 8.dp)) { LanNotice() } }
        if (isGlass) {
            item { GlassGroup(footer = about) { GlassSwitchRow("Automatic", pinned == null, { pin(if (it) null else active ?: list.firstOrNull()?.url) }, subtitle = if (pinned == null) "Using the best address" else "Pinned to one address") } }
            item {
                GlassGroup(title = app.prefs.serverName ?: "Jellyfin") {
                    list.forEachIndexed { i, a ->
                        GlassGroupRow(
                            a.label, subtitle = "${a.url}\n${listOfNotNull("In use".takeIf { a.url == active }, "Pinned".takeIf { a.url == pinned }, status(a)).joinToString(" · ")}",
                            titleColor = if (a.url == active) Glow else Color.Unspecified,
                        ) {
                            GlassMenuButton(label = "Options for ${a.label}") {
                                GlassMenuItem("Pinned", checked = a.url == pinned) { pin(a.url.takeIf { it != pinned }) }
                                GlassMenuItem("Reachable from TV", checked = a.tv) { save(list.toMutableList().also { it[i] = a.copy(tv = !a.tv) }) }
                                if (i > 0) GlassMenuItem("Move up", icon = GlassIcons.Up) { move(i, -1) }
                                if (i < list.lastIndex) GlassMenuItem("Move down", icon = GlassIcons.Down) { move(i, 1) }
                                if (list.size > 1) GlassMenuItem("Remove", icon = GlassIcons.Trash, danger = true) { save(list - a) }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text("${app.prefs.serverName ?: "Jellyfin"} · ${list.size} ${if (list.size == 1) "address" else "addresses"}", Modifier.padding(start = 16.dp, top = 8.dp), style = MaterialTheme.typography.titleMedium)
                Text(
                    about,
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall,
                )
            }
            item {
                Row2("Automatic", if (pinned == null) "Using the best address" else "Pinned to one address", { pin(null) }) {
                    RadioButton(pinned == null, { pin(null) })
                }
                HorizontalDivider(color = Ink.copy(alpha = .08f))
            }
            itemsIndexed(list, key = { _, a -> a.url }) { i, a ->
                val ms = latency[a.url]
                val known = a.url in latency
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(when { !known -> Faint; ms == null -> Dusk; else -> Color(0xFF7EE0A1) }))
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(a.label + if (a.url == active) " · in use" else "", Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleSmall, color = if (a.url == active) Glow else Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                addressKind(a.url).name, Modifier.padding(start = 8.dp).clip(RoundedCornerShape(6.dp)).background(Raised2).padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall, color = Sub,
                            )
                        }
                        Text(a.url, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(status(a), style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton({ save(list.toMutableList().also { it[i] = a.copy(tv = !a.tv) }) }) { Icon(Icons.Rounded.Cast, "Reachable from TV", tint = if (a.tv) Violet else Faint) }
                    IconButton({ pin(a.url.takeIf { it != pinned }) }) { Icon(if (pinned == a.url) Icons.Rounded.PushPin else Icons.Outlined.PushPin, "Pin", tint = if (pinned == a.url) Glow else Faint) }
                    if (i > 0) IconButton({ move(i, -1) }) { Icon(Icons.Rounded.ArrowUpward, "Move up") }
                    if (i < list.lastIndex) IconButton({ move(i, 1) }) { Icon(Icons.Rounded.ArrowDownward, "Move down") }
                    if (list.size > 1) IconButton({ save(list - a) }) { Icon(Icons.Rounded.Delete, "Remove") }
                }
            }
        }
        item {
            Column(Modifier.margins().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestion?.takeIf { s -> list.none { it.url == s } }?.let { s ->
                    TextButton({ save(insertByKind(list, Address(s, addressKind(s).name))) }) { Text("Add the server's local address $s") }
                }
                AuroraButton({ adding = true }) { Text("Add address") }
            }
        }
    }
    if (adding) AddAddressDialog({ adding = false }) { a ->
        save(insertByKind(list, a))
        adding = false
    }
}

/** New addresses go in LAN → Tailscale → public order; the user can reorder afterwards. */
private fun insertByKind(list: List<Address>, a: Address): List<Address> {
    val at = list.indexOfFirst { addressKind(it.url) > addressKind(a.url) }.takeIf { it >= 0 } ?: list.size
    return list.toMutableList().apply { add(at, a) }
}

@Composable
private fun AddAddressDialog(onDismiss: () -> Unit, onAdd: (Address) -> Unit) {
    val app = App.it
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var unreachable by remember { mutableStateOf<String?>(null) }
    val normalized = normalizeAddress(url)
    val insecure = url.isNotBlank() && normalized.startsWith("http://") && addressKind(normalized) == AddressKind.Public

    AlertDialog(
        onDismiss,
        title = { Text("Add address") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(url, { url = it; error = null }, label = { Text("Address") }, placeholder = { Text("https://jellyfin.example.com") }, singleLine = true)
                OutlinedTextField(label, { label = it }, label = { Text("Label (optional)") }, placeholder = { Text(addressKind(normalized).name) }, singleLine = true)
                if (insecure) Text("Plain http over the internet sends your login unencrypted. Use https for public addresses.", color = Dusk, style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(
                {
                    val address = Address(normalized, label.ifBlank { addressKind(normalized).name })
                    if (unreachable == normalized) {
                        // Nothing gets sent there until a check sees our server's id answering on it.
                        onAdd(address)
                        return@TextButton
                    }
                    busy = true
                    scope.launch {
                        val info = withContext(Dispatchers.IO) { runCatching { Api.publicInfo(normalized) }.getOrNull() }
                        when {
                            app.prefs.addresses.any { it.url == normalized } -> error = "Already in the list"
                            // Only the same server ever gets our token.
                            info != null && info.id != app.prefs.serverId -> error = "That's a different Jellyfin server (${info.name})"
                            info == null -> {
                                error = "Nothing answered there right now (Tailscale off, or away from home?). You can add it anyway; it's only used once it answers as your server."
                                unreachable = normalized
                            }
                            else -> onAdd(address)
                        }
                        busy = false
                    }
                },
                enabled = url.isNotBlank() && !busy,
            ) { Text(if (busy) "Checking…" else if (unreachable == normalized) "Add anyway" else "Add") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

/**
 * Preferred languages in order: the first one a video has wins. Empty follows the server user's
 * preference ([server]).
 */
@Composable
private fun LanguageList(title: String, server: String?, get: () -> List<String>, set: (List<String>) -> Unit) {
    var list by remember { mutableStateOf(get()) }
    var open by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    fun save(l: List<String>) {
        list = l
        set(l)
    }
    Row2(
        title,
        list.joinToString(", ") { languageName(it) }.ifEmpty { server?.ifEmpty { null }?.let { "Server default: ${languageName(it)}" } ?: "Not set" },
        { open = true; adding = list.isEmpty() },
    )
    if (!open) return
    AlertDialog(
        { open = false; query = "" },
        title = { Text(if (adding) "Add a language" else title) },
        text = {
            if (adding) Column {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = { Text("Search") }, singleLine = true)
                LazyColumn(Modifier.padding(top = 8.dp).heightIn(max = 360.dp)) {
                    val q = query.trim()
                    // Names starting with the query first, so "engl" finds English before Middle English.
                    val matches = allLanguages.filter { (code, name) -> code !in list && (q.isEmpty() || name.contains(q, true) || code.startsWith(q, true)) }
                        .sortedBy { (_, name) -> if (q.isEmpty() || name.startsWith(q, true)) 0 else 1 }
                    itemsIndexed(matches) { _, (code, name) ->
                        Text(
                            name, Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { save(list + code); adding = false; query = "" }.padding(12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            } else Column {
                if (list.isEmpty()) Text(
                    server?.ifEmpty { null }?.let { "None set, so the server's preference (${languageName(it)}) is used." } ?: "None set: the video's default track is used.",
                    style = MaterialTheme.typography.bodySmall,
                )
                list.forEachIndexed { i, code ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}. ${languageName(code)}", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        if (i > 0) IconButton({ save(list.toMutableList().also { it.add(i - 1, it.removeAt(i)) }) }) { Icon(Icons.Rounded.ArrowUpward, "Move up") }
                        IconButton({ save(list - code) }) { Icon(Icons.Rounded.Delete, "Remove") }
                    }
                }
                if (list.size > 1) Text("The first one a video has is used.", Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            if (adding) TextButton({ adding = false; query = "" }) { Text(if (list.isEmpty()) "Close" else "Back") }
            else Row {
                TextButton({ adding = true }) { Text("Add language") }
                TextButton({ open = false }) { Text("Done") }
            }
        },
    )
}

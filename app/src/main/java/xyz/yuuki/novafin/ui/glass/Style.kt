package xyz.yuuki.novafin.ui.glass

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import xyz.yuuki.glass.theme.GlassStyle
import xyz.yuuki.glass.theme.rememberSavedGlassStyle
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.STYLE_CLASSIC
import xyz.yuuki.novafin.STYLE_GLASS
import xyz.yuuki.novafin.ui.Aurora
import xyz.yuuki.novafin.usesGlass

/** Whether the app is drawn in Liquid Glass. Setting it changes the app at once, and is kept. */
var isGlass: Boolean by mutableStateOf(usesGlass(App.it.prefs.style, Build.VERSION.SDK_INT))
    private set

fun pickGlass(glass: Boolean) {
    App.it.prefs.style = if (glass) STYLE_GLASS else STYLE_CLASSIC
    isGlass = usesGlass(App.it.prefs.style, Build.VERSION.SDK_INT)
}

/** What the user chose about the glass: accent, light or dark, tint, haptics. The accent starts as Novafin's violet. */
@Composable
fun rememberNovafinGlass(): GlassStyle {
    val context = LocalContext.current
    remember {
        val saved = context.getSharedPreferences("glass_style", Context.MODE_PRIVATE)
        if ("accent" !in saved) saved.edit { putInt("accent", Aurora.Violet.toArgb()) }
    }
    return rememberSavedGlassStyle()
}

package xyz.yuuki.novafin.ui

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.R

/** A launcher entry in the manifest, by its alias; the first is on unless another was picked. */
enum class AppIcon(val alias: String, val res: Int) {
    Eclipse("MainActivity", R.mipmap.ic_launcher),
    Aurora("IconAurora", R.mipmap.ic_launcher_aurora),
    Screen("IconScreen", R.mipmap.ic_launcher_screen),
    Pearl("IconPearl", R.mipmap.ic_launcher_pearl),
    Orbit("IconOrbit", R.mipmap.ic_launcher_orbit);

    fun component(ctx: Context) = ComponentName(ctx, "xyz.yuuki.novafin.$alias")
}

/** Picked, but not on yet: see [applyIcon]. */
private var picked by mutableStateOf<AppIcon?>(null)

fun currentIcon(ctx: Context = App.it) =
    picked ?: AppIcon.entries.firstOrNull { ctx.packageManager.getComponentEnabledSetting(it.component(ctx)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED } ?: AppIcon.Eclipse

/**
 * Turns the picked entry on, then the rest off, so the app is never without one. Only for when the app is out of sight:
 * Android closes the task that was opened through an entry that goes off.
 */
fun applyIcon(ctx: Context) {
    val chosen = picked ?: return
    AppIcon.entries.sortedBy { it != chosen }.forEach {
        ctx.packageManager.setComponentEnabledSetting(
            it.component(ctx),
            if (it == chosen) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
    picked = null
}

/** An app icon as the launcher shows it, in this phone's icon shape. */
@Composable
fun LauncherIcon(res: Int, size: Dp, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bmp = remember(resources, res, px) { resources.getDrawable(res, null).toBitmap(px, px).asImageBitmap() }
    Image(bmp, null, modifier.size(size))
}

@Composable
fun AppIconPicker() {
    val ctx = LocalContext.current
    val icon = currentIcon(ctx)
    Group("App icon") {
        FlowRow(Modifier.fillMaxWidth().padding(8.dp).selectableGroup(), Arrangement.spacedBy(4.dp)) {
            for (i in AppIcon.entries) Column(
                Modifier.width(84.dp).clip(RoundedCornerShape(12.dp)).selectable(i == icon, role = Role.RadioButton) { picked = i }.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val ring = if (i == icon) MaterialTheme.colorScheme.primary else Color.Transparent
                Box(Modifier.border(2.dp, ring, RoundedCornerShape(20.dp)).padding(5.dp)) { LauncherIcon(i.res, 56.dp) }
                Text(i.name, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.labelMedium, color = if (i == icon) Ink else Sub)
            }
        }
    }
    Note("Your home screen shows the new one shortly after you leave the app.")
}

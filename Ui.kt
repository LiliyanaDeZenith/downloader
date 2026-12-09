package id.netleszetsu.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val APP_VERSION = "1.0.0"

val LocalFx = compositionLocalOf { true }
val LocalStyle = compositionLocalOf { Style.CLAUDE }
val LocalLang = compositionLocalOf { "id" }

@Composable
fun t(k: String): String = I18n.get(LocalLang.current, k)

fun fmt(n: Long): String = when {
    n >= 1_000_000 -> "%.1fM".format(n / 1e6)
    n >= 1_000 -> "%.1fK".format(n / 1e3)
    else -> "$n"
}

/** Background polos, atau blob warna yang geser pelan kalo efek ON */
@Composable
fun FxBg(on: Boolean) {
    val p = MaterialTheme.colorScheme.primary
    val s = MaterialTheme.colorScheme.secondary
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (on) {
            val tr = rememberInfiniteTransition(label = "bg")
            val a by tr.animateFloat(0f, 1f, infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Reverse), label = "a")
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                fun blob(cx: Float, cy: Float, r: Float, col: Color) {
                    drawCircle(Brush.radialGradient(listOf(col, Color.Transparent), center = Offset(cx, cy), radius = r), r, Offset(cx, cy))
                }
                blob(w * (0.2f + 0.5f * a), h * 0.15f, w * 0.7f, p.copy(alpha = 0.22f))
                blob(w * (0.9f - 0.6f * a), h * (0.55f + 0.1f * a), w * 0.8f, p.copy(alpha = 0.14f))
                blob(w * 0.3f, h * (0.95f - 0.2f * a), w * 0.7f, s.copy(alpha = 0.12f))
            }
        }
    }
}

/** Tombol: mantul pas dipencet (kalo efek ON), bentuk ngikutin tema */
@Composable
fun Btn(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null, enabled: Boolean = true, tonal: Boolean = false,
) {
    val fx = LocalFx.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed && fx) 0.94f else 1f, spring(dampingRatio = 0.5f), label = "sc")
    val shape = if (LocalStyle.current == Style.ANDROID) CircleShape else MaterialTheme.shapes.medium
    val m = modifier.graphicsLayer { scaleX = sc; scaleY = sc }
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
    if (tonal) FilledTonalButton(onClick = onClick, modifier = m, enabled = enabled, shape = shape, interactionSource = src, content = content)
    else Button(onClick = onClick, modifier = m, enabled = enabled, shape = shape, interactionSource = src, content = content)
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val a = if (LocalFx.current) 0.9f else 1f
    Card(
        modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = a)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun Bar(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingRow(
    icon: ImageVector, title: String, sub: String? = null,
    onClick: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
) {
    val base = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
    Row(
        (if (onClick != null) base.clickable(onClick = onClick) else base).padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (trailing != null) trailing()
        else if (onClick != null) Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Stat(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

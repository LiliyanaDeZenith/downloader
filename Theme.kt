package id.netleszetsu.app

import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

enum class Style(val key: String) {
    CLAUDE("claude"), IOS("ios"), ANDROID("android"), PC("pc");
    companion object { fun of(k: String) = values().firstOrNull { it.key == k } ?: CLAUDE }
}

private fun c(v: Long) = Color(v)

fun colors(s: Style, d: Boolean): ColorScheme = when (s) {
    Style.CLAUDE -> if (d) darkColorScheme(
        primary = c(0xFFD97757), onPrimary = c(0xFF1F1E1D), secondary = c(0xFFC2C0B6),
        background = c(0xFF262624), onBackground = c(0xFFFAF9F5), surface = c(0xFF30302E), onSurface = c(0xFFFAF9F5),
        surfaceVariant = c(0xFF3A3938), onSurfaceVariant = c(0xFFC2C0B6),
        primaryContainer = c(0xFF5A3A2E), onPrimaryContainer = c(0xFFFFE3D8), outline = c(0xFF5A5957),
    ) else lightColorScheme(
        primary = c(0xFFC96442), onPrimary = c(0xFFFFFFFF), secondary = c(0xFF5E5D59),
        background = c(0xFFFAF9F5), onBackground = c(0xFF1F1E1D), surface = c(0xFFFFFFFF), onSurface = c(0xFF1F1E1D),
        surfaceVariant = c(0xFFF0EEE6), onSurfaceVariant = c(0xFF5E5D59),
        primaryContainer = c(0xFFFBE4DA), onPrimaryContainer = c(0xFF5A2A18), outline = c(0xFFDAD7CB),
    )
    Style.IOS -> if (d) darkColorScheme(
        primary = c(0xFF0A84FF), onPrimary = c(0xFFFFFFFF), secondary = c(0xFF8E8E93),
        background = c(0xFF000000), onBackground = c(0xFFFFFFFF), surface = c(0xFF1C1C1E), onSurface = c(0xFFFFFFFF),
        surfaceVariant = c(0xFF2C2C2E), onSurfaceVariant = c(0xFF8E8E93),
        primaryContainer = c(0xFF0B3A66), onPrimaryContainer = c(0xFFD6E8FF), outline = c(0xFF38383A),
    ) else lightColorScheme(
        primary = c(0xFF007AFF), onPrimary = c(0xFFFFFFFF), secondary = c(0xFF8E8E93),
        background = c(0xFFF2F2F7), onBackground = c(0xFF000000), surface = c(0xFFFFFFFF), onSurface = c(0xFF000000),
        surfaceVariant = c(0xFFE5E5EA), onSurfaceVariant = c(0xFF6C6C70),
        primaryContainer = c(0xFFD6E8FF), onPrimaryContainer = c(0xFF00315F), outline = c(0xFFD1D1D6),
    )
    Style.ANDROID -> if (d) darkColorScheme(
        primary = c(0xFF62DD8D), onPrimary = c(0xFF00391C), secondary = c(0xFFB3CCB8),
        background = c(0xFF191C1A), onBackground = c(0xFFE1E3DE), surface = c(0xFF202421), onSurface = c(0xFFE1E3DE),
        surfaceVariant = c(0xFF3F4941), onSurfaceVariant = c(0xFFBFC9C0),
        primaryContainer = c(0xFF00522B), onPrimaryContainer = c(0xFF7FFBA6), outline = c(0xFF89938B),
    ) else lightColorScheme(
        primary = c(0xFF006D3B), onPrimary = c(0xFFFFFFFF), secondary = c(0xFF4F6354),
        background = c(0xFFF7FBF3), onBackground = c(0xFF191C1A), surface = c(0xFFFDFDF8), onSurface = c(0xFF191C1A),
        surfaceVariant = c(0xFFDCE5DC), onSurfaceVariant = c(0xFF404943),
        primaryContainer = c(0xFF7FFBA6), onPrimaryContainer = c(0xFF00210F), outline = c(0xFF707972),
    )
    Style.PC -> if (d) darkColorScheme(
        primary = c(0xFF60CDFF), onPrimary = c(0xFF00263A), secondary = c(0xFF9AA0A6),
        background = c(0xFF202020), onBackground = c(0xFFFFFFFF), surface = c(0xFF2B2B2B), onSurface = c(0xFFFFFFFF),
        surfaceVariant = c(0xFF383838), onSurfaceVariant = c(0xFFC8C8C8),
        primaryContainer = c(0xFF004A6B), onPrimaryContainer = c(0xFFCDEEFF), outline = c(0xFF4A4A4A),
    ) else lightColorScheme(
        primary = c(0xFF0067C0), onPrimary = c(0xFFFFFFFF), secondary = c(0xFF5F6368),
        background = c(0xFFF3F3F3), onBackground = c(0xFF1A1A1A), surface = c(0xFFFFFFFF), onSurface = c(0xFF1A1A1A),
        surfaceVariant = c(0xFFE8E8E8), onSurfaceVariant = c(0xFF505050),
        primaryContainer = c(0xFFCDE6FA), onPrimaryContainer = c(0xFF00294A), outline = c(0xFFD0D0D0),
    )
}

fun shapesFor(s: Style) = when (s) {
    Style.CLAUDE -> Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(22.dp))
    Style.IOS -> Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(20.dp))
    Style.ANDROID -> Shapes(small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(28.dp))
    Style.PC -> Shapes(small = RoundedCornerShape(3.dp), medium = RoundedCornerShape(5.dp), large = RoundedCornerShape(8.dp))
}

fun typoFor(s: Style): Typography {
    val b = Typography()
    return if (s == Style.CLAUDE) b.copy(
        headlineMedium = b.headlineMedium.copy(fontFamily = FontFamily.Serif),
        headlineSmall = b.headlineSmall.copy(fontFamily = FontFamily.Serif),
        titleLarge = b.titleLarge.copy(fontFamily = FontFamily.Serif),
    ) else b
}

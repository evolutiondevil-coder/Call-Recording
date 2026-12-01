package bg.evolution.callrecorder.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import bg.evolution.callrecorder.core.ColorTheme
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Builds Material 3 colour schemes from a few key colours, the way Material's own tonal
 * palettes work: every role uses a fixed "tone" (perceived lightness, CIE L*) of its palette,
 * so text always has enough contrast whatever the theme's hue.
 */
internal object Palettes {

    /** Hue (CIE LCh, degrees) and colourfulness of a theme's palettes. */
    private data class Spec(
        val hue: Double,
        val chroma: Double,
        val tertiaryHue: Double,
        val tertiaryChroma: Double = 32.0,
        val secondaryChroma: Double = 14.0,
        val neutralChroma: Double = 3.0,
    )

    private fun spec(theme: ColorTheme): Spec = when (theme) {
        ColorTheme.TEAL -> Spec(hue = 182.0, chroma = 42.0, tertiaryHue = 225.0)
        ColorTheme.OCEAN -> Spec(hue = 272.0, chroma = 55.0, tertiaryHue = 220.0)
        ColorTheme.VIOLET -> Spec(hue = 305.0, chroma = 55.0, tertiaryHue = 350.0)
        ColorTheme.ROSE -> Spec(hue = 355.0, chroma = 52.0, tertiaryHue = 40.0)
        ColorTheme.SUNSET -> Spec(hue = 55.0, chroma = 55.0, tertiaryHue = 15.0)
        ColorTheme.FOREST -> Spec(hue = 135.0, chroma = 42.0, tertiaryHue = 190.0)
        ColorTheme.GRAPHITE -> Spec(hue = 250.0, chroma = 8.0, tertiaryHue = 250.0, tertiaryChroma = 14.0, secondaryChroma = 6.0, neutralChroma = 2.0)
    }

    private class Tones(val hue: Double, val chroma: Double) {
        operator fun get(tone: Int): Color = lch(tone.toDouble(), chroma, hue)
    }

    fun scheme(theme: ColorTheme, dark: Boolean, black: Boolean = false): ColorScheme {
        val s = spec(theme)
        val p = Tones(s.hue, s.chroma)
        val sec = Tones(s.hue, s.secondaryChroma)
        val t = Tones(s.tertiaryHue, s.tertiaryChroma)
        val n = Tones(s.hue, s.neutralChroma)
        val nv = Tones(s.hue, s.neutralChroma * 2.5)
        return if (!dark) {
            lightColorScheme(
                primary = p[40], onPrimary = p[100], primaryContainer = p[90], onPrimaryContainer = p[10], inversePrimary = p[80],
                secondary = sec[40], onSecondary = sec[100], secondaryContainer = sec[90], onSecondaryContainer = sec[10],
                tertiary = t[40], onTertiary = t[100], tertiaryContainer = t[90], onTertiaryContainer = t[10],
                background = n[98], onBackground = n[10], surface = n[98], onSurface = n[10],
                surfaceVariant = nv[90], onSurfaceVariant = nv[30], surfaceTint = p[40],
                inverseSurface = n[20], inverseOnSurface = n[95], outline = nv[50], outlineVariant = nv[80],
                surfaceBright = n[98], surfaceDim = n[87], surfaceContainerLowest = n[100], surfaceContainerLow = n[96],
                surfaceContainer = n[94], surfaceContainerHigh = n[92], surfaceContainerHighest = n[90],
                error = Color(0xFFBA1A1A), onError = Color.White, errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
            )
        } else {
            val base = darkColorScheme(
                primary = p[80], onPrimary = p[20], primaryContainer = p[30], onPrimaryContainer = p[90], inversePrimary = p[40],
                secondary = sec[80], onSecondary = sec[20], secondaryContainer = sec[30], onSecondaryContainer = sec[90],
                tertiary = t[80], onTertiary = t[20], tertiaryContainer = t[30], onTertiaryContainer = t[90],
                background = n[6], onBackground = n[90], surface = n[6], onSurface = n[90],
                surfaceVariant = nv[30], onSurfaceVariant = nv[80], surfaceTint = p[80],
                inverseSurface = n[90], inverseOnSurface = n[20], outline = nv[60], outlineVariant = nv[30],
                surfaceBright = n[24], surfaceDim = n[6], surfaceContainerLowest = n[4], surfaceContainerLow = n[10],
                surfaceContainer = n[12], surfaceContainerHigh = n[17], surfaceContainerHighest = n[22],
                error = Color(0xFFFFB4AB), onError = Color(0xFF690005), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
            )
            if (black) blacken(base) else base
        }
    }

    /** Pure black backgrounds for OLED screens (their pixels are then switched off). */
    fun blacken(s: ColorScheme): ColorScheme = s.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0B0B0C),
        surfaceContainer = Color(0xFF111113),
        surfaceContainerHigh = Color(0xFF1A1B1D),
        surfaceContainerHighest = Color(0xFF242527),
        surfaceBright = Color(0xFF2A2B2D),
    )

    /** The two ends of the big gradient card on the home screen, and the text on it. */
    fun hero(theme: ColorTheme, dark: Boolean): Triple<Color, Color, Color> {
        val s = spec(theme)
        val p = Tones(s.hue, s.chroma + 6)
        val t = Tones(s.tertiaryHue, maxOf(s.tertiaryChroma, s.chroma - 6))
        return if (dark) Triple(p[35], t[25], p[97]) else Triple(p[55], t[35], Color.White)
    }

    /** A sample colour for the theme picker. */
    fun swatch(theme: ColorTheme): Pair<Color, Color> {
        val (a, b, _) = hero(theme, dark = false)
        return a to b
    }

    // ---- CIE LCh(ab) -> sRGB, reducing chroma until the colour fits the screen's gamut ----------

    fun lch(l: Double, c: Double, h: Double): Color {
        if (l >= 100.0) return Color.White
        if (l <= 0.0) return Color.Black
        var lo = 0.0
        var hi = c
        var best = toRgb(l, 0.0, h)!!
        if (toRgb(l, c, h)?.let { best = it; true } == true) return best.toColor()
        repeat(18) {
            val mid = (lo + hi) / 2
            val rgb = toRgb(l, mid, h)
            if (rgb != null) {
                best = rgb
                lo = mid
            } else {
                hi = mid
            }
        }
        return best.toColor()
    }

    private fun DoubleArray.toColor() = Color(this[0].toFloat(), this[1].toFloat(), this[2].toFloat())

    /** Gamma-encoded sRGB in 0..1, or null if the colour is outside sRGB. */
    private fun toRgb(l: Double, c: Double, hDeg: Double): DoubleArray? {
        val h = Math.toRadians(hDeg)
        val a = c * cos(h)
        val b = c * sin(h)
        val fy = (l + 16) / 116
        val fx = fy + a / 500
        val fz = fy - b / 200
        fun inv(f: Double) = if (f.pow(3) > 216.0 / 24389) f.pow(3) else (116 * f - 16) / (24389.0 / 27)
        val x = 0.95047 * inv(fx)
        val y = inv(fy)
        val z = 1.08883 * inv(fz)
        val rl = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
        val gl = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
        val bl = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z
        val eps = 1e-4
        if (listOf(rl, gl, bl).any { it < -eps || it > 1 + eps }) return null
        fun gamma(v: Double): Double {
            val u = v.coerceIn(0.0, 1.0)
            return if (u <= 0.0031308) 12.92 * u else 1.055 * u.pow(1 / 2.4) - 0.055
        }
        return doubleArrayOf(gamma(rl), gamma(gl), gamma(bl))
    }
}

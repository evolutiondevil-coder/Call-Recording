package bg.evolution.callrecorder.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import bg.evolution.callrecorder.core.ColorTheme
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class PalettesTest {
    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance() + 0.05
        val lb = b.luminance() + 0.05
        return maxOf(la, lb).toDouble() / minOf(la, lb)
    }

    @Test
    fun everyThemeIsReadable() {
        for (theme in ColorTheme.entries) for (dark in listOf(false, true)) for (black in listOf(false, true)) {
            if (black && !dark) continue
            val s = Palettes.scheme(theme, dark, black)
            val name = "$theme dark=$dark black=$black"
            assertWithMessage("$name primary").that(contrast(s.primary, s.onPrimary)).isAtLeast(4.5)
            assertWithMessage("$name primaryContainer").that(contrast(s.primaryContainer, s.onPrimaryContainer)).isAtLeast(4.5)
            assertWithMessage("$name secondaryContainer").that(contrast(s.secondaryContainer, s.onSecondaryContainer)).isAtLeast(4.5)
            assertWithMessage("$name surface").that(contrast(s.surface, s.onSurface)).isAtLeast(7.0)
            assertWithMessage("$name surfaceVariant text").that(contrast(s.surfaceContainerHigh, s.onSurfaceVariant)).isAtLeast(4.5)
            assertWithMessage("$name primary on surface").that(contrast(s.surface, s.primary)).isAtLeast(3.0)
            val (start, end, on) = Palettes.hero(theme, dark)
            assertWithMessage("$name hero").that(minOf(contrast(start, on), contrast(end, on))).isAtLeast(3.0)
        }
    }

    @Test
    fun blackThemeHasBlackBackground() {
        val s = Palettes.scheme(ColorTheme.OCEAN, dark = true, black = true)
        assertWithMessage("background").that(s.background).isEqualTo(Color.Black)
        assertWithMessage("surface").that(s.surface).isEqualTo(Color.Black)
    }
}

package dev.kevin.kevbazar.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.kevin.kevbazar.scene.ColorMath
import dev.kevin.kevbazar.scene.Palette
import dev.kevin.kevbazar.ui.theme.BazarColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * L'interface peint avec la palette vérifiée par les tests du moteur (contraste WCAG, daltonismes) :
 * on contrôle ici qu'elle n'en a pas dévié, et les contrastes propres à l'écran.
 */
class PaletteTest {
    private fun argb(c: Color): Long = c.toArgb().toLong() and 0xFFFFFFFFL

    @Test
    fun `les couleurs de l'interface sont celles de la palette verifiee`() {
        assertEquals(Palette.CREAM, argb(BazarColors.Cream))
        assertEquals(Palette.INK, argb(BazarColors.Ink))
        assertEquals(Palette.ACTION, argb(BazarColors.Action))
        assertEquals(Palette.GOLD, argb(BazarColors.Gold))
        assertEquals(Palette.DANGER, argb(BazarColors.Danger))
        Palette.WARMTH.indices.forEach { w -> assertEquals(Palette.WARMTH[w], argb(BazarColors.warmth(w))) }
        assertEquals(argb(BazarColors.warmth(Palette.WARMTH.size - 1)), argb(BazarColors.warmth(Palette.WARMTH.size)))
        assertEquals(argb(BazarColors.warmth(0)), argb(BazarColors.warmth(-1)))
    }

    @Test
    fun `textes de l'ecran - encre sur or - blanc sur l'action - rouge sur papier`() {
        val pairs =
            listOf(
                "encre sur jaune" to (BazarColors.Ink to BazarColors.Gold),
                "blanc sur le contour du bouton" to (BazarColors.White to BazarColors.ActionDeep),
                "avertissement rouge" to (BazarColors.Danger to BazarColors.Paper),
                "encre sur crème foncée" to (BazarColors.Ink to BazarColors.CreamDeep),
            )
        pairs.forEach { (name, colors) ->
            val ratio = ColorMath.contrast(argb(colors.first), argb(colors.second))
            assertTrue(ratio >= TEXT_CONTRAST, "$name : $ratio")
        }
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5
    }
}

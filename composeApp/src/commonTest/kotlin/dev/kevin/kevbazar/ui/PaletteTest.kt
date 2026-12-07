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
    fun `textes du jeu - encre sur or - blanc sur l'action - rouge sur papier`() {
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

    @Test
    fun `l'etal - craie sur l'ardoise - encre sur le kraft - kraft sur les planches`() {
        val pairs =
            listOf(
                "craie sur l'ardoise" to (BazarColors.Chalk to BazarColors.Slate),
                "craie orange sur l'ardoise" to (BazarColors.ChalkOrange to BazarColors.Slate),
                "craie verte sur l'ardoise" to (BazarColors.ChalkGreen to BazarColors.Slate),
                "craie rouge sur l'ardoise" to (BazarColors.ChalkRed to BazarColors.Slate),
                "libellé des cagettes sur l'étiquette" to (BazarColors.Charcoal to BazarColors.Kraft),
                "tampon orange sur l'étiquette" to (BazarColors.FruitInk to BazarColors.Kraft),
                "encre sur le kraft" to (BazarColors.Ink to BazarColors.Kraft),
                "encre sur le kraft foncé" to (BazarColors.Ink to BazarColors.KraftDeep),
                "encre douce sur le kraft" to (BazarColors.InkSoft to BazarColors.Kraft),
                "encre douce sur le kraft foncé" to (BazarColors.InkSoft to BazarColors.KraftDeep),
                "kraft sur les planches" to (BazarColors.Kraft to BazarColors.Wall),
                "kraft sur les planches claires" to (BazarColors.Kraft to BazarColors.WallLight),
                "kraft sur le voile" to (BazarColors.Kraft to Color(Palette.SCRIM_SOLID)),
            )
        pairs.forEach { (name, colors) ->
            val ratio = ColorMath.contrast(argb(colors.first), argb(colors.second))
            assertTrue(ratio >= TEXT_CONTRAST, "$name : $ratio")
        }
    }

    @Test
    fun `l'etal - les objets et les signes se detachent de leur fond`() {
        val symbols =
            listOf(
                "étoile sur l'étiquette" to (BazarColors.FruitInk to BazarColors.Kraft),
                "icône sur le sac orange" to (BazarColors.Charcoal to BazarColors.Fruit),
                "icône sur la cagette" to (BazarColors.Charcoal to BazarColors.Kraft),
                "cagette sur les planches" to (BazarColors.Pine to BazarColors.Wall),
                "cadre de l'ardoise sur les planches" to (BazarColors.Pine to BazarColors.Wall),
                "étiquette sur la bâche verte" to (BazarColors.Kraft to BazarColors.Awning),
                "coche faite sur le kraft" to (BazarColors.Awning to BazarColors.KraftDeep),
            )
        symbols.forEach { (name, colors) ->
            val ratio = ColorMath.contrast(argb(colors.first), argb(colors.second))
            assertTrue(ratio >= SYMBOL_CONTRAST, "$name : $ratio")
        }
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5
        const val SYMBOL_CONTRAST = 3.0
    }
}

package dev.kevin.kevbazar.scene

import kotlin.test.Test
import kotlin.test.assertTrue

/** La palette est vérifiée, pas supposée : contrastes WCAG et écarts sous les trois daltonismes. */
class PaletteTest {
    @Test
    fun `textes lisibles - encre sur creme et papier - blanc sur l'action - blanc sur le voile`() {
        listOf(
            Palette.INK to Palette.CREAM,
            Palette.INK to Palette.PAPER,
            Palette.INK to Palette.CREAM_DEEP,
            Palette.INK_SOFT to Palette.CREAM,
            Palette.WHITE to Palette.ACTION,
            Palette.WHITE to Palette.SCRIM_SOLID,
            Palette.INK to Palette.GOLD,
        ).forEach { (fg, bg) ->
            val ratio = ColorMath.contrast(fg, bg)
            assertTrue(ratio >= TEXT, "${fg.toString(16)} sur ${bg.toString(16)} : $ratio")
        }
    }

    @Test
    fun `les chaleurs de babou se distinguent sous chaque vision`() {
        ColorMath.Vision.entries.forEach { vision ->
            Palette.WARMTH.zipWithNext().forEach { (a, b) ->
                val d = ColorMath.deltaE(a, b, vision)
                assertTrue(d >= DELTA, "$vision : ${a.toString(16)} / ${b.toString(16)} : $d")
            }
        }
    }

    @Test
    fun `trouve et rate se distinguent sous chaque vision - et de l'action`() {
        ColorMath.Vision.entries.forEach { vision ->
            listOf(Palette.GOLD to Palette.DANGER, Palette.GOLD to Palette.ACTION, Palette.ACTION to Palette.DANGER).forEach { (a, b) ->
                assertTrue(ColorMath.deltaE(a, b, vision) >= DELTA, "$vision ${a.toString(16)} ${b.toString(16)}")
            }
        }
    }

    private companion object {
        const val TEXT = 4.5
        const val DELTA = 10.0
    }
}

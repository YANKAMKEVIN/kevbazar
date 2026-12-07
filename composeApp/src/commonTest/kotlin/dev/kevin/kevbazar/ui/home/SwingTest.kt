package dev.kevin.kevbazar.ui.home

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Le balancement de l'ardoise : il part de l'immobile, reste discret, s'amortit et finit exactement à zéro. */
class SwingTest {
    private fun peak(
        from: Int,
        to: Int,
    ): Float = (from until to step STEP).maxOf { abs(Swing.degrees(it.toFloat())) }

    @Test
    fun `l'ardoise est immobile avant et apres le balancement`() {
        assertEquals(0f, Swing.degrees(0f))
        assertEquals(0f, Swing.degrees(-STEP.toFloat()))
        assertEquals(0f, Swing.degrees(Swing.SWING_MS.toFloat()))
        assertEquals(0f, Swing.degrees(Swing.SWING_MS * 2f))
    }

    @Test
    fun `le balancement reste discret et ne depasse jamais son amplitude`() {
        val most = peak(0, Swing.SWING_MS)
        assertTrue(most > 1f, "le balancement doit se voir : $most degrés")
        assertTrue(most <= Swing.AMPLITUDE, "trop ample : $most degrés")
    }

    @Test
    fun `le balancement s'amortit puis s'eteint sans a-coup`() {
        val half = Swing.SWING_MS / 2
        assertTrue(peak(half, Swing.SWING_MS) < peak(0, half) / 2, "l'ardoise ne s'amortit pas")
        // Aucun saut d'une image à l'autre (60 images par seconde), même à la fin.
        (0 until Swing.SWING_MS step FRAME).forEach { t ->
            val jump = abs(Swing.degrees(t + FRAME.toFloat()) - Swing.degrees(t.toFloat()))
            assertTrue(jump < MAX_JUMP, "saut de $jump degrés à $t ms")
        }
    }

    private companion object {
        const val STEP = 10
        const val FRAME = 16
        const val MAX_JUMP = 0.6f
    }
}

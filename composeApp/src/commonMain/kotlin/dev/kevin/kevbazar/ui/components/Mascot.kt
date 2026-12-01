package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.kevbazar.ui.theme.BazarColors

/** Humeurs de Babou, le caméléon chineur. */
enum class Mood { HAPPY, CHEER, PROUD, SAD, THINK }

/**
 * Babou, le caméléon chineur : casque sur la tête, gros œil en tourelle, queue en spirale, et son
 * panier de chine en bandoulière. Dessiné en code, il change de pose selon l'humeur (content, ravi la
 * langue au vent, fier, déçu, pensif l'œil en l'air) et de couleur selon la chaleur de l'indice
 * ([skin]) ; [heat] ondes au-dessus de sa tête disent la même chose sans la couleur.
 */
@Composable
fun Mascot(
    mood: Mood,
    modifier: Modifier = Modifier,
    skin: Color = BazarColors.warmth(0),
    heat: Int = 0,
) {
    Canvas(modifier.clearAndSetSemantics {}) { MascotPainter(this, mood, skin, heat).draw() }
}

private class MascotPainter(
    private val scope: DrawScope,
    private val mood: Mood,
    skin: Color,
    private val heat: Int,
) {
    private val u = scope.size.minDimension / UNITS
    private val left = (scope.size.width - UNITS * u) / 2
    private val top = (scope.size.height - UNITS * u) / 2
    private val body = if (mood == Mood.SAD) lerp(skin, Color.Gray, SAD_FADE) else skin
    private val dark = lerp(body, BazarColors.Ink, DARKER)
    private val belly = lerp(body, Color.White, LIGHTER)

    private fun at(
        x: Float,
        y: Float,
    ) = Offset(left + x * u, top + y * u)

    private fun oval(
        color: Color,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
    ) = scope.drawOval(color, at(cx - w / 2, cy - h / 2), Size(w * u, h * u))

    private fun circle(
        color: Color,
        cx: Float,
        cy: Float,
        r: Float,
    ) = scope.drawCircle(color, r * u, at(cx, cy))

    private fun line(
        color: Color,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) = scope.drawLine(color, at(x0, y0), at(x1, y1), width * u, StrokeCap.Round)

    private fun curve(
        x0: Float,
        y0: Float,
        cx: Float,
        cy: Float,
        x1: Float,
        y1: Float,
    ): Path =
        Path().apply {
            moveTo(left + x0 * u, top + y0 * u)
            quadraticTo(left + cx * u, top + cy * u, left + x1 * u, top + y1 * u)
        }

    private fun poly(
        color: Color,
        vararg p: Float,
    ) {
        val path = Path()
        for (i in p.indices step 2) {
            val o = at(p[i], p[i + 1])
            if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
        }
        path.close()
        scope.drawPath(path, color)
    }

    private fun stroke(width: Float) = Stroke(width * u, cap = StrokeCap.Round)

    fun draw() {
        oval(BazarColors.Shadow, 50f, 93f, 70f, 7f)
        branch()
        tail()
        legs(back = true)
        torso()
        basket()
        legs(back = false)
        head()
        eye()
        mouth()
        waves()
    }

    private fun branch() {
        line(Wood, 8f, 88f, 92f, 86f, 5f)
        line(WoodDark, 20f, 88f, 14f, 95f, 2.4f)
    }

    private fun tail() {
        val curl = if (mood == Mood.THINK) 7f else 9f
        scope.drawPath(curve(26f, 70f, 10f, 68f, 12f, 80f), dark, style = stroke(7.5f))
        scope.drawPath(curve(26f, 70f, 10f, 68f, 12f, 80f), body, style = stroke(5.5f))
        scope.drawCircle(body, curl * u, at(19f, 80f), style = stroke(4.5f))
        circle(dark, 19f, 80f, 2f)
    }

    private fun legs(back: Boolean) {
        val xs = if (back) listOf(34f, 62f) else listOf(40f, 68f)
        val c = if (back) dark else body
        xs.forEach { x ->
            line(c, x, 70f, x - 3f, 85f, 5f)
            oval(c, x - 3f, 86f, 7f, 3.5f)
        }
    }

    private fun torso() {
        oval(dark, 50f, 66f, 54f, 30f)
        oval(body, 50f, 65f, 51f, 27f)
        scope.drawPath(curve(28f, 72f, 50f, 84f, 74f, 70f), belly, style = stroke(4f))
        // Taches et crête du dos.
        listOf(36f to 60f, 48f to 57f, 58f to 62f, 44f to 68f).forEach { (x, y) -> oval(dark, x, y, 5f, 3.5f) }
        for (i in 0..4) poly(dark, 30f + i * 7f, 53f - i * 0.4f, 33.5f + i * 7f, 48.5f - i * 0.4f, 37f + i * 7f, 53f - i * 0.4f)
    }

    private fun basket() {
        // Le panier de chine, en bandoulière.
        line(BasketDark, 44f, 52f, 58f, 74f, 1.6f)
        scope.drawRoundRect(BasketDark, at(50f, 68f), Size(16f * u, 12f * u), CornerRadius(3f * u))
        scope.drawRoundRect(Basket, at(51f, 69f), Size(14f * u, 10f * u), CornerRadius(2.5f * u))
        for (i in 0..2) line(BasketDark, 52f, 71.5f + i * 3f, 64f, 71.5f + i * 3f, 0.8f)
        circle(BazarColors.Gold, 54f, 68f, 2.2f)
    }

    private fun head() {
        poly(dark, 66f, 52f, 74f, 30f, 84f, 48f)
        poly(body, 68f, 51f, 74f, 33f, 82f, 48f)
        oval(dark, 78f, 54f, 30f, 24f)
        oval(body, 78f, 53.5f, 28f, 22f)
        scope.drawPath(curve(66f, 60f, 80f, 66f, 92f, 57f), belly, style = stroke(3f))
    }

    private fun eye() {
        oval(dark, 78f, 50f, 15f, 15f)
        oval(body, 78f, 50f, 13f, 13f)
        when (mood) {
            Mood.CHEER -> scope.drawPath(curve(73f, 51f, 78f, 45f, 83f, 51f), BazarColors.Ink, style = stroke(2.2f))
            else -> {
                oval(Color.White, 78f, 50f, 8f, 8f)
                val (dx, dy) =
                    when (mood) {
                        Mood.THINK -> -1.8f to -2f
                        Mood.SAD -> 0f to 1.6f
                        else -> 1.6f to 0f
                    }
                circle(BazarColors.Ink, 78f + dx, 50f + dy, 2.4f)
                circle(Color.White, 77f + dx, 49f + dy, 0.8f)
                if (mood == Mood.PROUD) scope.drawRect(dark, at(73f, 44f), Size(10f * u, 5f * u))
                if (mood == Mood.SAD) line(BazarColors.Ink, 72f, 43f, 82f, 45f, 1.4f)
            }
        }
    }

    private fun mouth() {
        val ink = BazarColors.Ink
        when (mood) {
            Mood.HAPPY, Mood.PROUD -> scope.drawPath(curve(82f, 58f, 87f, 61f, 91f, 56f), ink, style = stroke(1.6f))
            Mood.CHEER -> {
                // La langue du caméléon, lancée en spirale.
                scope.drawPath(curve(90f, 58f, 97f, 62f, 95f, 70f), Tongue, style = stroke(2.4f))
                circle(Tongue, 94.5f, 71f, 2.4f)
                scope.drawPath(curve(82f, 58f, 87f, 62f, 91f, 57f), ink, style = stroke(1.6f))
            }
            Mood.SAD -> scope.drawPath(curve(82f, 61f, 86f, 57f, 91f, 60f), ink, style = stroke(1.6f))
            Mood.THINK -> line(ink, 83f, 59f, 90f, 58f, 1.6f)
        }
    }

    /** Ondes de chaleur au-dessus du casque : 0 à 3, le même message que la couleur. */
    private fun waves() {
        for (i in 0 until heat.coerceIn(0, MAX_HEAT)) {
            val x = 66f + i * 7f
            scope.drawPath(curve(x, 26f, x - 2.5f, 21f, x, 16f), BazarColors.Danger, style = stroke(1.8f))
            scope.drawPath(curve(x, 16f, x + 2.5f, 11f, x, 6f), BazarColors.Danger, style = stroke(1.8f))
        }
    }
}

private val Wood = Color(0xFF8A5A33)
private val WoodDark = Color(0xFF5C3A1E)
private val Basket = Color(0xFFE2BE72)
private val BasketDark = Color(0xFFB88E44)
private val Tongue = Color(0xFFE57B8B)
private const val UNITS = 100f
private const val MAX_HEAT = 3
private const val SAD_FADE = 0.35f
private const val DARKER = 0.35f
private const val LIGHTER = 0.45f

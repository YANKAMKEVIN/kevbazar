package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing

/**
 * Le compte des marchés jusqu'au prochain arrivage, dessiné comme on le note sur l'ardoise : une
 * petite cagette par marché, [done] remplies d'un fruit orange, les autres vides, juste le contour.
 * [chalk] : à la craie (sur l'ardoise) ; sinon à l'encre (sur le kraft). Le texte qui l'accompagne
 * dit la même chose : ce dessin ne parle pas aux lecteurs d'écran.
 */
@Composable
fun CrateTally(
    done: Int,
    of: Int,
    modifier: Modifier = Modifier,
    chalk: Boolean = true,
) {
    val line = if (chalk) BazarColors.Chalk else BazarColors.InkSoft
    Canvas(
        modifier
            .width(Dimens.tallyCrate * of + Spacing.xxs * (of - 1))
            .height(Dimens.tallyCrate)
            .clearAndSetSemantics {},
    ) {
        val side = Dimens.tallyCrate.toPx()
        val step = side + Spacing.xxs.toPx()
        val stroke = Stroke(STROKE)
        repeat(of) { i ->
            val x = i * step
            val box = Size(side - STROKE, side * BOX_HEIGHT)
            val top = side - box.height - STROKE / 2
            if (i < done) {
                // Le fruit qui dépasse, puis la cagette pleine devant.
                drawCircle(BazarColors.Fruit, side * FRUIT, Offset(x + side / 2, top + side * FRUIT * FRUIT_RISE))
                drawRect(if (chalk) BazarColors.Pine else BazarColors.PinePost, Offset(x + STROKE / 2, top), box)
            }
            drawRect(line, Offset(x + STROKE / 2, top), box, style = stroke)
            drawLine(line, Offset(x + STROKE / 2, top + box.height / 2), Offset(x + side - STROKE / 2, top + box.height / 2), STROKE / 2)
        }
    }
}

private const val STROKE = 2f
private const val BOX_HEIGHT = 0.62f
private const val FRUIT = 0.26f
private const val FRUIT_RISE = 0.2f

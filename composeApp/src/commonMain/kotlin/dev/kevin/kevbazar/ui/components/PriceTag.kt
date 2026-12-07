package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens

/**
 * Étiquette-prix de kraft : rectangle aux deux coins de gauche coupés, œillet percé, ombre portée sur
 * le bois. Le contenu est poussé à droite de l'œillet. [face] et [edge] changent le papier (une
 * étiquette faite fonce, une étiquette qui presse passe à l'orange).
 */
fun Modifier.priceTag(
    face: Color = BazarColors.Kraft,
    edge: Color = BazarColors.KraftEdge,
): Modifier =
    drawBehind {
        translate(top = Dimens.crateDrop.toPx() / 2) { drawPath(tagPath(), TAG_SHADOW) }
        val path = tagPath()
        drawPath(path, face)
        drawPath(path, edge, style = Stroke(1.2f))
        val notch = Dimens.tagNotch.toPx()
        drawCircle(BazarColors.Wall, Dimens.tagHole.toPx(), Offset(notch * HOLE_AT, size.height / 2))
        drawCircle(edge, Dimens.tagHole.toPx(), Offset(notch * HOLE_AT, size.height / 2), style = Stroke(1.2f))
    }.padding(start = Dimens.tagNotch)

/** Le contour de l'étiquette : deux coins coupés à gauche (côté œillet), deux coins droits à droite. */
private fun DrawScope.tagPath(): Path {
    val notch = minOf(Dimens.tagNotch.toPx(), size.height / 2)
    return Path().apply {
        moveTo(notch, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, size.height)
        lineTo(notch, size.height)
        lineTo(0f, size.height - notch)
        lineTo(0f, notch)
        close()
    }
}

private val TAG_SHADOW = Color(0x4D000000)
private const val HOLE_AT = 0.75f

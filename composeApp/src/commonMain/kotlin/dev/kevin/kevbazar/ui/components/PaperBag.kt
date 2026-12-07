package dev.kevin.kevbazar.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens

/**
 * Un outil de l'étal : le sac en papier kraft où le marchand glisse ce qu'on lui demande, bord du haut
 * découpé en dents, pli du soufflet, l'icône imprimée dessus. [paper] change le papier (orange fruit
 * quand l'outil est à apprendre). Cible de [size], au moins 48 dp.
 */
@Composable
fun PaperBag(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = Dimens.toolButton,
    paper: Color = BazarColors.Kraft,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f)
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.alpha(if (enabled) 1f else DISABLED_ALPHA)
            .drawBehind { drawBag(paper) }
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                feedback()
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = BazarColors.Charcoal,
            modifier = Modifier.padding(top = size * ICON_DROP).size(Dimens.icon),
        )
    }
}

/** Le sac : un peu plus large en bas, dents en haut, deux plis de soufflet, ombre sur le bois. */
private fun DrawScope.drawBag(paper: Color) {
    val w = size.width
    val h = size.height
    val side = w * TAPER
    val teeth = TEETH
    val tooth = w * TOOTH
    val top = h * TOP_AT
    val bag =
        Path().apply {
            moveTo(side, top)
            val step = (w - side * 2) / teeth
            repeat(teeth) { i ->
                lineTo(side + step * (i + HALF), top - tooth)
                lineTo(side + step * (i + 1), top)
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
    translate(left = 1f, top = Dimens.crateDrop.toPx() / 2) { drawPath(bag, SHADOW) }
    drawPath(bag, paper)
    // Le pli du rabat, puis les plis du soufflet sur les côtés.
    drawLine(FOLD, Offset(side * FOLD_IN, h * FLAP), Offset(w - side * FOLD_IN, h * FLAP), FOLD_WIDTH)
    drawLine(FOLD, Offset(side, top), Offset(side * HALF, h), 1f)
    drawLine(FOLD, Offset(w - side, top), Offset(w - side * HALF, h), 1f)
    drawPath(bag, BazarColors.KraftEdge, style = Stroke(1.2f))
}

private val SHADOW = Color(0x4D000000)
private val FOLD = Color(0x40704A1E)
private const val TAPER = 0.08f
private const val TEETH = 6
private const val TOOTH = 0.05f
private const val TOP_AT = 0.06f
private const val HALF = 0.5f
private const val FLAP = 0.26f
private const val FOLD_IN = 1.2f
private const val FOLD_WIDTH = 2f
private const val ICON_DROP = 0.12f
private const val PRESSED_SCALE = 0.9f
private const val DISABLED_ALPHA = 0.45f

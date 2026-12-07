package dev.kevin.kevbazar.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens

/**
 * Bouton à icône (pause, retour, réglages, album) : une petite cagette carrée, l'icône peinte sur un
 * carré de kraft collé au milieu. Cible de 48 dp au moins. [background] change le papier (orange fruit
 * pour ce qui presse).
 */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = Dimens.iconButton,
    background: Color = BazarColors.Kraft,
    tint: Color = BazarColors.Charcoal,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f)
    Box(
        modifier =
            modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.alpha(if (enabled) 1f else DISABLED_ALPHA)
                .drawBehind {
                    drawCrate(handle = false)
                    val inset = this.size.width * LABEL_INSET
                    val label = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                    drawRect(LABEL_SHADOW, Offset(inset + 1f, inset + 2f), label)
                    drawRect(background, Offset(inset, inset), label)
                }.clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(Dimens.icon))
    }
}

private val LABEL_SHADOW = Color(0x40000000)
private const val LABEL_INSET = 0.18f
private const val PRESSED_SCALE = 0.9f
private const val DISABLED_ALPHA = 0.45f

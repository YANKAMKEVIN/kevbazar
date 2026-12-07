package dev.kevin.kevbazar.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing

/** Les trois rangs de bouton : l'action (une seule par écran), le secondaire, le discret. */
enum class ButtonStyle { PRIMARY, SECONDARY, GHOST }

/**
 * Bouton en cagette de bois blond (voir [drawCrate]) : l'étiquette d'origine collée sur le devant porte
 * le libellé peint, et [note] tamponné dessous (« niveau 12 »). La cagette d'action a son étiquette
 * barrée d'orange fruit. Elle s'enfonce sous le doigt, joue le son d'interface et un effleurement
 * haptique. Le discret n'est qu'un mot peint sur le bois.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.SECONDARY,
    enabled: Boolean = true,
    small: Boolean = false,
    note: String? = null,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sink by animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    val height = if (small) Dimens.buttonHeightSmall else Dimens.buttonHeight
    val crate = style != ButtonStyle.GHOST
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    val scale = 1f - sink * PRESSED_SHRINK
                    scaleX = scale
                    scaleY = scale
                    translationY = sink * Dimens.crateDrop.toPx() / 2
                }.alpha(if (enabled) 1f else DISABLED_ALPHA)
                .then(if (crate) Modifier.drawBehind { drawCrate() } else Modifier)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                }.defaultMinSize(minHeight = height)
                .then(
                    if (crate) {
                        Modifier.padding(
                            start = Dimens.cratePost + Spacing.xs,
                            end = Dimens.cratePost + Spacing.xs,
                            top = Dimens.crateHandleBand,
                            bottom = Dimens.crateLabelPad,
                        )
                    } else {
                        Modifier.padding(horizontal = Spacing.l, vertical = Spacing.s)
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (crate) {
            CrateLabel(text, note, primary = style == ButtonStyle.PRIMARY, small = small)
        } else {
            Text(
                text,
                style = BazarTheme.type.heading.copy(color = BazarColors.Kraft, textDecoration = TextDecoration.Underline),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/** L'étiquette d'origine collée sur la cagette : le libellé peint, puis la mention tamponnée. */
@Composable
private fun CrateLabel(
    text: String,
    note: String?,
    primary: Boolean,
    small: Boolean,
) {
    val type = BazarTheme.type
    Column(
        Modifier
            .drawBehind { drawLabel(primary) }
            .padding(horizontal = Spacing.m, vertical = if (small) Spacing.xxs else Spacing.xs)
            .padding(top = if (primary) Dimens.crateLabelBand else 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text,
            style = if (small) type.button.copy(fontSize = SMALL_SIZE.sp, lineHeight = SMALL_LINE.sp) else type.button,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (note != null) {
            Text(note, style = type.stamp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Le papier de l'étiquette : kraft, un liseré, et pour l'action une bande orange fruit en haut. */
private fun DrawScope.drawLabel(primary: Boolean) {
    drawRect(LABEL_SHADOW, Offset(1f, 2f), size)
    drawRect(BazarColors.Kraft)
    if (primary) drawRect(BazarColors.Fruit, Offset.Zero, Size(size.width, Dimens.crateLabelBand.toPx()))
    drawRect(BazarColors.KraftEdge, style = Stroke(1f))
}

private val LABEL_SHADOW = Color(0x40000000)
private const val PRESSED_SHRINK = 0.04f
private const val DISABLED_ALPHA = 0.5f
private const val SMALL_SIZE = 19
private const val SMALL_LINE = 22

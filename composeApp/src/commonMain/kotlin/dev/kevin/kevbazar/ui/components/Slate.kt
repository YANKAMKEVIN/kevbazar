package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing

/**
 * L'ardoise du marchand : fond d'ardoise à traces de craie mal effacée, cadre de bois blond cloué
 * ([frame] : un cadre peint en orange ou en rouge dit un conseil ou une alerte), ombre portée. Ce qui
 * s'y écrit est à la craie (`BazarTheme.type.chalk`, `onSlate`). [compact] serre les marges.
 */
@Composable
fun Slate(
    modifier: Modifier = Modifier,
    frame: Color = BazarColors.Pine,
    compact: Boolean = false,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(Dimens.slateCorner)
    Column(
        modifier
            .drawBehind {
                val corner = CornerRadius(Dimens.slateCorner.toPx())
                drawRoundRect(DROP, Offset(0f, Dimens.crateDrop.toPx()), size, corner)
            }.clip(shape)
            .background(Brush.verticalGradient(listOf(frame, frame.shaded())))
            .drawBehind { drawNails(Dimens.slateFrame.toPx() / 2) }
            .padding(Dimens.slateFrame)
            .background(BazarColors.Slate)
            .drawBehind { drawChalkDust() }
            .padding(horizontal = if (compact) Spacing.s else Spacing.m, vertical = if (compact) Spacing.xxs else Spacing.s),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}

/** Le bas du cadre, dans l'ombre. */
private fun Color.shaded(): Color = copy(red = red * SHADE, green = green * SHADE, blue = blue * SHADE)

/** Un clou à chaque coin du cadre. */
private fun DrawScope.drawNails(inset: Float) {
    val r = Dimens.nail.toPx()
    listOf(
        Offset(inset, inset),
        Offset(size.width - inset, inset),
        Offset(inset, size.height - inset),
        Offset(
            size.width - inset,
            size.height - inset,
        ),
    ).forEach { drawCircle(NAIL, r, it) }
}

/** Quelques traînées de craie mal effacée : l'ardoise a servi. */
private fun DrawScope.drawChalkDust() {
    DUST.forEach { (x, y, w) ->
        drawOval(BazarColors.SlateDust, Offset(size.width * x, size.height * y), Size(size.width * w, size.height * DUST_HEIGHT))
    }
}

private val DROP = Color(0x59000000)
private val NAIL = Color(0x995A3B25)
private const val SHADE = 0.78f
private const val DUST_HEIGHT = 0.16f

/** Traînées de craie : position (x, y) et largeur, en part de l'ardoise. */
private val DUST = listOf(Triple(0.06f, 0.12f, 0.38f), Triple(0.52f, 0.5f, 0.42f), Triple(0.22f, 0.66f, 0.3f))

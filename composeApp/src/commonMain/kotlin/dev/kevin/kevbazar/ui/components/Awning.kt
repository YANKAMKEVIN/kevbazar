package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens
import kotlin.math.ceil

/**
 * La bâche rayée de l'étal, tendue en haut de l'écran : rayures vert bâche et toile écrue, ombre du
 * repli en haut, festons arrondis qui pendent au bord. [height] est la toile tendue ; les festons
 * débordent dessous de [Dimens.scallop]. Le contenu se pose sur la toile.
 */
@Composable
fun Awning(
    modifier: Modifier = Modifier,
    height: Dp = Dimens.awning,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height + Dimens.scallop)
            .drawWithCache {
                val stripe = Dimens.stripe.toPx()
                val cloth = height.toPx()
                val drop = Dimens.scallop.toPx()
                val fold = Brush.verticalGradient(0f to FOLD_SHADOW, FOLD_TO to Color.Transparent, endY = cloth)
                onDrawBehind {
                    drawAwning(stripe, cloth, drop)
                    drawRect(fold, size = Size(size.width, cloth))
                }
            }.padding(bottom = Dimens.scallop),
        content = content,
    )
}

/** Dessine les rayures et leurs festons, centrés pour que l'écran reste symétrique. */
private fun DrawScope.drawAwning(
    stripe: Float,
    cloth: Float,
    drop: Float,
) {
    val count = ceil(size.width / stripe).toInt() + 1
    val start = (size.width - count * stripe) / 2
    // D'abord l'ombre portée des festons, puis la toile par-dessus.
    val shadow = Path()
    repeat(count) { i ->
        val x = start + i * stripe
        shadow.addArcBottom(Rect(x, cloth - drop + SHADOW_DROP, x + stripe, cloth + drop + SHADOW_DROP))
    }
    drawPath(shadow, HEM_SHADOW)
    repeat(count) { i ->
        val x = start + i * stripe
        val color = if (i % 2 == 0) BazarColors.Awning else BazarColors.Canvas
        drawRect(color, Offset(x, 0f), Size(stripe, cloth))
        drawPath(Path().apply { addArcBottom(Rect(x, cloth - drop, x + stripe, cloth + drop)) }, color)
    }
    // Un trait de couture le long de l'ourlet.
    val hem = cloth - drop * HEM_AT
    drawLine(BazarColors.AwningDeep.copy(alpha = HEM_ALPHA), Offset(0f, hem), Offset(size.width, hem), 1f)
}

/** Demi-disque du bas de [r] (un feston). */
private fun Path.addArcBottom(r: Rect) {
    moveTo(r.left, r.center.y)
    arcTo(r, 180f, -180f, false)
    close()
}

private val FOLD_SHADOW = Color(0x42000000)
private val HEM_SHADOW = Color(0x33000000)
private const val FOLD_TO = 0.45f
private const val SHADOW_DROP = 3f
private const val HEM_AT = 0.55f
private const val HEM_ALPHA = 0.5f

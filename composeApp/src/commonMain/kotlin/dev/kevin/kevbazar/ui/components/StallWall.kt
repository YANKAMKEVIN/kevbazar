package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens
import kotlin.math.ceil

/** Fond de tous les écrans : le fond de planches de l'étal, contenu dans la zone sûre. */
@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        StallWall(Modifier.matchParentSize())
        Box(Modifier.fillMaxSize().safeDrawingPadding(), content = content)
    }
}

/**
 * Le fond de l'étal : planches verticales de bois sombre, une sur deux un peu plus claire, joints
 * creusés, et l'ombre de la bâche en haut. Dessiné une fois sur son propre calque : il ne se redessine
 * pas quand l'écran s'anime par-dessus.
 */
@Composable
fun StallWall(modifier: Modifier = Modifier) {
    Spacer(
        modifier
            .graphicsLayer()
            .drawWithCache {
                val plank = Dimens.plank.toPx()
                val gap = Dimens.plankGap.toPx()
                val count = ceil(size.width / plank).toInt() + 1
                val start = (size.width - count * plank) / 2
                val shade =
                    Brush.verticalGradient(
                        0f to SHADE_TOP,
                        SHADE_TO to Color.Transparent,
                        1f to SHADE_BOTTOM,
                    )
                onDrawBehind {
                    drawRect(BazarColors.Wall)
                    repeat(count) { i ->
                        val x = start + i * plank
                        if (i % 2 == 1) drawRect(BazarColors.WallLight, Offset(x, 0f), Size(plank, size.height))
                        // Le veinage : deux traits fins, décalés d'une planche à l'autre.
                        val grain = x + plank * GRAIN[i % GRAIN.size]
                        drawLine(GRAIN_LINE, Offset(grain, 0f), Offset(grain, size.height), 1f)
                        drawRect(BazarColors.WallGap, Offset(x, 0f), Size(gap, size.height))
                    }
                    drawRect(shade)
                }
            },
    )
}

private val SHADE_TOP = Color(0x66000000)
private val SHADE_BOTTOM = Color(0x33000000)
private val GRAIN_LINE = Color(0x1A000000)
private const val SHADE_TO = 0.3f
private val GRAIN = listOf(0.35f, 0.7f, 0.55f)

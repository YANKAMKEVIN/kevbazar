package dev.kevin.kevbazar.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.presentation.home.HomeUiState
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.app_title
import dev.kevin.kevbazar.resources.arrival_in
import dev.kevin.kevbazar.resources.game_beyond
import dev.kevin.kevbazar.ui.components.CrateTally
import dev.kevin.kevbazar.ui.components.LocalAnimated
import dev.kevin.kevbazar.ui.components.Slate
import dev.kevin.kevbazar.ui.text.stageName
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * L'ardoise du marchand, pendue à la bâche par deux ficelles : le nom du jeu à la craie (« Grand » en
 * blanc, « bazar » en orange, comme un prix), le marché en cours, puis le compte jusqu'au prochain
 * arrivage en petites cagettes. Elle se balance à l'arrivée ([Swing]) puis s'immobilise.
 */
@Composable
fun StallSign(
    state: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val clock = swingClock(LocalAnimated.current)
    Column(
        modifier.graphicsLayer {
            transformOrigin = TransformOrigin(PIVOT_X, 0f)
            rotationZ = Swing.degrees(clock.value)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Strings()
        Slate(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            SignTitle()
            Journey(state)
        }
    }
}

/** Les deux ficelles, des crochets de la bâche aux coins de l'ardoise. */
@Composable
private fun Strings() {
    Canvas(Modifier.fillMaxWidth().height(Dimens.scallop * 2).clearAndSetSemantics {}) {
        val inset = size.width * STRING_INSET
        val hook = size.width * HOOK_INSET
        val width = Dimens.string.toPx()
        drawLine(BazarColors.KraftEdge, Offset(hook, 0f), Offset(inset, size.height), width)
        drawLine(BazarColors.KraftEdge, Offset(size.width - hook, 0f), Offset(size.width - inset, size.height), width)
        drawCircle(BazarColors.PinePost, width * 2, Offset(hook, width))
        drawCircle(BazarColors.PinePost, width * 2, Offset(size.width - hook, width))
    }
}

/** Le nom du jeu : la première ligne à la craie blanche, la seconde à la craie orange. */
@Composable
private fun SignTitle() {
    val lines = stringResource(Res.string.app_title).split("\n")
    val style = BazarTheme.type.sign
    Column(
        Modifier.semantics(mergeDescendants = true) { heading() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        lines.forEachIndexed { i, line ->
            Text(
                line,
                style = if (i == lines.lastIndex && lines.size > 1) style.copy(color = BazarColors.ChalkOrange) else style,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/** Le marché en cours, puis les cagettes jusqu'au prochain arrivage. */
@Composable
private fun Journey(state: HomeUiState) {
    val beyond = state.level > Campaign.LEVELS
    // Un trait de craie en pointillé sépare le nom du jeu de ce qui change.
    Canvas(Modifier.fillMaxWidth(DIVIDER).height(Spacing.s).clearAndSetSemantics {}) {
        drawLine(
            BazarColors.Chalk.copy(alpha = DIVIDER_ALPHA),
            Offset(0f, size.height / 2),
            Offset(size.width, size.height / 2),
            2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH, DASH)),
        )
    }
    Text(
        stringResource(if (beyond) Res.string.game_beyond else stageName(state.stage)),
        style = BazarTheme.type.chalk.copy(color = BazarColors.ChalkGreen),
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    if (!beyond) {
        Column(
            Modifier.semantics(mergeDescendants = true) {}.padding(bottom = Spacing.xxs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            CrateTally(Campaign.STAGE - state.toChest, Campaign.STAGE)
            Text(
                pluralStringResource(Res.plurals.arrival_in, state.toChest, state.toChest),
                style = BazarTheme.type.chalkSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private const val PIVOT_X = 0.5f
private const val STRING_INSET = 0.16f
private const val HOOK_INSET = 0.24f
private const val DIVIDER = 0.6f
private const val DIVIDER_ALPHA = 0.55f
private const val DASH = 8f

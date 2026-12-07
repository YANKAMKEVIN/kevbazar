package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.campaign.Lesson
import dev.kevin.kevbazar.domain.model.Status
import dev.kevin.kevbazar.game.GameEvent
import dev.kevin.kevbazar.game.GameMode
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.game.Overlay
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.game_beyond
import dev.kevin.kevbazar.resources.game_daily
import dev.kevin.kevbazar.resources.game_hard
import dev.kevin.kevbazar.resources.game_level
import dev.kevin.kevbazar.resources.game_pause
import dev.kevin.kevbazar.resources.game_stars_left
import dev.kevin.kevbazar.resources.tool_hint
import dev.kevin.kevbazar.resources.tool_restart
import dev.kevin.kevbazar.scene.Viewport
import dev.kevin.kevbazar.ui.components.Awning
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.components.PaperBag
import dev.kevin.kevbazar.ui.components.RoundIconButton
import dev.kevin.kevbazar.ui.components.StarRow
import dev.kevin.kevbazar.ui.components.priceTag
import dev.kevin.kevbazar.ui.components.pulse
import dev.kevin.kevbazar.ui.text.stageName
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Barre du haut, sur la bâche de l'étal : la cagette de pause à gauche, l'étiquette du marché et de son
 * quartier au centre, l'étiquette-prix des étoiles encore possibles à droite.
 */
@Composable
fun GameTopBar(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
) {
    val starsLabel = pluralStringResource(Res.plurals.game_stars_left, state.stars, state.stars)
    Awning(height = Dimens.awningBar) {
        Box(Modifier.fillMaxSize().padding(horizontal = Spacing.m)) {
            RoundIconButton(
                BazarIcons.Pause,
                stringResource(Res.string.game_pause),
                { onEvent(GameEvent.PauseClicked) },
                Modifier.align(Alignment.CenterStart).testTag("pause"),
            )
            Column(
                Modifier
                    .align(Alignment.Center)
                    .widthIn(max = Dimens.titleTagMax)
                    .priceTag()
                    .padding(horizontal = Spacing.s, vertical = Spacing.xxs),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val (title, subtitle) = titles(state.mode)
                Text(
                    title,
                    style = BazarTheme.type.heading.copy(color = BazarColors.Charcoal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = BazarTheme.type.caption.copy(color = BazarColors.Ink, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            StarRow(
                state.stars,
                Modifier
                    .align(Alignment.CenterEnd)
                    .priceTag()
                    .padding(horizontal = Spacing.xs, vertical = Spacing.xs)
                    .semantics { contentDescription = starsLabel }
                    .testTag("etoiles"),
                size = Dimens.starSmall,
            )
        }
    }
}

/** Le titre de l'étiquette (le marché) et sa ligne de dessous (le quartier), selon le mode. */
@Composable
private fun titles(mode: GameMode): Pair<String, String?> =
    when (mode) {
        is GameMode.Route ->
            stringResource(Res.string.game_level, mode.number) to
                when {
                    Campaign.isHard(mode.number) -> stringResource(Res.string.game_hard)
                    mode.number > Campaign.LEVELS -> stringResource(Res.string.game_beyond)
                    else -> stringResource(stageName(Campaign.stage(mode.number)))
                }
        is GameMode.Daily -> stringResource(Res.string.game_daily) to null
    }

/**
 * Les deux outils, gratuits et sans limite, posés sur le rebord de l'étal comme deux sacs en papier :
 * l'indice et recommencer la chine depuis le début. [compact] : la rangée ne prend que sa place (paysage).
 */
@Composable
fun GameToolBar(
    state: GameUiState,
    view: Viewport?,
    onEvent: (GameEvent) -> Unit,
    compact: Boolean = false,
) {
    val playing = state.game.status == Status.PLAYING && state.overlay == Overlay.None
    Row(
        (if (compact) Modifier else Modifier.fillMaxWidth()).height(Dimens.toolBar).padding(horizontal = Spacing.l),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tool(
            BazarIcons.Hint,
            stringResource(Res.string.tool_hint),
            "indice",
            enabled = playing,
            urgent = playing && state.lesson == Lesson.HINT && state.hint == null,
        ) { onEvent(GameEvent.HintClicked(view?.centerX ?: 0f, view?.centerY ?: 0f)) }
        Tool(BazarIcons.Restart, stringResource(Res.string.tool_restart), "recommencer", enabled = state.canRestart) {
            onEvent(GameEvent.RestartClicked)
        }
    }
}

/** Un outil : son sac en papier et son nom dessous. [urgent] le passe en orange et le fait battre (la leçon de l'indice). */
@Composable
private fun Tool(
    icon: ImageVector,
    label: String,
    tag: String,
    enabled: Boolean,
    urgent: Boolean = false,
    onClick: () -> Unit,
) {
    val beat by pulse(urgent)
    Column(
        Modifier.widthIn(min = Dimens.toolWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        PaperBag(
            icon = icon,
            contentDescription = label,
            onClick = onClick,
            enabled = enabled,
            paper = if (urgent) BazarColors.Fruit else BazarColors.Kraft,
            modifier =
                Modifier.testTag(tag).graphicsLayer {
                    scaleX = 1f + beat * URGENT_GROW
                    scaleY = 1f + beat * URGENT_GROW
                },
        )
        Text(
            label,
            style = BazarTheme.type.label.copy(color = if (enabled) BazarColors.Kraft else BazarColors.KraftDeep.copy(alpha = DIM)),
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

private const val URGENT_GROW = 0.12f
private const val DIM = 0.6f

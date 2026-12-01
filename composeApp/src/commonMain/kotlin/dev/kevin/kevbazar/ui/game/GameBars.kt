package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.components.RoundIconButton
import dev.kevin.kevbazar.ui.components.StarRow
import dev.kevin.kevbazar.ui.components.pulse
import dev.kevin.kevbazar.ui.text.stageName
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Barre du haut : pause à gauche, le marché et son quartier au centre, les étoiles encore possibles à droite. */
@Composable
fun GameTopBar(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
) {
    val starsLabel = pluralStringResource(Res.plurals.game_stars_left, state.stars, state.stars)
    Box(Modifier.fillMaxWidth().height(Dimens.topBar).padding(horizontal = Spacing.m)) {
        RoundIconButton(
            BazarIcons.Pause,
            stringResource(Res.string.game_pause),
            { onEvent(GameEvent.PauseClicked) },
            Modifier.align(Alignment.CenterStart).testTag("pause"),
        )
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            when (val mode = state.mode) {
                is GameMode.Route -> {
                    Text(
                        stringResource(Res.string.game_level, mode.number),
                        style = BazarTheme.type.heading,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        when {
                            Campaign.isHard(mode.number) -> stringResource(Res.string.game_hard)
                            mode.number > Campaign.LEVELS -> stringResource(Res.string.game_beyond)
                            else -> stringResource(stageName(Campaign.stage(mode.number)))
                        },
                        style = BazarTheme.type.label,
                    )
                }
                is GameMode.Daily ->
                    Text(
                        stringResource(Res.string.game_daily),
                        style = BazarTheme.type.heading,
                        modifier = Modifier.semantics { heading() },
                    )
            }
        }
        StarRow(
            state.stars,
            Modifier
                .align(Alignment.CenterEnd)
                .clip(CircleShape)
                .background(BazarColors.Paper)
                .padding(horizontal = Spacing.s, vertical = Spacing.xs)
                .semantics { contentDescription = starsLabel }
                .testTag("etoiles"),
            size = Dimens.starSmall,
        )
    }
}

/** Les deux outils, gratuits et sans limite : l'indice et recommencer la chine depuis le début. */
@Composable
fun GameToolBar(
    state: GameUiState,
    view: Viewport?,
    onEvent: (GameEvent) -> Unit,
) {
    val playing = state.game.status == Status.PLAYING && state.overlay == Overlay.None
    Row(
        Modifier.fillMaxWidth().height(Dimens.toolBar).padding(horizontal = Spacing.l),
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

/** Un outil : bouton rond et son nom dessous. [urgent] le fait battre en or (la leçon de l'indice). */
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
        RoundIconButton(
            icon = icon,
            contentDescription = label,
            onClick = onClick,
            enabled = enabled,
            size = Dimens.toolButton,
            background = if (urgent) BazarColors.Gold else BazarColors.Paper,
            modifier =
                Modifier.testTag(tag).graphicsLayer {
                    scaleX = 1f + beat * URGENT_GROW
                    scaleY = 1f + beat * URGENT_GROW
                },
        )
        Text(
            label,
            style = BazarTheme.type.label.copy(color = if (enabled) BazarColors.Ink else BazarColors.InkSoft),
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

private const val URGENT_GROW = 0.12f

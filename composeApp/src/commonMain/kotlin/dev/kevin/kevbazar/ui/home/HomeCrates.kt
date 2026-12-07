package dev.kevin.kevbazar.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import dev.kevin.kevbazar.presentation.home.HomeEvent
import dev.kevin.kevbazar.presentation.home.HomeUiState
import dev.kevin.kevbazar.presentation.home.HomeViewModel
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.game_daily
import dev.kevin.kevbazar.resources.game_level
import dev.kevin.kevbazar.resources.home_daily_done
import dev.kevin.kevbazar.resources.home_daily_locked
import dev.kevin.kevbazar.resources.home_daily_pitch
import dev.kevin.kevbazar.resources.home_resume
import dev.kevin.kevbazar.resources.home_unpack
import dev.kevin.kevbazar.resources.streak
import dev.kevin.kevbazar.ui.components.AppButton
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.components.ButtonStyle
import dev.kevin.kevbazar.ui.components.priceTag
import dev.kevin.kevbazar.ui.components.pulse
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Les cagettes de l'accueil, sous le pouce : la grande « Déballer », qui lance le prochain marché (son
 * étiquette tamponne lequel, ou qu'on le reprend), puis la cagette du marché du jour et sa série.
 */
@Composable
fun HomeCrates(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        val beat by pulse(active = state.level == 1 && !state.inProgress)
        AppButton(
            stringResource(Res.string.home_unpack),
            { onEvent(HomeEvent.PlayClicked) },
            Modifier
                .widthIn(min = Dimens.buttonMinWidth)
                .testTag("jouer")
                .graphicsLayer {
                    scaleX = 1f + beat * PLAY_GROW
                    scaleY = 1f + beat * PLAY_GROW
                },
            ButtonStyle.PRIMARY,
            note = stringResource(if (state.inProgress) Res.string.home_resume else Res.string.game_level, state.level),
        )
        Daily(state, onEvent)
    }
}

/** Le marché du jour : une chine par jour, qui fait grandir une série. Fermé tant que les gestes s'apprennent. */
@Composable
private fun Daily(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    if (!state.dailyOpen) {
        Row(
            Modifier.priceTag().padding(horizontal = Spacing.s, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Icon(BazarIcons.Lock, contentDescription = null, tint = BazarColors.InkSoft, modifier = Modifier.size(Dimens.starSmall))
            Text(
                stringResource(Res.string.home_daily_locked, HomeViewModel.DAILY_FROM + 1),
                style = BazarTheme.type.label.copy(color = BazarColors.Ink),
            )
        }
        return
    }
    AppButton(
        stringResource(if (state.dailyDone) Res.string.home_daily_done else Res.string.game_daily),
        { onEvent(HomeEvent.DailyClicked) },
        Modifier.widthIn(min = Dimens.buttonMinWidth).testTag("jour"),
        enabled = !state.dailyDone,
        small = true,
    )
    Text(
        if (state.streak > 0) {
            pluralStringResource(Res.plurals.streak, state.streak, state.streak)
        } else {
            stringResource(Res.string.home_daily_pitch)
        },
        style = BazarTheme.type.label.copy(color = BazarColors.Kraft),
        textAlign = TextAlign.Center,
    )
}

private const val PLAY_GROW = 0.05f

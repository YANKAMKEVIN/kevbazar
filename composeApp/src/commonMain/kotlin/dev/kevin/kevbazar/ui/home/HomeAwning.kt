package dev.kevin.kevbazar.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import dev.kevin.kevbazar.presentation.home.HomeEvent
import dev.kevin.kevbazar.presentation.home.HomeUiState
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.album_title
import dev.kevin.kevbazar.resources.settings_title
import dev.kevin.kevbazar.resources.stars
import dev.kevin.kevbazar.ui.components.Awning
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.components.RoundIconButton
import dev.kevin.kevbazar.ui.components.priceTag
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Le haut de l'accueil : la bâche rayée de l'étal. À gauche, l'étiquette-prix des étoiles gagnées ; à
 * droite, les petites cagettes de l'album et des réglages.
 */
@Composable
fun HomeAwning(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val starsLabel = pluralStringResource(Res.plurals.stars, state.stars, state.stars)
    Awning(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.m).align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            Box(Modifier.weight(1f)) {
                Row(
                    Modifier
                        .priceTag()
                        .padding(horizontal = Spacing.s, vertical = Spacing.xxs)
                        .clearAndSetSemantics { contentDescription = starsLabel }
                        .testTag("etoiles-accueil"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Icon(BazarIcons.Star, contentDescription = null, tint = BazarColors.FruitInk, modifier = Modifier.size(Dimens.star))
                    Text("${state.stars}", style = BazarTheme.type.number.copy(color = BazarColors.Charcoal))
                }
            }
            RoundIconButton(
                BazarIcons.Album,
                stringResource(Res.string.album_title),
                { onEvent(HomeEvent.AlbumClicked) },
                Modifier.testTag("carnet"),
            )
            RoundIconButton(
                BazarIcons.Settings,
                stringResource(Res.string.settings_title),
                { onEvent(HomeEvent.SettingsClicked) },
                Modifier.testTag("reglages"),
            )
        }
    }
}

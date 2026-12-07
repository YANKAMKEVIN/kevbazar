package dev.kevin.kevbazar.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kevbazar.presentation.home.HomeEvent
import dev.kevin.kevbazar.presentation.home.HomeUiState
import dev.kevin.kevbazar.presentation.home.HomeViewModel
import dev.kevin.kevbazar.ui.components.ScreenBackground
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreenContent(state, viewModel::onEvent)
}

/**
 * L'accueil, c'est l'étal : la bâche rayée en haut (étoiles, album, réglages), l'ardoise du marchand
 * pendue dessous avec le nom du jeu à la craie, Babou assis sur le rebord entre deux tas de fruits ;
 * sous le pouce, la cagette « Déballer » qui lance le prochain marché, puis celle du marché du jour.
 * En portrait, la cagette principale est toujours au même endroit (son haut à 73 % de la hauteur).
 * En paysage, l'ardoise et Babou à gauche, les cagettes à droite.
 */
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    ScreenBackground(Modifier.testTag("ecran-accueil")) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight) {
                Landscape(state, onEvent)
                return@BoxWithConstraints
            }
            val screen = maxHeight
            val buttonTop = screen * BUTTON_AT
            Column(Modifier.fillMaxWidth().height(buttonTop), horizontalAlignment = Alignment.CenterHorizontally) {
                HomeAwning(state, onEvent)
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    StallSign(state, Modifier.widthIn(max = Dimens.signMaxWidth).fillMaxWidth())
                    CounterShelf(
                        Modifier
                            .widthIn(max = Dimens.contentMaxWidth)
                            .fillMaxWidth()
                            .height(min(Dimens.mascotHome, screen * MASCOT_SHARE))
                            .padding(bottom = Spacing.m),
                    )
                }
            }
            HomeCrates(
                state,
                onEvent,
                Modifier.align(Alignment.TopCenter).offset(y = buttonTop).padding(horizontal = Spacing.l),
            )
        }
    }
}

/** Paysage : la bâche sur toute la largeur ; dessous l'ardoise, Babou sur son rebord, et les cagettes. */
@Composable
private fun Landscape(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        HomeAwning(state, onEvent)
        Row(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                StallSign(state, Modifier.widthIn(max = Dimens.signMaxWidth).fillMaxWidth())
            }
            CounterShelf(Modifier.width(Dimens.mascotLandscape * SHELF_WIDE).height(Dimens.mascotLandscape))
            HomeCrates(state, onEvent, Modifier.weight(1f))
        }
    }
}

private const val BUTTON_AT = 0.73f
private const val MASCOT_SHARE = 0.17f
private const val SHELF_WIDE = 2.6f

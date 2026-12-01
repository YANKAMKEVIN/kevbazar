package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.game.Tone
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.heat_0
import dev.kevin.kevbazar.resources.heat_1
import dev.kevin.kevbazar.resources.heat_2
import dev.kevin.kevbazar.resources.heat_3
import dev.kevin.kevbazar.scene.Viewport
import dev.kevin.kevbazar.scene.Warmth
import dev.kevin.kevbazar.ui.components.Mascot
import dev.kevin.kevbazar.ui.components.Mood
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Babou, en coin du marché. Quand il a flairé un objet (l'indice), il change de couleur selon la
 * distance entre la vue et l'objet, et le dit aussi en ondes et en un mot (Froid, Tiède, Chaud,
 * Brûlant) : jamais la couleur seule. Il hoche la tête après un raté ([shake], -1..1).
 */
@Composable
fun BabouBadge(
    state: GameUiState,
    view: Viewport,
    shake: Float,
    modifier: Modifier = Modifier,
) {
    val hint = state.hint
    val heat =
        hint?.let {
            val b =
                state.game.panorama.objects[it.focus]
                    .box
            Warmth.level(view, b.x, b.y)
        }
    val mood =
        when {
            heat != null -> if (heat == Warmth.LEVELS - 1) Mood.CHEER else Mood.THINK
            state.note?.tone == Tone.GOOD -> Mood.HAPPY
            state.note?.tone == Tone.WARN -> Mood.SAD
            else -> Mood.HAPPY
        }
    val word = heat?.let { stringResource(heatWord(it)) }
    Column(
        modifier
            .testTag("babou")
            .semantics {
                liveRegion = LiveRegionMode.Polite
                if (word != null) contentDescription = word
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mascot(
            mood,
            Modifier.size(Dimens.babou).graphicsLayer { rotationZ = shake * SHAKE_DEG },
            skin = BazarColors.warmth(heat ?: 0),
            heat = heat ?: 0,
        )
        if (word != null) {
            Text(
                word,
                style = BazarTheme.type.label,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(BazarColors.Paper)
                        .padding(horizontal = Spacing.s)
                        .clearAndSetSemantics {},
            )
        }
    }
}

private fun heatWord(level: Int): StringResource =
    when (level) {
        0 -> Res.string.heat_0
        1 -> Res.string.heat_1
        2 -> Res.string.heat_2
        else -> Res.string.heat_3
    }

private const val SHAKE_DEG = 8f

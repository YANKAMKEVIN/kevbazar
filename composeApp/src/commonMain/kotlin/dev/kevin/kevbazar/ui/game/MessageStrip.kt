package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import dev.kevin.kevbazar.game.GameEvent
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.game.Overlay
import dev.kevin.kevbazar.game.Tone
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.upcoming
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.components.Slate
import dev.kevin.kevbazar.ui.text.label
import dev.kevin.kevbazar.ui.text.say
import dev.kevin.kevbazar.ui.text.text
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

private class Message(
    val text: String,
    /** Le cadre de l'ardoise : bois blond, orange pour un conseil, rouge pour un raté. */
    val frame: Color,
    /** La craie de l'icône. */
    val chalk: Color,
    val icon: ImageVector?,
    /** Toucher le bandeau d'un indice le referme. */
    val dismiss: Boolean = false,
)

/**
 * L'ardoise du marchand, de hauteur fixe pour que le marché ne bouge jamais : une seule phrase à la
 * fois, écrite à la craie, la plus utile sur le moment (l'indice demandé, la trouvaille ou le raté, le
 * geste à apprendre, la nouveauté qui approche). Le cadre dit le ton, l'icône aussi : jamais la couleur seule.
 */
@Composable
fun MessageStrip(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = Dimens.messageStrip,
) {
    // À la victoire, le titre de la fête prend cette place : l'ardoise s'efface (sa place reste).
    val message = if (state.overlay is Overlay.Won) null else messageFor(state)
    Box(
        modifier.fillMaxWidth().height(height).padding(horizontal = Spacing.m, vertical = Spacing.xxs),
        contentAlignment = Alignment.Center,
    ) {
        if (message != null) {
            Slate(
                Modifier
                    .fillMaxSize()
                    .then(if (message.dismiss) Modifier.clickable { onEvent(GameEvent.HintDismissed) } else Modifier)
                    .testTag("conseil")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                frame = message.frame,
                compact = true,
            ) {
                Row(
                    Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (message.icon != null) {
                        Icon(message.icon, contentDescription = null, tint = message.chalk, modifier = Modifier.size(Dimens.star))
                    }
                    Text(
                        message.text,
                        style = BazarTheme.type.onSlate.copy(fontSize = NOTE_SIZE.sp, lineHeight = NOTE_LINE.sp),
                        maxLines = if (height < Dimens.messageStrip) 2 else 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun messageFor(state: GameUiState): Message? {
    val hint = state.hint
    val note = state.note
    val lesson = state.lesson
    val upcoming = state.upcoming
    return when {
        hint != null -> Message(say(hint.line), BazarColors.Fruit, BazarColors.ChalkOrange, BazarIcons.Hint, dismiss = true)
        note != null ->
            when (note.tone) {
                Tone.GOOD -> Message(say(note.line), BazarColors.Pine, BazarColors.ChalkGreen, BazarIcons.Check)
                Tone.WARN -> Message(say(note.line), BazarColors.Danger, BazarColors.ChalkRed, BazarIcons.Cross)
                Tone.INFO -> Message(say(note.line), BazarColors.Pine, BazarColors.Chalk, null)
            }
        lesson != null -> Message(stringResource(lesson.text), BazarColors.Fruit, BazarColors.ChalkOrange, null)
        upcoming != null ->
            Message(
                stringResource(Res.string.upcoming, upcoming.level, stringResource(upcoming.label)),
                BazarColors.Pine,
                BazarColors.Chalk,
                BazarIcons.Lock,
            )
        else -> null
    }
}

private const val NOTE_SIZE = 14
private const val NOTE_LINE = 17

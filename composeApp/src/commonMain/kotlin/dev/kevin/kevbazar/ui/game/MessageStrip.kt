package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.kevin.kevbazar.game.GameEvent
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.game.Tone
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.upcoming
import dev.kevin.kevbazar.ui.components.BazarIcons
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
    val border: Color,
    val icon: ImageVector?,
    /** Toucher le bandeau d'un indice le referme. */
    val dismiss: Boolean = false,
)

/**
 * Le bandeau de Babou, de hauteur fixe pour que le marché ne bouge jamais : une seule phrase à la
 * fois, la plus utile sur le moment (l'indice demandé, la trouvaille ou le raté, le geste à apprendre,
 * la nouveauté qui approche). Le bord dit le ton, l'icône aussi : jamais la couleur seule.
 */
@Composable
fun MessageStrip(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = messageFor(state)
    Box(
        modifier.fillMaxWidth().height(Dimens.messageStrip).padding(horizontal = Spacing.m, vertical = Spacing.xxs),
        contentAlignment = Alignment.Center,
    ) {
        if (message != null) {
            val shape = RoundedCornerShape(Dimens.cardRadius)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(BazarColors.Paper)
                    .border(Dimens.border, message.border, shape)
                    .then(if (message.dismiss) Modifier.clickable { onEvent(GameEvent.HintDismissed) } else Modifier)
                    .padding(horizontal = Spacing.m, vertical = Spacing.xs)
                    .testTag("conseil")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (message.icon != null) {
                    Icon(message.icon, contentDescription = null, tint = BazarColors.Ink, modifier = Modifier.size(Dimens.star))
                }
                Text(
                    message.text,
                    style = BazarTheme.type.bodyStrong.copy(fontSize = NOTE_SIZE.sp, lineHeight = NOTE_LINE.sp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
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
        hint != null -> Message(say(hint.line), BazarColors.Gold, BazarIcons.Hint, dismiss = true)
        note != null ->
            when (note.tone) {
                Tone.GOOD -> Message(say(note.line), BazarColors.Gold, BazarIcons.Check)
                Tone.WARN -> Message(say(note.line), BazarColors.Danger, BazarIcons.Cross)
                Tone.INFO -> Message(say(note.line), BazarColors.Line, null)
            }
        lesson != null -> Message(stringResource(lesson.text), BazarColors.Gold, null)
        upcoming != null ->
            Message(
                stringResource(Res.string.upcoming, upcoming.level, stringResource(upcoming.label)),
                BazarColors.Line,
                BazarIcons.Lock,
            )
        else -> null
    }
}

private const val NOTE_SIZE = 15
private const val NOTE_LINE = 19

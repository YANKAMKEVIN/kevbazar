package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.game.GameEvent
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.game.WantCard
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.want_done
import dev.kevin.kevbazar.resources.want_progress
import dev.kevin.kevbazar.scene.BazaarScene
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.scene.Pen
import dev.kevin.kevbazar.ui.scene.drawKind
import dev.kevin.kevbazar.ui.text.say
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource
import dev.kevin.kevbazar.domain.model.Box as Area

/**
 * La liste à trouver, en pictogrammes sous le marché : une case par ligne (le dessin, son ombre seule,
 * ou un « ? » pour l'énigme), un compteur pour les paires, une coche quand la ligne est faite. Sur une
 * ou deux rangées pour rester entière à l'écran. Toucher une case fait lire à Babou ce qu'elle demande.
 * [onPlace] reçoit le centre de chaque case (dans la fenêtre), où volent les objets trouvés.
 */
@Composable
fun WantBar(
    state: GameUiState,
    scene: BazaarScene,
    frame: Long,
    onEvent: (GameEvent) -> Unit,
    onPlace: (Int, Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = state.wants.indices.chunked(if (state.wants.size > PER_ROW) (state.wants.size + 1) / 2 else PER_ROW)
    Column(
        modifier.fillMaxWidth().padding(horizontal = Spacing.m, vertical = Spacing.xs).testTag("liste"),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                row.forEach { i -> WantChip(i, state.wants[i], scene, frame, onEvent, onPlace) }
            }
        }
    }
}

@Composable
private fun WantChip(
    index: Int,
    card: WantCard,
    scene: BazaarScene,
    frame: Long,
    onEvent: (GameEvent) -> Unit,
    onPlace: (Int, Offset) -> Unit,
) {
    val pose = scene.chipPose(index, frame)
    val done = pose.shown >= card.count
    val shake = with(LocalDensity.current) { Spacing.s.toPx() }
    val said =
        if (done) {
            stringResource(Res.string.want_done, say(card.ask))
        } else {
            stringResource(Res.string.want_progress, say(card.ask), pose.shown, card.count)
        }
    val shape = RoundedCornerShape(Dimens.cardRadius / 2)
    Box(
        Modifier
            .size(Dimens.wantCard)
            .onGloballyPositioned { c ->
                val p = c.positionInRoot()
                onPlace(index, Offset(p.x + c.size.width / 2f, p.y + c.size.height / 2f))
            }.graphicsLayer {
                scaleX = pose.scale
                scaleY = pose.scale
                translationX = pose.shake * shake
            }.clip(shape)
            .background(if (done) BazarColors.CreamDeep else BazarColors.Paper)
            .border(Dimens.border, if (done) BazarColors.Gold else BazarColors.Line, shape)
            .clickable { onEvent(GameEvent.WantTapped(index)) }
            .testTag("liste-$index")
            .semantics { contentDescription = said },
    ) {
        if (card.clue == Clue.RIDDLE) {
            Text("?", style = BazarTheme.type.heading, modifier = Modifier.align(Alignment.Center).clearAndSetSemantics {})
        } else {
            Canvas(Modifier.fillMaxSize().padding(Spacing.s).clearAndSetSemantics {}) {
                val pen = Pen(this, 1f)
                val silhouette = card.clue == Clue.SILHOUETTE
                (if (silhouette) pen.with(mono = BazarColors.Ink) else pen).drawKind(card.kind, fit(card.kind, size.width, size.height))
            }
        }
        if (card.count > 1 && !done) {
            Text(
                "${pose.shown}/${card.count}",
                style = BazarTheme.type.label,
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(BazarColors.White)
                        .padding(horizontal = Spacing.xs)
                        .clearAndSetSemantics {},
            )
        }
        if (done) {
            Icon(
                BazarIcons.Check,
                contentDescription = null,
                tint = BazarColors.Ink,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(Dimens.starSmall)
                        .clip(CircleShape)
                        .background(BazarColors.Gold),
            )
        }
    }
}

/** La boîte (en pixels) où dessiner [kind] dans une case de [w] x [h], en gardant ses proportions. */
internal fun fit(
    kind: Kind,
    w: Float,
    h: Float,
): Area {
    val k = minOf(w / kind.w, h / kind.h)
    return Area(w / 2, h / 2, kind.w * k, kind.h * k)
}

private const val PER_ROW = 5

package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.game.GameEvent
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.game_market
import dev.kevin.kevbazar.scene.BazaarScene
import dev.kevin.kevbazar.scene.Viewport
import dev.kevin.kevbazar.ui.components.BazarIcons
import dev.kevin.kevbazar.ui.components.LocalAnimated
import dev.kevin.kevbazar.ui.scene.Pen
import dev.kevin.kevbazar.ui.scene.awningColor
import dev.kevin.kevbazar.ui.scene.drawMarket
import dev.kevin.kevbazar.ui.scene.drawPlaced
import dev.kevin.kevbazar.ui.scene.drawVeil
import dev.kevin.kevbazar.ui.text.say
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Le panorama du marché, vu par [view] : glisser fait défiler, pincer zoome, toucher cherche (test
 * tolérant du moteur, zone d'au moins 44 dp au zoom courant). Il ne se redessine que quand la vue ou
 * l'image d'animation [frame] change. Chaque objet encore à trouver est aussi une cible nommée pour
 * les lecteurs d'écran (au moins 48 dp), placée sur lui.
 */
@Composable
fun PanoramaView(
    state: GameUiState,
    scene: BazaarScene,
    frame: Long,
    view: Viewport,
    onView: (Viewport) -> Unit,
    onEvent: (GameEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = state.game.panorama
    val density = LocalDensity.current
    val animated = LocalAnimated.current
    val label = stringResource(Res.string.game_market)
    val current = rememberUpdatedState(view)
    Box(modifier.fillMaxSize()) {
        Canvas(
            Modifier
                .fillMaxSize()
                .testTag("marche")
                .semantics { contentDescription = label }
                .pointerInput(p) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        onView(current.value.zoomBy(zoom, centroid.x, centroid.y).pan(pan.x, pan.y))
                    }
                }.pointerInput(p) {
                    detectTapGestures { o ->
                        val v = current.value
                        onEvent(GameEvent.Tapped(v.worldX(o.x), v.worldY(o.y), v.touch(density.density)))
                    }
                },
        ) {
            clipRect { drawPanorama(p, state, scene, frame, view) }
        }
        val side = with(density) { Dimens.touchTarget.toPx() }
        p.targets.filter { it !in state.game.found }.forEach { obj ->
            val b = p.objects[obj].box
            val w = maxOf(side, b.w * view.unit)
            val h = maxOf(side, b.h * view.unit)
            val name = say(state.wants[checkNotNull(p.wantOf(obj))].ask)
            Box(
                Modifier
                    .absoluteOffset { IntOffset((view.sx(b.x) - w / 2).roundToInt(), (view.sy(b.y) - h / 2).roundToInt()) }
                    .size(with(density) { w.toDp() }, with(density) { h.toDp() })
                    .testTag("objet-$obj")
                    .semantics {
                        contentDescription = name
                        onClick {
                            onEvent(GameEvent.ObjectPicked(obj))
                            true
                        }
                    },
            )
        }
        state.pointAt?.let { obj ->
            val b = p.objects[obj].box
            val bob = if (animated) sin(frame % BOB_MS / BOB_MS.toFloat() * 2 * PI.toFloat()) else 0f
            val hand = with(density) { Dimens.hand.toPx() }
            Icon(
                BazarIcons.Hand,
                contentDescription = null,
                tint = BazarColors.Ink,
                modifier =
                    Modifier
                        .absoluteOffset {
                            IntOffset(
                                (view.sx(b.x) - hand * HAND_TIP_X).roundToInt(),
                                (view.sy(b.y) - hand * HAND_TIP_Y).roundToInt(),
                            )
                        }.size(Dimens.hand)
                        .graphicsLayer { translationY = bob * hand * BOB_AMOUNT },
            )
        }
    }
}

private fun DrawScope.drawPanorama(
    p: Panorama,
    state: GameUiState,
    scene: BazaarScene,
    t: Long,
    view: Viewport,
) {
    val pen = Pen.of(this, view)
    val from = view.x
    val to = view.x + view.visibleW
    pen.drawMarket(p, from, to)
    p.objects.forEachIndexed { i, o ->
        if (o.box.right < from || o.box.left > to) return@forEachIndexed
        val pose = scene.objectPose(i, t)
        if (pose.gone) return@forEachIndexed
        val stall = p.stalls.firstOrNull { o.box.x in it.left..it.right }
        val camo = if (p.camouflage && stall != null) pen.with(toward = awningColor(p, stall), blend = CAMOUFLAGE) else pen
        camo.with(alpha = pose.alpha).drawPlaced(o, pose.scale)
    }
    p.veils.forEach { if (it.box.right >= from && it.box.left <= to) pen.drawVeil(it) }
    state.hint?.zone?.let { c ->
        val center = Offset(view.sx(c.x), view.sy(c.y))
        drawCircle(BazarColors.White.copy(alpha = ZONE_FILL), c.r * view.unit, center)
        drawCircle(BazarColors.Gold, c.r * view.unit, center, style = Stroke(ZONE_EDGE * view.unit))
        drawCircle(BazarColors.Ink, c.r * view.unit + ZONE_EDGE * view.unit, center, style = Stroke(ZONE_LINE * view.unit))
    }
    scene.missMark(t)?.let { m ->
        val s = CROSS
        listOf(BazarColors.White to CROSS_EDGE, BazarColors.Danger to CROSS_WIDTH).forEach { (c, w) ->
            val col = c.copy(alpha = m.alpha)
            drawLine(
                col,
                Offset(view.sx(m.x - s), view.sy(m.y - s)),
                Offset(view.sx(m.x + s), view.sy(m.y + s)),
                w * view.unit,
                StrokeCap.Round,
            )
            drawLine(
                col,
                Offset(view.sx(m.x + s), view.sy(m.y - s)),
                Offset(view.sx(m.x - s), view.sy(m.y + s)),
                w * view.unit,
                StrokeCap.Round,
            )
        }
    }
}

private const val CAMOUFLAGE = 0.4f
private const val ZONE_FILL = 0.16f
private const val ZONE_EDGE = 0.9f
private const val ZONE_LINE = 0.3f
private const val CROSS = 2.6f
private const val CROSS_WIDTH = 0.9f
private const val CROSS_EDGE = 1.6f
private const val BOB_MS = 900L
private const val BOB_AMOUNT = 0.14f
private const val HAND_TIP_X = 0.38f
private const val HAND_TIP_Y = 0.12f

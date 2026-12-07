package dev.kevin.kevbazar.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kevbazar.game.GameEvent
import dev.kevin.kevbazar.game.GameMode
import dev.kevin.kevbazar.game.GameUiState
import dev.kevin.kevbazar.game.Overlay
import dev.kevin.kevbazar.presentation.game.GameViewModel
import dev.kevin.kevbazar.scene.BazaarScene
import dev.kevin.kevbazar.scene.Viewport
import dev.kevin.kevbazar.ui.components.LocalAnimated
import dev.kevin.kevbazar.ui.components.ScreenBackground
import dev.kevin.kevbazar.ui.scene.Pen
import dev.kevin.kevbazar.ui.scene.drawKind
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing
import dev.kevin.kit.ui.KeepScreenOn
import dev.kevin.kit.ui.PlatformBackHandler
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun GameScreen(
    mode: GameMode,
    viewModel: GameViewModel = koinViewModel { parametersOf(mode) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    KeepScreenOn()
    PlatformBackHandler(enabled = true) { viewModel.onBack() }
    GameScreenContent(state, viewModel.scene, viewModel::now, viewModel::onEvent, viewModel::starShown, viewModel::chestShown)
}

/**
 * L'écran de chine. De haut en bas, toujours au même endroit : la barre du marché, le bandeau de
 * Babou (hauteur fixe : le marché ne bouge jamais), le panorama avec Babou en coin, la liste à trouver,
 * puis les outils sous le pouce. La vue du panorama vit ici : l'indice peut l'amener sur une zone.
 * L'horloge des images ne tourne que pendant une animation.
 */
@Composable
fun GameScreenContent(
    state: GameUiState,
    scene: BazaarScene,
    now: () -> Long,
    onEvent: (GameEvent) -> Unit,
    onStar: (Int) -> Unit = {},
    onChest: () -> Unit = {},
) {
    val animated = LocalAnimated.current
    val panorama = state.game.panorama
    var frame by remember { mutableLongStateOf(now()) }
    var view by remember(panorama) { mutableStateOf<Viewport?>(null) }
    val currentView by rememberUpdatedState(view)
    val chips = remember(panorama) { mutableStateMapOf<Int, Offset>() }
    var marketAt by remember { mutableStateOf(Offset.Zero) }
    val pointing = animated && state.pointAt != null
    LaunchedEffect(state.game, pointing) {
        do {
            withFrameNanos { }
            val t = now()
            frame = t
        } while (scene.animating(t) || pointing)
    }
    LaunchedEffect(state.focus?.stamp) {
        val focus = state.focus ?: return@LaunchedEffect
        val from = currentView ?: return@LaunchedEffect
        glide(from, from.centeredOn(focus.x, focus.y), animated, now) { view = it }
    }
    ScreenBackground(Modifier.testTag("ecran-partie")) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // En paysage, la liste et les outils partagent une seule rangée : le marché garde de la hauteur.
            val compact = maxWidth > maxHeight
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                GameTopBar(state, onEvent)
                MessageStrip(
                    state,
                    onEvent,
                    Modifier.widthIn(max = Dimens.contentMaxWidth),
                    if (compact) Dimens.messageStripCompact else Dimens.messageStrip,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .onGloballyPositioned { marketAt = it.positionInRoot() }
                        .onSizeChanged { s ->
                            val w = s.width.toFloat()
                            val h = s.height.toFloat()
                            if (w > 0f && h > 0f) view = view?.resized(w, h) ?: Viewport.start(panorama.width, w, h)
                        },
                ) {
                    view?.let { v ->
                        PanoramaView(state, scene, frame, v, { view = it }, onEvent)
                        BabouBadge(state, v, scene.babouShake(frame), Modifier.align(Alignment.BottomStart).padding(Spacing.xs))
                    }
                }
                Counter(compact, { WantBar(state, scene, frame, onEvent, { i, at -> chips[i] = at }, it) }) {
                    GameToolBar(state, view, onEvent, compact)
                }
            }
        }
        view?.let { v -> Flights(state, scene, frame, v, marketAt) { chips[it] } }
        when (val overlay = state.overlay) {
            Overlay.None -> Unit
            Overlay.Pause -> PauseSheet(onEvent)
            is Overlay.Won -> WinOverlay(overlay, state.mode, onEvent, onStar, onChest)
            is Overlay.Lost -> LostOverlay(overlay, state.canRetry, onEvent)
        }
    }
}

/**
 * Le rebord de l'étal, sous le marché : la liste à trouver puis les outils, l'une au-dessus de l'autre
 * en portrait, côte à côte en paysage ([compact]). [list] reçoit le modificateur de sa largeur.
 */
@Composable
private fun Counter(
    compact: Boolean,
    list: @Composable (Modifier) -> Unit,
    tools: @Composable () -> Unit,
) {
    val edge = Modifier.fillMaxWidth().drawBehind { drawCounterEdge() }.padding(top = Dimens.counterEdge)
    if (compact) {
        Row(edge, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            list(Modifier.weight(1f, fill = false))
            tools()
        }
    } else {
        Column(edge, horizontalAlignment = Alignment.CenterHorizontally) {
            list(Modifier.widthIn(max = Dimens.contentMaxWidth))
            tools()
        }
    }
}

/** Le rebord de l'étal sous le marché : une planche de bois blond, sa tranche, son ombre. */
private fun DrawScope.drawCounterEdge() {
    val edge = Dimens.counterEdge.toPx()
    drawRect(COUNTER_SHADOW, Offset(0f, edge), Size(size.width, edge))
    drawRect(BazarColors.Pine, Offset.Zero, Size(size.width, edge * EDGE_TOP))
    drawRect(BazarColors.PineShade, Offset(0f, edge * EDGE_TOP), Size(size.width, edge * (1 - EDGE_TOP)))
}

/** Amène la vue de [from] à [to] en douceur (d'un coup si les animations sont coupées). */
private suspend fun glide(
    from: Viewport,
    to: Viewport,
    animated: Boolean,
    now: () -> Long,
    set: (Viewport) -> Unit,
) {
    if (!animated) {
        set(to)
        return
    }
    val start = now()
    do {
        withFrameNanos { }
        val t = ((now() - start).toFloat() / GLIDE_MS).coerceIn(0f, 1f)
        val e = BazaarScene.easeInOut(t)
        set(from.copy(x = from.x + (to.x - from.x) * e, y = from.y + (to.y - from.y) * e))
    } while (t < 1f)
}

/**
 * Les objets trouvés en vol, du marché jusqu'à leur case de la liste : ils rapetissent en chemin.
 * [market] est le coin du panorama et [chip] le centre d'une case, dans la fenêtre.
 */
@Composable
private fun Flights(
    state: GameUiState,
    scene: BazaarScene,
    frame: Long,
    view: Viewport,
    market: Offset,
    chip: (Int) -> Offset?,
) {
    val p = state.game.panorama
    var origin by remember { mutableStateOf(Offset.Zero) }
    Canvas(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }.clearAndSetSemantics {}) {
        state.game.found.forEach { obj ->
            val t = scene.flight(obj, frame)
            val want = p.wantOf(obj)
            val to = want?.let(chip)?.minus(origin)
            if (t < 0f || to == null) return@forEach
            val o = p.objects[obj]
            val fromX = market.x - origin.x + view.sx(o.box.x)
            val fromY = market.y - origin.y + view.sy(o.box.y)
            val k = view.unit * (1f - t * SHRINK)
            val box = o.box.copy(x = 0f, y = 0f, w = o.box.w * k, h = o.box.h * k)
            Pen(this, 1f, fromX + (to.x - fromX) * t, fromY + (to.y - fromY) * t).drawKind(o.kind, box, o.shade)
        }
    }
}

private const val GLIDE_MS = 520f
private const val EDGE_TOP = 0.6f
private val COUNTER_SHADOW = Color(0x40000000)
private const val SHRINK = 0.6f

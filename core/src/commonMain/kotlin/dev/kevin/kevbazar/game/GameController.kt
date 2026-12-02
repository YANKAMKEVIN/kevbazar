package dev.kevin.kevbazar.game

import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.campaign.Daily
import dev.kevin.kevbazar.domain.campaign.Feature
import dev.kevin.kevbazar.domain.campaign.Lesson
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Status
import dev.kevin.kevbazar.domain.session.GameSession
import dev.kevin.kevbazar.domain.session.SavedRun
import dev.kevin.kevbazar.domain.text.Explain
import dev.kevin.kevbazar.domain.text.Line
import dev.kevin.kevbazar.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevbazar.domain.usecase.RecordDailyWinUseCase
import dev.kevin.kevbazar.domain.usecase.RecordWinUseCase
import dev.kevin.kevbazar.domain.usecase.SaveDailyRunUseCase
import dev.kevin.kevbazar.domain.usecase.SaveRunUseCase
import dev.kevin.kevbazar.scene.BazaarScene
import dev.kevin.kevbazar.scene.Cue
import dev.kevin.kevbazar.scene.CueKind
import dev.kevin.kevbazar.scene.Timing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ce dont une chine a besoin, fourni par l'appli. */
class GameDeps(
    val observeProgress: ObserveProgressUseCase,
    val saveRun: SaveRunUseCase,
    val saveDailyRun: SaveDailyRunUseCase,
    val recordWin: RecordWinUseCase,
    val recordDailyWin: RecordDailyWinUseCase,
    val feedback: HuntFeedback,
    val timing: Timing,
    /** Horloge monotone en millisecondes, partagée avec l'écran qui dessine la scène. */
    val clock: () -> Long,
)

/**
 * Le déroulé d'une chine, en Kotlin pur : il applique les touchers aux règles, programme la scène
 * animée et les sons, fait parler Babou, sauvegarde à chaque geste et présente victoire ou échec une
 * fois les animations finies (la fête ne bloque jamais la main).
 */
class GameController(
    val mode: GameMode,
    private val deps: GameDeps,
    private val scope: CoroutineScope,
) {
    val panorama: Panorama
    private val session: GameSession
    val scene: BazaarScene
    private val mutable: MutableStateFlow<GameUiState>
    private var stamp = 0
    private var outcome: Job? = null

    val state: StateFlow<GameUiState>

    init {
        val progress = deps.observeProgress().value
        val saved: SavedRun?
        when (mode) {
            is GameMode.Route -> {
                panorama = Campaign.level(mode.number)
                saved = progress.run.takeIf { mode.number == progress.level }
            }
            is GameMode.Daily -> {
                panorama = Daily.level(mode.day)
                saved = progress.daily.run.takeIf { progress.daily.runDay == mode.day }
            }
        }
        session = GameSession(panorama, saved ?: SavedRun())
        scene = BazaarScene(panorama, deps.timing).also { it.reset(session.state, appearFrom = deps.clock()) }
        val cards = panorama.wants.map { WantCard(it.kind, it.clue, it.count, Explain.ask(it)) }
        mutable = MutableStateFlow(snapshot(GameUiState(mode, session.state, cards)))
        state = mutable.asStateFlow()
        deps.feedback.appear()
        if (session.state.status == Status.LOST) mutable.update { it.copy(overlay = Overlay.Lost(Explain.lost(panorama.patience))) }
    }

    fun onEvent(event: GameEvent) {
        when (event) {
            is GameEvent.Tapped -> if (open()) handle(session.tap(event.x, event.y, event.touch), event.x, event.y)
            is GameEvent.ObjectPicked -> pick(event.obj)
            is GameEvent.WantTapped -> ask(event.want)
            is GameEvent.HintClicked -> hint(event.viewX, event.viewY)
            GameEvent.RetryClicked -> retry()
            GameEvent.RestartClicked -> restart()
            GameEvent.PauseClicked -> if (open()) mutable.update { it.copy(overlay = Overlay.Pause) }
            GameEvent.ResumeClicked -> if (state.value.overlay == Overlay.Pause) mutable.update { it.copy(overlay = Overlay.None) }
            GameEvent.HintDismissed -> mutable.update { it.copy(hint = null) }
            GameEvent.NextClicked, GameEvent.HomeClicked -> Unit
        }
    }

    private fun open(): Boolean = state.value.overlay == Overlay.None

    private fun pick(obj: Int) {
        if (!open() || obj !in panorama.objects.indices) return
        val box = panorama.objects[obj].box
        handle(session.pick(obj), box.x, box.y)
    }

    private fun handle(
        result: MoveResult,
        x: Float,
        y: Float,
    ) {
        val note =
            when (result) {
                is MoveResult.Found -> Note(Explain.found(panorama, result.obj, result.complete), Tone.GOOD, ++stamp)
                is MoveResult.Missed -> Note(Explain.missed(panorama, result.decoy, result.state.slipsLeft), Tone.WARN, ++stamp)
                is MoveResult.Known -> Note(Line.Known, Tone.INFO, ++stamp)
                else -> null
            }
        if (result is MoveResult.Known) {
            mutable.update { it.copy(note = note) }
            return
        }
        if (result == MoveResult.Ignored) return
        play(scene.apply(result, deps.clock(), x, y))
        save()
        val keepHint = state.value.hint?.takeIf { it.focus !in session.state.found }
        mutable.update { snapshot(it).copy(note = note ?: it.note, hint = keepHint) }
        when (result) {
            is MoveResult.Won -> won()
            is MoveResult.Lost -> conclude(Overlay.Lost(Explain.lost(panorama.patience))) { deps.feedback.lose() }
            else -> Unit
        }
    }

    private fun ask(want: Int) {
        val card = state.value.wants.getOrNull(want) ?: return
        mutable.update { it.copy(note = Note(card.ask, Tone.INFO, ++stamp), hint = null) }
    }

    private fun retry() {
        if (!session.retry()) return
        outcome?.cancel()
        deps.feedback.retry()
        save()
        mutable.update { snapshot(it).copy(overlay = Overlay.None, note = null, hint = null) }
    }

    private fun restart() {
        outcome?.cancel()
        session.restart()
        scene.reset(session.state, appearFrom = deps.clock())
        deps.feedback.appear()
        save()
        mutable.update { snapshot(it).copy(overlay = Overlay.None, note = null, hint = null, focus = null) }
    }

    private fun hint(
        viewX: Float,
        viewY: Float,
    ) {
        if (!open()) return
        val hint = session.hint(viewX, viewY) ?: return
        deps.feedback.hint()
        save()
        // Seconde marche : la vue glisse jusqu'à la zone ; la première ne bouge pas la vue.
        val focus = hint.zone?.let { Focus(it.x, it.y, ++stamp) } ?: state.value.focus
        mutable.update { snapshot(it).copy(hint = hint, note = null, focus = focus) }
    }

    private fun won() {
        val stars = session.stars()
        val verdict = Explain.verdict(session.state, session.hints)
        val overlay =
            when (mode) {
                is GameMode.Route -> {
                    deps.recordWin(mode.number, stars)
                    val inCampaign = mode.number <= Campaign.LEVELS
                    Overlay.Won(
                        stars = stars,
                        title = (mode.number * TITLE_STEP + stars) % VICTORY_TITLES,
                        verdict = verdict,
                        toChest = if (inCampaign) Campaign.toNextChest(mode.number) % Campaign.STAGE else 0,
                        chest = if (inCampaign && mode.number % Campaign.STAGE == 0) mode.number / Campaign.STAGE - 1 else -1,
                        unlocks = Campaign.unlockedAt(mode.number + 1),
                        streak = 0,
                    )
                }
                is GameMode.Daily -> {
                    deps.recordDailyWin(mode.day)
                    val streak =
                        deps
                            .observeProgress()
                            .value.daily.streak
                    Overlay.Won(stars, ((mode.day % VICTORY_TITLES).toInt() + stars) % VICTORY_TITLES, verdict, 0, -1, null, streak)
                }
            }
        conclude(overlay) { deps.feedback.win() }
    }

    /** Présente l'issue une fois les animations du dernier geste terminées. */
    private fun conclude(
        overlay: Overlay,
        cue: () -> Unit,
    ) {
        outcome?.cancel()
        outcome =
            scope.launch {
                // Victoire : on savoure la grille résolue un instant avant que la fenêtre ne la recouvre.
                delay((scene.settleAt - deps.clock()).coerceAtLeast(0) + if (overlay is Overlay.Won) deps.timing.solvedHoldMs else 0L)
                cue()
                mutable.update { it.copy(overlay = overlay) }
            }
    }

    private fun play(cues: List<Cue>) {
        if (cues.isEmpty()) return
        scope.launch {
            for (cue in cues) {
                delay((cue.at - deps.clock()).coerceIn(0, MAX_CUE_DELAY))
                when (cue.kind) {
                    CueKind.APPEAR -> deps.feedback.appear()
                    CueKind.FOUND -> deps.feedback.found()
                    CueKind.LAND -> deps.feedback.land()
                    CueKind.COMPLETE -> deps.feedback.complete()
                    CueKind.MISS -> deps.feedback.miss()
                }
            }
        }
    }

    private fun save() {
        val run = session.snapshot().takeIf { session.state.status != Status.WON }
        when (mode) {
            is GameMode.Route -> deps.saveRun(run)
            is GameMode.Daily -> deps.saveDailyRun(mode.day, run)
        }
    }

    private fun lesson(): Lesson? = (mode as? GameMode.Route)?.let { Campaign.lesson(it.number) }

    private fun upcoming(): Feature? {
        val number = (mode as? GameMode.Route)?.number ?: return null
        return Feature.entries.firstOrNull { it.level > number }
    }

    private fun snapshot(previous: GameUiState): GameUiState {
        val s = session.state
        val teaching = lesson() == Lesson.TAP && s.status == Status.PLAYING
        return previous.copy(
            game = s,
            lesson = lesson(),
            upcoming = upcoming(),
            pointAt = if (teaching) panorama.targets.firstOrNull { it !in s.found } else null,
            canRetry = session.canRetry,
            canRestart = session.moves.isNotEmpty() || session.hints > 0,
            stars = session.stars(),
        )
    }

    companion object {
        /** Nombre de titres de victoire différents. */
        const val VICTORY_TITLES = 8
        private const val TITLE_STEP = 3
        private const val MAX_CUE_DELAY = 5_000L
    }
}

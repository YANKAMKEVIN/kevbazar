package dev.kevin.kevbazar.game

import dev.kevin.kevbazar.FakeProgressRepository
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.campaign.Daily
import dev.kevin.kevbazar.domain.campaign.Feature
import dev.kevin.kevbazar.domain.campaign.Lesson
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.DailyProgress
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Progress
import dev.kevin.kevbazar.domain.model.Status
import dev.kevin.kevbazar.domain.rules.Rules
import dev.kevin.kevbazar.domain.session.HintStep
import dev.kevin.kevbazar.domain.text.Explain
import dev.kevin.kevbazar.domain.text.Line
import dev.kevin.kevbazar.domain.text.lang.French
import dev.kevin.kevbazar.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevbazar.domain.usecase.RecordDailyWinUseCase
import dev.kevin.kevbazar.domain.usecase.RecordWinUseCase
import dev.kevin.kevbazar.domain.usecase.SaveDailyRunUseCase
import dev.kevin.kevbazar.domain.usecase.SaveRunUseCase
import dev.kevin.kevbazar.scene.Timing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Enregistre les sons demandés, dans l'ordre. */
private class RecordingFeedback : HuntFeedback {
    val log = ArrayList<String>()

    override fun appear() = log.add("appear").let { }

    override fun found() = log.add("found").let { }

    override fun land() = log.add("land").let { }

    override fun complete() = log.add("complete").let { }

    override fun miss() = log.add("miss").let { }

    override fun retry() = log.add("retry").let { }

    override fun hint() = log.add("hint").let { }

    override fun win() = log.add("win").let { }

    override fun lose() = log.add("lose").let { }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameControllerTest {
    private val feedback = RecordingFeedback()

    private fun TestScope.controller(
        mode: GameMode,
        repo: FakeProgressRepository = FakeProgressRepository(),
        timing: Timing = Timing.INSTANT,
    ): GameController {
        val deps =
            GameDeps(
                ObserveProgressUseCase(repo),
                SaveRunUseCase(repo),
                SaveDailyRunUseCase(repo),
                RecordWinUseCase(repo),
                RecordDailyWinUseCase(repo),
                feedback,
                timing,
                clock = { currentTime },
            )
        return GameController(mode, deps, backgroundScope).also { settle() }
    }

    private fun TestScope.settle() {
        advanceTimeBy(60_000)
        runCurrent()
    }

    private fun TestScope.send(
        c: GameController,
        vararg events: GameEvent,
    ) {
        events.forEach { c.onEvent(it) }
        settle()
    }

    private fun tap(
        p: Panorama,
        obj: Int,
    ): GameEvent {
        val b = p.objects[obj].box
        return GameEvent.Tapped(b.x, b.y, Bazaar.TOUCH)
    }

    /** Un point du décor où il n'y a rien. */
    private val empty = GameEvent.Tapped(1f, 2f, Bazaar.TOUCH)

    private fun decoy(p: Panorama): Int = p.objects.indices.first { !p.isTarget(it) }

    @Test
    fun `le premier marche montre l'objet et se gagne en un geste`() =
        runTest {
            val repo = FakeProgressRepository()
            val c = controller(GameMode.Route(1), repo)
            val target = c.panorama.targets.single()
            assertEquals(Lesson.TAP, c.state.value.lesson)
            assertEquals(target, c.state.value.pointAt)
            assertEquals(Feature.SILHOUETTE, c.state.value.upcoming)
            assertEquals(
                "Trouve une mangue.",
                French.say(
                    c.state.value.wants
                        .single()
                        .ask,
                ),
            )
            send(c, tap(c.panorama, target))
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(3, won.stars)
            assertEquals(9, won.toChest)
            assertEquals(-1, won.chest)
            assertEquals("Liste complète : 1 objet chiné, sans un seul raté.", French.say(won.verdict))
            assertNull(c.state.value.pointAt)
            assertEquals(2, repo.progress.value.level)
            assertNull(repo.progress.value.run)
            assertEquals(listOf("appear", "found", "land", "complete", "win"), feedback.log)
        }

    @Test
    fun `rater explique - deja trouve aussi - et la liste se lit en touchant une case`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3, stars = listOf(3, 3)))
            val c = controller(GameMode.Route(3), repo)
            val p = c.panorama
            send(c, GameEvent.ObjectPicked(decoy(p)))
            assertEquals(
                Tone.WARN,
                c.state.value.note
                    ?.tone,
            )
            assertTrue(
                French
                    .say(
                        c.state.value.note!!
                            .line,
                    ).startsWith("Ça, c'est"),
            )
            send(c, empty)
            assertEquals(
                Line.Missed(null, null),
                c.state.value.note
                    ?.line,
            )
            assertEquals(2, c.state.value.game.misses)
            assertEquals(3, c.state.value.stars)
            send(c, tap(p, p.targets[0]))
            assertEquals(
                Tone.GOOD,
                c.state.value.note
                    ?.tone,
            )
            send(c, GameEvent.ObjectPicked(p.targets[0]))
            assertEquals(
                Line.Known,
                c.state.value.note
                    ?.line,
            )
            send(c, GameEvent.WantTapped(1), GameEvent.WantTapped(99))
            assertEquals(
                c.state.value.wants[1]
                    .ask,
                c.state.value.note
                    ?.line,
            )
            assertEquals(
                listOf(Rules.MISS + decoy(p), Rules.MISS_EMPTY, p.targets[0]),
                repo.progress.value.run
                    ?.moves,
            )
            send(c, GameEvent.ObjectPicked(-1))
            p.targets.drop(1).forEach { send(c, GameEvent.ObjectPicked(it)) }
            assertEquals(3, assertIs<Overlay.Won>(c.state.value.overlay).stars)
            assertEquals(listOf(3, 3, 3), repo.progress.value.stars)
        }

    @Test
    fun `le vendeur range apres trop de rates - un toucher reprend - les trouvailles restent`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 6, stars = List(5) { 3 }))
            val c = controller(GameMode.Route(6), repo)
            val p = c.panorama
            send(c, GameEvent.ObjectPicked(p.targets[0]))
            repeat(p.patience) { send(c, empty) }
            val lost = assertIs<Overlay.Lost>(c.state.value.overlay)
            assertEquals(Explain.lost(p.patience), lost.reason)
            assertEquals(Status.LOST, c.state.value.game.status)
            assertTrue(c.state.value.canRetry)
            assertTrue(feedback.log.containsAll(listOf("miss", "lose")))
            // Une chine perdue reprend sur son échec à la réouverture.
            assertIs<Overlay.Lost>(controller(GameMode.Route(6), repo).state.value.overlay)
            send(c, GameEvent.RetryClicked)
            assertEquals(Overlay.None, c.state.value.overlay)
            assertEquals(setOf(p.targets[0]), c.state.value.game.found)
            assertEquals(
                1,
                repo.progress.value.run
                    ?.retries,
            )
            p.targets.drop(1).forEach { send(c, GameEvent.ObjectPicked(it)) }
            assertEquals(2, assertIs<Overlay.Won>(c.state.value.overlay).stars)
        }

    @Test
    fun `l'indice raisonne puis montre la zone - recommencer efface tout`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 4, stars = listOf(3, 3, 3)))
            val c = controller(GameMode.Route(4), repo)
            assertEquals(Lesson.HINT, c.state.value.lesson)
            send(c, GameEvent.HintClicked(120f, 60f))
            val first = assertNotNull(c.state.value.hint)
            assertEquals(HintStep.WHERE, first.step)
            assertNull(c.state.value.focus)
            assertEquals(1, c.state.value.stars)
            send(c, GameEvent.HintClicked(120f, 60f))
            assertEquals(
                HintStep.ZONE,
                c.state.value.hint
                    ?.step,
            )
            val focus = assertNotNull(c.state.value.focus)
            assertEquals(
                c.state.value.hint
                    ?.zone
                    ?.x,
                focus.x,
            )
            // L'indice reste affiché tant que l'objet flairé n'est pas trouvé.
            val other = c.panorama.targets.first { it != first.focus }
            send(c, GameEvent.ObjectPicked(other))
            assertNotNull(c.state.value.hint)
            send(c, GameEvent.ObjectPicked(first.focus))
            assertNull(c.state.value.hint)
            send(c, GameEvent.HintClicked(), GameEvent.HintDismissed)
            assertNull(c.state.value.hint)
            assertEquals(
                3,
                repo.progress.value.run
                    ?.hints,
            )
            send(c, GameEvent.RestartClicked)
            assertTrue(
                c.state.value.game.found
                    .isEmpty(),
            )
            assertFalse(c.state.value.canRestart)
            assertNull(repo.progress.value.run)
            c.panorama.targets.forEach { send(c, GameEvent.ObjectPicked(it)) }
            assertEquals(3, assertIs<Overlay.Won>(c.state.value.overlay).stars)
        }

    @Test
    fun `la pause bloque les gestes`() =
        runTest {
            val c = controller(GameMode.Route(3), FakeProgressRepository(Progress(level = 3)))
            val t = c.panorama.targets[0]
            send(c, GameEvent.PauseClicked, tap(c.panorama, t), GameEvent.ObjectPicked(t), GameEvent.HintClicked())
            assertEquals(Overlay.Pause, c.state.value.overlay)
            assertTrue(
                c.state.value.game.found
                    .isEmpty(),
            )
            send(c, GameEvent.ResumeClicked, GameEvent.ResumeClicked, GameEvent.NextClicked, GameEvent.HomeClicked, GameEvent.RetryClicked)
            assertEquals(Overlay.None, c.state.value.overlay)
        }

    @Test
    fun `la victoire attend que le dernier objet soit arrive dans sa case`() =
        runTest {
            val timing = Timing()
            val c = controller(GameMode.Route(1), FakeProgressRepository(), timing)
            c.onEvent(tap(c.panorama, c.panorama.targets.single()))
            runCurrent()
            assertEquals(Overlay.None, c.state.value.overlay)
            assertTrue(c.scene.animating(currentTime))
            advanceTimeBy(timing.popMs / 2 + timing.flyMs + timing.bumpMs + 1)
            runCurrent()
            // Animations finies : la grille résolue reste seule à l'écran un moment.
            assertEquals(Overlay.None, c.state.value.overlay)
            advanceTimeBy(timing.solvedHoldMs)
            runCurrent()
            assertIs<Overlay.Won>(c.state.value.overlay)
        }

    @Test
    fun `le coffre s'ouvre au dixieme marche - la nouveaute s'annonce`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 10, stars = List(9) { 3 }))
            val c = controller(GameMode.Route(10), repo)
            c.panorama.targets.forEach { send(c, GameEvent.ObjectPicked(it)) }
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(0, won.chest)
            assertEquals(0, won.toChest)
            assertEquals(Feature.SILHOUETTE, won.unlocks)
            assertEquals(11, repo.progress.value.level)
        }

    @Test
    fun `le marche du jour se sauvegarde a part et fait la serie`() =
        runTest {
            val day = 20_500L
            val repo = FakeProgressRepository(Progress(daily = DailyProgress(lastWin = day - 1, streak = 4)))
            val c = controller(GameMode.Daily(day), repo)
            assertNull(c.state.value.lesson)
            assertNull(c.state.value.upcoming)
            val p = Daily.level(day)
            send(c, GameEvent.ObjectPicked(p.targets[0]))
            assertEquals(day, repo.progress.value.daily.runDay)
            assertEquals(
                listOf(p.targets[0]),
                repo.progress.value.daily.run
                    ?.moves,
            )
            assertEquals(
                setOf(p.targets[0]),
                controller(GameMode.Daily(day), repo)
                    .state.value.game.found,
            )
            p.targets.drop(1).forEach { send(c, GameEvent.ObjectPicked(it)) }
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(5, won.streak)
            assertEquals(-1, won.chest)
            assertTrue(won.title in 0 until GameController.VICTORY_TITLES)
        }

    @Test
    fun `au-dela de la campagne - pas de coffre ni de nouveaute`() =
        runTest {
            val n = Campaign.LEVELS + 1
            val repo = FakeProgressRepository(Progress(level = n, stars = List(n - 1) { 1 }))
            val c = controller(GameMode.Route(n), repo)
            assertNull(c.state.value.upcoming)
            c.panorama.targets.forEach { send(c, GameEvent.ObjectPicked(it)) }
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(0, won.toChest)
            assertEquals(-1, won.chest)
        }
}

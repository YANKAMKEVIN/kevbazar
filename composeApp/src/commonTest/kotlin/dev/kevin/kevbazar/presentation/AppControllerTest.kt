package dev.kevin.kevbazar.presentation

import dev.kevin.kevbazar.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevbazar.presentation.feedback.Sounds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AppControllerTest {
    private val repo = FakeProgressRepository()
    private val sounds = RecordingSounds()
    private val haptics = RecordingHaptics()
    private val feedback = feedbackFor(repo, sounds, haptics)
    private val controller = AppController(ObserveProgressUseCase(repo), feedback, sounds)

    @Test
    fun `charge toute la banque de sons - un fichier manquant n'empeche rien`() =
        runTest {
            controller.loadSounds { path ->
                if (path.endsWith("${Sounds.VICTORY}.wav")) error("absent") else path.encodeToByteArray()
            }
            assertTrue(controller.isLoaded)
            assertEquals(Sounds.ALL.size - 1, sounds.loaded.size)
            assertEquals("files/sons/apparition.wav", sounds.loaded[Sounds.APPEAR]?.decodeToString())
        }

    @Test
    fun `la musique suit le reglage de volume et se coupe a zero`() =
        runTest(UnconfinedTestDispatcher()) {
            val job = launch { controller.followMusic() }
            assertEquals(Sounds.MUSIC, sounds.looping?.first)
            repo.update { it.copy(settings = it.settings.copy(music = 0.0)) }
            assertNull(sounds.looping)
            repo.update { it.copy(settings = it.settings.copy(music = 0.3)) }
            assertEquals(0.3f, sounds.looping?.second)
            job.cancel()
        }

    @Test
    fun `l'arriere-plan suspend le son`() {
        controller.onBackground(true)
        assertTrue(sounds.suspended)
        controller.onBackground(false)
        assertFalse(sounds.suspended)
        controller.uiTap()
        assertEquals(Sounds.UI, sounds.played.last())
    }

    @Test
    fun `chaque geste de la chine a son bruit - et sa vibration sauf l'apparition et l'arrivee`() {
        feedback.appear()
        feedback.found()
        feedback.land()
        feedback.complete()
        feedback.miss()
        feedback.retry()
        feedback.hint()
        feedback.win()
        feedback.lose()
        feedback.star(1)
        feedback.star(9)
        feedback.chest()
        assertEquals(
            listOf(
                Sounds.APPEAR,
                Sounds.FOUND,
                Sounds.LAND,
                Sounds.COMPLETE,
                Sounds.MISS,
                Sounds.RETRY,
                Sounds.HINT,
                Sounds.VICTORY,
                Sounds.DEFEAT,
                Sounds.star(1),
                Sounds.star(2),
                Sounds.CHEST,
            ),
            sounds.played,
        )
        assertEquals(sounds.played.size - 2, haptics.calls.size)
    }

    @Test
    fun `sans vibrations seuls les sons restent`() {
        repo.update { it.copy(settings = it.settings.copy(haptics = false)) }
        feedback.found()
        feedback.win()
        feedback.ui()
        assertEquals(3, sounds.played.size)
        assertTrue(haptics.calls.isEmpty())
    }

    @Test
    fun `tous les sons de la banque ont un nom distinct`() {
        assertEquals(Sounds.ALL.size, Sounds.ALL.toSet().size)
    }
}

package dev.kevin.kevbazar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.kevin.kevbazar.presentation.home.HomeUiState
import dev.kevin.kevbazar.ui.components.LocalAnimated
import dev.kevin.kevbazar.ui.home.HomeScreenContent
import dev.kevin.kevbazar.ui.home.Swing
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kit.i18n.AppLanguage
import dev.kevin.kit.i18n.LanguagePreference
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.ui.i18n.LocalizedApp
import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * L'étal de l'accueil : le verbe « Déballer » sur la cagette principale (traduit), les entrées du menu
 * comme vrais boutons accessibles et assez grands, et le balancement de l'ardoise, joué puis éteint, et
 * coupé quand les animations le sont.
 */
@OptIn(ExperimentalTestApi::class)
class StallScreensTest {
    private val midway = HomeUiState(level = 12, stage = 1, stars = 22, toChest = 9, dailyOpen = true, streak = 2)

    @Composable
    private fun Home(
        state: HomeUiState,
        language: AppLanguage = AppLanguage.FRENCH,
        animated: Boolean = false,
    ) {
        val preference = remember(language) { LanguagePreference(MemoryStore()).also { it.select(language) } }
        LocalizedApp(preference) {
            BazarTheme {
                CompositionLocalProvider(LocalAnimated provides animated) {
                    Box(Modifier.size(WIDTH.dp, HEIGHT.dp)) { HomeScreenContent(state, {}) }
                }
            }
        }
    }

    private fun ComposeUiTest.texts(tag: String): List<String> =
        onNodeWithTag(tag, useUnmergedTree = false)
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsProperties.Text)
            ?.map { it.text }
            .orEmpty()

    @Test
    fun `la cagette principale dit Deballer et tamponne le marche a venir`() =
        runDesktopComposeUiTest(WIDTH, HEIGHT) {
            var state by mutableStateOf(midway)
            setContent { Home(state) }
            assertEquals(listOf("Déballer", "Niveau 12"), texts("jouer"))
            state = midway.copy(inProgress = true)
            waitForIdle()
            assertEquals(listOf("Déballer", "Reprendre le marché 12"), texts("jouer"))
        }

    @Test
    fun `le verbe est traduit`() =
        runDesktopComposeUiTest(WIDTH, HEIGHT) {
            setContent { Home(midway, AppLanguage.ENGLISH) }
            assertEquals("Unpack", texts("jouer").first())
        }

    @Test
    fun `les entrees de l'etal sont des boutons nommes d'au moins 48 dp`() =
        runDesktopComposeUiTest(WIDTH, HEIGHT) {
            setContent { Home(midway) }
            val entries = listOf("jouer", "jour", "carnet", "reglages")
            val clickable = onAllNodes(hasClickAction()).fetchSemanticsNodes()
            assertEquals(entries.size, clickable.size)
            entries.forEach { tag ->
                val node = onNodeWithTag(tag).assertHasClickAction().fetchSemanticsNode()
                assertEquals(Role.Button, node.config.getOrNull(SemanticsProperties.Role), "$tag : rôle")
                val named =
                    node.config
                        .getOrNull(SemanticsProperties.ContentDescription)
                        .orEmpty()
                        .isNotEmpty() ||
                        node.config
                            .getOrNull(SemanticsProperties.Text)
                            .orEmpty()
                            .isNotEmpty()
                assertTrue(named, "$tag : sans nom pour les lecteurs d'écran")
                assertTrue(node.size.width >= MIN_TARGET && node.size.height >= MIN_TARGET, "$tag : ${node.size}")
            }
            // Le titre reste un titre pour les lecteurs d'écran.
            val headings = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).fetchSemanticsNodes()
            assertTrue(headings.isNotEmpty(), "le nom du jeu n'est plus un titre")
            assertFalse(onAllNodes(hasTestTag("etoiles-accueil") and hasClickAction()).fetchSemanticsNodes().isNotEmpty())
        }

    @Test
    fun `l'ardoise se balance a l'arrivee puis ne bouge plus`() =
        runDesktopComposeUiTest(WIDTH, HEIGHT) {
            mainClock.autoAdvance = false
            setContent { Home(midway, animated = true) }
            mainClock.advanceTimeBy(QUARTER_SWING)
            val swinging = shot()
            mainClock.advanceTimeBy(Swing.SWING_MS.toLong())
            val settled = shot()
            mainClock.advanceTimeBy(Swing.SWING_MS.toLong())
            val later = shot()
            assertFalse(same(swinging, settled), "l'ardoise ne s'est pas balancée")
            assertTrue(same(settled, later), "l'accueil bouge encore au repos")
        }

    @Test
    fun `animations coupees - l'ardoise est immobile des la premiere image`() =
        runDesktopComposeUiTest(WIDTH, HEIGHT) {
            mainClock.autoAdvance = false
            setContent { Home(midway, animated = false) }
            mainClock.advanceTimeBy(FRAME)
            val first = shot()
            mainClock.advanceTimeBy(Swing.SWING_MS.toLong())
            assertTrue(same(first, shot()), "l'ardoise bouge alors que les animations sont coupées")
        }

    private fun ComposeUiTest.shot(): BufferedImage = onRoot().captureToImage().toAwtImage()

    private fun same(
        a: BufferedImage,
        b: BufferedImage,
    ): Boolean =
        (0 until a.width step STRIDE).all { x ->
            (0 until a.height step STRIDE).all { y -> a.getRGB(x, y) == b.getRGB(x, y) }
        }

    private companion object {
        const val WIDTH = 360
        const val HEIGHT = 800
        const val MIN_TARGET = 48
        const val STRIDE = 4
        const val FRAME = 16L
        const val QUARTER_SWING = 260L
    }
}

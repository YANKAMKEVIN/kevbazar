package dev.kevin.kevbazar.ecrans

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.kevin.kevbazar.App
import dev.kevin.kevbazar.di.appModules
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.model.Progress
import dev.kevin.kevbazar.domain.repository.ProgressRepository
import dev.kevin.kevbazar.presentation.AppConfig
import dev.kevin.kit.i18n.AppLanguage
import dev.kevin.kit.i18n.LanguagePreference
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.ui.NoHaptics
import dev.kevin.kit.ui.NoSounds
import dev.kevin.kit.ui.PlatformServices
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Captures d'écran de l'appli entière (densité 2, comme un téléphone) : l'accueil en portrait, en paysage,
 * dans plusieurs langues et largeurs, une chine en cours, la pause, la victoire, l'album et les réglages.
 * Les PNG vont dans `build/reports/captures` (la CI les garde avec les rapports) ; le test vérifie
 * seulement qu'ils ne sont pas vides (une image d'une seule couleur trahit un écran qui ne s'est pas dessiné).
 */
@OptIn(ExperimentalTestApi::class)
class CapturesTest {
    @AfterTest
    fun stop() = stopKoin()

    @Test
    fun `accueil - portrait - paysage - langues et largeurs`() {
        capture("accueil", progress = MIDWAY)
        capture("accueil-debut")
        capture("accueil-paysage", width = HEIGHT, height = WIDTH, progress = MIDWAY)
        capture("accueil-320", width = NARROW, progress = MIDWAY)
        capture("accueil-en", language = AppLanguage.ENGLISH, progress = MIDWAY)
        capture("accueil-ar", language = AppLanguage.ARABIC, progress = MIDWAY)
        capture("accueil-ru", language = AppLanguage.RUSSIAN, progress = MIDWAY)
        capture("accueil-hi", language = AppLanguage.HINDI, progress = MIDWAY)
        capture("accueil-zh", language = AppLanguage.MANDARIN, progress = MIDWAY)
    }

    @Test
    fun `partie - pause - victoire - album - reglages`() {
        capture("partie", progress = MIDWAY) {
            tap("jouer")
            waitTag("ecran-partie")
            pick(Campaign.level(PLAYED).targets.first())
        }
        capture("partie-paysage", width = HEIGHT, height = WIDTH, progress = MIDWAY) {
            tap("jouer")
            waitTag("ecran-partie")
        }
        capture("pause", progress = MIDWAY) {
            tap("jouer")
            waitTag("ecran-partie")
            tap("pause")
            waitTag("pause-fenetre")
        }
        capture("victoire") {
            tap("jouer")
            waitTag("ecran-partie")
            pick(Campaign.level(1).targets.single())
            waitTag("victoire")
        }
        capture("echec", progress = MIDWAY) {
            tap("jouer")
            waitTag("ecran-partie")
            repeat(Campaign.level(PLAYED).patience) {
                onNodeWithTag("marche").performTouchInput { click(Offset(SKY, SKY)) }
                waitForIdle()
            }
            waitTag("echec")
        }
        capture("carnet", progress = MIDWAY) {
            tap("carnet")
            waitTag("ecran-carnet")
        }
        capture("reglages") {
            tap("reglages")
            waitTag("ecran-reglages")
        }
    }

    private fun capture(
        name: String,
        width: Int = WIDTH,
        height: Int = HEIGHT,
        language: AppLanguage = AppLanguage.FRENCH,
        progress: Progress? = null,
        steps: ComposeUiTest.() -> Unit = {},
    ) {
        stopKoin()
        val store = MemoryStore().also { LanguagePreference(it).select(language) }
        startKoin {
            modules(
                appModules(PlatformServices(store, NoHaptics, NoSounds, edgeSwipeBack = false), AppConfig(fast = true, version = "1.0")),
            )
        }
        if (progress != null) GlobalContext.get().get<ProgressRepository>().update { progress }
        runDesktopComposeUiTest(width * SCALE, height * SCALE) {
            setContent { Phone(width, height) { App() } }
            waitTag("ecran-accueil")
            steps()
            waitForIdle()
            val image = onRoot().captureToImage().toAwtImage()
            val pixels =
                (0 until image.width step STRIDE).flatMap { x ->
                    (0 until image.height step STRIDE).map { y -> image.getRGB(x, y) }
                }
            assertTrue(pixels.toSet().size > MIN_COLORS, "$name : capture vide")
            val out = File("build/reports/captures/$name.png").apply { parentFile.mkdirs() }
            ImageIO.write(image, "png", out)
            dumpToLog(name, out)
        }
        stopKoin()
    }

    // TEMPORAIRE : les artefacts de la CI ne sont pas lisibles d'ici ; l'image passe par le journal.
    private fun dumpToLog(
        name: String,
        file: File,
    ) {
        val text =
            java.util.Base64
                .getEncoder()
                .encodeToString(file.readBytes())
        println("CAPTURE-BEGIN $name")
        text.chunked(CHUNK).forEach { println("CAPTURE|$it") }
        println("CAPTURE-END $name")
    }

    private fun ComposeUiTest.exists(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.waitTag(tag: String) = waitUntil(timeoutMillis = TIMEOUT) { exists(tag) }

    private fun ComposeUiTest.tap(tag: String) {
        waitTag(tag)
        onNodeWithTag(tag).performClick()
        waitForIdle()
    }

    /** Désigne un objet du marché, comme le ferait un lecteur d'écran. */
    private fun ComposeUiTest.pick(obj: Int) {
        waitTag("objet-$obj")
        onNodeWithTag("objet-$obj").performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
    }

    private companion object {
        const val WIDTH = 360
        const val NARROW = 320
        const val HEIGHT = 800
        const val SCALE = 2
        const val TIMEOUT = 20_000L
        const val STRIDE = 16
        const val MIN_COLORS = 8
        const val PLAYED = 12
        const val SKY = 6f
        const val CHUNK = 4000
        val MIDWAY = Progress(level = PLAYED, stars = List(PLAYED - 1) { 2 })
    }
}

/** Cycle de vie « au premier plan » : la fenêtre de bureau le fournit, pas l'hôte de test. */
private class ResumedOwner : LifecycleOwner {
    private val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry

    init {
        registry.currentState = Lifecycle.State.RESUMED
    }
}

/** Un téléphone de [width] x [height] dp, à la densité 2. */
@Composable
private fun Phone(
    width: Int,
    height: Int,
    content: @Composable () -> Unit,
) {
    val owner = remember { ResumedOwner() }
    CompositionLocalProvider(LocalLifecycleOwner provides owner, LocalDensity provides Density(2f)) {
        Box(Modifier.size(width.dp, height.dp)) { content() }
    }
}

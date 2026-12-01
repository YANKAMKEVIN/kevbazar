package dev.kevin.kevbazar.scene

import dev.kevin.kevbazar.MANGO
import dev.kevin.kevbazar.RADIO
import dev.kevin.kevbazar.SAMPLE
import dev.kevin.kevbazar.SANDAL_A
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.rules.Rules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SceneTest {
    private val start = Rules.initial(SAMPLE)

    @Test
    fun `les cases de la liste rebondissent une a une a l'apparition`() {
        val scene = BazaarScene(SAMPLE)
        scene.reset(start, appearFrom = 1_000)
        assertEquals(0f, scene.chipPose(0, 1_000).scale)
        assertEquals(0f, scene.chipPose(1, 1_050).scale)
        assertTrue(scene.chipPose(0, 1_300).scale > 1f)
        assertEquals(1f, scene.chipPose(1, 2_000).scale, 0.001f)
        assertTrue(scene.animating(1_200))
        assertTrue(!scene.animating(3_000))
    }

    @Test
    fun `l'objet trouve s'efface en moins de 400 ms - vole - et le compteur defile a l'arrivee`() {
        val t = Timing()
        assertTrue(t.popMs < 400)
        val scene = BazaarScene(SAMPLE, t)
        scene.reset(start)
        val cues = scene.apply(Rules.pick(start, MANGO), 0)
        assertEquals(listOf(CueKind.FOUND, CueKind.LAND, CueKind.COMPLETE), cues.map { it.kind })
        val land = cues[1].at
        assertEquals(t.popMs / 2 + t.flyMs, land)
        assertTrue(scene.objectPose(MANGO, t.popMs / 2).scale > 1f)
        assertTrue(scene.objectPose(MANGO, t.popMs).gone)
        assertEquals(-1f, scene.flight(MANGO, 0))
        assertTrue(scene.flight(MANGO, land - 10) in 0.9f..1f)
        assertEquals(-1f, scene.flight(MANGO, land + 1))
        assertEquals(0, scene.chipPose(0, land - 1).shown)
        assertEquals(1, scene.chipPose(0, land).shown)
        assertTrue(scene.chipPose(0, land + t.bumpMs / 2).scale > 1f)
        assertEquals(land + t.bumpMs, scene.settleAt)
        // Une paire à moitié trouvée : pas de son de ligne complète.
        val pair = scene.apply(Rules.pick(start, SANDAL_A), 0)
        assertEquals(listOf(CueKind.FOUND, CueKind.LAND), pair.map { it.kind })
        assertEquals(ObjectPose(1f, 1f), scene.objectPose(RADIO, 0))
    }

    @Test
    fun `un rate laisse une croix qui s'efface - babou dit non - le rangement secoue la liste`() {
        val scene = BazaarScene(SAMPLE)
        scene.reset(start)
        assertEquals(listOf(CueKind.MISS), scene.apply(Rules.miss(start, RADIO), 100, 12f, 34f).map { it.kind })
        val mark = assertNotNull(scene.missMark(200))
        assertEquals(12f, mark.x)
        assertTrue(mark.alpha in 0f..1f)
        assertNull(scene.missMark(1_000))
        assertNull(scene.missMark(50))
        assertTrue(scene.babouShake(150) != 0f)
        assertEquals(0f, scene.babouShake(1_000))
        val lost = Rules.miss(start.copy(slips = 2), null)
        scene.apply(lost, 2_000)
        assertTrue(scene.chipPose(0, 2_100).shake != 0f)
        assertEquals(0f, scene.chipPose(0, 3_000).shake)
        assertEquals(emptyList(), scene.apply(MoveResult.Known(0), 0))
    }

    @Test
    fun `apres reprise les objets deja trouves ne sont plus dessines - et tout est instantane en mode rapide`() {
        val found = Rules.stateOf(Rules.pick(start, MANGO))!!
        val scene = BazaarScene(SAMPLE, Timing.INSTANT)
        scene.reset(found, appearFrom = 0)
        assertTrue(scene.objectPose(MANGO, 0).gone)
        assertEquals(1, scene.chipPose(0, 0).shown)
        assertEquals(1f, scene.chipPose(0, 0).scale)
        scene.apply(Rules.pick(found, SANDAL_A), 5)
        assertTrue(scene.objectPose(SANDAL_A, 5).gone)
        assertTrue(!scene.animating(5))
    }

    @Test
    fun `courbes d'animation`() {
        assertEquals(0f, BazaarScene.easeOutBack(0f), 0.001f)
        assertEquals(1f, BazaarScene.easeOutBack(1f), 0.001f)
        assertEquals(0.5f, BazaarScene.easeInOut(0.5f), 0.001f)
        assertEquals(0f, BazaarScene.wave(1f), 0.001f)
    }

    @Test
    fun `la vue suit le doigt - zoome autour des doigts - ne sort jamais du marche`() {
        val v = Viewport.start(300f, 360f, 500f)
        assertEquals(5f, v.unit)
        assertEquals(72f, v.visibleW)
        assertEquals(0f, v.x)
        val panned = v.pan(-100f, 0f)
        assertEquals(20f, panned.x, 0.01f)
        assertEquals(0f, v.pan(500f, 0f).x)
        assertEquals(300f - 72f, v.pan(-1e5f, 0f).x, 0.01f)
        val zoomed = v.zoomBy(2f, 180f, 250f)
        assertEquals(2f, zoomed.zoom)
        // Le point sous les doigts ne bouge pas.
        assertEquals(v.worldX(180f), zoomed.worldX(180f), 0.01f)
        assertEquals(v.worldY(250f), zoomed.worldY(250f), 0.01f)
        assertEquals(Bazaar.MAX_ZOOM, v.zoomBy(10f, 0f, 0f).zoom)
        assertEquals(1f, zoomed.zoomBy(0.1f, 0f, 0f).zoom)
        assertEquals(0f, zoomed.zoomBy(0.1f, 0f, 0f).y)
        assertEquals(150f, v.centeredOn(150f, 50f).centerX, 0.01f)
        assertEquals(100f, v.sx(v.worldX(100f)), 0.01f)
        assertEquals(40f, v.sy(v.worldY(40f)), 0.01f)
        // Un marché plus étroit que l'écran est centré.
        val narrow = Viewport.start(50f, 360f, 500f)
        assertEquals(-11f, narrow.x, 0.01f)
        assertEquals(narrow.unit * 2, narrow.resized(720f, 1000f).unit, 0.01f)
    }

    @Test
    fun `la zone tactile mesure 44 dp quel que soit le zoom - et au moins TOUCH a l'ecran le plus petit`() {
        val small = Viewport.start(300f, 320f, Bazaar.MIN_HEIGHT_DP)
        assertTrue(small.touch(1f) <= Bazaar.TOUCH)
        val v = Viewport.start(300f, 1080f, 1500f)
        assertEquals(44f * 3f / v.unit, v.touch(3f), 0.01f)
        assertEquals(v.touch(3f) / 2, v.zoomBy(2f, 0f, 0f).touch(3f), 0.01f)
    }

    @Test
    fun `babou se rechauffe quand la vue s'approche de l'objet flaire`() {
        val v = Viewport.start(300f, 360f, 500f)
        assertEquals(3, Warmth.level(v, v.centerX, v.centerY))
        assertEquals(2, Warmth.level(v, v.centerX + 20f, v.centerY))
        assertEquals(1, Warmth.level(v, v.centerX + 60f, v.centerY))
        assertEquals(0, Warmth.level(v, v.centerX + 200f, v.centerY))
    }
}

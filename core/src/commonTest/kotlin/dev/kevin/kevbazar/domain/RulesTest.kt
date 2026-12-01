package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.COCO
import dev.kevin.kevbazar.MANGO
import dev.kevin.kevbazar.RADIO
import dev.kevin.kevbazar.SAMPLE
import dev.kevin.kevbazar.SANDAL_A
import dev.kevin.kevbazar.SANDAL_B
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.model.Spotted
import dev.kevin.kevbazar.domain.model.Status
import dev.kevin.kevbazar.domain.rules.Hit
import dev.kevin.kevbazar.domain.rules.Rules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesTest {
    private val start = Rules.initial(SAMPLE)

    private fun box(obj: Int): Box = SAMPLE.objects[obj].box

    @Test
    fun `toucher un objet de la liste le trouve`() {
        val b = box(MANGO)
        val r = Rules.tap(start, b.x, b.y, Bazaar.TOUCH)
        assertIs<MoveResult.Found>(r)
        assertEquals(0, r.want)
        assertTrue(r.complete)
        assertEquals(setOf(MANGO), r.state.found)
    }

    @Test
    fun `le toucher est tolerant - a cote de l'objet mais dans sa zone`() {
        val b = box(MANGO)
        val r = Rules.tap(start, b.right + 4f, b.y, Bazaar.TOUCH)
        assertIs<MoveResult.Found>(r)
        // Hors de la zone : raté dans le décor.
        val far = Rules.tap(start, b.x, b.y - Bazaar.TOUCH, Bazaar.TOUCH)
        assertEquals(MoveResult.Missed(null, start.copy(misses = 1, slips = 1)), far)
    }

    @Test
    fun `un toucher precis sur un leurre est un rate qui nomme l'objet`() {
        val b = box(RADIO)
        val r = Rules.tap(start, b.x, b.y, Bazaar.TOUCH)
        assertIs<MoveResult.Missed>(r)
        assertEquals(RADIO, r.decoy)
        assertEquals(1, r.state.misses)
        assertEquals(Spotted.Decoy(COCO), Hit.locate(SAMPLE, emptySet(), box(COCO).x, box(COCO).y))
    }

    @Test
    fun `une paire demande ses deux exemplaires`() {
        val one = Rules.pick(start, SANDAL_A)
        assertIs<MoveResult.Found>(one)
        assertFalse(one.complete)
        assertEquals(1, one.state.foundOf(1))
        val two = Rules.pick(one.state, SANDAL_B)
        assertIs<MoveResult.Found>(two)
        assertTrue(two.complete)
        val won = Rules.pick(two.state, MANGO)
        assertIs<MoveResult.Won>(won)
        assertEquals(Status.WON, won.state.status)
        assertEquals(0, won.state.left)
    }

    @Test
    fun `un objet deja trouve ne compte pas - ni la chine finie`() {
        val s = Rules.stateOf(Rules.pick(start, MANGO))!!
        assertEquals(MoveResult.Known(MANGO), Rules.pick(s, MANGO))
        assertEquals(MoveResult.Known(MANGO), Rules.tap(s, box(MANGO).x, box(MANGO).y, Bazaar.TOUCH))
        assertEquals(MoveResult.Ignored, Rules.pick(start, 99))
        assertEquals(MoveResult.Ignored, Rules.pick(start.copy(status = Status.WON), MANGO))
        assertEquals(MoveResult.Ignored, Rules.miss(start.copy(status = Status.LOST), null))
        assertNull(Rules.stateOf(MoveResult.Ignored))
    }

    @Test
    fun `la patience epuisee fait ranger le vendeur - la reprise garde les trouvailles`() {
        var s = Rules.stateOf(Rules.pick(start, MANGO))!!
        repeat(SAMPLE.patience - 1) { s = Rules.stateOf(Rules.miss(s, null))!! }
        assertEquals(1, s.slipsLeft)
        val lost = Rules.miss(s, RADIO)
        assertIs<MoveResult.Lost>(lost)
        assertEquals(Status.LOST, lost.state.status)
        val back = Rules.retry(lost.state)!!
        assertEquals(Status.PLAYING, back.status)
        assertEquals(0, back.slips)
        assertEquals(SAMPLE.patience, back.misses)
        assertEquals(setOf(MANGO), back.found)
        assertNull(Rules.retry(back))
    }

    @Test
    fun `sans patience fixee on peut rater sans fin`() {
        var s = Rules.initial(SAMPLE.copy(patience = 0))
        repeat(20) { s = Rules.stateOf(Rules.miss(s, null))!! }
        assertEquals(Status.PLAYING, s.status)
        assertNull(s.slipsLeft)
    }

    @Test
    fun `les gestes se codent et se rejouent`() {
        val moves =
            listOf(
                Rules.pick(start, MANGO),
                Rules.miss(start, RADIO),
                Rules.miss(start, null),
            ).map { Rules.code(it)!! }
        assertEquals(listOf(MANGO, Rules.MISS + RADIO, Rules.MISS_EMPTY), moves)
        var s = start
        moves.forEach { s = Rules.replay(s, it)!! }
        assertEquals(setOf(MANGO), s.found)
        assertEquals(2, s.misses)
        assertNull(Rules.code(MoveResult.Known(0)))
        assertNull(Rules.replay(start, Rules.RETRY))
        assertTrue(Rules.isMove(Rules.RETRY))
        assertFalse(Rules.isMove(-1))
        assertFalse(Rules.isMove(Rules.MISS_EMPTY + 1))
        val lost = Rules.miss(start.copy(slips = 2), null)
        assertEquals(Rules.MISS_EMPTY, Rules.code(lost))
    }
}

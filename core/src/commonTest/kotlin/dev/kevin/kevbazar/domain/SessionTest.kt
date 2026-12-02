package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.MANGO
import dev.kevin.kevbazar.RADIO
import dev.kevin.kevbazar.SAMPLE
import dev.kevin.kevbazar.SANDAL_A
import dev.kevin.kevbazar.SANDAL_B
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.model.Status
import dev.kevin.kevbazar.domain.rules.Rules
import dev.kevin.kevbazar.domain.session.GameSession
import dev.kevin.kevbazar.domain.session.HintStep
import dev.kevin.kevbazar.domain.session.SavedRun
import dev.kevin.kevbazar.domain.session.Zone
import dev.kevin.kevbazar.domain.text.lang.French
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionTest {
    @Test
    fun `une chine se joue et se sauvegarde geste par geste`() {
        val s = GameSession(SAMPLE)
        val b = SAMPLE.objects[MANGO].box
        assertIs<MoveResult.Found>(s.tap(b.x, b.y, Bazaar.TOUCH))
        assertIs<MoveResult.Missed>(s.pick(RADIO))
        assertIs<MoveResult.Known>(s.pick(MANGO))
        assertEquals(listOf(MANGO, Rules.MISS + RADIO), s.moves)
        val again = GameSession(SAMPLE, s.snapshot())
        assertEquals(s.state, again.state)
    }

    @Test
    fun `une sauvegarde abimee s'arrete au premier geste sans effet`() {
        val s = GameSession(SAMPLE, SavedRun(listOf(MANGO, MANGO, SANDAL_A)))
        assertEquals(setOf(MANGO), s.state.found)
        assertEquals(listOf(MANGO), s.moves)
    }

    @Test
    fun `reprise apres le rangement puis etoiles`() {
        val s = GameSession(SAMPLE)
        repeat(SAMPLE.patience) { s.pick(RADIO) }
        assertEquals(Status.LOST, s.state.status)
        assertTrue(s.canRetry)
        assertTrue(s.retry())
        assertFalse(s.retry())
        assertEquals(1, s.retries)
        val reloaded = GameSession(SAMPLE, s.snapshot())
        assertEquals(Status.PLAYING, reloaded.state.status)
        listOf(MANGO, SANDAL_A, SANDAL_B).forEach { s.pick(it) }
        assertEquals(Status.WON, s.state.status)
        assertEquals(2, s.stars())
        s.restart()
        assertEquals(Rules.initial(SAMPLE), s.state)
        assertEquals(0, s.retries)
    }

    @Test
    fun `trois etoiles malgre deux rates - une seule avec l'indice`() {
        val s = GameSession(SAMPLE)
        repeat(GameSession.CALM) { s.pick(RADIO) }
        assertEquals(3, s.stars())
        s.pick(RADIO)
        assertNull(s.state.slipsLeft?.takeIf { it > 0 })
        val h = GameSession(SAMPLE)
        assertNotNull(h.hint())
        assertEquals(1, h.stars())
    }

    @Test
    fun `l'indice explique d'abord ou chercher - puis montre la zone`() {
        val s = GameSession(SAMPLE)
        // La vue est à droite : Babou flaire la sandale la plus proche.
        val first = s.hint(55f, 80f)!!
        assertEquals(HintStep.WHERE, first.step)
        assertEquals(SANDAL_B, first.focus)
        assertNull(first.zone)
        assertTrue(French.say(first.line).contains("par terre"))
        val second = s.hint(55f, 80f)!!
        assertEquals(HintStep.ZONE, second.step)
        assertEquals(SANDAL_B, second.focus)
        assertTrue(second.zone!!.covers(SAMPLE.objects[SANDAL_B].box))
        // Trouvé : l'indice suivant repart de la première marche.
        s.pick(SANDAL_B)
        val third = s.hint(0f, 0f)!!
        assertEquals(HintStep.WHERE, third.step)
        assertEquals(MANGO, third.focus)
        assertEquals(3, s.hints)
        s.pick(MANGO)
        s.pick(SANDAL_A)
        assertNull(s.hint())
    }

    @Test
    fun `la zone de l'indice contient l'objet sans le viser`() {
        (5..Campaign.LEVELS step 5).forEach { n ->
            val p = Campaign.level(n)
            p.targets.forEach { t ->
                val box = p.objects[t].box
                val c = Zone.around(p, box)
                assertTrue(c.covers(box), "niveau $n objet $t")
                assertTrue(c.x != box.x || c.y != box.y)
            }
        }
    }
}

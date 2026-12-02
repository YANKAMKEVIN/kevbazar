package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.MANGO
import dev.kevin.kevbazar.RADIO
import dev.kevin.kevbazar.SAMPLE
import dev.kevin.kevbazar.SANDAL_A
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kevbazar.domain.model.Want
import dev.kevin.kevbazar.domain.text.Explain
import dev.kevin.kevbazar.domain.text.Line
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.lang.French
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Ce que dit Babou, en français (les autres langues : [VoicesTest]). */
class TextTest {
    private fun where(
        p: Panorama,
        obj: Int,
    ): String = French.say(Explain.where(p, obj))

    @Test
    fun `chaque objet a une enigme qui ne le nomme pas`() {
        Kind.entries.forEach { k ->
            val riddle = French.riddle(k)
            assertTrue(riddle.length in 20..120, "$k")
            val noun =
                French
                    .name(k)
                    .substringAfter(' ')
                    .substringAfter('\'')
                    .substringBefore(' ')
            assertFalse(riddle.lowercase().contains(noun.lowercase()), "$k : $riddle")
        }
    }

    @Test
    fun `le domaine choisit la phrase - sans texte`() {
        assertEquals(Line.Found(Kind.MANGUE, MANGO % Line.CHEERS), Explain.found(SAMPLE, MANGO, true))
        assertEquals(Line.Half(Kind.SANDALES), Explain.found(SAMPLE, SANDAL_A, false))
        assertEquals(Line.Missed(Kind.RADIO, null), Explain.missed(SAMPLE, RADIO, 6))
        assertEquals(Line.Missed(null, 3), Explain.missed(SAMPLE, null, 3))
        assertEquals(Line.Missed(null, null), Explain.missed(SAMPLE, null, 0))
        assertEquals(Line.Lost(5), Explain.lost(5))
        assertEquals(Line.Ask(Kind.CLE, Clue.RIDDLE, 1), Explain.ask(Want(Kind.CLE, Clue.RIDDLE, listOf(0))))
        assertEquals(Line.Verdict(3, true, 0), Explain.verdict(HuntState(SAMPLE), 2))
        val w = Explain.where(SAMPLE, MANGO)
        assertEquals(Line.Where(Kind.MANGUE, Clue.PICTURE, Spot.TABLE, Side.START, masked = false, camouflage = false), w)
    }

    @Test
    fun `babou dit ce qu'on a touche et combien de rates restent`() {
        assertEquals("Bien vu : la mangue !", French.say(Explain.found(SAMPLE, MANGO, true)))
        assertTrue(French.say(Explain.found(SAMPLE, SANDAL_A, false)).startsWith("Un sur deux ! Les sandales vont par paire"))
        assertTrue(French.say(Line.Half(Kind.MANGUE)).startsWith("Un sur deux ! La mangue va par paire"))
        assertEquals("Ça, c'est une radio : pas sur ta liste.", French.say(Explain.missed(SAMPLE, RADIO, null)))
        assertEquals("Rien à chiner ici. Encore 2 ratés permis.", French.say(Explain.missed(SAMPLE, null, 2)))
        assertTrue(French.say(Explain.missed(SAMPLE, null, 1)).contains("encore un raté"))
        assertEquals("Rien à chiner ici.", French.say(Explain.missed(SAMPLE, null, 6)))
        assertTrue(French.say(Explain.lost(5)).startsWith("5 touchers au hasard"))
        assertEquals("Déjà dans ton panier !", French.say(Line.Known))
        assertTrue(French.say(Line.Zone).startsWith("Babou a flairé la zone"))
    }

    @Test
    fun `la liste demande sans trahir l'ombre ni l'enigme`() {
        fun ask(want: Want) = French.say(Explain.ask(want))
        assertEquals("Trouve une mangue.", ask(Want(Kind.MANGUE, Clue.PICTURE, listOf(0))))
        assertEquals("Trouve deux exemplaires : les sandales.", ask(Want(Kind.SANDALES, Clue.PICTURE, listOf(1, 2))))
        assertFalse(ask(Want(Kind.MANGUE, Clue.SILHOUETTE, listOf(0))).contains("mangue"))
        assertTrue(ask(Want(Kind.MANGUE, Clue.SILHOUETTE, listOf(0, 1))).contains("deux"))
        assertEquals("Énigme : « ${French.riddle(Kind.CLE)} »", ask(Want(Kind.CLE, Clue.RIDDLE, listOf(0))))
    }

    @Test
    fun `l'indice raisonne - rangement - cote du marche - cache - camouflage`() {
        val text = where(SAMPLE, MANGO)
        assertTrue(text.startsWith("On range la mangue sur les tables"), text)
        assertTrue(text.contains("au début du marché"))
        assertTrue(where(SAMPLE.copy(width = 20f), MANGO).contains("vers le bout du marché, à droite"))
        assertTrue(where(SAMPLE.copy(width = 30f), MANGO).contains("milieu"))
        val hidden = SAMPLE.copy(veils = listOf(Veil(VeilType.CRATE, Box(14f, 63f, 4f, 8f))), camouflage = true)
        val masked = where(hidden, MANGO)
        assertTrue(masked.contains("Un bout seulement dépasse"))
        assertTrue(masked.contains("fie-toi à sa forme"))
        val shadow = SAMPLE.copy(wants = SAMPLE.wants.map { it.copy(clue = Clue.SILHOUETTE) })
        assertTrue(where(shadow, MANGO).startsWith("Cette forme, c'est une mangue."))
        val riddle = SAMPLE.copy(wants = SAMPLE.wants.map { it.copy(clue = Clue.RIDDLE) })
        assertTrue(where(riddle, MANGO).startsWith("L'énigme parle d'une mangue."))
        assertTrue(where(riddle, SANDAL_A).startsWith("L'énigme parle des sandales."))
        assertTrue(where(SAMPLE, SANDAL_A).contains("par terre"))
        assertTrue(
            French
                .say(
                    Line.Where(Kind.BANANES, Clue.RIDDLE, Spot.HOOK, Side.MIDDLE, false, false),
                ).startsWith("L'énigme parle d'un régime"),
        )
        assertTrue(French.say(Line.Where(Kind.LOUCHE, Clue.PICTURE, Spot.HOOK, Side.END, false, false)).contains("crochets"))
    }

    @Test
    fun `le bilan nomme la performance`() {
        fun verdict(
            s: HuntState,
            hints: Int,
        ) = French.say(Explain.verdict(s, hints))
        val s = HuntState(SAMPLE)
        assertEquals("Liste complète : 3 objets chinés, sans un seul raté.", verdict(s, 0))
        assertTrue(verdict(s.copy(misses = 1), 0).endsWith("avec un seul raté."))
        assertTrue(verdict(s.copy(misses = 4), 0).endsWith("avec 4 ratés."))
        assertTrue(verdict(s, 2).endsWith("avec l'aide de Babou."))
        val one = SAMPLE.copy(wants = SAMPLE.wants.take(1))
        assertTrue(verdict(HuntState(one), 0).contains("1 objet chiné,"))
    }
}

package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.MANGO
import dev.kevin.kevbazar.RADIO
import dev.kevin.kevbazar.SAMPLE
import dev.kevin.kevbazar.SANDAL_A
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kevbazar.domain.model.Want
import dev.kevin.kevbazar.domain.text.Explain
import dev.kevin.kevbazar.domain.text.Riddles
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TextTest {
    @Test
    fun `chaque objet a une enigme qui ne le nomme pas`() {
        Kind.entries.forEach { k ->
            val riddle = Riddles.of(k)
            assertTrue(riddle.length in 20..120, "$k")
            val noun =
                k.the
                    .substringAfter(' ')
                    .substringAfter('\'')
                    .substringBefore(' ')
            assertFalse(riddle.lowercase().contains(noun.lowercase()), "$k : $riddle")
        }
        assertEquals(
            Kind.entries.size,
            Kind.entries
                .map { Riddles.of(it) }
                .toSet()
                .size,
        )
    }

    @Test
    fun `babou dit ce qu'on a touche et combien de rates restent`() {
        assertEquals("Bien vu : la mangue !", Explain.found(SAMPLE, MANGO, true))
        assertTrue(Explain.found(SAMPLE, SANDAL_A, false).startsWith("Un sur deux ! Les sandales vont par paire"))
        assertEquals("Ça, c'est une radio : pas sur ta liste.", Explain.missed(SAMPLE, RADIO, null))
        assertEquals("Rien à chiner ici. Encore 2 ratés permis.", Explain.missed(SAMPLE, null, 2))
        assertTrue(Explain.missed(SAMPLE, null, 1).contains("encore un raté"))
        assertEquals("Rien à chiner ici.", Explain.missed(SAMPLE, null, 6))
        assertTrue(Explain.lost(5).startsWith("5 touchers au hasard"))
    }

    @Test
    fun `la liste demande sans trahir l'ombre ni l'enigme`() {
        assertEquals("Trouve une mangue.", Explain.ask(Want(Kind.MANGUE, Clue.PICTURE, listOf(0))))
        assertEquals("Trouve deux exemplaires : les sandales.", Explain.ask(Want(Kind.SANDALES, Clue.PICTURE, listOf(1, 2))))
        assertFalse(Explain.ask(Want(Kind.MANGUE, Clue.SILHOUETTE, listOf(0))).contains("mangue"))
        assertTrue(Explain.ask(Want(Kind.MANGUE, Clue.SILHOUETTE, listOf(0, 1))).contains("deux"))
        assertTrue(Explain.ask(Want(Kind.CLE, Clue.RIDDLE, listOf(0))).contains(Riddles.of(Kind.CLE)))
    }

    @Test
    fun `l'indice raisonne - rangement - cote du marche - cache - camouflage`() {
        val where = Explain.where(SAMPLE, MANGO)
        assertTrue(where.startsWith("On range la mangue sur les tables"), where)
        assertTrue(where.contains("au début du marché"))
        val far = SAMPLE.copy(width = 20f)
        assertTrue(Explain.where(far, MANGO).contains("vers le bout du marché, à droite"))
        assertTrue(Explain.where(SAMPLE.copy(width = 30f), MANGO).contains("milieu"))
        val hidden = SAMPLE.copy(veils = listOf(Veil(VeilType.CRATE, Box(14f, 63f, 4f, 8f))), camouflage = true)
        val text = Explain.where(hidden, MANGO)
        assertTrue(text.contains("Un bout seulement dépasse"))
        assertTrue(text.contains("fie-toi à sa forme"))
        val shadow = SAMPLE.copy(wants = SAMPLE.wants.map { it.copy(clue = Clue.SILHOUETTE) })
        assertTrue(Explain.where(shadow, MANGO).startsWith("Cette forme, c'est une mangue."))
        val riddle = SAMPLE.copy(wants = SAMPLE.wants.map { it.copy(clue = Clue.RIDDLE) })
        assertTrue(Explain.where(riddle, MANGO).startsWith("L'énigme parle d'une mangue."))
        assertTrue(Explain.where(riddle, SANDAL_A).startsWith("L'énigme parle des sandales."))
        assertTrue(Explain.where(SAMPLE, SANDAL_A).contains("par terre"))
        val hook = SAMPLE.copy(wants = listOf(Want(Kind.BANANES, Clue.RIDDLE, listOf(5))))
        assertTrue(Explain.where(hook, 5).contains("L'énigme parle de un régime") || Explain.where(hook, 5).contains("crochets"))
    }

    @Test
    fun `le bilan nomme la performance`() {
        val s = HuntState(SAMPLE)
        assertEquals("Liste complète : 3 objets chinés, sans un seul raté.", Explain.verdict(s, 0))
        assertTrue(Explain.verdict(s.copy(misses = 1), 0).endsWith("avec un seul raté."))
        assertTrue(Explain.verdict(s.copy(misses = 4), 0).endsWith("avec 4 ratés."))
        assertTrue(Explain.verdict(s, 2).endsWith("avec l'aide de Babou."))
        val one = SAMPLE.copy(wants = SAMPLE.wants.take(1))
        assertTrue(Explain.verdict(HuntState(one), 0).contains("1 objet chiné,"))
    }
}

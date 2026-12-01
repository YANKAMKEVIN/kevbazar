package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.SAMPLE
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.campaign.Daily
import dev.kevin.kevbazar.domain.check.Checker
import dev.kevin.kevbazar.domain.check.Visibility
import dev.kevin.kevbazar.domain.generator.BazaarGenerator
import dev.kevin.kevbazar.domain.generator.Difficulty
import dev.kevin.kevbazar.domain.generator.GenParams
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Circle
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.Placed
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kevbazar.domain.model.Want
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GeneratorTest {
    @Test
    fun `meme graine meme marche - autre graine autre marche`() {
        val p = GenParams(Market.EPICES, width = 220f, wants = 5, silhouettes = 1, riddles = 1, pairs = 1, masked = 2)
        assertEquals(BazaarGenerator.generate(p, 42), BazaarGenerator.generate(p, 42))
        assertTrue(BazaarGenerator.generate(p, 42) != BazaarGenerator.generate(p, 43))
    }

    @Test
    fun `le generateur respecte les reglages`() {
        val params = GenParams(Market.BROCANTE, width = 260f, wants = 6, silhouettes = 2, riddles = 1, pairs = 2, masked = 3, patience = 5)
        for (seed in 1L..20L) {
            val p = BazaarGenerator.generate(params, seed)
            assertTrue(Checker.fair(p), Checker.problems(p).toString())
            assertEquals(6, p.wants.size)
            assertEquals(2, p.wants.count { it.count == 2 })
            assertEquals(1, p.wants.count { it.clue == Clue.RIDDLE })
            assertEquals(2, p.wants.count { it.clue == Clue.SILHOUETTE })
            assertTrue(p.wants.none { it.clue == Clue.RIDDLE && it.count == 2 })
            assertTrue(p.width <= 260f && p.width > 200f)
            assertEquals(5, p.patience)
            assertTrue(p.wants.count { it.kind in Market.BROCANTE.featured } >= 3)
            // Chaque objet est à sa place : suspendu aux crochets, sur une table, ou par terre.
            p.objects.forEach {
                when (it.kind.spot) {
                    Spot.HOOK -> assertEquals(Bazaar.HOOK_Y, it.box.top, 0.01f)
                    Spot.TABLE -> assertTrue(it.box.bottom == Bazaar.SHELF_Y || it.box.bottom == Bazaar.TABLE_Y)
                    Spot.GROUND -> assertTrue(it.box.bottom in Bazaar.GROUND_Y - 1.01f..Bazaar.GROUND_Y + 2.01f)
                }
            }
            // Des objets à moitié cachés, mais jamais trop.
            val hidden = p.targets.count { Visibility.of(p.objects[it].box, p.veils) < 1f }
            assertTrue(hidden >= 1, "graine $seed")
        }
    }

    @Test
    fun `un reglage impossible retombe sur une liste plus courte toujours juste`() {
        val p = BazaarGenerator.generate(GenParams(Market.FRUITS, width = 60f, wants = 8, pairs = 2), 3)
        assertTrue(Checker.fair(p))
        assertTrue(p.wants.size < 8)
    }

    @Test
    fun `le controleur repere chaque injustice`() {
        assertTrue(Checker.fair(SAMPLE))
        val mango = SAMPLE.objects[0]
        assertTrue(Checker.problems(SAMPLE.copy(wants = emptyList())).isNotEmpty())
        // Un leurre du genre d'un objet demandé.
        assertFalse(Checker.fair(SAMPLE.copy(objects = SAMPLE.objects.dropLast(1) + mango.copy(box = mango.box.copy(x = 60f)))))
        // Deux objets qui se chevauchent, et deux zones tactiles qui se recouvrent.
        val near = SAMPLE.objects.toMutableList().also { it[1] = it[1].copy(box = it[1].box.copy(x = 17f)) }
        assertFalse(Checker.fair(SAMPLE.copy(objects = near)))
        val close = SAMPLE.objects.toMutableList().also { it[3] = it[3].copy(box = it[3].box.copy(x = 30f)) }
        assertTrue(Checker.problems(SAMPLE.copy(objects = close)).any { it.startsWith("zones") })
        // Un objet trop caché, hors cadre, une ligne mal formée.
        val wall = Veil(VeilType.CRATE, mango.box.grow(1f))
        assertTrue(Checker.problems(SAMPLE.copy(veils = listOf(wall))).any { it.contains("visible") })
        assertFalse(Checker.fair(SAMPLE.copy(width = 40f)))
        assertFalse(Checker.fair(SAMPLE.copy(wants = SAMPLE.wants + Want(Kind.MANGUE, Clue.PICTURE, listOf(0)))))
        assertFalse(Checker.fair(SAMPLE.copy(wants = listOf(Want(Kind.RADIO, Clue.PICTURE, listOf(0))))))
        assertFalse(Checker.fair(SAMPLE.copy(wants = listOf(Want(Kind.SANDALES, Clue.PICTURE, listOf(2, 3, 3))))))
    }

    @Test
    fun `la visibilite compte la part non couverte`() {
        val b = Box(10f, 10f, 10f, 10f)
        assertEquals(1f, Visibility.of(b, emptyList()))
        assertEquals(0.5f, Visibility.of(b, listOf(Veil(VeilType.SACK, Box(5f, 10f, 10f, 20f)))), 0.01f)
        assertEquals(0f, Visibility.of(b, listOf(Veil(VeilType.SACK, b.grow(1f)))))
    }

    @Test
    fun `geometrie - boites et cercles`() {
        val b = Box.standing(10f, 20f, 4f, 6f)
        assertEquals(17f, b.y)
        assertEquals(Box(10f, 13f, 4f, 6f), Box.hanging(10f, 10f, 4f, 6f))
        assertEquals(Box(10f, 17f, 15f, 15f), b.zone(15f))
        assertTrue(b.overlaps(b.copy(x = 14.5f), 1f))
        assertFalse(b.overlaps(b.copy(x = 14.5f)))
        val c = Circle(0f, 0f, 10f)
        assertTrue(c.covers(Box(0f, 0f, 6f, 6f)))
        assertFalse(c.covers(Box(5f, 5f, 6f, 6f)))
        assertTrue(Kind.CISEAUX.plural)
        assertEquals("La mangue", Kind.MANGUE.capital)
        assertTrue(Market.NUIT.night)
        assertEquals(2, Want(Kind.MANGUE, Clue.PICTURE, listOf(1, 2)).count)
        assertEquals(Placed(Kind.CLE, b), Placed(Kind.CLE, b, 0f, 0))
    }

    @Test
    fun `tous les marches de la campagne et du jour sont justes`() {
        (1..Campaign.LEVELS + 5).forEach { n ->
            val p = Campaign.level(n)
            assertTrue(Checker.fair(p), "niveau $n : ${Checker.problems(p)}")
        }
        (20_000L..20_013L).forEach { day ->
            val p = Daily.level(day)
            assertTrue(Checker.fair(p), "jour $day : ${Checker.problems(p)}")
            assertEquals(Market.entries[(day % 6).toInt()], p.market)
        }
    }

    @Test
    fun `la difficulte monte de marche en marche`() {
        val scores = (1..Campaign.LEVELS).map { Difficulty.score(Campaign.level(it)) }
        val stages = scores.chunked(Campaign.STAGE).map { it.average() }
        stages.zipWithNext().forEach { (a, b) -> assertTrue(b > a, "moyennes $stages") }
        // Les chines corsées dépassent la précédente ; le répit suit.
        (Campaign.STAGE..Campaign.LEVELS step Campaign.STAGE / 2).forEach { n ->
            assertTrue(scores[n - 1] > scores[n - 2], "niveau $n : $scores")
            if (n < Campaign.LEVELS) assertTrue(scores[n] < scores[n - 1], "répit après $n")
        }
    }
}

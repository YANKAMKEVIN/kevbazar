package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.text.Line
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice
import dev.kevin.kevbazar.domain.text.lang.Arabic
import dev.kevin.kevbazar.domain.text.lang.English
import dev.kevin.kevbazar.domain.text.lang.Mandarin
import dev.kevin.kevbazar.domain.text.lang.Portuguese
import dev.kevin.kevbazar.domain.text.lang.Russian
import dev.kevin.kevbazar.domain.text.lang.Spanish
import dev.kevin.kit.i18n.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Babou parle toutes les langues du jeu : chaque phrase, pour chaque objet, sans trou ni reste de gabarit. */
class VoicesTest {
    private val voices = AppLanguage.entries.associateWith { Voice.of(it) }

    /** Toutes les phrases que le jeu peut demander à Babou. */
    private val lines: List<Line> =
        buildList {
            add(Line.Known)
            add(Line.Zone)
            listOf(0, 1, 2, 3, 5, 7, 11, 21, 102).forEach { add(Line.Lost(it)) }
            add(Line.Missed(null, null))
            for (slips in listOf(null, 1, 2, 3)) Kind.entries.forEach { add(Line.Missed(it, slips)) }
            for (found in 1..25) for (misses in 0..25) add(Line.Verdict(found, helped = misses % 7 == 3, misses = misses))
            Kind.entries.forEach { k ->
                add(Line.Half(k))
                repeat(Line.CHEERS) { add(Line.Found(k, it)) }
                for (clue in Clue.entries) {
                    for (count in 1..2) add(Line.Ask(k, clue, count))
                    for (side in Side.entries) {
                        add(Line.Where(k, clue, k.spot, side, masked = side == Side.MIDDLE, camouflage = side != Side.START))
                    }
                }
            }
        }

    @Test
    fun `chaque langue a sa voix`() {
        assertEquals(AppLanguage.entries.size, voices.values.toSet().size)
    }

    @Test
    fun `chaque langue nomme chaque objet et a une enigme pour chacun - sans le nommer`() {
        voices.forEach { (language, voice) ->
            Kind.entries.forEach { k ->
                val name = voice.name(k)
                val riddle = voice.riddle(k)
                assertTrue(name.isNotBlank() && name == name.trim(), "$language $k")
                assertTrue(riddle.length in 8..140, "$language $k : $riddle")
                assertFalse(riddle.lowercase().contains(name.lowercase()), "$language $k : $riddle")
                assertEquals("", voice.reveal(k, Clue.PICTURE))
            }
            assertEquals(
                Kind.entries.size,
                Kind.entries
                    .map(voice::riddle)
                    .toSet()
                    .size,
                "$language",
            )
            assertEquals(
                Kind.entries.size,
                Kind.entries
                    .map(voice::name)
                    .toSet()
                    .size,
                "$language",
            )
        }
    }

    @Test
    fun `chaque phrase est complete dans chaque langue`() {
        voices.forEach { (language, voice) ->
            lines.forEach { line ->
                val text = voice.say(line)
                assertTrue(text.isNotBlank() && text == text.trim(), "$language $line")
                listOf("%", "$", "{", "}", "null", "  ").forEach { assertFalse(text.contains(it), "$language $line : $text") }
                if (language != AppLanguage.FRENCH) {
                    // Pas de ponctuation à la française (espace avant : ! ? ;) hors du français.
                    assertFalse(Regex(" [:!?;]").containsMatchIn(text), "$language $line : $text")
                }
            }
        }
    }

    @Test
    fun `les accords suivent la grammaire de chaque langue`() {
        assertTrue(English.say(Line.Half(Kind.SANDALES)).contains("The sandals come"))
        assertTrue(English.say(Line.Half(Kind.MANGUE)).contains("The mango comes"))
        assertTrue(English.say(Line.Missed(Kind.CISEAUX, null)).startsWith("That's a pair of scissors"))
        assertTrue(Spanish.say(Line.Half(Kind.CISEAUX)).contains("van de dos en dos: busca las otras"))
        assertTrue(Spanish.say(Line.Half(Kind.ANANAS)).contains("va de dos en dos: busca la otra"))
        assertTrue(Spanish.say(Line.Missed(Kind.SANDALES, null)).startsWith("Eso son unas sandalias: no están"))
        assertTrue(Spanish.say(Line.Missed(Kind.RADIO, null)).startsWith("Eso es una radio: no está"))
        assertTrue(Portuguese.say(Line.Half(Kind.LUNETTES)).contains("Os óculos vêm aos pares: procura os outros"))
        assertTrue(Russian.say(Line.Ask(Kind.CHAPEAU, Clue.PICTURE, 1)) == "Найди соломенную шляпу.")
        assertTrue(Russian.say(Line.Verdict(21, false, 0)).contains("21 предмет,"))
        assertTrue(Russian.say(Line.Verdict(3, false, 0)).contains("3 предмета,"))
        assertTrue(Russian.say(Line.Verdict(12, false, 0)).contains("12 предметов,"))
        assertTrue(Russian.say(Line.Lost(5)).startsWith("5 касаний"))
        assertTrue(Arabic.say(Line.Verdict(2, false, 2)).contains("وجدت غرضين"))
        assertTrue(Arabic.say(Line.Verdict(2, false, 2)).contains("مع خطأين"))
        assertTrue(Arabic.say(Line.Missed(Kind.BALLON, 2)).startsWith("هذه كرة"))
        assertTrue(Arabic.say(Line.Missed(Kind.BALLON, 2)).endsWith("مرتين أخريين."))
        assertEquals("找两双凉鞋。", Mandarin.say(Line.Ask(Kind.SANDALES, Clue.PICTURE, 2)))
    }
}

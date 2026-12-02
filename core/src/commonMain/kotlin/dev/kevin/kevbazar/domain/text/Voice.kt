package dev.kevin.kevbazar.domain.text

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.lang.Arabic
import dev.kevin.kevbazar.domain.text.lang.Bengali
import dev.kevin.kevbazar.domain.text.lang.English
import dev.kevin.kevbazar.domain.text.lang.French
import dev.kevin.kevbazar.domain.text.lang.Hindi
import dev.kevin.kevbazar.domain.text.lang.Indonesian
import dev.kevin.kevbazar.domain.text.lang.Mandarin
import dev.kevin.kevbazar.domain.text.lang.Portuguese
import dev.kevin.kevbazar.domain.text.lang.Russian
import dev.kevin.kevbazar.domain.text.lang.Spanish
import dev.kevin.kevbazar.domain.text.lang.Urdu
import dev.kevin.kit.i18n.AppLanguage

/**
 * Babou dans une langue : chaque phrase est rédigée en entier, avec la grammaire de la langue
 * (articles, genres, cas, pluriels, classificateurs), à partir des noms d'objets de son lexique.
 * [say] assemble les morceaux d'un indice avec la ponctuation de la langue ([gap]).
 */
abstract class Voice {
    /** Nom d'un objet tel qu'on le cite seul (avec article défini si la langue en a) : « la mangue ». */
    abstract fun name(kind: Kind): String

    /** L'énigme de l'objet, qui le décrit sans le nommer. */
    abstract fun riddle(kind: Kind): String

    abstract val known: String
    abstract val zone: String
    abstract val masked: String
    abstract val camouflage: String

    abstract fun found(
        kind: Kind,
        cheer: Int,
    ): String

    abstract fun half(kind: Kind): String

    /** Raté sur un leurre ([decoy]) ou dans le vide. */
    abstract fun missed(decoy: Kind?): String

    /** Avertissement : plus que [left] ratés permis (1 : le dernier). */
    abstract fun slips(left: Int): String

    abstract fun lost(patience: Int): String

    abstract fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String

    /** « L'énigme parle d'une mangue. » ou « Cette forme, c'est une mangue. » */
    abstract fun reveal(
        kind: Kind,
        clue: Clue,
    ): String

    /** Où l'on range l'objet et de quel côté regarder. */
    abstract fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String

    abstract fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String

    /** Ce qui sépare deux phrases (une espace ; rien en chinois). */
    protected open val gap: String = " "

    fun say(line: Line): String =
        when (line) {
            Line.Known -> known
            Line.Zone -> zone
            is Line.Found -> found(line.kind, line.cheer)
            is Line.Half -> half(line.kind)
            is Line.Missed -> listOfNotNull(missed(line.decoy), line.slipsLeft?.let(::slips)).joinToString(gap)
            is Line.Lost -> lost(line.patience)
            is Line.Ask -> ask(line.kind, line.clue, line.count)
            is Line.Where -> where(line)
            is Line.Verdict -> verdict(line.found, line.helped, line.misses)
        }

    private fun where(line: Line.Where): String =
        buildList {
            if (line.clue != Clue.PICTURE) add(reveal(line.kind, line.clue))
            add(spot(line.kind, line.spot, line.side))
            if (line.masked) add(masked)
            if (line.camouflage) add(camouflage)
        }.joinToString(gap)

    companion object {
        /** Babou dans la langue [language] (toutes les langues du jeu sont couvertes). */
        fun of(language: AppLanguage): Voice =
            when (language) {
                AppLanguage.FRENCH -> French
                AppLanguage.ENGLISH -> English
                AppLanguage.MANDARIN -> Mandarin
                AppLanguage.HINDI -> Hindi
                AppLanguage.SPANISH -> Spanish
                AppLanguage.ARABIC -> Arabic
                AppLanguage.BENGALI -> Bengali
                AppLanguage.PORTUGUESE -> Portuguese
                AppLanguage.RUSSIAN -> Russian
                AppLanguage.URDU -> Urdu
                AppLanguage.INDONESIAN -> Indonesian
            }
    }
}

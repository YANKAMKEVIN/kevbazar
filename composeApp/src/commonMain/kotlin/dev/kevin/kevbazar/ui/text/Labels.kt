package dev.kevin.kevbazar.ui.text

import dev.kevin.kevbazar.domain.campaign.Feature
import dev.kevin.kevbazar.domain.campaign.Lesson
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.feature_camouflage
import dev.kevin.kevbazar.resources.feature_pairs
import dev.kevin.kevbazar.resources.feature_riddle
import dev.kevin.kevbazar.resources.feature_silhouette
import dev.kevin.kevbazar.resources.lesson_hint
import dev.kevin.kevbazar.resources.lesson_scroll
import dev.kevin.kevbazar.resources.lesson_tap
import dev.kevin.kevbazar.resources.lesson_zoom
import dev.kevin.kevbazar.resources.market_artisans
import dev.kevin.kevbazar.resources.market_brocante
import dev.kevin.kevbazar.resources.market_epices
import dev.kevin.kevbazar.resources.market_fruits
import dev.kevin.kevbazar.resources.market_nuit
import dev.kevin.kevbazar.resources.market_tissus
import dev.kevin.kevbazar.resources.win_title_0
import dev.kevin.kevbazar.resources.win_title_1
import dev.kevin.kevbazar.resources.win_title_2
import dev.kevin.kevbazar.resources.win_title_3
import dev.kevin.kevbazar.resources.win_title_4
import dev.kevin.kevbazar.resources.win_title_5
import dev.kevin.kevbazar.resources.win_title_6
import dev.kevin.kevbazar.resources.win_title_7
import org.jetbrains.compose.resources.StringResource

/** Nom d'un marché. */
val Market.label: StringResource
    get() =
        when (this) {
            Market.FRUITS -> Res.string.market_fruits
            Market.TISSUS -> Res.string.market_tissus
            Market.EPICES -> Res.string.market_epices
            Market.ARTISANS -> Res.string.market_artisans
            Market.BROCANTE -> Res.string.market_brocante
            Market.NUIT -> Res.string.market_nuit
        }

/** Nom du marché [stage] de la campagne (0 à 5). */
fun stageName(stage: Int): StringResource = Market.entries[stage.coerceIn(0, Market.entries.size - 1)].label

/** Nom d'une nouveauté de la campagne, annoncée à l'avance. */
val Feature.label: StringResource
    get() =
        when (this) {
            Feature.SILHOUETTE -> Res.string.feature_silhouette
            Feature.PAIRS -> Res.string.feature_pairs
            Feature.RIDDLE -> Res.string.feature_riddle
            Feature.CAMOUFLAGE -> Res.string.feature_camouflage
        }

/** Le geste qu'apprend chacun des quatre premiers marchés. */
val Lesson.text: StringResource
    get() =
        when (this) {
            Lesson.TAP -> Res.string.lesson_tap
            Lesson.SCROLL -> Res.string.lesson_scroll
            Lesson.ZOOM -> Res.string.lesson_zoom
            Lesson.HINT -> Res.string.lesson_hint
        }

/** Titres de victoire : ils tournent d'un marché à l'autre. */
fun victoryTitle(index: Int): StringResource =
    when (index) {
        0 -> Res.string.win_title_0
        1 -> Res.string.win_title_1
        2 -> Res.string.win_title_2
        3 -> Res.string.win_title_3
        4 -> Res.string.win_title_4
        5 -> Res.string.win_title_5
        6 -> Res.string.win_title_6
        else -> Res.string.win_title_7
    }

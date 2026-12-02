package dev.kevin.kevbazar.game

import dev.kevin.kevbazar.domain.campaign.Feature
import dev.kevin.kevbazar.domain.campaign.Lesson
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.session.Hint
import dev.kevin.kevbazar.domain.text.Line

/** Ce qu'on joue : un marché de la campagne, ou le marché du jour. */
sealed interface GameMode {
    data class Route(
        val number: Int,
    ) : GameMode

    data class Daily(
        val day: Long,
    ) : GameMode
}

/** Fenêtre affichée par-dessus le marché (le marché ne bouge jamais). */
sealed interface Overlay {
    data object None : Overlay

    data object Pause : Overlay

    data class Won(
        val stars: Int,
        /** Numéro du titre de victoire (ils changent à chaque fois). */
        val title: Int,
        /** Le bilan de la chine, en une phrase (rédigée par l'écran dans la langue du joueur). */
        val verdict: Line,
        /** Marchés restants avant le prochain coffre (campagne seulement). */
        val toChest: Int,
        /** Marché dont le coffre vient de s'ouvrir, ou -1. */
        val chest: Int,
        /** Nouveauté qui arrive au niveau suivant. */
        val unlocks: Feature?,
        /** Série de jours après le marché du jour, ou 0 en campagne. */
        val streak: Int,
    ) : Overlay

    /** Le vendeur a rangé : [reason] explique la règle. */
    data class Lost(
        val reason: Line,
    ) : Overlay
}

/** Ton du bandeau : une info, une bonne trouvaille, ou un avertissement (toujours avec son symbole). */
enum class Tone { INFO, GOOD, WARN }

/** Une phrase de Babou dans le bandeau ; [stamp] change à chaque fois pour rejouer l'effet. */
data class Note(
    val line: Line,
    val tone: Tone,
    val stamp: Int,
)

/** Une case de la liste : le genre (dessin ou ombre), la façon de demander, la phrase pour le lire. */
data class WantCard(
    val kind: Kind,
    val clue: Clue,
    val count: Int,
    val ask: Line,
)

/** Demande à l'écran d'amener la vue sur un point du marché (l'indice) ; [stamp] change à chaque demande. */
data class Focus(
    val x: Float,
    val y: Float,
    val stamp: Int,
)

data class GameUiState(
    val mode: GameMode,
    val game: HuntState,
    val wants: List<WantCard>,
    val note: Note? = null,
    val hint: Hint? = null,
    val focus: Focus? = null,
    val lesson: Lesson? = null,
    /** Objet montré par la main du tutoriel. */
    val pointAt: Int? = null,
    val overlay: Overlay = Overlay.None,
    /** Prochaine nouveauté de la campagne, annoncée dans le bandeau. */
    val upcoming: Feature? = null,
    val canRetry: Boolean = false,
    val canRestart: Boolean = false,
    /** Étoiles encore possibles si la chine se termine maintenant. */
    val stars: Int = 3,
)

sealed interface GameEvent {
    /** Toucher le point ([x], [y]) du marché, avec une zone tactile de [touch] unités. */
    data class Tapped(
        val x: Float,
        val y: Float,
        val touch: Float,
    ) : GameEvent

    /** Désigner un objet (lecteur d'écran). */
    data class ObjectPicked(
        val obj: Int,
    ) : GameEvent

    /** Toucher une case de la liste : Babou lit ce qu'elle demande. */
    data class WantTapped(
        val want: Int,
    ) : GameEvent

    /** Demander l'aide de Babou ; ([viewX], [viewY]) est le centre de la vue. */
    data class HintClicked(
        val viewX: Float = 0f,
        val viewY: Float = 0f,
    ) : GameEvent

    /** Reprendre après que le vendeur a rangé. */
    data object RetryClicked : GameEvent

    data object RestartClicked : GameEvent

    data object PauseClicked : GameEvent

    data object ResumeClicked : GameEvent

    data object HintDismissed : GameEvent

    /** Gérés par l'écran (navigation) : niveau suivant et retour à l'accueil. */
    data object NextClicked : GameEvent

    data object HomeClicked : GameEvent
}

/** Sons et vibrations de la chine (fournis par l'appli, muets en test). */
interface HuntFeedback {
    fun appear()

    fun found()

    fun land()

    fun complete()

    fun miss()

    fun retry()

    fun hint()

    fun win()

    fun lose()

    object Silent : HuntFeedback {
        override fun appear() = Unit

        override fun found() = Unit

        override fun land() = Unit

        override fun complete() = Unit

        override fun miss() = Unit

        override fun retry() = Unit

        override fun hint() = Unit

        override fun win() = Unit

        override fun lose() = Unit
    }
}

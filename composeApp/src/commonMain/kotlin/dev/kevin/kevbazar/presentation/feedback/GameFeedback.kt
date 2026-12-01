package dev.kevin.kevbazar.presentation.feedback

import dev.kevin.kevbazar.domain.model.GameSettings
import dev.kevin.kevbazar.game.HuntFeedback
import dev.kevin.kit.ui.Haptics
import dev.kevin.kit.ui.SoundPlayer

/** Noms des sons de la banque (synthétisés par `outils/sons.py`). */
object Sounds {
    const val MUSIC = "musique"
    const val APPEAR = "apparition"
    const val FOUND = "trouve"
    const val LAND = "arrivee"
    const val COMPLETE = "ligne"
    const val MISS = "rate"
    const val RETRY = "reprise"
    const val HINT = "indice"
    const val UI = "interface"
    const val VICTORY = "victoire"
    const val DEFEAT = "echec"
    const val CHEST = "coffre"

    fun star(i: Int) = "etoile_$i"

    val ALL: List<String> =
        listOf(MUSIC, APPEAR, FOUND, LAND, COMPLETE, MISS, RETRY, HINT, UI, VICTORY, DEFEAT, CHEST) + (0..2).map(::star)
}

/** Sons et vibrations du jeu, selon les réglages du joueur. */
class GameFeedback(
    private val sounds: SoundPlayer,
    private val haptics: Haptics,
    private val settings: () -> GameSettings,
) : HuntFeedback {
    private val sfx: Float get() = settings().sfx.toFloat()
    private val hapticsOn: Boolean get() = settings().haptics

    /** Les cases de la liste se posent : un petit grelot, sans vibration. */
    override fun appear() = sounds.play(Sounds.APPEAR, sfx)

    override fun found() {
        sounds.play(Sounds.FOUND, sfx)
        if (hapticsOn) haptics.click()
    }

    override fun miss() {
        sounds.play(Sounds.MISS, sfx)
        if (hapticsOn) haptics.tick()
    }

    /** L'objet trouvé arrive dans sa case : un toc de bois. */
    override fun land() = sounds.play(Sounds.LAND, sfx)

    /** Une ligne de la liste est complète. */
    override fun complete() {
        sounds.play(Sounds.COMPLETE, sfx)
        if (hapticsOn) haptics.thud(LINE_THUD)
    }

    override fun retry() {
        sounds.play(Sounds.RETRY, sfx)
        if (hapticsOn) haptics.tick()
    }

    override fun hint() {
        sounds.play(Sounds.HINT, sfx)
        if (hapticsOn) haptics.tick()
    }

    override fun win() {
        sounds.play(Sounds.VICTORY, sfx)
        if (hapticsOn) haptics.success()
    }

    override fun lose() {
        sounds.play(Sounds.DEFEAT, sfx)
        if (hapticsOn) haptics.failure()
    }

    fun ui() {
        sounds.play(Sounds.UI, sfx)
        if (hapticsOn) haptics.tick()
    }

    fun star(i: Int) {
        sounds.play(Sounds.star(i.coerceIn(0, 2)), sfx)
        if (hapticsOn) haptics.click()
    }

    fun chest() {
        sounds.play(Sounds.CHEST, sfx)
        if (hapticsOn) haptics.success()
    }

    /** Musique d'ambiance (coupée si le volume est nul). */
    fun music() {
        val v = settings().music.toFloat()
        if (v <= 0f) sounds.stopLoop() else sounds.loop(Sounds.MUSIC, v)
    }

    fun suspend(background: Boolean) = sounds.suspendAll(background)

    private companion object {
        const val LINE_THUD = 0.6f
    }
}

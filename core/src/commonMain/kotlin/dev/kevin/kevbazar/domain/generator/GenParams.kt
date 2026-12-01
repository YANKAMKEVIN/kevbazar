package dev.kevin.kevbazar.domain.generator

import dev.kevin.kevbazar.domain.model.Market

/**
 * Réglages du générateur de panoramas.
 *  - [width] : largeur visée, en unités (le panorama fait 100 de haut) ;
 *  - [wants] : lignes de la liste ; dont [silhouettes] en ombre, [riddles] en énigme, [pairs] par paires ;
 *  - [masked] : objets à trouver volontairement à moitié cachés (passant, sac, pagne, cagette) ;
 *  - [decoys] : leurres par étal ; [crowd] : passants pour 40 unités de large ;
 *  - [patience] : ratés permis (0 : illimité) ; [camouflage] : objets aux couleurs de l'étal.
 */
data class GenParams(
    val market: Market,
    val width: Float = 160f,
    val wants: Int = 4,
    val silhouettes: Int = 0,
    val riddles: Int = 0,
    val pairs: Int = 0,
    val masked: Int = 0,
    val decoys: Int = 3,
    val crowd: Float = 0.6f,
    val patience: Int = 0,
    val camouflage: Boolean = false,
)

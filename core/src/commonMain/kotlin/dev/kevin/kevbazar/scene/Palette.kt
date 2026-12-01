package dev.kevin.kevbazar.scene

/**
 * Palette du jeu (ARGB), partagée par l'interface et vérifiée par les tests du moteur : fond crème,
 * encre brune, une seule couleur d'action (le vert feuille du caméléon), l'or pour ce qui est trouvé,
 * le rouge brique pour ce qui tombe à côté.
 */
object Palette {
    const val CREAM = 0xFFFBF0DC
    const val CREAM_DEEP = 0xFFF0DDB8
    const val LINE = 0xFFDBC092
    const val PAPER = 0xFFFFFBF2
    const val INK = 0xFF3A2312
    const val INK_SOFT = 0xFF6A4630
    const val INK_FAINT = 0x666A4630
    const val ACTION = 0xFF1E7258
    const val ACTION_LIGHT = 0xFF3FA383
    const val ACTION_DEEP = 0xFF124A39
    const val GOLD = 0xFFF2B33D
    const val GOLD_DEEP = 0xFFC98712
    const val DANGER = 0xFFC8432C
    const val WHITE = 0xFFFFFFFF
    const val SHADOW = 0x33301808
    const val SCRIM = 0xB8241406

    /** Opaque équivalent du voile, pour mesurer le contraste du texte posé dessus. */
    const val SCRIM_SOLID = 0xFF241406

    /**
     * Couleurs de Babou selon la chaleur (froid, tiède, chaud, brûlant). Elles ne sont jamais seules :
     * le nombre d'ondes au-dessus de sa tête et le mot affiché disent la même chose.
     */
    val WARMTH: List<Long> = listOf(0xFF5DAE47, 0xFFE6C640, 0xFFEE8A2A, 0xFFC8341F)
}

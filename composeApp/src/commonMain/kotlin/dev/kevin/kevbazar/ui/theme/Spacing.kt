package dev.kevin.kevbazar.ui.theme

import androidx.compose.ui.unit.dp

/** Espacements (jetons) : jamais de valeur en dur dans les écrans. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/** Tailles des éléments récurrents. */
object Dimens {
    /** Bouton principal : au moins 240 x 52 dp, sous le pouce. */
    val buttonHeight = 60.dp
    val buttonHeightSmall = 48.dp
    val buttonMinWidth = 240.dp
    val buttonLip = 5.dp
    val iconButton = 48.dp
    val toolButton = 58.dp
    val icon = 24.dp
    val border = 2.dp
    val contentMaxWidth = 520.dp
    val menuMaxWidth = 320.dp
    val cardRadius = 20.dp
    val dialogRadius = 28.dp
    val topBar = 56.dp
    val toolBar = 80.dp
    val star = 22.dp
    val starBig = 54.dp
    val mascot = 150.dp
    val mascotBig = 190.dp
    val stamp = 64.dp
    val progressBar = 14.dp
    val hand = 54.dp
    val toolWidth = 76.dp
    val mascotSmall = 96.dp
    val titleOutline = 6.dp
    val logoOutline = 8.dp
    val chip = 36.dp

    /** Case de la liste : une cible franche, au-delà des 44 dp. */
    val wantCard = 56.dp

    /** Cible minimale d'un objet pour les lecteurs d'écran. */
    val touchTarget = 48.dp

    /** Badge de Babou, en coin du marché. */
    val babou = 72.dp
    val messageStrip = 72.dp
    val starSmall = 16.dp

    // L'étal.

    /** Bâche de l'accueil et des menus (toile tendue), puis ses festons. */
    val awning = 64.dp
    val awningBar = 56.dp
    val scallop = 12.dp

    /** Largeur d'une rayure de la bâche. */
    val stripe = 28.dp
    val plank = 30.dp
    val plankGap = 2.dp

    /** Cagette : montants d'angle, bande de la poignée, poignée découpée, coin, ombre portée. */
    val cratePost = 14.dp
    val crateHandleBand = 15.dp
    val crateHandleWidth = 40.dp
    val crateHandleHeight = 7.dp
    val crateCorner = 4.dp
    val crateDrop = 4.dp
    val crateLabelPad = 6.dp
    val crateLabelBand = 4.dp
    val nail = 1.6.dp

    /** Ardoise : cadre de bois, coin, ficelles. */
    val slateFrame = 5.dp
    val slateCorner = 6.dp
    val string = 1.5.dp

    /** Étiquette-prix : encoche du trou, coin coupé. */
    val tagHole = 3.5.dp
    val tagNotch = 10.dp
    val chalkIcon = 18.dp
    val tallyCrate = 16.dp
    val mascotHome = 124.dp
    val mascotLandscape = 90.dp
    val signMaxWidth = 340.dp
    val titleTagMax = 190.dp
    val counterEdge = 10.dp
    val messageStripCompact = 52.dp
}

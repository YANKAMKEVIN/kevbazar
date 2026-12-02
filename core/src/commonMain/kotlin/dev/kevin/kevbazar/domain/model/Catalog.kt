package dev.kevin.kevbazar.domain.model

/** Où un objet se trouve sur un étal : c'est aussi ce que l'indice explique. */
enum class Spot {
    /** Suspendu aux crochets, sous l'auvent. */
    HOOK,

    /** Posé sur l'étagère du fond ou sur la table. */
    TABLE,

    /** Posé par terre, dans l'allée devant les étals. */
    GROUND,
}

/** Familles d'objets : l'indice s'en sert pour dire où chercher (les fruits avec les fruits…). */
enum class Family { FRUIT, TISSU, CUISINE, ARTISANAT, BROCANTE, JEU }

/**
 * Le catalogue des objets à chiner, tous dessinés en code : leur taille dans le panorama (unités),
 * où ils se rangent et leur famille. Leurs noms, dans chaque langue, sont dans `domain/text/lang`.
 */
enum class Kind(
    val w: Float,
    val h: Float,
    val spot: Spot,
    val family: Family,
) {
    MANGUE(6f, 5f, Spot.TABLE, Family.FRUIT),
    ANANAS(6f, 10f, Spot.TABLE, Family.FRUIT),
    BANANES(8f, 9f, Spot.HOOK, Family.FRUIT),
    PASTEQUE(10f, 7f, Spot.GROUND, Family.FRUIT),
    COCO(6f, 6f, Spot.GROUND, Family.FRUIT),
    PAGNE(10f, 5f, Spot.TABLE, Family.TISSU),
    BOBINE(4f, 5f, Spot.TABLE, Family.TISSU),
    CISEAUX(6f, 4f, Spot.TABLE, Family.TISSU),
    CHAPEAU(10f, 5f, Spot.HOOK, Family.TISSU),
    SANDALES(8f, 3.5f, Spot.GROUND, Family.TISSU),
    CALEBASSE(8f, 6f, Spot.TABLE, Family.CUISINE),
    LOUCHE(4f, 9f, Spot.HOOK, Family.CUISINE),
    THEIERE(7f, 7f, Spot.TABLE, Family.CUISINE),
    MORTIER(7f, 11f, Spot.GROUND, Family.CUISINE),
    POISSON(9f, 4f, Spot.TABLE, Family.CUISINE),
    CANARI(9f, 10f, Spot.GROUND, Family.ARTISANAT),
    DJEMBE(7f, 11f, Spot.GROUND, Family.ARTISANAT),
    PANIER(9f, 6f, Spot.TABLE, Family.ARTISANAT),
    COLLIER(6f, 7f, Spot.HOOK, Family.ARTISANAT),
    EVENTAIL(7f, 6f, Spot.TABLE, Family.ARTISANAT),
    RADIO(9f, 6f, Spot.TABLE, Family.BROCANTE),
    LANTERNE(5f, 8f, Spot.HOOK, Family.BROCANTE),
    REVEIL(5f, 5f, Spot.TABLE, Family.BROCANTE),
    LUNETTES(7f, 3f, Spot.TABLE, Family.BROCANTE),
    CLE(6f, 3f, Spot.TABLE, Family.BROCANTE),
    CADENAS(4f, 5f, Spot.HOOK, Family.BROCANTE),
    TELEPHONE(3.5f, 6f, Spot.TABLE, Family.BROCANTE),
    BALLON(6f, 6f, Spot.GROUND, Family.JEU),
}

/** Les six marchés de la campagne, chacun avec ses objets de prédilection et son ambiance. */
enum class Market(
    val featured: List<Kind>,
) {
    FRUITS(listOf(Kind.MANGUE, Kind.ANANAS, Kind.BANANES, Kind.PASTEQUE, Kind.COCO, Kind.PANIER, Kind.CALEBASSE, Kind.CHAPEAU)),
    TISSUS(listOf(Kind.PAGNE, Kind.BOBINE, Kind.CISEAUX, Kind.CHAPEAU, Kind.SANDALES, Kind.COLLIER, Kind.EVENTAIL, Kind.PANIER)),
    EPICES(listOf(Kind.CALEBASSE, Kind.LOUCHE, Kind.THEIERE, Kind.MORTIER, Kind.POISSON, Kind.PANIER, Kind.CANARI, Kind.MANGUE)),
    ARTISANS(listOf(Kind.CANARI, Kind.DJEMBE, Kind.PANIER, Kind.COLLIER, Kind.EVENTAIL, Kind.CALEBASSE, Kind.SANDALES, Kind.CHAPEAU)),
    BROCANTE(listOf(Kind.RADIO, Kind.LANTERNE, Kind.REVEIL, Kind.LUNETTES, Kind.CLE, Kind.CADENAS, Kind.TELEPHONE, Kind.BALLON)),
    NUIT(listOf(Kind.LANTERNE, Kind.POISSON, Kind.THEIERE, Kind.RADIO, Kind.BALLON, Kind.COCO, Kind.TELEPHONE, Kind.DJEMBE)),
    ;

    val night: Boolean get() = this == NUIT
}

/** Comment un objet est demandé dans la liste. */
enum class Clue {
    /** Son dessin en couleurs. */
    PICTURE,

    /** Sa seule silhouette, en ombre. */
    SILHOUETTE,

    /** Une énigme écrite, sans dessin. */
    RIDDLE,
}

/** Ce qui passe ou pend devant les objets et en cache une partie. */
enum class VeilType {
    /** Un passant de la foule. */
    PERSON,

    /** Un sac de jute posé dans l'allée. */
    SACK,

    /** Un pagne déplié qui pend de l'auvent. */
    CLOTH,

    /** Une cagette posée sur la table. */
    CRATE,
}

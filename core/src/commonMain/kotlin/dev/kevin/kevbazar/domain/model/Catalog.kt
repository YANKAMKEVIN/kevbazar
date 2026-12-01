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
 * où ils se rangent, leur famille et leur nom (avec article défini et indéfini, pour les phrases).
 */
enum class Kind(
    val w: Float,
    val h: Float,
    val spot: Spot,
    val family: Family,
    /** « la mangue » */
    val the: String,
    /** « une mangue » */
    val a: String,
) {
    MANGUE(6f, 5f, Spot.TABLE, Family.FRUIT, "la mangue", "une mangue"),
    ANANAS(6f, 10f, Spot.TABLE, Family.FRUIT, "l'ananas", "un ananas"),
    BANANES(8f, 9f, Spot.HOOK, Family.FRUIT, "le régime de bananes", "un régime de bananes"),
    PASTEQUE(10f, 7f, Spot.GROUND, Family.FRUIT, "la pastèque", "une pastèque"),
    COCO(6f, 6f, Spot.GROUND, Family.FRUIT, "la noix de coco", "une noix de coco"),
    PAGNE(10f, 5f, Spot.TABLE, Family.TISSU, "le rouleau de pagne", "un rouleau de pagne"),
    BOBINE(4f, 5f, Spot.TABLE, Family.TISSU, "la bobine de fil", "une bobine de fil"),
    CISEAUX(6f, 4f, Spot.TABLE, Family.TISSU, "les ciseaux", "des ciseaux"),
    CHAPEAU(10f, 5f, Spot.HOOK, Family.TISSU, "le chapeau de paille", "un chapeau de paille"),
    SANDALES(8f, 3.5f, Spot.GROUND, Family.TISSU, "les sandales", "des sandales"),
    CALEBASSE(8f, 6f, Spot.TABLE, Family.CUISINE, "la calebasse", "une calebasse"),
    LOUCHE(4f, 9f, Spot.HOOK, Family.CUISINE, "la louche", "une louche"),
    THEIERE(7f, 7f, Spot.TABLE, Family.CUISINE, "la théière", "une théière"),
    MORTIER(7f, 11f, Spot.GROUND, Family.CUISINE, "le mortier et son pilon", "un mortier et son pilon"),
    POISSON(9f, 4f, Spot.TABLE, Family.CUISINE, "le poisson fumé", "un poisson fumé"),
    CANARI(9f, 10f, Spot.GROUND, Family.ARTISANAT, "la jarre en terre", "une jarre en terre"),
    DJEMBE(7f, 11f, Spot.GROUND, Family.ARTISANAT, "le djembé", "un djembé"),
    PANIER(9f, 6f, Spot.TABLE, Family.ARTISANAT, "le panier tressé", "un panier tressé"),
    COLLIER(6f, 7f, Spot.HOOK, Family.ARTISANAT, "le collier de perles", "un collier de perles"),
    EVENTAIL(7f, 6f, Spot.TABLE, Family.ARTISANAT, "l'éventail", "un éventail"),
    RADIO(9f, 6f, Spot.TABLE, Family.BROCANTE, "la radio", "une radio"),
    LANTERNE(5f, 8f, Spot.HOOK, Family.BROCANTE, "la lampe-tempête", "une lampe-tempête"),
    REVEIL(5f, 5f, Spot.TABLE, Family.BROCANTE, "le réveil", "un réveil"),
    LUNETTES(7f, 3f, Spot.TABLE, Family.BROCANTE, "les lunettes", "des lunettes"),
    CLE(6f, 3f, Spot.TABLE, Family.BROCANTE, "la grosse clé", "une grosse clé"),
    CADENAS(4f, 5f, Spot.HOOK, Family.BROCANTE, "le cadenas", "un cadenas"),
    TELEPHONE(3.5f, 6f, Spot.TABLE, Family.BROCANTE, "le vieux téléphone", "un vieux téléphone"),
    BALLON(6f, 6f, Spot.GROUND, Family.JEU, "le ballon", "un ballon"),
    ;

    /** Le nom avec une majuscule, en tête de phrase. */
    val capital: String get() = the.replaceFirstChar { it.uppercaseChar() }

    /** Nom au pluriel grammatical (« les ciseaux sont… ») : l'accord des phrases en dépend. */
    val plural: Boolean get() = the.startsWith("les ")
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

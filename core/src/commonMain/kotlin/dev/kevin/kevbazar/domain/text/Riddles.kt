package dev.kevin.kevbazar.domain.text

import dev.kevin.kevbazar.domain.model.Kind

/** Les énigmes écrites : une par objet du catalogue, qui décrit sans nommer. */
object Riddles {
    fun of(kind: Kind): String = checkNotNull(ALL[kind])

    private val ALL: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Orange dedans, j'ai un gros noyau plat ; on me pèle pour me croquer.",
            Kind.ANANAS to "J'ai une couronne de feuilles, mais je ne suis pas roi.",
            Kind.BANANES to "Nous pendons ensemble en grappe, et l'on nous pèle une à une.",
            Kind.PASTEQUE to "Verte dehors, rouge dedans, pleine de pépins noirs.",
            Kind.COCO to "Dure et poilue dehors, j'ai du lait dedans.",
            Kind.PAGNE to "Roulé sur la table, on me déroule pour coudre une tenue de fête.",
            Kind.BOBINE to "On me tire le fil sans jamais me fâcher.",
            Kind.CISEAUX to "Deux lames qui ne coupent qu'ensemble.",
            Kind.CHAPEAU to "Tressé de paille, je garde ta tête à l'ombre.",
            Kind.SANDALES to "Toujours par deux, on nous porte aux pieds.",
            Kind.CALEBASSE to "Je pousse au champ, puis on me coupe en deux pour servir de bol.",
            Kind.LOUCHE to "Long manche, grand creux : je sers la sauce.",
            Kind.THEIERE to "J'ai un bec mais je ne parle pas ; je verse le thé de très haut.",
            Kind.MORTIER to "On me frappe avec un bâton pour piler le mil ou le piment.",
            Kind.POISSON to "J'ai nagé, puis j'ai séché à la fumée.",
            Kind.CANARI to "Ventre de terre cuite, je garde l'eau bien fraîche.",
            Kind.DJEMBE to "On me frappe et je ne pleure pas : je fais danser.",
            Kind.PANIER to "Tressé de fibres, j'ai une anse pour aller au marché.",
            Kind.COLLIER to "Des perles enfilées, je fais le tour du cou.",
            Kind.EVENTAIL to "Quand il fait chaud, on m'agite pour faire du vent.",
            Kind.RADIO to "Avec mon antenne, je chante et je donne les nouvelles.",
            Kind.LANTERNE to "Une flamme dans un verre : j'éclaire quand le courant est coupé.",
            Kind.REVEIL to "J'ai deux aiguilles et je sonne le matin.",
            Kind.LUNETTES to "Deux verres posés sur le nez, pour mieux lire.",
            Kind.CLE to "Je n'ouvre pas la bouche, j'ouvre les portes.",
            Kind.CADENAS to "Je ferme sans être une porte, et il me faut une clé.",
            Kind.TELEPHONE to "J'ai des touches, et je sonne quand on t'appelle.",
            Kind.BALLON to "Tout rond, on me tape du pied dans la cour.",
        )
}

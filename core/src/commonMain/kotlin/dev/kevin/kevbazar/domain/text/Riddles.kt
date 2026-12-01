package dev.kevin.kevbazar.domain.text

import dev.kevin.kevbazar.domain.model.Kind

/** Les énigmes écrites : une par objet du catalogue, qui décrit sans nommer. */
object Riddles {
    fun of(kind: Kind): String =
        when (kind) {
            Kind.MANGUE -> "Orange dedans, j'ai un gros noyau plat ; on me pèle pour me croquer."
            Kind.ANANAS -> "J'ai une couronne de feuilles, mais je ne suis pas roi."
            Kind.BANANES -> "Nous pendons ensemble en grappe, et l'on nous pèle une à une."
            Kind.PASTEQUE -> "Verte dehors, rouge dedans, pleine de pépins noirs."
            Kind.COCO -> "Dure et poilue dehors, j'ai du lait dedans."
            Kind.PAGNE -> "Roulé sur la table, on me déroule pour coudre une tenue de fête."
            Kind.BOBINE -> "On me tire le fil sans jamais me fâcher."
            Kind.CISEAUX -> "Deux lames qui ne coupent qu'ensemble."
            Kind.CHAPEAU -> "Tressé de paille, je garde ta tête à l'ombre."
            Kind.SANDALES -> "Toujours par deux, on nous porte aux pieds."
            Kind.CALEBASSE -> "Je pousse au champ, puis on me coupe en deux pour servir de bol."
            Kind.LOUCHE -> "Long manche, grand creux : je sers la sauce."
            Kind.THEIERE -> "J'ai un bec mais je ne parle pas ; je verse le thé de très haut."
            Kind.MORTIER -> "On me frappe avec un bâton pour piler le mil ou le piment."
            Kind.POISSON -> "J'ai nagé, puis j'ai séché à la fumée."
            Kind.CANARI -> "Ventre de terre cuite, je garde l'eau bien fraîche."
            Kind.DJEMBE -> "On me frappe et je ne pleure pas : je fais danser."
            Kind.PANIER -> "Tressé de fibres, j'ai une anse pour aller au marché."
            Kind.COLLIER -> "Des perles enfilées, je fais le tour du cou."
            Kind.EVENTAIL -> "Quand il fait chaud, on m'agite pour faire du vent."
            Kind.RADIO -> "Avec mon antenne, je chante et je donne les nouvelles."
            Kind.LANTERNE -> "Une flamme dans un verre : j'éclaire quand le courant est coupé."
            Kind.REVEIL -> "J'ai deux aiguilles et je sonne le matin."
            Kind.LUNETTES -> "Deux verres posés sur le nez, pour mieux lire."
            Kind.CLE -> "Je n'ouvre pas la bouche, j'ouvre les portes."
            Kind.CADENAS -> "Je ferme sans être une porte, et il me faut une clé."
            Kind.TELEPHONE -> "J'ai des touches, et je sonne quand on t'appelle."
            Kind.BALLON -> "Tout rond, on me tape du pied dans la cour."
        }
}

# Grand bazar (kevbazar)

Jeu d'objets cachés dans de grands marchés d'Afrique de l'Ouest et centrale, dessinés en code. Le
panorama défile sous le doigt et se zoome en pinçant ; en bas de l'écran, la liste à trouver en
pictogrammes. Les objets se cachent derrière un passant, un sac de jute ou une cagette, se fondent
dans les couleurs d'un étal ; certaines lignes ne montrent que leur ombre, d'autres demandent deux
exemplaires, d'autres encore sont une énigme écrite. Babou, le caméléon chineur, aide en changeant
de couleur à mesure qu'on s'approche de l'objet qu'il a flairé.

« Grand bazar » est un nom de travail : le nom public et l'icône restent à choisir.

**Android** : [télécharger la dernière version](https://github.com/YANKAMKEVIN/kevbazar/releases/latest/download/kevbazar.apk)

## Le parti pris

Le genre est dominé par des jeux bien faits mais plombés par la publicité. Celui-ci est aussi soigné
et plus juste :

- aucune publicité, pas de vies, pas d'attente, pas de compte, pas de connexion ;
- le toucher est tolérant : une zone d'au moins 44 dp au zoom courant, et un toucher précis sur un
  leurre voisin compte pour le leurre, jamais pour un objet d'à côté ;
- l'indice est gratuit et sans limite : Babou dit d'abord de quel côté chercher, puis entoure une zone,
  sans jamais toucher à ta place ;
- toucher au hasard finit par faire ranger le vendeur, mais la reprise est immédiate et garde les
  trouvailles ;
- la couleur n'est jamais seule : la chaleur de Babou se dit aussi en ondes et en un mot, et la palette
  est vérifiée pour les trois daltonismes.

Contenu : 60 marchés en 6 lieux (aux fruits, aux tissus, souk aux épices, allée des artisans, grande
brocante, marché de nuit), les 4 premiers apprennent un geste chacun (toucher, défiler, zoomer, l'indice) ;
des marchés sans fin ensuite, un coffre et un tampon toutes les 10 chines, des nouveautés annoncées à
l'avance (ombres, paires, énigmes, camouflage), et un marché du jour qui fait grandir une série.

## L'étal et son ardoise

L'interface est fabriquée avec l'étal du marchand : bâche rayée vert et toile en haut de l'écran,
ardoise pendue où le nom du jeu et le prochain arrivage s'écrivent à la craie, boutons en cagettes de
bois blond portant une étiquette d'origine tamponnée (« Déballer », niveau 12), étiquettes-prix en
kraft pour la liste et les étoiles, sacs en papier pour les outils, feuilles de kraft pour les menus.
Titres en Chewy. À l'arrivée, l'ardoise se balance au bout de ses ficelles puis s'immobilise ; rien
ne bouge au repos, et le balancement est coupé quand les animations le sont.

## Architecture

Kotlin Multiplatform et Compose Multiplatform : une seule base de code pour Android et iOS.

| Module | Rôle |
| --- | --- |
| `kit:core` | Socle réutilisable, Kotlin pur : hasard reproductible, sauvegarde versionnée, pile d'écrans |
| `kit:ui` | Socle réutilisable, Compose : vibrations, sons, stockage, retour, veille |
| `core` | Le jeu en Kotlin pur : catalogue, générateur de panoramas, contrôle d'équité, toucher tolérant, indice, campagne, sauvegarde, vue, scène animée, déroulé d'une chine |
| `composeApp` | Le jeu à l'écran : ViewModels, navigation, interface Compose partagée |
| `androidApp` | Coquille Android |
| `iosApp` | Coquille iOS (projet Xcode généré par XcodeGen) |

Les règles ne connaissent ni l'écran ni l'horloge. La vue du panorama (défilement, zoom, zone tactile)
et la scène animée (`core/scene`) sont en Kotlin pur : l'écran lit la frise à chaque image et ne
redessine que pendant une animation ou un geste. Chaque panorama est généré de façon reproductible
(`Mulberry32`) puis contrôlé dans les tests : chaque objet demandé est visible au moins à 45 %, assez
loin des autres pour que deux zones tactiles ne se recouvrent jamais, et aucun leurre n'est du genre
d'un objet demandé (la liste ne ment jamais).

## Commandes

```bash
./gradlew ktlintCheck detekt                       # style et analyse
./gradlew :kit:core:jvmTest :core:jvmTest          # moteur (règles, générateur, campagne, sauvegarde, scène)
./gradlew :core:koverVerify                        # couverture du moteur (90 % au moins)
./gradlew :composeApp:desktopTest                  # présentation, palette, parcours d'interface complet
./gradlew :composeApp:run                          # le jeu dans une fenêtre de bureau
./gradlew :androidApp:assembleDebug                # APK de développement
python3 outils/sons.py                             # régénère la banque de sons (synthèse, déterministe)
python3 outils/icone.py                            # régénère icônes et écrans de démarrage
```

Sans SDK Android, seuls `kit:core` et `core` sont inclus : ils se compilent et se testent partout.

## Qualité

La CI bloque sur : ktlint, detekt, tests du moteur avec couverture, tests de présentation, parcours
d'interface complet sur bureau, APK signé et contrôlé (paquet, version, aucune permission réseau),
parcours instrumenté sur émulateur Android avec captures, puis compilation et démarrage sur simulateur
iPhone. Les contrôles d'ergonomie sont automatisés : un seul écran avant de jouer, premier geste en
moins de dix secondes, bouton principal sous le pouce, cibles d'au moins 44 dp, contraste des textes,
simulation des daltonismes.

La version est dans le fichier `VERSION`. Pour signer l'APK avec la clé de Kevin, ajouter les secrets
`ANDROID_KEYSTORE_BASE64` et `ANDROID_KEYSTORE_PASSWORD` au dépôt ; sans eux, l'APK est signé avec une
clé de debug.

## Crédits

Police Chewy (licence Apache 2.0, `composeApp/src/commonMain/composeResources/files/licences/`) et Nunito
(SIL Open Font License). Sons, musique, icône et illustrations créés pour
le jeu, par synthèse et dessin en code.

package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice
import dev.kevin.kevbazar.domain.text.lang.G.F
import dev.kevin.kevbazar.domain.text.lang.G.FP
import dev.kevin.kevbazar.domain.text.lang.G.M
import dev.kevin.kevbazar.domain.text.lang.G.MP

/** O Babou em português. */
object Portuguese : Voice() {
    private fun n(kind: Kind): Gendered = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).the

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "Já está no teu cesto!"
    override val zone = "O Babou farejou a zona: procura dentro do círculo. Quanto mais te aproximas, mais vermelho ele fica."
    override val masked = "Só se vê uma pontinha: espreita atrás das pessoas, dos sacos e dos panos."
    override val camouflage = "As cores confundem-se com a banca: confia na forma."

    private val cheers = listOf("Bem visto: %s!", "Pechincha: %s!", "Para o cesto: %s!", "Achado: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).the)

    override fun half(kind: Kind): String {
        val n = n(kind)
        val other = n.g.pick("o outro", "a outra", "os outros", "as outras")
        return "Um de dois! ${n.the.capitalized()} ${n.g.number("vem", "vêm")} aos pares: procura $other."
    }

    override fun missed(decoy: Kind?): String =
        decoy?.let {
            val n = n(it)
            "${n.g.number("Isso é", "Isso são")} ${n.a}: não ${n.g.number("está", "estão")} na tua lista."
        } ?: "Aqui não há nada para levar."

    override fun slips(left: Int): String =
        if (left == 1) "Cuidado: mais uma falha e o vendedor arruma tudo." else "Ainda podes falhar $left vezes."

    override fun lost(patience: Int): String =
        "$patience toques ao acaso: o vendedor arruma a banca. Procura primeiro com os olhos, toca depois. " +
            "O que encontraste fica no teu cesto."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "Encontra dois exemplares: ${n(kind).the}." else "Encontra ${n(kind).a}."
            Clue.SILHOUETTE -> if (count == 2) "Encontra os dois objetos com esta forma." else "Encontra o objeto com esta forma."
            Clue.RIDDLE -> "Adivinha: «${riddle(kind)}»"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "A adivinha fala de ${n(kind).a}."
            Clue.SILHOUETTE -> "Esta forma corresponde a ${n(kind).a}."
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val n = n(kind)
        val the = n.the.capitalized()
        val where =
            when (spot) {
                Spot.HOOK -> "$the ${n.g.number("pendura-se", "penduram-se")} nos ganchos, debaixo dos toldos"
                Spot.TABLE -> "$the ${n.g.number("arruma-se", "arrumam-se")} nas mesas e prateleiras das bancas"
                Spot.GROUND -> "$the ${n.g.number("pousa-se", "pousam-se")} no chão, no corredor"
            }
        val look =
            when (side) {
                Side.START -> "no início do mercado, à esquerda"
                Side.MIDDLE -> "a meio do mercado"
                Side.END -> "para o fundo do mercado, à direita"
            }
        return "$where: olha $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = if (found == 1) "1 objeto encontrado" else "$found objetos encontrados"
        val how =
            when {
                helped -> "com a ajuda do Babou"
                misses == 0 -> "sem uma única falha"
                misses == 1 -> "com uma só falha"
                else -> "com $misses falhas"
            }
        return "Lista completa: $objects, $how."
    }

    private val NOUNS: Map<Kind, Gendered> =
        mapOf(
            Kind.MANGUE to Gendered("a manga", "uma manga", F),
            Kind.ANANAS to Gendered("o ananás", "um ananás", M),
            Kind.BANANES to Gendered("o cacho de bananas", "um cacho de bananas", M),
            Kind.PASTEQUE to Gendered("a melancia", "uma melancia", F),
            Kind.COCO to Gendered("o coco", "um coco", M),
            Kind.PAGNE to Gendered("o rolo de pano africano", "um rolo de pano africano", M),
            Kind.BOBINE to Gendered("a bobina de linha", "uma bobina de linha", F),
            Kind.CISEAUX to Gendered("a tesoura", "uma tesoura", F),
            Kind.CHAPEAU to Gendered("o chapéu de palha", "um chapéu de palha", M),
            Kind.SANDALES to Gendered("as sandálias", "umas sandálias", FP),
            Kind.CALEBASSE to Gendered("a cabaça", "uma cabaça", F),
            Kind.LOUCHE to Gendered("a concha da sopa", "uma concha da sopa", F),
            Kind.THEIERE to Gendered("o bule", "um bule", M),
            Kind.MORTIER to Gendered("o pilão", "um pilão", M),
            Kind.POISSON to Gendered("o peixe fumado", "um peixe fumado", M),
            Kind.CANARI to Gendered("a bilha de barro", "uma bilha de barro", F),
            Kind.DJEMBE to Gendered("o djembé", "um djembé", M),
            Kind.PANIER to Gendered("o cesto entrançado", "um cesto entrançado", M),
            Kind.COLLIER to Gendered("o colar de contas", "um colar de contas", M),
            Kind.EVENTAIL to Gendered("o leque", "um leque", M),
            Kind.RADIO to Gendered("o rádio", "um rádio", M),
            Kind.LANTERNE to Gendered("o candeeiro a petróleo", "um candeeiro a petróleo", M),
            Kind.REVEIL to Gendered("o despertador", "um despertador", M),
            Kind.LUNETTES to Gendered("os óculos", "uns óculos", MP),
            Kind.CLE to Gendered("a chave grande", "uma chave grande", F),
            Kind.CADENAS to Gendered("o cadeado", "um cadeado", M),
            Kind.TELEPHONE to Gendered("o telefone antigo", "um telefone antigo", M),
            Kind.BALLON to Gendered("a bola", "uma bola", F),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Cor de laranja por dentro, tenho um caroço grande e chato; descascam-me para me trincar.",
            Kind.ANANAS to "Tenho uma coroa de folhas, mas não sou rei.",
            Kind.BANANES to "Pendemos todas juntas, e descascam-nos uma a uma.",
            Kind.PASTEQUE to "Verde por fora, vermelha por dentro, cheia de pevides pretas.",
            Kind.COCO to "Duro e peludo por fora, tenho leite por dentro.",
            Kind.PAGNE to "Enrolado na mesa, desenrolam-me para coser uma roupa de festa.",
            Kind.BOBINE to "Puxam-me o fio e eu nunca me zango.",
            Kind.CISEAUX to "Duas lâminas que só cortam juntas.",
            Kind.CHAPEAU to "Entrançado de palha, protejo a tua cabeça do sol.",
            Kind.SANDALES to "Sempre aos pares, levam-nos nos pés.",
            Kind.CALEBASSE to "Cresço no campo e depois cortam-me ao meio para servir de tigela.",
            Kind.LOUCHE to "Cabo comprido, grande cova: sirvo o molho.",
            Kind.THEIERE to "Tenho bico mas não falo; deito o chá lá do alto.",
            Kind.MORTIER to "Batem-me com um pau para pisar o milho-miúdo ou o piri-piri.",
            Kind.POISSON to "Nadei e depois sequei ao fumo.",
            Kind.CANARI to "Barriga de barro cozido, guardo a água bem fresquinha.",
            Kind.DJEMBE to "Batem-me e não choro: ponho toda a gente a dançar.",
            Kind.PANIER to "Entrançado de fibras, tenho uma asa para ir ao mercado.",
            Kind.COLLIER to "Contas enfiadas, dou a volta ao pescoço.",
            Kind.EVENTAIL to "Quando está calor, abanam-me para fazer vento.",
            Kind.RADIO to "Com a minha antena, canto e dou as notícias.",
            Kind.LANTERNE to "Uma chama dentro de um vidro: ilumino quando falta a luz.",
            Kind.REVEIL to "Tenho dois ponteiros e toco de manhã.",
            Kind.LUNETTES to "Duas lentes pousadas no nariz, para ler melhor.",
            Kind.CLE to "Não abro a boca, abro portas.",
            Kind.CADENAS to "Fecho sem ser porta, e preciso de uma chave.",
            Kind.TELEPHONE to "Tenho teclas e toco quando te ligam.",
            Kind.BALLON to "Toda redonda, levo pontapés no recreio.",
        )
}

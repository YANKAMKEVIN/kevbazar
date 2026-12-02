package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** Бабу по-русски. */
object Russian : Voice() {
    /** Имя предмета в именительном ([nom]) и винительном ([acc]) падеже. */
    private class N(
        val nom: String,
        val acc: String = nom,
    )

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).nom

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "Уже в твоей корзинке!"
    override val zone = "Бабу учуял место: ищи внутри круга. Чем ближе подходишь, тем сильнее он краснеет."
    override val masked = "Видно только краешек: загляни за прохожих, мешки и ткани."
    override val camouflage = "Цвета предмета сливаются с прилавком: ориентируйся на форму."

    private val cheers = listOf("Отлично: %s!", "Есть: %s!", "В корзинку: %s!", "Находка: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).nom)

    override fun half(kind: Kind): String = "Один из двух! Найди второй экземпляр: ${n(kind).nom}."

    override fun missed(decoy: Kind?): String = decoy?.let { "Это ${n(it).nom}: такого нет в твоём списке." } ?: "Здесь нечего брать."

    override fun slips(left: Int): String =
        if (left == 1) {
            "Осторожно: ещё один промах — и продавец всё уберёт."
        } else {
            "Можно промахнуться ещё $left ${ruPlural(left, "раз", "раза", "раз")}."
        }

    override fun lost(patience: Int): String =
        "$patience ${ruPlural(patience, "касание", "касания", "касаний")} наугад: продавец сворачивает прилавок. " +
            "Сначала ищи глазами, потом касайся. Находки остаются в корзинке."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "Найди два экземпляра: ${n(kind).nom}." else "Найди ${n(kind).acc}."
            Clue.SILHOUETTE -> if (count == 2) "Найди два предмета такой формы." else "Найди предмет такой формы."
            Clue.RIDDLE -> "Загадка: «${riddle(kind)}»"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "Загадка — про ${n(kind).acc}."
            Clue.SILHOUETTE -> "Эта форма — ${n(kind).nom}."
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val acc = n(kind).acc.capitalized()
        val where =
            when (spot) {
                Spot.HOOK -> "$acc вешают на крючки под навесами"
                Spot.TABLE -> "$acc кладут на столы и полки прилавков"
                Spot.GROUND -> "$acc ставят прямо на землю, в проходе"
            }
        val look =
            when (side) {
                Side.START -> "в начале рынка, слева"
                Side.MIDDLE -> "ближе к середине рынка"
                Side.END -> "ближе к концу рынка, справа"
            }
        return "$where: смотри $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = "$found ${ruPlural(found, "предмет", "предмета", "предметов")}"
        val how =
            when {
                helped -> "с помощью Бабу"
                misses == 0 -> "без единого промаха"
                misses == 1 -> "всего с одним промахом"
                else -> "с $misses ${ruPlural(misses, "промахом", "промахами", "промахами")}"
            }
        return "Список собран: $objects, $how."
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("манго"),
            Kind.ANANAS to N("ананас"),
            Kind.BANANES to N("связка бананов", "связку бананов"),
            Kind.PASTEQUE to N("арбуз"),
            Kind.COCO to N("кокос"),
            Kind.PAGNE to N("рулон африканской ткани"),
            Kind.BOBINE to N("катушка ниток", "катушку ниток"),
            Kind.CISEAUX to N("ножницы"),
            Kind.CHAPEAU to N("соломенная шляпа", "соломенную шляпу"),
            Kind.SANDALES to N("сандалии"),
            Kind.CALEBASSE to N("тыква-горлянка", "тыкву-горлянку"),
            Kind.LOUCHE to N("половник"),
            Kind.THEIERE to N("заварочный чайник"),
            Kind.MORTIER to N("ступка с пестиком", "ступку с пестиком"),
            Kind.POISSON to N("копчёная рыба", "копчёную рыбу"),
            Kind.CANARI to N("глиняный кувшин"),
            Kind.DJEMBE to N("джембе"),
            Kind.PANIER to N("плетёная корзина", "плетёную корзину"),
            Kind.COLLIER to N("ожерелье из бусин"),
            Kind.EVENTAIL to N("веер"),
            Kind.RADIO to N("радиоприёмник"),
            Kind.LANTERNE to N("керосиновая лампа", "керосиновую лампу"),
            Kind.REVEIL to N("будильник"),
            Kind.LUNETTES to N("очки"),
            Kind.CLE to N("большой ключ"),
            Kind.CADENAS to N("навесной замок"),
            Kind.TELEPHONE to N("старый телефон"),
            Kind.BALLON to N("мяч"),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Оранжевое внутри, с большой плоской косточкой; меня чистят, прежде чем откусить.",
            Kind.ANANAS to "Ношу корону из листьев, но я не король.",
            Kind.BANANES to "Висим все вместе, а чистят нас по одному.",
            Kind.PASTEQUE to "Зелёный снаружи, красный внутри, полон чёрных семечек.",
            Kind.COCO to "Твёрдый и мохнатый снаружи, а внутри у меня молоко.",
            Kind.PAGNE to "Лежу свёрнутым на столе, меня разворачивают, чтобы сшить праздничный наряд.",
            Kind.BOBINE to "Из меня тянут нитку, а я никогда не сержусь.",
            Kind.CISEAUX to "Два лезвия, что режут только вместе.",
            Kind.CHAPEAU to "Сплетённая из соломы, я прячу твою голову в тень.",
            Kind.SANDALES to "Всегда парой, нас носят на ногах.",
            Kind.CALEBASSE to "Расту в поле, а потом меня режут пополам, чтобы вышла миска.",
            Kind.LOUCHE to "Длинная ручка, глубокий черпачок: я разливаю соус.",
            Kind.THEIERE to "У меня есть носик, но я молчу; наливаю чай с высоты.",
            Kind.MORTIER to "Меня бьют палкой, чтобы растолочь просо или перец.",
            Kind.POISSON to "Я плавала, а потом сохла в дыму.",
            Kind.CANARI to "Пузо из обожжённой глины, я храню воду прохладной.",
            Kind.DJEMBE to "Меня бьют, а я не плачу: я зову танцевать.",
            Kind.PANIER to "Сплетённая из волокон, с ручкой — чтобы ходить на рынок.",
            Kind.COLLIER to "Бусины на нитке, я обвиваю шею.",
            Kind.EVENTAIL to "Когда жарко, мной машут, чтобы стало прохладнее.",
            Kind.RADIO to "С антенной я пою и рассказываю новости.",
            Kind.LANTERNE to "Огонёк за стеклом: я свечу, когда отключают свет.",
            Kind.REVEIL to "У меня две стрелки, и я звеню по утрам.",
            Kind.LUNETTES to "Два стёклышка на носу, чтобы лучше читать.",
            Kind.CLE to "Я не открываю рта, я открываю двери.",
            Kind.CADENAS to "Я запираю, хоть я и не дверь, и мне нужен ключ.",
            Kind.TELEPHONE to "У меня есть кнопки, и я звеню, когда тебе звонят.",
            Kind.BALLON to "Круглый-круглый, меня пинают во дворе.",
        )
}

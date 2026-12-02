package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/**
 * بابو اردو میں۔ اسم ہمیشہ اپنی اصل شکل میں آتا ہے (حرفِ جار کے بغیر)، اور جمع اسم کے ساتھ فعل « ہیں » ہوتا ہے۔
 */
object Urdu : Voice() {
    private class N(
        val name: String,
        val plural: Boolean = false,
    )

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).name

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "یہ تو پہلے ہی آپ کی ٹوکری میں ہے!"
    override val zone = "بابو نے جگہ سونگھ لی ہے: دائرے کے اندر ڈھونڈیں۔ آپ جتنا قریب جائیں گے، وہ اتنا لال ہوگا۔"
    override val masked = "بس ایک کونا دکھائی دے رہا ہے: راہگیروں، بوریوں اور کپڑوں کے پیچھے دیکھیں۔"
    override val camouflage = "اس کے رنگ دکان میں گھل مل گئے ہیں: اس کی شکل پر بھروسا کریں۔"

    private val cheers = listOf("کیا نظر ہے: %s!", "زبردست تلاش: %s!", "ٹوکری میں: %s!", "شاباش: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).name)

    override fun half(kind: Kind): String = "دو میں سے ایک! ایک اور ڈھونڈیں: ${n(kind).name}۔"

    override fun missed(decoy: Kind?): String =
        decoy?.let {
            val n = n(it)
            "یہ تو ${n.name} ${if (n.plural) "ہیں" else "ہے"}: آپ کی فہرست میں نہیں۔"
        } ?: "یہاں لینے لائق کچھ نہیں۔"

    override fun slips(left: Int): String =
        if (left == 1) "خبردار: ایک اور چوک، اور دکاندار سب سمیٹ لے گا۔" else "ابھی آپ $left بار اور چوک سکتے ہیں۔"

    override fun lost(patience: Int): String =
        "$patience بار اندازے سے چھوا: دکاندار اپنی دکان سمیٹ رہا ہے۔ پہلے آنکھوں سے ڈھونڈیں، پھر چھوئیں۔ " +
            "جو مل چکا ہے، وہ ٹوکری میں ہی رہے گا۔"

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "ایسی دو چیزیں ڈھونڈیں: ${n(kind).name}۔" else "${n(kind).name} ڈھونڈیں۔"
            Clue.SILHOUETTE -> if (count == 2) "اس شکل کی دو چیزیں ڈھونڈیں۔" else "اس شکل کی چیز ڈھونڈیں۔"
            Clue.RIDDLE -> "پہیلی: “${riddle(kind)}”"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "پہیلی کا جواب: ${n(kind).name}۔"
            Clue.SILHOUETTE -> "یہ شکل ہے: ${n(kind).name}۔"
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val name = n(kind).name
        val where =
            when (spot) {
                Spot.HOOK -> "$name: ایسی چیزیں چھجوں کے نیچے کھونٹیوں پر لٹکی رہتی ہیں۔"
                Spot.TABLE -> "$name: ایسی چیزیں دکانوں کی میزوں اور تختوں پر رکھی رہتی ہیں۔"
                Spot.GROUND -> "$name: ایسی چیزیں راستے میں زمین پر رکھی رہتی ہیں۔"
            }
        val look =
            when (side) {
                Side.START -> "بازار کے شروع میں، بائیں طرف دیکھیں۔"
                Side.MIDDLE -> "بازار کے بیچ میں دیکھیں۔"
                Side.END -> "بازار کے آخری سرے پر، دائیں طرف دیکھیں۔"
            }
        return "$where $look"
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = if (found == 1) "1 چیز ملی" else "$found چیزیں ملیں"
        val how =
            when {
                helped -> "بابو کی مدد سے"
                misses == 0 -> "ایک بھی چوک کے بغیر"
                misses == 1 -> "صرف ایک چوک کے ساتھ"
                else -> "$misses چوکوں کے ساتھ"
            }
        return "فہرست مکمل: $objects، $how۔"
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("آم"),
            Kind.ANANAS to N("انناس"),
            Kind.BANANES to N("کیلوں کا گچھا"),
            Kind.PASTEQUE to N("تربوز"),
            Kind.COCO to N("ناریل"),
            Kind.PAGNE to N("افریقی کپڑے کا تھان"),
            Kind.BOBINE to N("دھاگے کی ریل"),
            Kind.CISEAUX to N("قینچی"),
            Kind.CHAPEAU to N("تنکوں کی ٹوپی"),
            Kind.SANDALES to N("سینڈل", plural = true),
            Kind.CALEBASSE to N("تونبا"),
            Kind.LOUCHE to N("ڈوئی"),
            Kind.THEIERE to N("چائے دانی"),
            Kind.MORTIER to N("اوکھلی اور موسل", plural = true),
            Kind.POISSON to N("دھوئیں میں سکھائی مچھلی"),
            Kind.CANARI to N("مٹی کا گھڑا"),
            Kind.DJEMBE to N("جیمبے ڈھول"),
            Kind.PANIER to N("بُنی ہوئی ٹوکری"),
            Kind.COLLIER to N("موتیوں کا ہار"),
            Kind.EVENTAIL to N("ہاتھ کا پنکھا"),
            Kind.RADIO to N("ریڈیو"),
            Kind.LANTERNE to N("لالٹین"),
            Kind.REVEIL to N("الارم گھڑی"),
            Kind.LUNETTES to N("عینک"),
            Kind.CLE to N("بڑی چابی"),
            Kind.CADENAS to N("تالا"),
            Kind.TELEPHONE to N("پرانا ٹیلی فون"),
            Kind.BALLON to N("گیند"),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "اندر سے نارنجی، بڑی چپٹی گٹھلی؛ چھیل کر مجھے کھاتے ہیں۔",
            Kind.ANANAS to "پتوں کا تاج پہنتا ہوں، مگر بادشاہ نہیں ہوں۔",
            Kind.BANANES to "ہم گچھے میں ساتھ لٹکتے ہیں، اور ایک ایک کر کے چھیلے جاتے ہیں۔",
            Kind.PASTEQUE to "باہر سے ہرا، اندر سے لال، کالے بیجوں سے بھرا۔",
            Kind.COCO to "باہر سے سخت اور ریشے دار، اندر میٹھا پانی۔",
            Kind.PAGNE to "میز پر لپٹا رہتا ہوں، کھول کر مجھ سے تہوار کے کپڑے سیتے ہیں۔",
            Kind.BOBINE to "سب میرا دھاگا کھینچتے ہیں، پھر بھی میں کبھی ناراض نہیں ہوتی۔",
            Kind.CISEAUX to "دو دھاریں، جو مل کر ہی کاٹتی ہیں۔",
            Kind.CHAPEAU to "تنکوں سے بُنی، میں آپ کے سر پر سایہ کرتی ہوں۔",
            Kind.SANDALES to "ہمیشہ جوڑی میں، ہمیں پاؤں میں پہنتے ہیں۔",
            Kind.CALEBASSE to "کھیت میں اگتا ہوں، پھر آدھا کاٹ کر مجھ سے کٹورا بنا لیتے ہیں۔",
            Kind.LOUCHE to "لمبا دستہ، گہرا پیٹ: میں سالن نکالتی ہوں۔",
            Kind.THEIERE to "میری ٹونٹی ہے مگر میں بولتی نہیں؛ اونچائی سے چائے انڈیلتی ہوں۔",
            Kind.MORTIER to "ڈنڈے سے مجھے کوٹتے ہیں، باجرا یا مرچ پیسنے کے لیے۔",
            Kind.POISSON to "میں پانی میں تیرتی تھی، پھر دھوئیں میں سوکھی۔",
            Kind.CANARI to "پکی مٹی کا پیٹ، پانی کو ٹھنڈا رکھتا ہوں۔",
            Kind.DJEMBE to "مجھے پیٹتے ہیں مگر میں روتا نہیں: میں سب کو نچاتا ہوں۔",
            Kind.PANIER to "ریشوں سے بُنی، میرا دستہ پکڑ کر بازار جاتے ہیں۔",
            Kind.COLLIER to "پروئے ہوئے موتی، میں گلے کے گرد رہتا ہوں۔",
            Kind.EVENTAIL to "گرمی میں مجھے جھلتے ہیں، تاکہ ہوا لگے۔",
            Kind.RADIO to "اپنے انٹینا سے میں گاتا ہوں اور خبریں سناتا ہوں۔",
            Kind.LANTERNE to "شیشے میں ایک لو: بجلی جانے پر میں روشنی کرتی ہوں۔",
            Kind.REVEIL to "میری دو سوئیاں ہیں اور میں صبح بجتی ہوں۔",
            Kind.LUNETTES to "ناک پر ٹکے دو شیشے، اچھی طرح پڑھنے کے لیے۔",
            Kind.CLE to "میں منہ نہیں کھولتی، دروازے کھولتی ہوں۔",
            Kind.CADENAS to "دروازہ نہیں ہوں، پھر بھی بند کرتا ہوں، اور مجھے چابی چاہیے۔",
            Kind.TELEPHONE to "مجھ میں بٹن ہیں، اور جب کوئی آپ کو بلاتا ہے تو میں بجتا ہوں۔",
            Kind.BALLON to "بالکل گول، صحن میں مجھے ٹھوکریں لگتی ہیں۔",
        )
}

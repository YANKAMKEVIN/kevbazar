package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** 巴布说中文。 */
object Mandarin : Voice() {
    /** 物品名称及其量词（一把剪刀、一双凉鞋）。 */
    private class N(
        val name: String,
        val cl: String,
    ) {
        fun one(): String = "一$cl$name"
    }

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override val gap = ""

    override fun name(kind: Kind): String = n(kind).name

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "已经在你的篮子里了！"
    override val zone = "巴布嗅到了大概的位置：在圆圈里找找。你离得越近，它就越红。"
    override val masked = "只露出一小截：看看行人、麻袋和挂着的布后面。"
    override val camouflage = "它的颜色和摊位融为一体：靠形状来认。"

    private val cheers = listOf("眼力真好：%s！", "淘到了：%s！", "放进篮子：%s！", "找到了：%s！")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).name)

    override fun half(kind: Kind): String {
        val n = n(kind)
        return "两个找到一个！再找另一${n.cl}${n.name}。"
    }

    override fun missed(decoy: Kind?): String = decoy?.let { "这是${n(it).one()}：不在你的清单上。" } ?: "这里没什么可淘的。"

    override fun slips(left: Int): String = if (left == 1) "小心：再错一次，摊主就要收摊了。" else "还能失误 $left 次。"

    override fun lost(patience: Int): String = "乱点了 $patience 次：摊主收摊了。先用眼睛找，再动手点。找到的东西还留在你的篮子里。"

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "找两${n(kind).cl}${n(kind).name}。" else "找${n(kind).one()}。"
            Clue.SILHOUETTE -> if (count == 2) "找出两件这个形状的东西。" else "找出这个形状的东西。"
            Clue.RIDDLE -> "谜语：“${riddle(kind)}”"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "谜底是${n(kind).one()}。"
            Clue.SILHOUETTE -> "这个形状是${n(kind).one()}。"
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
                Spot.HOOK -> "${name}一般挂在遮阳篷下的挂钩上"
                Spot.TABLE -> "${name}一般摆在摊位的桌子和架子上"
                Spot.GROUND -> "${name}一般放在地上，就在过道里"
            }
        val look =
            when (side) {
                Side.START -> "市场开头的左边"
                Side.MIDDLE -> "市场中间一带"
                Side.END -> "市场尽头的右边"
            }
        return "$where：看看$look。"
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val how =
            when {
                helped -> "多亏了巴布帮忙"
                misses == 0 -> "一次都没失误"
                misses == 1 -> "只失误了一次"
                else -> "失误了 $misses 次"
            }
        return "清单完成：淘到 $found 件东西，$how。"
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("芒果", "个"),
            Kind.ANANAS to N("菠萝", "个"),
            Kind.BANANES to N("香蕉", "串"),
            Kind.PASTEQUE to N("西瓜", "个"),
            Kind.COCO to N("椰子", "个"),
            Kind.PAGNE to N("非洲花布", "卷"),
            Kind.BOBINE to N("线轴", "个"),
            Kind.CISEAUX to N("剪刀", "把"),
            Kind.CHAPEAU to N("草帽", "顶"),
            Kind.SANDALES to N("凉鞋", "双"),
            Kind.CALEBASSE to N("葫芦瓢", "个"),
            Kind.LOUCHE to N("长柄汤勺", "把"),
            Kind.THEIERE to N("茶壶", "把"),
            Kind.MORTIER to N("臼和杵", "套"),
            Kind.POISSON to N("熏鱼", "条"),
            Kind.CANARI to N("陶罐", "个"),
            Kind.DJEMBE to N("非洲鼓", "面"),
            Kind.PANIER to N("编织篮", "个"),
            Kind.COLLIER to N("珠子项链", "条"),
            Kind.EVENTAIL to N("扇子", "把"),
            Kind.RADIO to N("收音机", "台"),
            Kind.LANTERNE to N("马灯", "盏"),
            Kind.REVEIL to N("闹钟", "个"),
            Kind.LUNETTES to N("眼镜", "副"),
            Kind.CLE to N("大钥匙", "把"),
            Kind.CADENAS to N("挂锁", "把"),
            Kind.TELEPHONE to N("旧电话", "部"),
            Kind.BALLON to N("皮球", "个"),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "里面是橙色的，有一颗扁扁的大核；剥了皮才好咬。",
            Kind.ANANAS to "头戴一顶叶子王冠，可我不是国王。",
            Kind.BANANES to "我们一大把挂在一起，剥皮时一根一根来。",
            Kind.PASTEQUE to "外面绿，里面红，满肚子黑籽。",
            Kind.COCO to "外壳又硬又毛糙，肚子里装着奶。",
            Kind.PAGNE to "卷着躺在桌上，展开来能做一身节日盛装。",
            Kind.BOBINE to "大家都扯我身上的线，我从来不生气。",
            Kind.CISEAUX to "两片刀刃，只有合在一起才能剪。",
            Kind.CHAPEAU to "用麦秆编成，替你的脑袋遮阴。",
            Kind.SANDALES to "总是成双成对，穿在你的脚上。",
            Kind.CALEBASSE to "我长在田里，后来被剖成两半，当碗来用。",
            Kind.LOUCHE to "长长的柄，深深的窝：我来盛酱汁。",
            Kind.THEIERE to "我有嘴却不说话；我从高处倒茶。",
            Kind.MORTIER to "人们用棍子捶我，把小米或辣椒捣碎。",
            Kind.POISSON to "我游过水，后来在烟里熏干了。",
            Kind.CANARI to "肚子是烧过的泥土做的，能把水存得凉凉的。",
            Kind.DJEMBE to "人们敲打我，我不哭：我让大家跳起舞来。",
            Kind.PANIER to "用纤维编成，有个提手，赶集正合适。",
            Kind.COLLIER to "一颗颗珠子串起来，绕在脖子上一圈。",
            Kind.EVENTAIL to "天热的时候，摇一摇我就有风。",
            Kind.RADIO to "我有一根天线，会唱歌，还会播新闻。",
            Kind.LANTERNE to "玻璃里有一团火：停电的时候我来照亮。",
            Kind.REVEIL to "我有两根指针，早上会响铃。",
            Kind.LUNETTES to "两片镜片架在鼻梁上，帮你看清字。",
            Kind.CLE to "我不开口，却能开门。",
            Kind.CADENAS to "我不是门，却能锁住东西，还得用钥匙开。",
            Kind.TELEPHONE to "我身上有按键，有人找你时我就响。",
            Kind.BALLON to "圆滚滚的，在院子里被踢来踢去。",
        )
}

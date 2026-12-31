package com.dalbam.jeombang.core

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

enum class Tone(val label: String) { GOOD("좋은 달"), PLAIN("무난한 달"), CARE("조심할 달") }

/** 절기로 나눈 한 달. [start]는 절입 시각(한국 시간). */
data class YearMonthLuck(
    val pillar: Pillar, val start: LocalDateTime, val stemGod: TenGod, val branchGod: TenGod,
    val ties: List<SeatTie>, val score: Int, val tone: Tone,
) {
    val name get() = "${start.monthValue}월"
    val basis get() = (listOf("${pillar.ko}월, ${Pillar.STEMS_KO[pillar.stem].toString().josa("은", "는")} ${stemGod.ko.josa("이고", "고")} ${Pillar.BRANCHES_KO[pillar.branch].toString().josa("은", "는")} ${branchGod.ko}") +
        ties.map { it.basis }).joinToString(". ")
    fun has(r: Relation) = stemGod.relation == r || branchGod.relation == r
}

/** 한 해만 깊게 보는 신년운세. 달의 좋고 나쁨은 한 번만 정하고 돈, 일, 연애 풀이가 모두 그 판정을 따른다. */
class YearLuck(val s: Saju, val year: Int) {
    val pillar = Saju.yearPillar(year)
    val stemGod = TenGod.ofStem(s.day.stem, pillar.stem)
    val branchGod = TenGod.ofBranch(s.day.stem, pillar.branch)
    val ties = s.ties(pillar.branch)

    val months: List<YearMonthLuck> = run {
        val raw = starts(year).mapIndexed { i, at ->
            val p = Pillar((pillar.stem % 5 * 2 + 2 + i) % 10, (i + 2) % 12)
            val g = TenGod.ofStem(s.day.stem, p.stem)
            val b = TenGod.ofBranch(s.day.stem, p.branch)
            val t = s.ties(p.branch)
            val score = (if (s.welcomes(g.relation)) 2 else -2) + (if (s.welcomes(b.relation)) 3 else -3) + t.sumOf {
                val w = if (it.seat == Seat.DAY) 2 else 1
                when (it.tie) { Tie.CLASH -> -2 * w; Tie.PUNISH, Tie.HARM -> -w; Tie.JOIN -> w; Tie.HALF -> 1 }.toInt()
            }
            YearMonthLuck(p, at, g, b, t, score, Tone.PLAIN)
        }
        val order = raw.sortedByDescending { it.score }
        val good = order.take(4).toSet()
        val care = order.takeLast(4).toSet()
        raw.map { it.copy(tone = if (it in good) Tone.GOOD else if (it in care) Tone.CARE else Tone.PLAIN) }
    }
    val best get() = months.sortedByDescending { it.score }.take(3)
    val worst get() = months.sortedByDescending { it.score }.takeLast(3).reversed()

    private fun pick(n: Int, test: (YearMonthLuck) -> Boolean): List<YearMonthLuck> {
        val open = months.filter { it.tone != Tone.CARE }.sortedByDescending { it.score }
        return open.filter(test).ifEmpty { open }.take(n).sortedBy { it.start }
    }
    private fun care(n: Int, test: (YearMonthLuck) -> Boolean): List<YearMonthLuck> {
        val hard = months.filter { it.tone == Tone.CARE }.sortedBy { it.score }
        return hard.filter(test).ifEmpty { hard }.take(n).sortedBy { it.start }
    }

    private val partner = if (s.birth.gender == Gender.MALE) Relation.WEALTH else Relation.OFFICER
    val moneyIn = pick(2) { it.has(Relation.WEALTH) }
    val moneyOut = care(2) { it.has(Relation.PEER) || it.ties.any { t -> t.tie == Tie.CLASH } }
    val workMove = pick(1) { it.has(Relation.OFFICER) || it.has(Relation.OUTPUT) }.first()
    val workCare = care(1) { it.ties.any { t -> t.seat == Seat.MONTH && !t.tie.smooth } || it.has(Relation.OFFICER) }.first()
    val loveIn = pick(2) { it.has(partner) || it.ties.any { t -> t.seat == Seat.DAY && t.tie.smooth } }
    val loveCare = care(1) { it.ties.any { t -> t.seat == Seat.DAY && !t.tie.smooth } }.first()

    /** 일터 자리나 내 자리가 흔들리면 옮기는 쪽, 묶이거나 조용하면 버티는 쪽. */
    val moves = ties.any { !it.tie.smooth && (it.seat == Seat.MONTH || it.seat == Seat.DAY) }

    companion object {
        private val SEOUL = ZoneId.of("Asia/Seoul")

        /** 11월부터는 다가오는 해를 본다. */
        fun target(now: LocalDate) = if (now.monthValue >= 11) now.year + 1 else now.year

        fun starts(year: Int): List<LocalDateTime> = (0 until 12).map { i ->
            val near = LocalDate.of(year, 2, 4).plusDays((i * 30.44).toLong()).atStartOfDay(SEOUL).toInstant()
            SolarTerms.crossing((315.0 + 30 * i) % 360, near).atZone(SEOUL).toLocalDateTime()
        }
    }
}

object YearReading {
    private class Guest(val name: String, val sharp: String, val soft: String, val body: String, val month: String, val todo: String)

    private val guests = mapOf(
        TenGod.BIGYEON to Guest("나와 꼭 닮은 동갑내기", "올해는 나 같은 놈이 하나 더 오오", "같이 할 사람이 생기는 해요",
            "나와 비슷한 사람을 자주 만나게 돼요. 같이 하자는 제안이 늘고, 혼자 미루던 일도 시작하게 돼요. 그런데 원하는 것까지 같아서 한 자리나 한 몫을 두고 다툴 수 있어요. 친할수록 돈과 역할을 먼저 정해 두세요.",
            "같은 것을 원하는 경쟁자가 나타나요. 같이 하자는 제안도 함께 들어와요.", "나눌 몫을 글로 적어 두세요."),
        TenGod.GEOBJAE to Guest("돈 쓰게 만드는 친구", "올해 돈은 사람 때문에 나가오", "사람들과 큰일을 벌이는 해요",
            "혼자라면 못 했을 큰일을 같이 해 보자는 사람이 나타나요. 그 덕에 실제로 기회가 생기기도 해요. 대신 돈이 많이 나가요. 밥값, 모임비, 빌려준 돈처럼 이름은 달라도 결국 사람 때문에 쓰는 돈이에요.",
            "사람 때문에 돈 쓸 일이 생겨요. 거절하기 어려운 부탁이 들어오기 쉬워요.", "빌려줄 수 있는 한도를 미리 정하세요."),
        TenGod.SIKSIN to Guest("재촉하지 않는 느긋한 형", "편하다고 눌러앉으면 한 해가 다 가오", "잘하는 일로 돈을 버는 해요",
            "이미 잘하는 일이 돈이 되기 쉬워요. 만드는 일, 가르치는 일, 손에 익은 일을 찾는 사람이 늘어요. 새로 배우는 것보다 하던 것을 꾸준히 하는 편이 나아요. 다만 마음이 편해서 급한 일도 내일로 미루게 돼요.",
            "손에 익은 일이 잘 풀려요. 만들어 둔 것을 찾는 사람이 생겨요.", "만들어 둔 것 하나를 팔거나 남에게 보여 주세요."),
        TenGod.SANGGWAN to Guest("할 말 다 하는 친구", "올해 그 입이 사고도 치고 돈도 버오", "말과 글로 눈에 띄는 해요",
            "참던 말을 하게 되는 해예요. 새 아이디어가 많이 떠오르고, 글이나 발표로 주목받을 일이 생겨요. 그런데 윗사람이나 규칙과 부딪히기 쉬워요. 맞는 말을 하고도 말투 때문에 손해를 볼 수 있어요.",
            "하고 싶은 말을 참기 어려워요. 눈에 띄는 만큼 말실수를 지적받기도 쉬워요.", "메시지는 보내기 전에 한 번 더 읽으세요."),
        TenGod.PYEONJAE to Guest("큰돈 이야기를 하는 장사꾼", "크게 벌게 해 준다는 말부터 의심하시오", "돈 벌 기회가 많아지는 해요",
            "새 거래나 부업 제안이 자주 들어와요. 밖으로 다니고 사람을 많이 만날수록 버는 돈이 늘어요. 그런데 들어온 돈이 빨리 나가기도 해요. 얼마를 벌었는지보다 얼마가 남았는지를 매달 확인하세요.",
            "뜻밖의 돈 이야기나 새 거래가 들어와요. 밖에 나갈 일이 늘어요.", "들어온 돈의 일부를 그날 바로 떼어 두세요."),
        TenGod.JEONGJAE to Guest("영수증부터 확인하는 살림꾼", "한 방은 없소. 모은 만큼만 남소", "돈이 꾸준히 모이는 해요",
            "월급이나 고정 거래처처럼 정해진 수입이 안정돼요. 일한 만큼 받는 해라 갑자기 큰돈이 생기지는 않아요. 저축이나 빚 갚기처럼 매달 하는 일에서 효과를 봐요. 한 번에 불리려고 무리하면 오히려 손해를 보기 쉬워요.",
            "정해진 돈이 제때 들어와요. 생활비와 계약서를 살펴볼 일이 생겨요.", "다달이 나가는 돈을 하나 줄이세요."),
        TenGod.PYEONGWAN to Guest("숙제부터 내는 무서운 선생", "올해는 봐주는 사람이 없소", "힘들지만 실력이 느는 해요",
            "급한 일이나 어려운 책임을 갑자기 맡게 돼요. 까다로운 상사나 손님을 만나기도 쉬워요. 해내면 남들이 못 하는 일을 하는 사람으로 인정받아요. 다만 다 받으면 지치니, 맡을 일과 거절할 일을 처음부터 나누세요.",
            "갑자기 떨어지는 일이 있어요. 까다로운 사람을 상대하게 돼요.", "못 하는 일은 날짜를 정해 거절하세요."),
        TenGod.JEONGGWAN to Guest("원칙대로 하는 상사", "대충 넘긴 일, 올해 다 걸리오", "직함이나 합격을 얻기 쉬운 해요",
            "시험, 승진, 정식 계약처럼 남에게 평가받는 일이 많아요. 약속과 날짜를 잘 지키면 직함이나 합격 같은 결과를 얻기 쉬워요. 돈보다 평판이 먼저 좋아져요. 반대로 대충 넘긴 약속이나 밀린 서류는 다시 문제가 돼요.",
            "평가받거나 정식으로 맡는 일이 생겨요. 서류와 약속이 중요해져요.", "밀린 서류나 신고를 끝내세요."),
        TenGod.PYEONIN to Guest("남다른 것을 가르치는 스승", "생각만 하다 해 넘기기 딱 좋소", "남들이 모르는 것을 배우는 해요",
            "평소에 관심 없던 분야를 배우게 돼요. 특이한 기술이나 공부가 나중에 쓸모 있어지고, 전혀 다른 분야에서 답을 얻기도 해요. 그런데 생각이 많아져서 시작을 못 하기 쉬워요. 걱정만 하다가 하루가 끝나는 날이 늘어요.",
            "혼자 생각할 일이 많아져요. 평소에 안 보던 공부나 정보에 관심이 가요.", "고민 하나에 끝낼 날짜를 붙이세요."),
        TenGod.JEONGIN to Guest("밥은 먹었느냐고 묻는 어른", "챙겨 줄 때 배우시오. 해마다 오지 않소", "윗사람에게 도움받는 해요",
            "모르는 것을 물어보면 가르쳐 주는 사람이 생겨요. 자격증, 계약서, 집처럼 서류로 남는 일이 잘 풀려요. 배우던 것을 끝내기에도 좋아요. 다만 도움받는 데 익숙해져서 스스로 정할 일을 미루게 돼요.",
            "도와주겠다는 어른이나 배울 기회가 생겨요. 서류에 이름을 적을 일도 있어요.", "도움받은 사람에게 먼저 연락하세요."),
    )

    /** 해의 지지(아래 글자): 손님의 속마음. */
    private val inside = mapOf(
        Relation.PEER to "한 해 내내 '내 것과 네 것'을 나누는 문제가 따라다녀요. 같이 쓰는 돈과 같이 한 일은 그때그때 정리하세요.",
        Relation.OUTPUT to "가만히 있으면 아무 일도 생기지 않아요. 만든 것을 보여 주거나 먼저 말을 꺼내야 일이 시작돼요.",
        Relation.WEALTH to "어떤 일이든 마지막에는 돈 이야기로 끝나요. 시작하기 전에 얼마를 받고 얼마를 쓸지 정하세요.",
        Relation.OFFICER to "가볍게 시작한 일에도 책임이 따라와요. 하겠다고 말하기 전에 언제까지 해야 하는지 확인하세요.",
        Relation.RESOURCE to "서두르면 막히고, 물어보면 풀려요. 혼자 알아내려고 하지 말고 먼저 해 본 사람에게 물어보세요.",
    )

    /** 어느 자리가 어떻게 걸리는지에 따라 실제로 생기는 일을 그대로 말한다. */
    private val tieWord = mapOf(
        Seat.DAY to mapOf(
            Tie.CLASH to "연인이나 배우자, 또는 가장 친한 사람과 크게 다투거나 사이가 갑자기 달라질 수 있어요.",
            Tie.PUNISH to "연인이나 배우자, 또는 가장 친한 사람과 말다툼이 잦아져요. 걱정해서 한 말이 잔소리로 들리기 쉬워요.",
            Tie.HARM to "연인이나 배우자, 또는 가장 친한 사람에게 서운한 일이 생겨요. 말하지 않으면 오래 가요.",
            Tie.JOIN to "연인이나 배우자, 또는 가장 친한 사람과 사이가 좋아져요. 부탁이나 사과를 하면 잘 받아 줘요.",
            Tie.HALF to "가까운 사람과 같이 하는 일이 잘돼요. 여행이나 운동을 같이 시작하기 좋아요.",
        ),
        Seat.MONTH to mapOf(
            Tie.CLASH to "직장이나 집에서 갑자기 바뀌는 일이 생겨요. 부서나 맡은 일, 사는 곳이 달라질 수 있어요.",
            Tie.PUNISH to "직장이나 부모 형제와 말다툼이 생기기 쉬워요. 좋은 뜻으로 한 말도 따지는 말로 들려요.",
            Tie.HARM to "직장 동료나 부모 형제에게 서운한 일이 생겨요. 작은 오해가 오래 갈 수 있어요.",
            Tie.JOIN to "직장이나 집에서 막혔던 이야기가 풀려요. 부탁할 일이 있으면 지금 말하세요.",
            Tie.HALF to "직장이나 집에서 내 편을 들어 주는 사람이 생겨요. 같이 할 일을 제안하기 좋아요.",
        ),
        Seat.YEAR to mapOf(
            Tie.CLASH to "집안 어른이나 오래된 친구와 의견이 크게 갈릴 수 있어요. 오래 이어 온 모임이 끝나기도 해요.",
            Tie.PUNISH to "집안 어른이나 오래된 친구와 말이 엇갈려요. 옛날 일로 다시 다툴 수 있어요.",
            Tie.HARM to "집안 어른이나 오래된 친구에게 섭섭한 말을 듣기 쉬워요.",
            Tie.JOIN to "집안 어른이나 오래된 친구가 도와줘요. 오랜만에 연락해도 반갑게 받아 줘요.",
            Tie.HALF to "오래 알던 사람과 새로 같이 할 일이 생겨요.",
        ),
        Seat.HOUR to mapOf(
            Tie.CLASH to "세워 둔 계획을 바꿔야 할 일이 생겨요. 자녀나 후배의 일로 바빠질 수도 있어요.",
            Tie.PUNISH to "자녀나 후배와 말이 안 통해서 답답해요. 앞으로의 계획도 자꾸 고치게 돼요.",
            Tie.HARM to "자녀나 후배에게 서운한 일이 생겨요. 도와준 일을 몰라줄 수 있어요.",
            Tie.JOIN to "앞으로의 계획이 구체적으로 정해져요. 자녀나 후배에게 좋은 소식을 듣기도 해요.",
            Tie.HALF to "후배나 나이 어린 사람이 도움이 돼요. 새 계획을 같이 세우기 좋아요.",
        ),
    )
    private val quiet = mapOf(
        Relation.PEER to "크게 다툴 일은 없고, 모임이나 약속이 늘어요.",
        Relation.OUTPUT to "크게 다툴 일은 없고, 내가 한 일을 알아봐 주는 사람이 생겨요.",
        Relation.WEALTH to "크게 다툴 일은 없고, 가격을 정하거나 돈을 계산할 일이 생겨요.",
        Relation.OFFICER to "크게 다툴 일은 없고, 마감이나 약속 날짜가 늘어요.",
        Relation.RESOURCE to "크게 다툴 일은 없고, 혼자 정리하거나 공부할 시간이 생겨요.",
    )

    private fun tieText(ties: List<SeatTie>, else_: Relation): String =
        ties.firstOrNull()?.let { tieWord.getValue(it.seat).getValue(it.tie) } ?: quiet.getValue(else_)

    /** 천간은 열 달마다 돌아오므로 마지막 두 달은 지지 쪽 글자로 풀어 같은 말이 되풀이되지 않게 한다. */
    private fun guest(y: YearLuck, m: YearMonthLuck) = guests.getValue(if (y.months.indexOf(m) >= 10) m.branchGod else m.stemGod)

    /** 달의 판정과 말이 어긋나지 않게, 좋은 달의 부딪힘은 단서로, 조심할 달의 순한 자리는 숨 돌릴 곳으로 잇는다. */
    private fun turn(m: YearMonthLuck): String {
        val text = tieText(m.ties, m.branchGod.relation)
        val tie = m.ties.firstOrNull()?.tie
        return when {
            m.tone == Tone.GOOD && tie != null && !tie.smooth -> "다만 $text 그래도 얻는 것이 더 많아요."
            m.tone == Tone.CARE && (tie == null || tie.smooth) -> "다 받으면 지치니 절반만 맡으세요. $text"
            m.tone == Tone.CARE -> "지치기 쉬운 때라 다 챙기기 어려워요. $text"
            else -> text
        }
    }

    private fun rude(y: YearLuck, m: YearMonthLuck) = Rough.guest.getValue(if (y.months.indexOf(m) >= 10) m.branchGod else m.stemGod).second
    private fun names(l: List<YearMonthLuck>) = l.joinToString("과 ") { it.name }
    private fun basis(l: List<YearMonthLuck>) = l.joinToString(" / ") { "${it.name} ${it.basis}" }

    fun read(s: Saju, now: LocalDate = LocalDate.now()): Reading {
        val y = YearLuck(s, YearLuck.target(now))
        val g = guests.getValue(y.stemGod)
        val title = "${y.year}년 신년운세"
        val stem = Pillar.STEMS_KO[y.pillar.stem].toString()
        val branch = Pillar.BRANCHES_KO[y.pillar.branch].toString()
        val power = "${if (s.strong) "신강" else "신약"}(돕는 기운 ${(s.support * 100).toInt()}%)"
        val yearBasis = (listOf("일간 ${Pillar.STEMS_KO[s.day.stem]} 기준 ${stem.josa("은", "는")} ${y.stemGod.ko}, ${branch.josa("은", "는")} ${y.branchGod.ko}", power) + y.ties.map { it.basis }).joinToString(". ")

        val welcome = s.welcomes(y.stemGod.relation)
        val person = Section("${y.year}년을 사람으로 치면 ${g.name}", buildString {
            append(g.body).append("\n\n")
            append(inside.getValue(y.branchGod.relation)).append("\n\n")
            append(if (s.strong) "나는 타고난 힘이 센 편이에요. " else "나는 쉽게 지치는 편이에요. ")
            append(if (welcome) "올해 들어오는 일은 나와 잘 맞아서, 먼저 나설수록 얻는 게 많아요. " else "올해 들어오는 일은 나에게 조금 벅차서, 다 받지 말고 할 수 있는 만큼만 골라야 해요. ")
            append(tieText(y.ties, y.branchGod.relation))
        }, basis = yearBasis, rough = "${Rough.guest.getValue(y.stemGod).first}\n\n${Facts.harsh(tieText(y.ties, y.branchGod.relation))}")

        val money = Section("돈", buildString {
            append("돈이 들어오기 쉬운 때는 ${names(y.moneyIn)}이에요. ")
            append(if (y.moneyIn.any { it.has(Relation.WEALTH) }) "미뤄 둔 견적이나 연봉 이야기, 받을 돈 이야기는 이때 하세요. " else "당장 큰돈보다 나중에 돈이 될 일이 들어와요. 새 거래처나 부업은 이때 알아보세요. ")
            append("돈이 많이 나가는 때는 ${names(y.moneyOut)}이에요. ")
            append(if (y.moneyOut.any { it.has(Relation.PEER) }) "사람 때문에 나가는 돈이에요. 모임, 선물, 빌려주는 돈의 한도를 그 전에 정해 두세요. " else "갑자기 바꾸거나 고칠 일로 돈이 나가요. 큰 물건은 이때를 피해 사고, 비상금을 먼저 채워 두세요. ")
            append("\n\n꼭 잡을 것은 ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "함께 버는 자리예요. 혼자 다 하는 것보다 나눠 맡고 몫을 적어 두는 편이 남는 게 커요. "
                Relation.OUTPUT -> "내가 잘하는 일로 받는 돈이에요. 공짜로 해 주던 일 하나에 가격을 붙여 보세요. "
                Relation.WEALTH -> "이미 이야기가 오가는 거래예요. 여러 개를 벌이기보다 가장 확실한 하나를 끝까지 받아 내세요. "
                Relation.OFFICER -> "안정된 자리에서 나오는 돈이에요. 직함이나 정식 계약이 붙은 일을 먼저 고르세요. "
                Relation.RESOURCE -> "서류를 내야 받는 돈이에요. 자격, 계약, 지원 제도처럼 서류로 받는 것을 챙기세요. "
            })
            append("조심할 것은 ")
            append(if (s.welcomes(Relation.WEALTH)) "자신감이에요. 감당할 힘이 있다고 믿고 한 번에 크게 걸기 쉬우니, 잃어도 되는 금액을 먼저 정하세요." else "욕심의 크기예요. 일을 다 받으면 지쳐서 하나도 제대로 못 끝내요. 일을 줄이고, 받을 돈을 확실히 받는 편이 나아요.")
        }, "${y.moneyOut.first().name}엔 지갑을 두고 나가시오.", basis(y.moneyIn + y.moneyOut))

        val work = Section("일", buildString {
            if (y.moves) append("올해는 옮기는 편이 나아요. 부서나 맡은 일이 바뀌기 쉬운 해라서, 어쩔 수 없이 옮기기보다 내가 날짜를 정해 옮기는 편이 유리해요. ")
            else append("올해는 옮기지 않는 편이 나아요. 지금 다니는 곳에서 연봉이나 조건을 다시 이야기하는 것이 새로 시작하는 것보다 얻는 게 많아요. ")
            append("움직인다면 ${y.workMove.name}이 가장 나아요. 지원, 면담, 계약, 새 일 시작을 이때로 맞추세요. ")
            append("${y.workCare.name}에는 큰 결정을 하지 마세요. ${tieText(y.workCare.ties, y.workCare.branchGod.relation)} ")
            append("\n\n꼭 잡을 것은 ")
            append(when (y.branchGod.relation) {
                Relation.PEER -> "같이 일할 짝이에요. 나와 비슷한 사람보다 내가 못하는 것을 하는 사람을 고르세요. "
                Relation.OUTPUT -> "결과물을 보여 줄 기회예요. 말로 설명하지 말고 완성된 것 하나를 꺼내세요. "
                Relation.WEALTH -> "숫자로 보이는 성과예요. 올해 한 일을 금액이나 건수로 적어 두면 연봉을 이야기할 때 근거가 돼요. "
                Relation.OFFICER -> "내 이름으로 맡는 일이에요. 힘들어도 하나를 제대로 끝내면 다음에 더 좋은 자리를 제안받아요. "
                Relation.RESOURCE -> "배움이에요. 회사 돈이나 지원으로 배울 수 있는 것을 먼저 신청하세요. "
            })
            append("조심할 것은 ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "누가 한 일인지 따지는 문제예요. 누가 무엇을 했는지 기록을 남기세요."
                Relation.OUTPUT -> "말투예요. 옳은 말도 회의 자리보다 따로 만난 자리에서 하세요."
                Relation.WEALTH -> "일의 개수예요. 동시에 세 가지를 넘기지 마세요."
                Relation.OFFICER -> "거절하지 못하는 버릇이에요. 새 일을 받으면 하던 일 하나를 넘기세요."
                Relation.RESOURCE -> "준비만 길어지는 것이에요. 완벽하지 않아도 보여 줄 날짜를 먼저 정하세요."
            })
        }, if (y.moves) "옮기고 싶은 것이오, 도망치고 싶은 것이오?" else "버티는 것과 미루는 것은 다르오.",
            "${if (y.moves) "일지나 월지가 ${branch.josa("과", "와")} 부딪힘" else "일지와 월지가 ${branch.josa("과", "와")} 부딪히지 않음"}. " + basis(listOf(y.workMove, y.workCare)))

        val dayTie = y.ties.firstOrNull { it.seat == Seat.DAY }?.tie
        val love = Section("연애", buildString {
            append("혼자라면 ${names(y.loveIn)}에 새로운 사람을 만나기 쉬워요. ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "친구의 친구, 같은 모임에서 만난 사람처럼 이미 아는 사람을 통해 시작되기 쉬워요. 다만 같은 사람을 좋아하는 경쟁자가 있을 수 있어요. "
                Relation.OUTPUT -> "내가 즐거워하는 자리에서 만나요. 취미나 배우는 곳에서 말이 먼저 트이는 사람을 눈여겨보세요. "
                Relation.WEALTH -> "밖으로 많이 다닐수록 만날 확률이 올라가요. 일하다 만난 사람이 사적인 연락으로 이어지기 쉬워요. "
                Relation.OFFICER -> "소개나 공식적인 자리에서 만나는 사람이 나아요. 처음에는 딱딱해 보여도 약속을 지키는 사람이에요. "
                Relation.RESOURCE -> "나를 챙겨 주는 사람이 다가와요. 두근거림보다 편안함으로 시작하는 인연이에요. "
            })
            append("\n\n만나는 사람이 있다면 ")
            append(when (dayTie) {
                Tie.CLASH -> "생활 방식을 바꾸는 이야기가 나와요. 사는 곳, 일, 거리 같은 문제를 피하지 말고 날짜를 잡아 이야기하세요. "
                Tie.PUNISH -> "서로 맞는 말만 하다가 상처를 주기 쉬워요. 누가 옳은지 가리는 대신 무엇이 서운했는지만 말하세요. "
                Tie.HARM -> "작은 서운함이 쌓이기 쉬워요. 별일 아니라고 넘긴 것을 그 주 안에 꺼내세요. "
                Tie.JOIN -> "사이가 한 단계 깊어져요. 함께 살 계획이나 가족 인사처럼 미뤄 둔 이야기를 꺼내기 좋아요. "
                Tie.HALF -> "무언가를 같이 하면 더 가까워져요. 여행이나 공부처럼 둘만의 목표를 하나 만드세요. "
                null -> "크게 싸울 일은 없지만 서로에게 무심해지기 쉬워요. 매달 한 번은 새로운 곳에 같이 가세요. "
            })
            append("${y.loveCare.name}에는 중요한 말을 문자로 하지 말고 만나서 하세요. 이때는 같은 말도 오해하기 쉬워요.")
        }, if (dayTie == null || dayTie.smooth) "조용하다고 다 괜찮은 게 아니오." else "이기고 나서 혼자 남을 셈이오?", 
            (listOf("${stem.josa("은", "는")} ${y.stemGod.ko}") + listOfNotNull(y.ties.firstOrNull { it.seat == Seat.DAY }?.basis)).joinToString(". ") + ". " + basis(y.loveIn + y.loveCare))

        val helperRelation = s.relation(s.helper)
        val clashAnimal = ANIMALS[(s.day.branch + 6) % 12]
        val joinAnimal = ANIMALS[(1 - s.day.branch).mod(12)]
        val people = Section("사람", buildString {
            append("도와줄 사람은 ")
            append(when (helperRelation) {
                Relation.PEER -> "나와 처지가 비슷한 또래예요. 조언보다 옆에서 같이 해 주는 사람이고, 도움을 청하면 바로 움직여요. "
                Relation.OUTPUT -> "나를 웃게 하고 말하게 만드는 사람이에요. 나이가 어리거나 새로운 것을 잘 아는 경우가 많아요. "
                Relation.WEALTH -> "숫자에 밝고 현실적인 사람이에요. 듣기 좋은 말 대신 얼마가 드는지부터 말해 줘요. "
                Relation.OFFICER -> "원칙이 분명한 윗사람이에요. 엄하지만 한 번 맡긴 일은 끝까지 밀어 줘요. "
                Relation.RESOURCE -> "먼저 겪어 본 연장자예요. 말수는 적어도 필요한 사람이나 자료를 조용히 건네줘요. "
            })
            append("띠로는 ${joinAnimal}띠와 손발이 잘 맞는 편이에요. ")
            append("\n\n부딪힐 사람은 ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "친하다는 이유로 셈을 흐리는 사람이에요. "
                Relation.OUTPUT -> "말꼬리를 잡고 형식을 따지는 사람이에요. "
                Relation.WEALTH -> "급하다며 오늘 안에 정하라고 재촉하는 사람이에요. "
                Relation.OFFICER -> "책임은 넘기고 확인만 하는 사람이에요. "
                Relation.RESOURCE -> "걱정해 준다며 자꾸 말리는 사람이에요. "
            })
            append("${clashAnimal}띠와는 속도가 달라 답답할 수 있어요. 띠만으로 사람을 가르지는 말고, 이런 행동이 보이면 결정을 하루 미루는 신호로 쓰세요.")
        }, basis = "나를 돕는 기운은 ${s.helper.ko}(${helperRelation.ko}). 일지 ${Pillar.BRANCHES_KO[s.day.branch]}의 합과 충")

        val monthly = y.months.map { m ->
            val mg = guest(y, m)
            val opening = when (m.tone) {
                Tone.GOOD -> "올해 일이 가장 잘 풀리는 때 가운데 하나예요. "
                Tone.PLAIN -> "큰일 없이 지나가는 때예요. "
                Tone.CARE -> "올해 가장 지치기 쉬운 때 가운데 하나예요. "
            }
            val from = "${m.start.monthValue}월 ${m.start.dayOfMonth}일부터"
            Section("${if (m.start.year != y.year) "${m.start.year}년 " else ""}${m.name}, ${m.tone.label}",
                "$opening${mg.month} ${turn(m)} ${YearMore.month(y.months.indexOf(m), m, false)}\n할 일: ${mg.todo}", basis = "$from ${m.basis}",
                rough = "${when (m.tone) { Tone.GOOD -> "일이 잘 풀리는 달이오. 이때도 안 하면 핑계가 없소. "; Tone.PLAIN -> ""; Tone.CARE -> "올해 힘든 달이오. 다 하려고 들지 마시오. " }}${rude(y, m)} ${Facts.harsh(tieText(m.ties, m.branchGod.relation))} ${YearMore.month(y.months.indexOf(m), m, true)}\n할 일: ${Facts.harsh(mg.todo)}")
        }

        fun three(l: List<YearMonthLuck>, last: List<String>, line: (YearMonthLuck) -> String) =
            l.mapIndexed { i, m -> "${i + 1}. ${m.name}. ${line(m)} ${last[i]}" }.joinToString("\n\n")
        val top = Section("가장 중요한 것 세 가지", three(y.best, listOf(
            "올해 일이 가장 잘 풀리는 때이니 제일 중요한 일을 이때 하세요.",
            "첫 번째 달에 못 끝낸 일은 이때 다시 해 보세요.",
            "새로 시작하기보다 하던 일을 끝내세요.",
        )) { m ->
            guest(y, m).month
        }, "좋은 달을 알려 줘도 쓰는 건 당신이오.", basis(y.best), three(y.best, listOf(
            "제일 급한 일을 이때 하시오. 미루면 다음 좋은 달까지 또 기다려야 하오.",
            "첫 번째에 못 했으면 이때 하시오. 핑계는 한 번만 통하오.",
            "새 일을 벌이지 마시오. 벌여 놓은 것부터 끝내시오.",
        )) { m -> rude(y, m) })
        val low = Section("가장 조심할 것 세 가지", three(y.worst, listOf(
            "올해 가장 지치기 쉬운 때이니 큰 계약은 다른 달로 옮기세요.",
            "답을 재촉받으면 하루만 미루고 다시 보세요.",
            "약속을 평소의 절반만 잡고 쉬는 날부터 달력에 적으세요.",
        )) { m ->
            "${tieText(m.ties, m.branchGod.relation)}"
        }, "조심하라 했는데 꼭 그달에 일을 벌이잖소.", basis(y.worst), three(y.worst, listOf(
            "이달에는 도장을 찍지 마시오. 한 달 늦게 찍어도 회사는 안 망하오.",
            "오늘 답하라고 하면 안 한다고 하시오. 급한 건 그쪽 사정이오.",
            "약속을 반으로 줄이시오. 다 나가면 끝에는 짜증만 내고 오오.",
        )) { m -> rude(y, m) })
        val first = y.months.first().start
        val before = Section("${first.monthValue}월 ${first.dayOfMonth}일 전에 해 둘 일 세 가지", listOf(
            "1. ${g.todo}",
            "2. ${names(y.moneyOut)}에 쓸 비상금 통장을 따로 만드세요.",
            "3. 달력의 ${y.best.first().name}에 '밀어붙이기', ${y.worst.first().name}에 '큰 결정 금지'라고 적어 두세요.",
        ).joinToString("\n"), "적기만 하고 안 할 거면 종이가 아깝소.", basis = "${y.year}년 입춘은 ${first.monthValue}월 ${first.dayOfMonth}일 ${first.hour}시 ${first.minute}분. 그 전까지는 ${Saju.yearPillar(y.year - 1).ko}년",
            rough = "1. ${Facts.harsh(g.todo)}\n2. ${names(y.moneyOut)}에 돈이 나가오. 다른 통장에 미리 빼 두시오. 있으면 다 쓰는 사람이잖소.\n3. 달력을 펴시오. ${y.best.first().name}에는 '하시오', ${y.worst.first().name}에는 '도장 금지'라고 적으시오.")

        val ordered = listOf(
            money.copy(rough = "${names(y.moneyIn)}에 들어온 돈이 ${names(y.moneyOut)}에 다 나가오. " + when (y.stemGod.relation) {
                Relation.PEER -> "사람 만나는 데 쓴 돈부터 줄이시오. 안 나간다고 끊어질 사이면 원래 그런 사이였소. "
                Relation.OUTPUT -> "재주를 공짜로 나눠 주고 있소. 친한 사람에게 먼저 가격을 말하시오. "
                Relation.WEALTH -> "돈 될 일이 보여서 이것저것 다 건드릴 것이오. 하나도 제대로 못 받고 바쁘기만 하오. "
                Relation.OFFICER -> "체면 때문에 쓰는 돈이 제일 크오. 못 낸다는 말을 연습하시오. "
                Relation.RESOURCE -> "알아보기만 하다 신청 날짜를 놓치오. 서류부터 내고 고민하시오. "
            } + "받을 돈이 있으면 ${y.moneyIn.first().name}에 날짜를 적어서 달라고 하시오. ${y.moneyOut.first().name}에는 할부로 아무것도 사지 마시오."),
            work.copy(rough = (if (y.moves) "올해는 자리가 바뀌오. 준비 안 하고 있다가 밀려나면 회사 탓을 할 것이오. 지금 이력서를 고치시오. " else "올해는 옮겨 봐야 조건이 비슷하오. 불만이 있으면 뒤에서 말하지 말고 한 일을 숫자로 적어 가시오. ") +
                "움직일 달은 ${y.workMove.name}이오. ${y.workCare.name}에는 화가 나도 그만둔다는 말을 하지 마시오. " + when (y.branchGod.relation) {
                    Relation.PEER -> "같이 한 일은 누가 했는지 꼭 적어 두시오. 안 적으면 당신이 안 한 일이 되오."
                    Relation.OUTPUT -> "맞는 말을 해도 회의 자리에서 하면 적이 생기오. 따로 가서 말하시오."
                    Relation.WEALTH -> "동시에 하는 일이 셋을 넘으면 셋 다 늦소. 지금 몇 개요?"
                    Relation.OFFICER -> "거절을 못 하니 일이 계속 쌓이오. 새 일을 받을 때 하나를 돌려주시오."
                    Relation.RESOURCE -> "준비 중이라는 말은 이제 그만하시오. 보여 줄 날짜를 상사에게 먼저 말하시오."
                }),
            love.copy(rough = "혼자라면 ${names(y.loveIn)}에 나가시오. 그때도 집에 있으면 연말에 또 외롭다고 할 것이오. " + when (y.branchGod.relation) {
                Relation.PEER -> "친구에게 소개해 달라고 말도 안 해 놓고 주변에 사람이 없다고 하오. "
                Relation.OUTPUT -> "취미 모임에 가서 취미만 하고 오지 마시오. 끝나고 밥이라도 같이 드시오. "
                Relation.WEALTH -> "겉모습과 조건에 또 혹하오. 약속 시간을 지키는지부터 보시오. "
                Relation.OFFICER -> "첫인상이 별로라고 한 번 만나고 끝내오. 두 번은 만나 보시오. "
                Relation.RESOURCE -> "외로울 때 잘해 주면 다 인연인 줄 아오. 안 외로운 날에도 보고 싶은지 보시오. "
            } + "\n\n만나는 사람이 있다면 " + (if (dayTie == null || dayTie.smooth) "편하다고 연락을 대충 하고 있소. 상대가 말을 안 할 뿐 다 알고 있소. " else "올해 크게 싸울 일이 있소. 이기려고 옛날 일까지 꺼내면 정말 헤어지오. ") +
                "${y.loveCare.name}에는 화난 채로 긴 메시지를 보내지 마시오."),
        )
        val peopleRough = people.copy(rough = when (helperRelation) {
            Relation.PEER -> "도와줄 사람은 당신과 처지가 비슷한 또래요. 그런데 비교하느라 도와 달라는 말을 못 하오. "
            Relation.OUTPUT -> "도와줄 사람은 당신보다 어리거나 가벼워 보이는 사람이오. 무시하다가 기회를 놓치오. "
            Relation.WEALTH -> "도와줄 사람은 듣기 싫은 돈 이야기를 하는 사람이오. 기분 나빠도 끝까지 들으시오. "
            Relation.OFFICER -> "도와줄 사람은 무서운 윗사람이오. 피해 다니지 말고 먼저 가서 물어보시오. "
            Relation.RESOURCE -> "도와줄 사람은 잔소리하는 어른이오. 듣기 싫다고 연락을 끊어서 손해 본 적이 있잖소. "
        } + "\n\n${joinAnimal}띠와 잘 맞고 ${clashAnimal}띠와는 답답할 수 있소. 그렇다고 띠를 핑계로 사람을 피하지는 마시오. 싸움의 절반은 당신 말투 때문이오.")
        return Reading(title, g.soft, g.sharp,
            listOf(person) + listOfNotNull(s.boundarySection()) + ordered + peopleRough + YearMore.sections(s, y) + top + low + before + monthly + YearMore.questions(y, s), months = y.months)
    }

    private val ANIMALS = listOf("쥐", "소", "호랑이", "토끼", "용", "뱀", "말", "양", "원숭이", "닭", "개", "돼지")
}

/** 쓰는 사람이 자기 AI에게 이어서 물을 때 보내는 질문지. 생년월일 대신 계산한 글자만 넣는다. */
object AiQuestion {
    fun text(s: Saju, now: LocalDate = LocalDate.now()): String {
        val y = YearLuck(s, YearLuck.target(now))
        val age = now.year - s.birth.date.year + 1
        return buildString {
            appendLine("너는 오래 상담한 사주 상담가야. 아래 사주로 ${y.year}년 ${y.pillar.ko}년 운세만 깊게 풀어 줘.")
            appendLine()
            appendLine("[이미 계산한 값. 다시 계산하지 말고 그대로 써]")
            listOf("년주" to s.year, "월주" to s.month, "일주" to s.day, "시주" to s.hour).forEach { (n, p) ->
                appendLine("$n: ${p?.let { "${it.ko}(${it.stemHanja}${it.branchHanja})" } ?: "모름. 시간이 필요한 풀이는 빼 줘"}")
            }
            appendLine("성별: ${if (s.birth.gender == Gender.MALE) "남성" else "여성"}")
            s.luck.lastOrNull { it.startAge <= age }?.let { appendLine("지금 대운: ${it.pillar.ko}") }
            appendLine("일간의 힘: ${if (s.strong) "강한 편" else "약한 편"}")
            appendLine("${y.year}년: ${y.pillar.stemHanja}=${y.stemGod.ko}, ${y.pillar.branchHanja}=${y.branchGod.ko}")
            appendLine("열두 달: " + y.months.joinToString(", ") { "${it.name} ${it.pillar.ko}(${it.start.monthValue}/${it.start.dayOfMonth}부터)" })
            appendLine()
            appendLine("[내가 채울 것]")
            appendLine("지금 하는 일: ")
            appendLine("요즘 제일 궁금한 것: ")
            appendLine()
            appendLine("[부탁]")
            appendLine("- 위 두 칸이 비어 있으면 풀이하기 전에 먼저 물어봐.")
            appendLine("- 돈, 일, 연애, 사람, 열두 달 순서로 상담하듯 자세히 써.")
            appendLine("- 결론마다 내 사주의 어떤 글자 때문인지 근거를 한 줄씩 붙여.")
            appendLine("- 누구에게나 맞는 말은 빼고, 좋은 점과 조심할 점을 같은 비중으로 써.")
            appendLine("- 쉬운 말로 쓰고, 사주 용어는 근거 줄에만 써.")
            append("- 병, 죽음, 사고, 이혼, 투자 종목은 단정하지 마.")
        }
    }
}

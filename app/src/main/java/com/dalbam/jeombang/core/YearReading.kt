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
        TenGod.BIGYEON to Guest("나와 꼭 닮은 동갑내기", "올해는 나 같은 놈이 하나 더 오오", "나란히 걸을 벗이 찾아오는 해요",
            "생각도 욕심도 나와 비슷해서 금방 말이 통해요. 같이 하자는 제안이 늘고, 혼자 미루던 일도 옆에서 뛰는 사람이 있으니 움직이게 돼요. 그런데 원하는 것까지 같아서 자리 하나, 몫 하나를 두고 나란히 서게 돼요. 친할수록 숫자와 역할을 먼저 말로 정해야 틀어지지 않아요.",
            "같은 것을 노리는 사람이 나타나요. 함께 하자는 말과 비교당하는 일이 같이 와요.", "나눌 몫을 글로 적어 두세요."),
        TenGod.GEOBJAE to Guest("판을 키우는 승부사 친구", "지갑 여는 소리를 듣고 오는 손님이오", "판을 키워 주는 친구가 찾아오는 해요",
            "배짱이 좋고 사람을 잘 끌고 다녀요. 혼자라면 못 했을 큰일을 해 보자고 부추기고, 실제로 문이 열리기도 해요. 대신 이 친구가 다녀가면 지갑이 가벼워져요. 밥값, 모임비, 빌려준 돈처럼 이름은 달라도 결국 사람 때문에 나가는 돈이에요.",
            "사람 때문에 돈 쓸 일이 생겨요. 거절하기 어려운 부탁이 들어오기 쉬워요.", "빌려줄 수 있는 한도를 미리 정하세요."),
        TenGod.SIKSIN to Guest("밥 잘 사 주는 느긋한 형", "편하다고 눌러앉으면 한 해가 다 가오", "재주를 밥으로 바꿔 줄 사람이 찾아오는 해요",
            "이 사람은 재촉하지 않아요. 내가 잘하는 것을 꾸준히 하게 두고, 그걸로 먹고살 길을 보여 줘요. 손에 익은 일, 만드는 일, 가르치는 일이 돈과 이름으로 이어지기 쉬워요. 다만 편안해서 급한 일도 내일로 미루게 돼요.",
            "손에 익은 일이 술술 풀려요. 만들어 둔 것을 찾는 사람이 생겨요.", "만들어 둔 것 하나를 밖에 내놓으세요."),
        TenGod.SANGGWAN to Guest("할 말 다 하는 재주꾼", "올해 그 입이 사고도 치고 돈도 버오", "말문을 틔워 주는 재주꾼이 찾아오는 해요",
            "눈치 보지 않고 할 말을 하게 만드는 사람이에요. 새 아이디어가 쏟아지고, 글이나 말, 발표로 눈에 띌 일이 많아져요. 그런데 이 사람은 윗사람과 규칙을 싫어해요. 맞는 말을 해 놓고도 말투 때문에 손해 보는 일이 생겨요.",
            "하고 싶은 말이 목까지 차올라요. 눈에 띄는 만큼 말꼬리도 잡혀요.", "보내기 전에 한 번 더 읽고 보내세요."),
        TenGod.PYEONJAE to Guest("큰돈 이야기를 들고 온 장사꾼", "크게 벌게 해 준다는 말부터 의심하시오", "기회를 한 보따리 들고 온 사람이 찾아오는 해요",
            "발이 넓고 손이 커요. 앉아 있을 틈 없이 여기저기 데리고 다니며 새 거래와 새 자리를 보여 줘요. 움직인 만큼 들어올 문이 넓어져요. 그런데 이 사람이 가져온 돈은 들어온 만큼 빨리 나가기도 해서, 잡은 것보다 남긴 것을 세어야 해요.",
            "뜻밖의 돈 이야기나 새 거래가 들어와요. 바깥으로 돌아다닐 일이 늘어요.", "들어온 돈의 일부를 그날 바로 떼어 두세요."),
        TenGod.JEONGJAE to Guest("장부를 꼼꼼히 쓰는 살림꾼", "한 방은 없소. 모은 만큼만 남소", "차곡차곡 쌓아 주는 살림꾼이 찾아오는 해요",
            "큰소리치지 않고 영수증부터 확인하는 사람이에요. 월급, 고정 거래처, 정해진 수입처럼 예상되는 돈을 단단하게 해 줘요. 일한 만큼 받는 해라서 계산이 맞아떨어져요. 대신 모험을 싫어해서, 무리하게 한 번에 불리려 하면 바로 제동을 걸어요.",
            "정해진 돈이 제때 들어와요. 살림과 계약서를 살펴볼 일이 생겨요.", "다달이 나가는 돈을 하나 줄이세요."),
        TenGod.PYEONGWAN to Guest("숨 돌릴 틈 안 주는 호랑이 선생", "올해는 봐주는 사람이 없소", "나를 단단하게 만들 선생이 찾아오는 해요",
            "말보다 숙제를 먼저 내미는 사람이에요. 급한 일, 어려운 책임, 센 상대가 갑자기 들이닥쳐요. 버텨 내면 남들이 못 하던 일을 하는 사람으로 이름이 나요. 다만 다 받아 내려 하면 몸과 마음이 먼저 지치니, 맡을 것과 돌려보낼 것을 처음부터 갈라야 해요.",
            "갑자기 떨어지는 일이 있어요. 까다로운 사람을 상대하게 돼요.", "못 하는 일은 날짜를 정해 거절하세요."),
        TenGod.JEONGGWAN to Guest("원칙대로 하는 반듯한 상사", "대충 넘긴 일에 도장 받으러 오오", "이름을 세워 줄 어른이 찾아오는 해요",
            "약속 시간과 서류를 중요하게 보는 사람이에요. 지킬 것을 지키면 자리와 직함, 합격처럼 남에게 보여 줄 수 있는 것을 줘요. 평판이 돈보다 먼저 움직이는 해예요. 반대로 대충 넘긴 약속이나 밀린 서류는 꼭 다시 꺼내서 물어봐요.",
            "평가받거나 정식으로 맡는 일이 생겨요. 서류와 약속이 중요해져요.", "밀린 서류나 신고를 끝내세요."),
        TenGod.PYEONIN to Guest("속을 알 수 없는 괴짜 스승", "생각만 하다 해 넘기기 딱 좋소", "남다른 눈을 길러 줄 스승이 찾아오는 해요",
            "남들이 안 보는 것을 가르쳐 주는 사람이에요. 낯선 공부, 특이한 기술, 혼자 파고드는 일에 눈이 떠져요. 전혀 다른 분야에서 답을 얻기도 해요. 그런데 이 사람과 오래 있으면 생각이 꼬리를 물어서, 시작도 전에 걱정으로 하루를 다 써요.",
            "혼자 생각할 일이 많아져요. 남다른 공부나 정보가 눈에 들어와요.", "고민 하나에 끝낼 날짜를 붙이세요."),
        TenGod.JEONGIN to Guest("말없이 챙겨 주는 어머니 같은 어른", "챙겨 줄 때 배우시오. 해마다 오지 않소", "든든한 어른이 찾아오는 해요",
            "밥은 먹었느냐고 먼저 묻는 사람이에요. 배움, 자격, 계약서, 집처럼 나를 지켜 주는 것들과 인연이 닿아요. 모르는 것을 물어보면 의외로 쉽게 길을 알려 줘요. 다만 편하게 기대다 보면 스스로 정하는 일을 자꾸 미루게 돼요.",
            "도와주겠다는 어른이나 배울 기회가 와요. 문서에 이름을 적을 일이 생겨요.", "도움받은 사람에게 먼저 연락하세요."),
    )

    /** 해의 지지(아래 글자): 손님의 속마음. */
    private val inside = mapOf(
        Relation.PEER to "겉모습 뒤의 속마음도 알아 둬야 해요. 이 손님은 속으로 나와 같은 자리를 바라봐요. 그래서 한 해 내내 '내 것과 네 것'을 가르는 일이 바닥에 깔려요.",
        Relation.OUTPUT to "겉모습 뒤의 속마음도 알아 둬야 해요. 이 손님은 속으로 내가 무언가를 꺼내 보이길 기다려요. 가만히 있으면 심심해하고, 보여 주면 움직여요.",
        Relation.WEALTH to "겉모습 뒤의 속마음도 알아 둬야 해요. 이 손님은 속으로 셈을 하고 있어요. 그래서 어떤 일이든 끝에 가면 돈과 결과 이야기로 이어져요.",
        Relation.OFFICER to "겉모습 뒤의 속마음도 알아 둬야 해요. 이 손님은 속으로 나를 시험해요. 웃으며 시작한 일도 뒤에는 책임과 약속이 따라와요.",
        Relation.RESOURCE to "겉모습 뒤의 속마음도 알아 둬야 해요. 이 손님은 속으로 나를 가르치고 싶어 해요. 서두르면 답답해하고, 물어보면 하나씩 풀어 줘요.",
    )

    private val seatWord = mapOf(
        Seat.DAY to "나와 가장 가까운 사람 사이", Seat.MONTH to "일터와 부모 형제 자리",
        Seat.YEAR to "집안 어른과 오래된 인연", Seat.HOUR to "앞날 계획과 아랫사람 자리",
    )
    private val tieWord = mapOf(
        Tie.CLASH to "에 바람이 불어요. 자리가 바뀌거나 미뤄 둔 결정이 한꺼번에 밀려와요.",
        Tie.PUNISH to "에서 말이 꼬여요. 좋은 뜻으로 한 말이 따지는 말로 들리기 쉬워요.",
        Tie.HARM to "에 서운함이 끼어요. 큰 다툼은 아니어도 작은 오해가 오래 남아요.",
        Tie.JOIN to "에 다리가 놓여요. 막힌 이야기가 풀리고, 먼저 손 내미는 쪽이 원하는 답을 얻어요.",
        Tie.HALF to "에서 힘이 모여요. 뜻이 맞는 사람과 한 가지를 같이 하기 좋아요.",
    )
    private val quiet = mapOf(
        Relation.PEER to "크게 부딪히는 자리는 없지만 사람을 만나는 자리가 잦아져요.",
        Relation.OUTPUT to "크게 부딪히는 자리는 없고, 내가 내놓은 말과 물건이 조용히 퍼져요.",
        Relation.WEALTH to "크게 부딪히는 자리는 없고, 값을 매기고 셈할 일이 생겨요.",
        Relation.OFFICER to "크게 부딪히는 자리는 없지만 지켜야 할 날짜가 늘어요.",
        Relation.RESOURCE to "크게 부딪히는 자리는 없고, 혼자 정리하고 배우는 시간이 생겨요.",
    )

    private fun tieText(ties: List<SeatTie>, else_: Relation): String =
        ties.firstOrNull()?.let { seatWord.getValue(it.seat) + tieWord.getValue(it.tie) } ?: quiet.getValue(else_)

    /** 천간은 열 달마다 돌아오므로 마지막 두 달은 지지 쪽 글자로 풀어 같은 말이 되풀이되지 않게 한다. */
    private fun guest(y: YearLuck, m: YearMonthLuck) = guests.getValue(if (y.months.indexOf(m) >= 10) m.branchGod else m.stemGod)

    /** 달의 판정과 말이 어긋나지 않게, 좋은 달의 부딪힘은 단서로, 조심할 달의 순한 자리는 숨 돌릴 곳으로 잇는다. */
    private fun turn(m: YearMonthLuck): String {
        val text = tieText(m.ties, m.branchGod.relation)
        val tie = m.ties.firstOrNull()?.tie
        return when {
            m.tone == Tone.GOOD && tie != null && !tie.smooth -> "다만 $text 그래도 얻는 쪽이 더 커요."
            m.tone == Tone.CARE && (tie == null || tie.smooth) -> "문제는 힘이에요. 다 받으면 지치니 절반만 맡으세요. $text"
            m.tone == Tone.CARE -> "그런데 힘이 달릴 때라 다 챙기기 어려워요. $text"
            else -> text
        }
    }

    private fun names(l: List<YearMonthLuck>) = l.joinToString("과 ") { it.name }
    private fun basis(l: List<YearMonthLuck>) = l.joinToString(" / ") { "${it.name} ${it.basis}" }

    fun read(s: Saju, concern: Concern, now: LocalDate = LocalDate.now()): Reading {
        val y = YearLuck(s, YearLuck.target(now))
        val g = guests.getValue(y.stemGod)
        val title = "${y.year}년 신년운세"
        val stem = Pillar.STEMS_KO[y.pillar.stem].toString()
        val branch = Pillar.BRANCHES_KO[y.pillar.branch].toString()
        val power = "${if (s.strong) "신강" else "신약"}(돕는 기운 ${(s.support * 100).toInt()}%)"
        val yearBasis = (listOf("일간 ${Pillar.STEMS_KO[s.day.stem]} 기준 ${stem.josa("은", "는")} ${y.stemGod.ko}, ${branch.josa("은", "는")} ${y.branchGod.ko}", power) + y.ties.map { it.basis }).joinToString(". ")

        val welcome = s.welcomes(y.stemGod.relation)
        val person = Section("${y.year}년은 ${g.name}", buildString {
            append(g.body).append("\n\n")
            append(inside.getValue(y.branchGod.relation)).append("\n\n")
            append(if (s.strong) "나는 타고난 힘이 센 편이라, " else "나는 힘을 밖에 많이 쓰는 편이라, ")
            append(if (welcome) "이 손님은 반가운 쪽이에요. 문을 열어 주고 먼저 말을 걸수록 얻는 게 많아요. " else "이 손님은 조금 벅찬 쪽이에요. 해 달라는 대로 다 맞추지 말고, 만나는 횟수와 몫을 내가 정해야 해요. ")
            append(tieText(y.ties, y.branchGod.relation))
        }, basis = yearBasis)

        val money = Section("돈", buildString {
            append("돈이 들어오기 쉬운 때는 ${names(y.moneyIn)}이에요. ")
            append(if (y.moneyIn.any { it.has(Relation.WEALTH) }) "값을 매기고 돈을 받는 기운이 드는 때라, 미뤄 둔 견적이나 연봉 이야기, 받을 돈 이야기를 여기에 맞춰 꺼내세요. " else "큰돈보다 다음 돈으로 이어질 일이 들어오는 때라, 새 거래처와 부수입의 씨앗을 심으세요. ")
            append("새기 쉬운 때는 ${names(y.moneyOut)}이에요. ")
            append(if (y.moneyOut.any { it.has(Relation.PEER) }) "사람을 따라 돈이 나가요. 모임, 선물, 빌려주는 돈의 한도를 그 전에 정해 두세요. " else "갑자기 바꾸거나 고칠 일로 돈이 나가요. 큰 물건은 이때를 피해 사고, 비상금을 먼저 채워 두세요. ")
            append("\n\n꼭 잡을 것은 ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "함께 버는 자리예요. 혼자 다 하는 것보다 나눠 맡고 몫을 적어 두는 편이 남는 게 커요. "
                Relation.OUTPUT -> "내 재주에 붙는 값이에요. 공짜로 해 주던 일 하나에 가격을 붙여 보세요. "
                Relation.WEALTH -> "눈앞에 온 거래예요. 여러 개를 벌이기보다 가장 확실한 하나를 끝까지 받아 내세요. "
                Relation.OFFICER -> "안정된 자리에서 나오는 돈이에요. 직함이나 정식 계약이 붙은 일을 먼저 고르세요. "
                Relation.RESOURCE -> "문서로 남는 돈이에요. 자격, 계약, 지원 제도처럼 서류로 받는 것을 챙기세요. "
            })
            append("조심할 것은 ")
            append(if (s.welcomes(Relation.WEALTH)) "자신감이에요. 감당할 힘이 있다고 믿고 한 번에 크게 걸기 쉬우니, 잃어도 되는 금액을 먼저 정하세요." else "욕심의 크기예요. 돈이 보여도 다 쥐려 하면 힘이 먼저 빠지니, 일을 줄여서라도 받을 것을 확실히 받는 편이 나아요.")
        }, "${y.moneyOut.first().name}엔 지갑을 두고 나가시오.", basis(y.moneyIn + y.moneyOut))

        val work = Section("일", buildString {
            if (y.moves) append("올해는 움직이는 쪽에 힘이 실려요. 있던 자리가 흔들리거나 역할이 바뀌는 일이 먼저 찾아와요. 떠밀려 나가기보다 내가 날짜를 정해 옮기는 편이 유리해요. ")
            else append("올해는 버티면서 자리를 굳히는 쪽에 힘이 실려요. 판이 크게 흔들리지 않으니, 지금 자리에서 조건을 바꾸는 협상이 새로 시작하는 것보다 얻는 게 많아요. ")
            append("움직인다면 ${y.workMove.name}이 가장 나아요. 지원, 면담, 계약, 새 일 시작을 이때로 맞추세요. ")
            append("${y.workCare.name}에는 큰 결정을 내리지 마세요. ${tieText(y.workCare.ties, y.workCare.branchGod.relation)} ")
            append("\n\n꼭 잡을 것은 ")
            append(when (y.branchGod.relation) {
                Relation.PEER -> "같이 일할 짝이에요. 나와 비슷한 사람보다 내가 못하는 것을 하는 사람을 고르세요. "
                Relation.OUTPUT -> "결과물을 보여 줄 기회예요. 말로 설명하지 말고 완성된 것 하나를 꺼내세요. "
                Relation.WEALTH -> "숫자로 보이는 성과예요. 올해 한 일을 금액이나 건수로 적어 두면 협상할 때 무기가 돼요. "
                Relation.OFFICER -> "이름이 붙는 책임이에요. 힘들어도 내 이름으로 끝낸 일 하나가 다음 자리를 불러와요. "
                Relation.RESOURCE -> "배움이에요. 회사 돈이나 지원으로 배울 수 있는 것을 먼저 신청하세요. "
            })
            append("조심할 것은 ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "공을 나누는 문제예요. 누가 무엇을 했는지 기록을 남기세요."
                Relation.OUTPUT -> "말투예요. 옳은 말도 회의 자리보다 따로 만난 자리에서 하세요."
                Relation.WEALTH -> "일의 개수예요. 동시에 세 가지를 넘기지 마세요."
                Relation.OFFICER -> "거절하지 못하는 버릇이에요. 새 일을 받으면 하던 일 하나를 넘기세요."
                Relation.RESOURCE -> "준비만 길어지는 것이에요. 완벽하지 않아도 보여 줄 날짜를 먼저 정하세요."
            })
        }, if (y.moves) "옮기고 싶은 것이오, 도망치고 싶은 것이오?" else "버티는 것과 미루는 것은 다르오.",
            "${if (y.moves) "일지나 월지가 ${branch.josa("과", "와")} 부딪힘" else "일지와 월지가 ${branch.josa("과", "와")} 부딪히지 않음"}. " + basis(listOf(y.workMove, y.workCare)))

        val dayTie = y.ties.firstOrNull { it.seat == Seat.DAY }?.tie
        val love = Section("연애", buildString {
            append("혼자라면 ${names(y.loveIn)}에 문이 열려요. ")
            append(when (y.stemGod.relation) {
                Relation.PEER -> "친구의 친구, 같은 모임에서 만난 사람처럼 이미 아는 테두리 안에서 시작되기 쉬워요. 다만 같은 사람을 좋아하는 경쟁자가 있을 수 있어요. "
                Relation.OUTPUT -> "내가 즐거워하는 자리에서 만나요. 취미나 배우는 곳에서 말이 먼저 트이는 사람을 눈여겨보세요. "
                Relation.WEALTH -> "밖으로 많이 다닐수록 만날 확률이 올라가요. 일하다 만난 사람이 사적인 연락으로 이어지기 쉬워요. "
                Relation.OFFICER -> "소개나 공식적인 자리에서 만나는 사람이 나아요. 처음에는 딱딱해 보여도 약속을 지키는 사람이에요. "
                Relation.RESOURCE -> "나를 챙겨 주는 사람이 다가와요. 두근거림보다 편안함으로 시작하는 인연이에요. "
            })
            append("\n\n만나는 사람이 있다면 ")
            append(when (dayTie) {
                Tie.CLASH -> "생활 방식을 바꾸는 이야기가 나와요. 사는 곳, 일, 거리 같은 문제를 피하지 말고 날짜를 잡아 이야기하세요. "
                Tie.PUNISH -> "맞는 말로 서로를 찌르기 쉬워요. 누가 옳은지 가리는 대신 무엇이 서운했는지만 말하세요. "
                Tie.HARM -> "작은 서운함이 쌓이기 쉬워요. 별일 아니라고 넘긴 것을 그 주 안에 꺼내세요. "
                Tie.JOIN -> "사이가 한 단계 깊어져요. 함께 살 계획이나 가족 인사처럼 미뤄 둔 이야기를 꺼내기 좋아요. "
                Tie.HALF -> "함께 하는 일이 사이를 붙여 줘요. 여행이나 공부처럼 둘만의 목표를 하나 만드세요. "
                null -> "큰 바람은 없지만 그만큼 무뎌지기 쉬워요. 매달 한 번은 새로운 곳에 같이 가세요. "
            })
            append("${y.loveCare.name}에는 중요한 말을 문자로 하지 말고 만나서 하세요. 이때는 같은 말도 차갑게 들려요.")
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
                Tone.GOOD -> "올해 안에서 손꼽히게 힘이 붙는 때예요. "
                Tone.PLAIN -> "크게 기울지 않는 때예요. "
                Tone.CARE -> "올해 안에서 힘이 많이 드는 때예요. "
            }
            val from = "${m.start.monthValue}월 ${m.start.dayOfMonth}일부터"
            Section("${if (m.start.year != y.year) "${m.start.year}년 " else ""}${m.name}, ${m.tone.label}",
                "$opening${mg.month} ${turn(m)}\n할 일: ${mg.todo}", basis = "$from ${m.basis}")
        }

        fun three(l: List<YearMonthLuck>, last: List<String>, line: (YearMonthLuck) -> String) =
            l.mapIndexed { i, m -> "${i + 1}. ${m.name}. ${line(m)} ${last[i]}" }.joinToString("\n\n")
        val top = Section("가장 중요한 것 세 가지", three(y.best, listOf(
            "올해 가장 힘이 실리는 때이니 제일 큰일을 여기에 두세요.",
            "첫 번째 달에 못 끝낸 일은 여기서 한 번 더 밀어 보세요.",
            "새로 벌이기보다 벌여 둔 일을 매듭짓는 데 쓰세요.",
        )) { m ->
            guest(y, m).month
        }, basis = basis(y.best))
        val low = Section("가장 조심할 것 세 가지", three(y.worst, listOf(
            "올해 가장 힘이 드는 때이니 큰 계약은 다른 달로 옮기세요.",
            "답을 재촉받으면 하루만 미루고 다시 보세요.",
            "약속을 평소의 절반만 잡고 쉬는 날부터 달력에 적으세요.",
        )) { m ->
            "${tieText(m.ties, m.branchGod.relation)}"
        }, basis = basis(y.worst))
        val first = y.months.first().start
        val before = Section("${first.monthValue}월 ${first.dayOfMonth}일 전에 해 둘 일 세 가지", listOf(
            "1. ${g.todo}",
            "2. ${names(y.moneyOut)}에 쓸 비상금 통장을 따로 만드세요.",
            "3. 달력의 ${y.best.first().name}에 '밀어붙이기', ${y.worst.first().name}에 '큰 결정 금지'라고 적어 두세요.",
        ).joinToString("\n"), basis = "${y.year}년 입춘은 ${first.monthValue}월 ${first.dayOfMonth}일 ${first.hour}시 ${first.minute}분. 그 전까지는 ${Saju.yearPillar(y.year - 1).ko}년")

        val topics = listOf(Concern.MONEY to money, Concern.WORK to work, Concern.LOVE to love)
        val ordered = topics.sortedBy { if (it.first == concern) 0 else 1 }.map { it.second }
        return Reading(title, g.soft, g.sharp,
            listOf(person) + listOfNotNull(s.boundarySection()) + ordered + people + top + low + before + monthly, months = y.months)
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

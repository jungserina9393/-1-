package com.dalbam.jeombang.core

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** 숫자로 딱 떨어지는 점. 난수를 쓰지 않고 사주 글자에 점수를 매겨 더한다. */
enum class Probe(val label: String, val about: String, val question: String) {
    FATE("진짜 인연", "진짜와 가짜가 언제 오나 가립니다", "진짜와 가짜를 가려 봅시다.\n언제 태어나셨소?"),
    CHARM("치명도", "홀리는 매력이 상위 몇 %인지 봅니다", "얼마나 홀리나 봅시다.\n언제 태어나셨소?"),
    SPIRIT("신기", "신기 있나 없나, 몇 퍼센트인지 봅니다", "신기가 있나 봅시다.\n언제 태어나셨소?"),
    REMAINING("남은 이성", "앞으로 만날 인연이 몇 명인지 셉니다", "몇 명 남았나 세어 봅시다.\n언제 태어나셨소?"),
    ROMANCE("연애운", "올해 연애운을 100점 만점으로 매깁니다", "올해 연애, 점수를 매기겠소.\n언제 태어나셨소?"),
}

/** @param reasons 점수가 붙은 까닭. 결과 화면에 그대로 보여 준다. */
data class Score(val value: Int, val reasons: List<String>, val peak: LuckPeriod? = null)

object Probes {
    const val DISCLAIMER = "과학적 증명 ㄴㄴ. 재미로 보는 수치"

    /** 삼합의 묶음(신자진 0, 사유축 1, 인오술 2, 해묘미 3)마다 정해진 글자. */
    private val peach = listOf(9, 6, 3, 0)
    private val canopy = listOf(4, 1, 10, 7)
    private fun trine(branch: Int) = branch.mod(4)

    private val gwimun = setOf(setOf(0, 9), setOf(1, 6), setOf(2, 7), setOf(3, 8), setOf(4, 11), setOf(5, 10))

    private fun marks(s: Saju, table: List<Int>) = setOf(table[trine(s.year.branch)], table[trine(s.day.branch)])
    internal fun peachMarks(s: Saju) = marks(s, peach)
    fun peachCount(s: Saju) = marks(s, peach).let { m -> s.pillars.count { it.branch in m } }
    fun canopyCount(s: Saju) = marks(s, canopy).let { m -> s.pillars.count { it.branch in m } }
    fun gwimunCount(s: Saju) = s.pillars.zipWithNext().count { (a, b) -> setOf(a.branch, b.branch) in gwimun }

    /** 전통 명리에서 이성으로 보는 글자: 남성은 재성, 여성은 관성. */
    internal fun partner(s: Saju) = if (s.birth.gender == Gender.MALE) Relation.WEALTH else Relation.OFFICER
    private fun joined(a: Int, b: Int) = (a + b) % 12 == 1

    private class Tally(var sum: Int) {
        val reasons = mutableListOf<String>()
        fun add(points: Int, reason: String) { if (points != 0) { sum += points; reasons += reason } }
    }

    fun spirit(s: Saju): Score = Tally(6).run {
        val c = canopyCount(s); val g = gwimunCount(s); val r = s.relationCount(Relation.RESOURCE)
        val gate = s.pillars.count { it.branch == 10 || it.branch == 11 }
        add(minOf(c, 2) * 13, "혼자 깊어지는 글자, 화개살 ${c}개")
        add(minOf(g, 2) * 22, "촉이 곤두서는 짝, 귀문관살 ${g}쌍")
        add(minOf(r, 3) * 6, "직감을 키우는 글자, 인성 ${r}개")
        add(minOf(gate, 2) * 9, "하늘 문이라 부르는 술과 해 ${gate}개")
        if (s.day.stem == 3 || s.day.stem == 9) add(9, "예민하게 타고난 일간 ${Pillar.STEMS_KO[s.day.stem]}")
        Score(sum.coerceIn(1, 99), reasons)
    }

    fun romance(s: Saju, now: LocalDate): Score = Tally(30).run {
        val year = Saju.yearPillar(Saju.sajuYear(now.atTime(LocalTime.NOON).atZone(ZoneId.of("Asia/Seoul")).toInstant()))
        val p = peachCount(s); val n = s.relationCount(partner(s))
        add(minOf(p, 2) * 11, "사람을 끄는 글자, 도화살 ${p}개")
        add(minOf(n, 3) * 7, "이성을 뜻하는 글자 ${n}개")
        if (s.relation(year.stemElement) == partner(s)) add(15, "올해 하늘 글자에 이성이 들어옴")
        if (s.relation(year.branchElement) == partner(s)) add(10, "올해 땅 글자에 이성이 들어옴")
        if (year.branch in marks(s, peach)) add(12, "올해가 도화의 해")
        if (joined(year.branch, s.day.branch)) add(13, "올해가 배우자 자리와 합을 이룸")
        if ((year.branch - s.day.branch).mod(12) == 6) add(-15, "올해가 배우자 자리와 부딪혀 감점")
        Score(sum.coerceIn(3, 99), reasons)
    }

    /** 지금부터 남은 대운(75세 전에 시작하는 것까지)을 훑어 인연 글자가 드는 만큼 센다. */
    fun remaining(s: Saju, now: LocalDate): Score {
        val age = now.year - s.birth.date.year + 1
        val left = s.luck.filter { it.startAge + 9 >= age && it.startAge < 75 }
        fun hits(l: LuckPeriod) = listOf(
            s.relation(l.pillar.stemElement) == partner(s), s.relation(l.pillar.branchElement) == partner(s),
            l.pillar.branch in marks(s, peach), joined(l.pillar.branch, s.day.branch),
        ).count { it }
        val natal = minOf(peachCount(s), 2)
        val reasons = buildList {
            add("남은 대운 ${left.size}개에 든 인연 글자 ${left.sumOf(::hits)}개")
            if (natal > 0) add("타고난 도화살 덕에 ${natal}명 더함")
        }
        val total = left.sumOf(::hits) + if (left.isEmpty()) 0 else natal
        return Score(maxOf(1, total), reasons, left.maxByOrNull(::hits)?.takeIf { hits(it) > 0 })
    }

    private class Line(val soft: String, val sharp: String, val sting: String, val body: String, val rough: String)

    private val spiritLines = listOf(
        Line("발 딛고 사는 현실파요", "신기는 없고 의심만 많소", "촉이 왔다던 그 느낌, 대개 배고픔이었소.", "보이는 것을 믿고 따져 보는 사람입니다. 느낌보다 기록이 잘 맞으니, 중요한 결정은 적어 놓고 고르세요.",
            "촉으로 산 복권, 촉으로 고른 사람, 다 틀렸소. 그런데도 느낌이 왔다는 말을 하오. 당신은 느낌 말고 후기를 읽으시오."),
        Line("가끔 촉이 스치는 사람이오", "촉은 있는데 꼭 지나고 나서 아오", "내 이럴 줄 알았다는 말, 왜 늘 끝나고 하오?", "느낌이 올 때가 있지만 스스로 무시하고 지나갑니다. 쎄했던 순간을 적어 두면 내 촉이 언제 맞는지 보입니다.",
            "쎄하다고 느끼고도 설마 하며 넘어갔소. 일이 터지고 나서 내 그럴 줄 알았다고 하오. 다음에는 터지기 전에 말하시오."),
        Line("촉이 제법 매서운 사람이오", "쎄한 사람 알아보고도 또 믿었소", "첫눈에 알았으면서 정 때문에 넘어갔소.", "사람과 분위기를 읽는 감이 좋습니다. 처음 느낀 불편함이 자주 맞으니, 설득당하기 전에 하루만 더 두고 보세요.",
            "첫날에 이미 아닌 줄 알았잖소. 그런데 잘해 준다고 또 믿어 줬소. 느낌이 틀린 게 아니라 당신이 무시한 것이오."),
        Line("남다른 직감을 타고났소", "점집을 갈 게 아니라 차려야겠소", "남의 속은 훤히 보면서 제 앞길만 못 보고 있소.", "사주에서 말하는 예민한 글자가 여럿 모였습니다. 남들보다 먼저 느끼는 만큼 쉽게 지치니, 혼자 조용히 쉬는 시간이 꼭 필요합니다.",
            "남의 연애 상담은 다 맞히면서 정작 내 연애는 매번 틀리오. 남의 기분을 읽느라 지쳐서 내 할 일은 못 하고 있소. 오늘은 남 걱정을 그만하시오."),
    )
    private val romanceLines = listOf(
        Line("올해는 나를 돌보는 해요", "올해 연애? 이불이나 덮으시오", "연락이 안 오는 게 아니라 연락할 사람이 없는 것이오.", "인연 글자가 조용한 해입니다. 억지로 나서기보다 새로운 모임에 하나 나가 두세요. 거기서 아는 사람이 늘면 내년에 소개받기 쉽습니다.",
            "올해 새로 저장한 연락처가 몇 개요? 집과 회사만 다니면서 왜 사람이 없냐고 하오. 이번 달에 모임 하나만 나가시오."),
        Line("천천히 가까워지는 해요", "올 듯 말 듯, 애만 태우는 해요", "읽씹인지 아닌지 세 번째 확인하고 있소.", "만날 기회는 있지만 가만히 있으면 사귀게 되지는 않습니다. 약속 날짜를 먼저 말하세요.",
            "좋아하는 티는 냈다고 하지만 상대는 모르오. 언제 한번 보자는 말만 세 번 했소. 날짜와 장소를 말하지 않으면 그대로 끝나오."),
        Line("만날 사람이 생기는 해요", "올해도 혼자면 그건 본인 탓이오", "신호는 왔소. 못 본 척한 것이지.", "인연 글자가 들어온 해입니다. 소개와 모임을 거절하지 말고, 마음에 드는 사람에게는 분명하게 표현하세요.",
            "소개해 준다는데 귀찮다고 거절했소. 상대가 먼저 연락했는데 하루 뒤에 답했소. 이래 놓고 인연이 없다고 하지 마시오."),
        Line("인기가 가장 많은 해요", "꼬이는 게 많으니 줄을 세우시오", "좋다는 사람 말고 나쁜 줄 아는 사람에게 또 끌리고 있소.", "사람을 끄는 힘이 가장 셀 때입니다. 많이 만나는 것보다 잘 고르는 것이 중요하니, 바라는 것 세 가지를 먼저 정해 두세요.",
            "연락 오는 사람은 많은데 꼭 나쁜 줄 아는 사람에게만 답하오. 잘해 주는 사람은 재미없다고 하오. 작년에도 그러다 울었잖소."),
    )
    private val remainingLines = listOf(
        Line("깊은 한 사람이 남았소", "몇 안 남았소. 까탈은 그만 부리시오", "이번에도 재다가 놓치면 정말 손해요.", "여러 명을 만나기보다 한 사람과 오래 만나는 사주입니다. 이미 곁에 있는 사람이 그 인연일 수 있습니다.",
            "키가 어떻고 말투가 어떻고 하다가 다 보냈소. 완벽한 사람은 안 오고, 와도 당신을 고른다는 보장은 없소. 지금 연락하는 사람에게 잘하시오."),
        Line("고를 만큼은 남았소", "남긴 남았는데 또 비슷한 사람이오", "헤어진 사람들을 나란히 세워 보시오. 다 닮았소.", "인연은 알맞게 이어집니다. 늘 만나던 유형 말고 다른 사람을 한 번 만나 보세요.",
            "처음에 끌리는 이유도 같고 헤어지는 이유도 같소. 상대 탓만 하기에는 고른 사람이 늘 당신이오. 이번에는 끌리지 않는 사람을 만나 보시오."),
        Line("만날 사람이 아직 많소", "많이도 남았소. 문제는 보는 눈이오", "괜찮은 사람은 심심하다며 다 돌려보냈소.", "인연 글자가 여러 번 들어옵니다. 숫자가 많다고 급할 것 없으니, 한 사람을 제대로 알아 가는 시간을 가지세요.",
            "또 누가 오겠지 하며 지금 사람에게 대충 하고 있소. 많이 만난다고 보는 눈이 좋아지지는 않았소. 한 명이라도 석 달은 제대로 만나시오."),
    )

    fun read(probe: Probe, s: Saju, now: LocalDate = LocalDate.now()): Reading {
        if (probe == Probe.CHARM) return Charm.read(s, now)
        if (probe == Probe.FATE) return Fates.read(s, now)
        val (score, line) = when (probe) {
            Probe.SPIRIT -> spirit(s).let { it to spiritLines[tier(it.value, 25, 45, 65)] }
            Probe.ROMANCE -> romance(s, now).let { it to romanceLines[tier(it.value, 42, 58, 75)] }
            else -> remaining(s, now).let { it to remainingLines[tier(it.value, 3, 5)] }
        }
        val figure = when (probe) {
            Probe.SPIRIT -> "${score.value}%"
            Probe.ROMANCE -> "${score.value}점"
            else -> "${score.value}명"
        }
        val sections = buildList {
            add(Section("점쟁이의 풀이", line.body, line.sting, rough = line.rough))
            addAll(when (probe) {
                Probe.SPIRIT -> SpiritMore.sections(s, score.value, now) + ExtraSpirit.spirit(s, now)
                Probe.ROMANCE -> RomanceMore.sections(s, now) + ExtraSpirit.romance(s, now)
                else -> RemainMore.sections(s, score.value, now) + ExtraPeople.remain(s) + ExtraShort.remain(s)
            })
            if (probe != Probe.REMAINING) score.peak?.let {
                add(Section("가장 붐비는 때", "세는나이 ${it.startAge}세부터 ${it.startAge + 9}세까지, ${it.pillar.ko} 대운에 인연 글자가 가장 많이 듭니다."))
            }
            add(Section("이 수치가 나온 까닭",
                score.reasons.ifEmpty { listOf("점수가 붙는 글자가 없어 기본 점수만 나왔습니다") }.joinToString("\n") +
                    if (s.hour == null) "\n태어난 시각을 몰라 여섯 글자로만 셈했습니다" else ""))
        }
        return Reading(probe.label, line.soft, line.sharp, sections, figure)
    }

    private fun tier(v: Int, vararg cuts: Int) = cuts.count { v >= it }
}

package com.dalbam.jeombang.core

/** 항목 하나. 줄마다 "독한 한마디|살살 본문|독한 본문"이고 {p}는 남자 또는 여자로 바뀐다. */
internal class Block(val title: String, private vararg val rows: String) {
    val size get() = rows.size

    fun at(i: Int, basis: String?, p: String = ""): Section {
        val (sting, soft, rough) = rows[i].split("|").map { it.replace("{p}", p) }
        return Section(title.replace("{p}", p), soft, sting, basis, if (rough.startsWith("~")) rough.drop(1) else Facts.of(soft) + rough)
    }

    fun at(r: Relation, basis: String?, p: String = "") = at(r.ordinal, basis, p)
    fun at(e: Element, basis: String?, p: String = "") = at(e.ordinal, basis, p)
}

/** 독한 글에도 알맹이가 있도록 살살 본문의 앞 문장을 점쟁이 말투로 옮겨 앞에 붙인다. */
internal object Facts {
    /** "이다"가 아니라 "-이다"로 끝나는 동사 */
    private val verbs = listOf("보입", "쌓입", "모입", "움직입", "섞입", "줄입", "쓰입", "들입", "높입", "붙입", "밀입")

    fun plain(line: String): String? {
        if (!line.endsWith("니다")) return null
        val head = line.dropLast(2)
        val c = head.last(); val stem = head.dropLast(1)
        return when {
            c == '습' -> stem + "소"
            c == '입' && verbs.none { head.endsWith(it) } -> stem + if ((stem.last() - '가') % 28 == 0) "요" else "이오"
            (c - '가') % 28 == 17 -> stem + (c - 17) + "오"
            else -> null
        }
    }

    /** 제자리에서 바뀌는 해요체 말끝 */
    private val swaps = listOf("늘어요" to "늘어나오", "줄어요" to "줄어드오", "알아봐요" to "알아보오", "이에요" to "이오", "예요" to "요", "세요" to "시오", "해요" to "하오", "돼요" to "되오", "져요" to "지오",
        "겨요" to "기오", "려요" to "리오", "여요" to "이오", "쳐요" to "치오", "와요" to "오오", "봐요" to "보오", "나요" to "나오", "가요" to "가오", "써요" to "쓰오", "커요" to "크오", "줘요" to "주오",
        "퍼요" to "프오", "뻐요" to "쁘오", "춰요" to "추오", "둬요" to "두오", "눠요" to "누오", "배워요" to "배우오", "키워요" to "키우오", "싸워요" to "싸우오", "채워요" to "채우오", "내요" to "내오", "퉈요" to "투오", "꿔요" to "꾸오", "껴요" to "끼오", "몰라요" to "모르오", "달라요" to "다르오", "빨라요" to "빠르오", "골라요" to "고르오", "올라요" to "오르오", "불러요" to "부르오", "흘러요" to "흐르오")

    /** 해요체와 합니다체 한 문장을 하오체로. 규칙에 없으면 null */
    fun blunt(line: String): String? {
        plain(line)?.let { return it }
        if (!line.endsWith("요")) return null
        swaps.firstOrNull { line.endsWith(it.first) }?.let { return line.removeSuffix(it.first) + it.second }
        val stem = line.dropLast(2); if (stem.isEmpty() || stem.last() !in '가'..'힣') return null
        val last = stem.last(); val tail = (last - '가') % 28
        return when (line[line.length - 2]) {
            '워' -> if (tail == 0) stem.dropLast(1) + (last + 17) + "소" else null
            '어', '아' -> if (tail == 8) stem.dropLast(1) + (last - 8) + "오" else if (tail != 0) stem + "소" else null
            else -> null
        }
    }

    /** 살살 쓴 글 전체를 하오체로 */
    fun harsh(text: String) = text.split("\n").joinToString("\n") { row ->
        row.split(". ").joinToString(". ") { s -> val dot = s.endsWith("."); val x = s.removeSuffix("."); (blunt(x) ?: x) + if (dot) "." else "" }
    }

    fun of(soft: String): String {
        if ("\n" in soft) return ""
        val said = soft.split(". ").map { it.removeSuffix(".") }.take(3).takeWhile { !it.endsWith("세요") }.mapNotNull(::blunt)
        return said.joinToString("") { "$it. " }
    }
}

/** 여러 점에서 함께 쓰는 자리 읽기. 근거 줄도 같이 만든다. */
internal class Seats(val s: Saju) {
    val partnerWord = if (s.birth.gender == Gender.FEMALE) "남자" else "여자"
    val year = s.relation(s.year.stemElement)
    val month = s.relation(s.month.stemElement)
    val yearLand = TenGod.ofBranch(s.day.stem, s.year.branch).relation
    val monthLand = TenGod.ofBranch(s.day.stem, s.month.branch).relation
    val dayLand = TenGod.ofBranch(s.day.stem, s.day.branch).relation
    val most = SajuReading.dominant(s)

    private fun stem(name: String, p: Pillar) = "$name ${Pillar.STEMS_KO[p.stem].toString().josa("은", "는")} 나에게 ${TenGod.ofStem(s.day.stem, p.stem).ko}"
    private fun land(name: String, p: Pillar) = "$name ${Pillar.BRANCHES_KO[p.branch].toString().josa("은", "는")} 나에게 ${TenGod.ofBranch(s.day.stem, p.branch).ko}"
    val self = "일간 ${Pillar.STEMS_KO[s.day.stem]}(${s.day.stemHanja}), ${s.self.ko} 기운"
    val yearBasis = stem("년간", s.year)
    val monthBasis = stem("월간", s.month)
    val yearLandBasis = land("년지", s.year)
    val monthLandBasis = land("월지", s.month)
    val dayLandBasis = land("일지", s.day)
    val mostBasis = "가장 많은 글자 ${most.ko}"
    val helpBasis = "사주에 필요한 ${s.helper.ko} 기운"

    companion object {
        val ANIMALS = listOf("쥐띠", "소띠", "호랑이띠", "토끼띠", "용띠", "뱀띠", "말띠", "양띠", "원숭이띠", "닭띠", "개띠", "돼지띠")

        /** 오늘 뒤로 오는 열두 달 */
        fun ahead(s: Saju, now: java.time.LocalDate): List<YearMonthLuck> {
            val target = YearLuck.target(now)
            return (target - 1..target + 1).flatMap { YearLuck(s, it).months }.filter { it.start > now.atStartOfDay() }.take(12)
        }

        fun label(m: YearMonthLuck, now: java.time.LocalDate) = (if (m.start.year != now.year) "${m.start.year}년 " else "") + m.name
    }
}

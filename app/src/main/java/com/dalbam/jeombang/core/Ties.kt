package com.dalbam.jeombang.core

/** 받침에 맞는 조사를 붙인다. "으로/로"는 ㄹ받침도 "로". */
fun String.josa(withFinal: String, without: String): String {
    val final = (last { it in '가'..'힣' } - '가') % 28
    return this + if (final == 0 || (withFinal == "으로" && final == 8)) without else withFinal
}

/** 십성. 순서는 관계 순서 × (음양이 같음, 다름). */
enum class TenGod(val ko: String) {
    BIGYEON("비견"), GEOBJAE("겁재"), SIKSIN("식신"), SANGGWAN("상관"), PYEONJAE("편재"),
    JEONGJAE("정재"), PYEONGWAN("편관"), JEONGGWAN("정관"), PYEONIN("편인"), JEONGIN("정인");

    val relation get() = Relation.entries[ordinal / 2]

    companion object {
        /** 지지의 본기(가장 센 천간). 자축인묘진사오미신유술해 순서. */
        private val main = listOf(9, 5, 0, 1, 4, 2, 3, 5, 6, 7, 4, 8)

        fun ofStem(self: Int, other: Int): TenGod {
            val relation = (other / 2 - self / 2).mod(5)
            return entries[relation * 2 + if (self % 2 == other % 2) 0 else 1]
        }

        fun ofBranch(self: Int, branch: Int) = ofStem(self, main[branch])
    }
}

/** 두 지지 사이의 관계. 앞에 있는 것일수록 세게 본다. */
enum class Tie(val ko: String) {
    CLASH("충"), PUNISH("형"), HARM("해"), JOIN("합"), HALF("반합");

    val smooth get() = this == JOIN || this == HALF

    companion object {
        private val punish = setOf(setOf(2, 5), setOf(5, 8), setOf(1, 10), setOf(10, 7), setOf(0, 3), setOf(4), setOf(6), setOf(9), setOf(11))
        private val harm = setOf(setOf(0, 7), setOf(1, 6), setOf(2, 5), setOf(3, 4), setOf(8, 11), setOf(9, 10))

        fun of(a: Int, b: Int): Tie? = when {
            (a - b).mod(12) == 6 -> CLASH
            setOf(a, b) in punish -> PUNISH
            setOf(a, b) in harm -> HARM
            (a + b) % 12 == 1 -> JOIN
            // 삼합 가운데 왕지(자오묘유)가 낀 짝만 반합으로 본다.
            a != b && a % 4 == b % 4 && (a % 3 == 0 || b % 3 == 0) -> HALF
            else -> null
        }
    }
}

enum class Seat(val ko: String) { YEAR("년지"), MONTH("월지"), DAY("일지"), HOUR("시지") }

data class SeatTie(val seat: Seat, val tie: Tie, val mine: Int, val other: Int) {
    val basis get() = "내 ${seat.ko} ${Pillar.BRANCHES_KO[mine].toString().josa("과", "와")} ${Pillar.BRANCHES_KO[mine]}${Pillar.BRANCHES_KO[other]}${tie.ko}"
}

fun Saju.ties(branch: Int): List<SeatTie> =
    listOf(Seat.DAY to day, Seat.MONTH to month, Seat.YEAR to year, Seat.HOUR to hour)
        .mapNotNull { (seat, p) -> p?.let { Tie.of(it.branch, branch)?.let { t -> SeatTie(seat, t, it.branch, branch) } } }
        .sortedBy { it.tie.ordinal * 4 + if (it.seat == Seat.DAY) 0 else 1 }

/** 강하면 덜어 내는 쪽, 약하면 돕는 쪽이 반갑다. */
fun Saju.welcomes(r: Relation) = (r == Relation.PEER || r == Relation.RESOURCE) != strong

/** 태어난 시각이 40분만 어긋나도 글자가 바뀌면 그 다른 여덟 글자들. */
fun Saju.nearby(): List<Saju> {
    val time = birth.time ?: return emptyList()
    val at = birth.date.atTime(time)
    return listOf(-40L, 40L).map { at.plusMinutes(it) }
        .map { Saju.of(birth.copy(date = it.toLocalDate(), time = it.toLocalTime())) }
        .filter { it.pillars != pillars }.distinctBy { it.pillars }
}

fun Saju.boundarySection(): Section? {
    val others = nearby().ifEmpty { return null }
    val text = others.joinToString(", 또는 ") { o ->
        listOf("년" to (year to o.year), "월" to (month to o.month), "일" to (day to o.day), "시" to (hour!! to o.hour!!))
            .filter { it.second.first != it.second.second }.joinToString(", ") { (n, p) -> "${n}주가 ${p.first.ko} 대신 ${p.second.ko}" }
    }
    return Section("태어난 시각이 경계에 있어요",
        "글자가 바뀌는 경계에서 40분 안쪽에 태어났어요. 적은 시각이 조금만 달라도 ${text.josa("으로", "로")} 바뀔 수 있어요. 풀이가 영 안 맞는다 싶으면 시각을 다시 확인해 보세요.",
        basis = "지금은 ${pillars.joinToString(" ") { it.ko }} 기준")
}

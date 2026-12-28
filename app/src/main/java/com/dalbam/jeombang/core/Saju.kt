package com.dalbam.jeombang.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.JulianFields
import kotlin.math.floor
import kotlin.math.roundToInt

enum class Element(val ko: String, val hanja: String) {
    WOOD("나무", "木"), FIRE("불", "火"), EARTH("흙", "土"), METAL("쇠", "金"), WATER("물", "水");

    val generates get() = entries[(ordinal + 1) % 5]
    val controls get() = entries[(ordinal + 2) % 5]
    val generatedBy get() = entries[(ordinal + 4) % 5]
}

/** 일간을 기준으로 본 다섯 관계. */
enum class Relation(val ko: String) { PEER("비겁"), OUTPUT("식상"), WEALTH("재성"), OFFICER("관성"), RESOURCE("인성") }

enum class Gender { MALE, FEMALE }

data class Pillar(val stem: Int, val branch: Int) {
    val stemElement get() = Element.entries[stem / 2]
    val branchElement get() = BRANCH_ELEMENTS[branch]
    val ko get() = "${STEMS_KO[stem]}${BRANCHES_KO[branch]}"
    val stemHanja get() = STEMS[stem].toString()
    val branchHanja get() = BRANCHES[branch].toString()

    fun plus(n: Int) = Pillar((stem + n).mod(10), (branch + n).mod(12))

    companion object {
        const val STEMS = "甲乙丙丁戊己庚辛壬癸"
        const val BRANCHES = "子丑寅卯辰巳午未申酉戌亥"
        const val STEMS_KO = "갑을병정무기경신임계"
        const val BRANCHES_KO = "자축인묘진사오미신유술해"
        private val BRANCH_ELEMENTS = with(Element.EARTH) {
            listOf(Element.WATER, this, Element.WOOD, Element.WOOD, this, Element.FIRE, Element.FIRE, this,
                Element.METAL, Element.METAL, this, Element.WATER)
        }

        fun ofCycle(n: Int) = Pillar(n.mod(10), n.mod(12))
    }
}

data class Birth(val date: LocalDate, val time: LocalTime?, val gender: Gender)

data class LuckPeriod(val startAge: Int, val pillar: Pillar)

data class Saju(
    val birth: Birth,
    val year: Pillar,
    val month: Pillar,
    val day: Pillar,
    val hour: Pillar?,
    val luck: List<LuckPeriod>,
) {
    val pillars get() = listOfNotNull(year, month, day, hour)
    val self get() = day.stemElement

    fun relation(e: Element) = Relation.entries[(e.ordinal - self.ordinal).mod(5)]

    /** 여덟(시간을 모르면 여섯) 글자의 오행 개수. */
    val counts: Map<Element, Int> by lazy {
        val all = pillars.flatMap { listOf(it.stemElement, it.branchElement) }
        Element.entries.associateWith { e -> all.count { it == e } }
    }

    /** 태어난 달(월지)을 세 배로 친, 일간을 돕는 기운의 비율. 일간 자신은 뺀다. */
    val support: Double by lazy {
        var helped = 0
        var total = 0
        fun add(e: Element, w: Int) {
            total += w
            if (e == self || e == self.generatedBy) helped += w
        }
        pillars.forEach { p ->
            if (p !== day) add(p.stemElement, 1)
            add(p.branchElement, if (p === month) 3 else 1)
        }
        helped.toDouble() / total
    }
    val strong get() = support >= 0.5

    /** 균형을 맞춰 줄 오행: 강하면 덜어 낼 쪽, 약하면 도울 쪽에서 더 부족한 것. */
    val helper: Element by lazy {
        val pool = if (strong) listOf(self.generates, self.controls, self.controls.generates)
        else listOf(self.generatedBy, self)
        pool.minBy { counts.getValue(it) }
    }

    fun relationCount(r: Relation) = Element.entries.filter { relation(it) == r }.sumOf { counts.getValue(it) }

    companion object {
        private val SEOUL = ZoneId.of("Asia/Seoul")

        /** 동경 127.5도 평균태양시. 표준시가 바뀐 해와 서머타임은 시간대 자료가 알아서 처리한다. */
        private val SOLAR = ZoneOffset.ofHoursMinutes(8, 30)

        fun yearPillar(year: Int) = Pillar.ofCycle(year - 4)

        fun dayPillar(date: LocalDate) = Pillar.ofCycle((date.getLong(JulianFields.JULIAN_DAY) + 49).mod(60L).toInt())

        /** 절기 기준 사주 연도. 입춘 전이면 지난해다. */
        fun sajuYear(t: Instant): Int {
            val date = t.atZone(SEOUL)
            return if (date.monthValue <= 2 && monthIndex(t) >= 10) date.year - 1 else date.year
        }

        /** 0 = 인월(입춘부터). */
        private fun monthIndex(t: Instant) = floor((SolarTerms.longitude(t) - 315).mod(360.0) / 30).toInt()

        fun of(birth: Birth): Saju {
            val instant = LocalDateTime.of(birth.date, birth.time ?: LocalTime.NOON).atZone(SEOUL).toInstant()
            val year = yearPillar(sajuYear(instant))
            val mi = monthIndex(instant)
            val month = Pillar((year.stem % 5 * 2 + 2 + mi) % 10, (mi + 2) % 12)

            val solar = instant.atOffset(SOLAR).toLocalDateTime()
            // 자시(태양시 23시)부터 다음 날 일주로 본다.
            val date = if (birth.time != null && solar.hour >= 23) solar.toLocalDate().plusDays(1) else
                if (birth.time == null) birth.date else solar.toLocalDate()
            val day = dayPillar(date)
            val hour = birth.time?.let {
                val branch = (solar.hour + 1) / 2 % 12
                Pillar((day.stem % 5 * 2 + branch) % 10, branch)
            }

            val forward = (year.stem % 2 == 0) == (birth.gender == Gender.MALE)
            val start = (SolarTerms.daysToJeol(instant, forward) / 3).roundToInt().coerceIn(1, 10)
            val luck = (0 until 8).map { i ->
                LuckPeriod(start + i * 10, month.plus(if (forward) i + 1 else -(i + 1)))
            }
            return Saju(birth, year, month, day, hour, luck)
        }
    }
}

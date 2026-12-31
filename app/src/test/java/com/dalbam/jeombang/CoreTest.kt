package com.dalbam.jeombang

import com.dalbam.jeombang.core.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class CoreTest {
    private fun saju(date: String, time: String?, g: Gender = Gender.MALE) =
        Saju.of(Birth(LocalDate.parse(date), time?.let(LocalTime::parse), g))

    /** terms.csv는 PyEphem(VSOP87)으로 따로 계산한 값. */
    @Test fun solarTermsMatchEphemeris() {
        val lines = javaClass.getResource("/terms.csv")!!.readText().trim().lines()
        assertEquals(48, lines.size)
        lines.forEach { line ->
            val (deg, at) = line.split(",")
            val expected = Instant.parse(at)
            val got = SolarTerms.crossing(deg.toDouble(), expected.plusSeconds(86400 * 3))
            val gap = Duration.between(expected, got).abs().seconds
            assertTrue("$line 차이 ${gap}초", gap < 120)
        }
    }

    @Test fun lunarNewYears() {
        mapOf(1984 to "1984-02-02", 1985 to "1985-02-20", 1997 to "1997-02-08", 2000 to "2000-02-05", 2023 to "2023-01-22",
            2024 to "2024-02-10", 2025 to "2025-01-29", 2026 to "2026-02-17", 2027 to "2027-02-07").forEach { (y, d) ->
            assertEquals(LocalDate.parse(d), LunarCalendar.toSolar(y, 1, 1, false))
        }
        assertEquals(LocalDate.parse("2023-03-22"), LunarCalendar.toSolar(2023, 2, 1, true))
        assertNull(LunarCalendar.toSolar(2024, 2, 1, true))
        assertNull(LunarCalendar.toSolar(1899, 1, 1, false))
    }

    @Test fun knownPillars() {
        val s = saju("2000-01-01", "12:00")
        assertEquals("기묘 병자 무오 무오", s.pillars.joinToString(" ") { it.ko })
        assertEquals("갑자", Saju.yearPillar(1984).ko)
        assertEquals("병오", Saju.yearPillar(2026).ko)
    }

    @Test fun yearAndMonthTurnAtIpchun() {
        // 2024년 입춘 2월 4일 17:27 KST
        val before = saju("2024-02-04", "17:20")
        val after = saju("2024-02-04", "17:35")
        assertEquals("계묘 을축", "${before.year.ko} ${before.month.ko}")
        assertEquals("갑진 병인", "${after.year.ko} ${after.month.ko}")
    }

    @Test fun hourUsesKoreanSolarTime() {
        assertEquals("오", saju("2000-01-01", "11:31").hour!!.ko.drop(1))
        assertEquals("사", saju("2000-01-01", "11:29").hour!!.ko.drop(1))
        // 서머타임(1988년)에는 한 시간이 더 밀린다.
        assertEquals("사", saju("1988-07-01", "12:20").hour!!.ko.drop(1))
        // 자시부터 다음 날
        assertEquals(saju("2000-01-02", "12:00").day, saju("2000-01-01", "23:40").day)
        assertEquals(saju("2000-01-01", "12:00").day, saju("2000-01-01", "23:20").day)
        assertEquals(saju("2000-01-02", "12:00").day, saju("2000-01-02", "00:10").day)
        assertNull(saju("2000-01-01", null).hour)
    }

    @Test fun luckDirection() {
        val m = saju("1984-06-15", "10:00", Gender.MALE)
        val f = saju("1984-06-15", "10:00", Gender.FEMALE)
        assertEquals(m.month.plus(1), m.luck[0].pillar)
        assertEquals(f.month.plus(-1), f.luck[0].pillar)
        assertTrue(m.luck[0].startAge + f.luck[0].startAge in 9..12)
    }

    /** 1900~2049년 아무 날이나 계산이 되고, 빈 풀이가 없다. */
    @Test fun everyBirthReads() {
        var d = LocalDate.of(1900, 1, 31)
        var i = 0
        while (d.year < 2050) {
            val s = Saju.of(Birth(d, if (i % 5 == 0) null else LocalTime.of(i % 24, i * 7 % 60), Gender.entries[i % 2]))
            assertEquals(s.pillars.size * 2, s.counts.values.sum())
            s.pillars.forEach { assertEquals(it.stem % 2, it.branch % 2) }
            Concern.entries.forEach { c ->
                val r = SajuReading.read(s, c, LocalDate.of(2026, 12, 28))
                assertEquals((if (c == Concern.OVERALL) 21 else 18) + if (s.nearby().isEmpty()) 0 else 1, r.sections.size)
                assertTrue(r.sections.all { it.body.isNotBlank() })
            }
            d = d.plusDays(37); i++
        }
    }

    @Test fun palmAndFaceRead() {
        PalmLine.entries.forEach { assertTrue(PalmReading.choices(it).size >= 3) }
        val picks = PalmLine.entries.associateWith { PalmReading.choices(it).first() }
        assertEquals(16, PalmReading.read(picks).sections.size)
        assertEquals("감정선으로 본 연애", PalmReading.read(picks).sections[1].title)
    }

    /** 값이 한곳에 몰리지 않고 네 단계가 모두 나온다. 같은 사주는 늘 같은 값이다. */
    @Test fun probeScoresSpread() {
        val now = LocalDate.of(2026, 12, 28)
        val people = (0 until 4000).map { i ->
            Saju.of(Birth(LocalDate.of(1965, 1, 1).plusDays(i * 4L), LocalTime.of(i * 5 % 24, 15), Gender.entries[i % 2]))
        }
        fun check(name: String, values: List<Int>, range: IntRange, cuts: List<Int>) {
            assertTrue(values.all { it in range })
            val share = (0..cuts.size).map { t -> values.count { v -> cuts.count { v >= it } == t } * 100 / values.size }
            println("PROBE $name ${values.min()}~${values.max()} 단계별 비율 $share")
            assertTrue("$name $share", share.all { it in 7..50 })
        }
        check("신기", people.map { Probes.spirit(it).value }, 1..99, listOf(25, 45, 65))
        check("연애운", people.map { Probes.romance(it, now).value }, 3..99, listOf(42, 58, 75))
        check("남은 이성", people.map { Probes.remaining(it, now).value }, 1..20, listOf(3, 5))
        assertEquals(Probes.read(Probe.SPIRIT, people[7], now), Probes.read(Probe.SPIRIT, people[7], now))
        assertEquals(1, Probes.remaining(saju("1930-01-10", null), now).value)
    }

    /** 진짜 인연은 앞날의 좋거나 무난한 달, 신년운세의 연애 달과 같은 판정. 가짜와 겹치지 않는다. */
    @Test fun fateMonths() {
        val heads = mutableMapOf<String, Int>()
        listOf(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 20), LocalDate.of(2027, 6, 15), LocalDate.of(2027, 10, 31)).forEach { now ->
            (0 until 400).forEach { i ->
                val s = Saju.of(Birth(LocalDate.of(1965, 1, 1).plusDays(i * 41L), if (i % 5 == 0) null else LocalTime.of(i * 5 % 24, 15), Gender.entries[i % 2]))
                val f = Fates.of(s, now)
                assertTrue(f.real.start.toLocalDate() > now && f.real.tone != Tone.CARE)
                assertTrue(f.fake.start != f.real.start && f.fake.tone != Tone.GOOD)
                assertTrue(f.real.start in (0..1).flatMap { YearLuck(s, YearLuck.target(now) + it).loveIn }.map { it.start })
                val r = Probes.read(Probe.FATE, s, now)
                r.sections.forEach { sec -> TenGod.entries.forEach { assertTrue(it.ko !in sec.body) } }
                if (now.year == 2026) r.sections.take(2).forEach { heads.merge(it.title.substringBefore(",") + it.title.substringAfter("쯤"), 1, Int::plus) }
                if (now.year == 2026) heads.merge(if (f.fakeMet) "met" else "later", 1, Int::plus)
            }
        }
        println("FATE $heads")
        assertTrue(heads.toString(), heads.size >= 12 && heads.values.all { it < 300 })
    }

    @Test fun namesFitTheSaju() {
        assertEquals(listOf(Element.WOOD, Element.FIRE, Element.EARTH, Element.METAL, Element.WATER), "김나이서박".map(Naming::sound))
        val sur = "김 이 박 최 정 강 조 윤 장 임 한 오 서 신 권 황 안 송 전 홍 유 고 문 양 손 배 백 허 남 심 노 하 곽 성 차 주 우 구 나 민 진 지 엄 채 원 천 방 공 변 여 추 도 소 석 선 설 마 길 연 위 표 명 기 반 왕 금 옥 육 인 맹 제 모 탁 국 어 은 편 용 남궁 황보 제갈 선우".split(" ")
        val seen = mutableMapOf<Element, MutableSet<String>>()
        (0 until 300).forEach { i ->
            val s = Saju.of(Birth(LocalDate.of(1990, 1, 1).plusDays(i * 43L), if (i % 5 == 0) null else LocalTime.of(i * 7 % 24, 10), Gender.entries[i % 2]))
            sur.forEach { f ->
                val n = Naming.pick(s, f)
                assertEquals("$f $n", 5, n.toSet().size)
                assertTrue(n.all { it.length == 2 && it.any { c -> Naming.sound(c) == s.helper } && it[0] != f.last() })
                seen.getOrPut(s.helper) { mutableSetOf() } += n
            }
            assertEquals(Naming.read(s, "김"), Naming.read(s, "김"))
        }
        seen.forEach { (e, n) -> println("NAMES ${e.ko} ${n.size} $n") }
        println("FULL " + listOf("김", "이", "박", "최", "정", "강", "조", "안", "고", "변").joinToString { f -> (0..5).flatMap { i ->
            Naming.pick(Saju.of(Birth(LocalDate.of(2026, 1 + i * 2, 11), LocalTime.of(9, 10), Gender.entries[i % 2])), f).take(3).map { f + it } }.toString() })
        assertTrue(seen.size == 5 && seen.values.all { it.size >= 12 })
        assertTrue(!Naming.validSurname("Kim") && !Naming.validSurname("ㄱ") && Naming.validSurname("남궁"))
    }

    /** 순위표가 실제 표본에서 나온 값인지 다시 셈해 본다. */
    @Test fun charmRankIsReal() {
        val birth = LocalDate.of(1950, 1, 1); val days = 58 * 365L
        fun table(hour: Boolean): List<Int> {
            val v = (0 until 12000).map { i -> Charm.score(Saju.of(Birth(birth.plusDays(i * 7919L % days), if (hour) LocalTime.of(i * 7 % 24, 15) else null, Gender.entries[i % 2]))).value }
            return (0..v.max()).map { c -> Math.round(v.count { it >= c } * 100.0 / v.size).toInt() }
        }
        val a = table(true); val b = table(false)
        println("RANKA " + a.joinToString()); println("RANKB " + b.joinToString())
        listOf(a to Charm.withHour, b to Charm.withoutHour).forEach { (real, kept) ->
            assertEquals(real, kept.toList())
        }
        val people = (0 until 3000).map { saju -> Saju.of(Birth(LocalDate.of(1961, 3, 1).plusDays(saju * 5L), LocalTime.of(saju * 5 % 24, 15), Gender.entries[saju % 2])) }
        val share = (0..3).map { t -> people.count { Charm.tier(Charm.top(it)) == t } * 100 / people.size }
        println("CHARM $share"); assertTrue(share.toString(), share.all { it >= 4 })
        assertTrue(Charm.allowed(LocalDate.of(2008, 12, 31), LocalDate.of(2027, 1, 1)) && !Charm.allowed(LocalDate.of(2009, 1, 1), LocalDate.of(2027, 1, 1)))
    }

    /** 연애, 재물, 일을 고르면 서로 다른 이야기만 하고, 독하게와 살살은 본문부터 다르다. */
    @Test fun topicsAndTonesDiffer() {
        val now = LocalDate.of(2026, 12, 30)
        val jargon = listOf("일간", "일지", "월지", "비겁", "식상", "재성", "관성", "인성", "십성")
        val sizes = mutableListOf<Int>()
        repeat(600) { i ->
            val s = Saju.of(Birth(LocalDate.of(1960, 1, 1).plusDays(i * 29L), LocalTime.of(i % 24, 30), if (i % 2 == 0) Gender.FEMALE else Gender.MALE))
            val rs = listOf(Concern.LOVE, Concern.MONEY, Concern.WORK).map { SajuReading.read(s, it, now) }
            assertEquals(3, rs.map { it.verdict }.toSet().size); assertEquals(3, rs.map { it.sharp }.toSet().size)
            val own = rs.flatMap { r -> r.sections.filter { it.title != "태어난 시각이 경계에 있어요" } }
            assertEquals(54, own.map { it.body }.toSet().size); assertEquals(54, own.map { it.text(true) }.toSet().size)
            rs.forEach { r -> assertEquals(r.sections.size, r.sections.map { it.sting ?: it.title }.toSet().size) }; assertEquals(54, own.map { it.title }.toSet().size)
            rs.forEach { r -> listOf(false, true).forEach { h -> assertTrue("${r.name} ${r.sections.sumOf { it.text(h).length }}", r.sections.sumOf { it.text(h).length } > 1900) } }
            if (i == 7) rs.forEach { r -> println("LEN ${r.name} soft ${r.sections.sumOf { it.body.length }} harsh ${r.sections.sumOf { it.text(true).length + (it.sting?.length ?: 0) }}") }
            if (i == 7) java.io.File("build/topics.txt").writeText(rs.joinToString("\n\n") { r -> "## ${r.name} / ${r.verdict} / ${r.sharp}\n" + r.sections.joinToString("\n\n") { "[${it.title}] ${it.sting}\n${it.body}\n독: ${it.rough}\n근거: ${it.basis}" } })
            rs.forEach { r -> val ages = r.sections.first { it.title.startsWith("나이대별") }.body.split("\n\n").map { it.substringAfter("\n") }; ages.zipWithNext().forEach { (a, b) -> assertTrue(a, a != b) } }
            val other = mapOf("연애 사주" to listOf("월급", "연봉", "승진", "부업"), "일 사주" to listOf("연애", "고백", "데이트"))
            rs.forEach { r -> r.sections.forEach { sec -> other[r.name].orEmpty().forEach { w -> assertTrue("${r.name} ${sec.title}: $w", w !in sec.title && (r.name != "일 사주" || w !in sec.body + sec.text(true))) } } }
            rs.forEach { r -> r.sections.forEach { sec -> listOf(sec.body, sec.text(true), sec.sting.orEmpty(), sec.title).forEach { assertTrue(it, "{" !in it) } } }
            SajuReading.read(s, Concern.OVERALL, now).let { all -> assertEquals(all.sections.size, all.sections.map { it.title }.toSet().size)
                rs.forEach { r -> assertTrue(all.sections.count { x -> r.sections.any { it.title == x.title } } >= 4 * 1) } }
            sizes += rs.map { r -> r.sections.sumOf { it.text(true).length + (it.sting?.length ?: 0) } }
            if (i == 599) println("LEN harsh avg ${sizes.average().toInt()} min ${sizes.min()} max ${sizes.max()}")
            own.forEach { sec -> jargon.forEach { w -> assertTrue("${sec.title}: $w", w !in sec.body && w !in sec.text(true)) } }
            (own + Fates.read(s, now).sections + YearReading.read(s, now).sections.filter { "할 일:" in it.body }).forEach { assertTrue(it.title, it.rough != null && it.rough != it.body) }
        }
    }

    @Test fun tarotDeck() {
        assertEquals(22, Tarot.cards.size)
        val faces = Tarot.cards.flatMap { listOf(it.up, it.down) }
        assertEquals(44, faces.map { it.sharp }.toSet().size); assertEquals(44, faces.map { it.body }.toSet().size); assertEquals(44, faces.map { it.heart }.toSet().size)
        assertTrue(faces.all { it.lean in -2..2 && it.body.endsWith("요.") && it.heart.endsWith("요.") })
        println("TAROT lean " + (-2..2).map { l -> faces.count { it.lean == l } })
        val seen = mutableSetOf<Drawn>()
        repeat(3000) { i ->
            val d = Tarot.shuffle(kotlin.random.Random(i)); assertEquals(Tarot.SPREAD, d.map { it.number }.toSet().size); seen += d
            Ask.entries.forEach { a -> assertEquals(a.seats.size, Tarot.read(a, d.take(a.seats.size)).cards.size) }
        }
        assertEquals(44, seen.size)
    }

    /** 풀이는 화면을 멈추지 않을 만큼 빨라야 한다. */
    @Test fun readingsAreFast() {
        val now = LocalDate.of(2026, 12, 28)
        val people = (0 until 200).map { Birth(LocalDate.of(1970, 1, 1).plusDays(it * 70L), LocalTime.of(9, 10), Gender.FEMALE) }
        people.take(50).forEach { b -> Saju.of(b).let { YearReading.read(it, now); Fates.read(it, now) } }
        fun ms(f: (Birth) -> Unit) = System.nanoTime().let { t -> people.forEach(f); (System.nanoTime() - t) / 1e6 / people.size }
        val speed = mapOf("사주" to ms { SajuReading.read(Saju.of(it), Concern.MONEY) }, "신년운세" to ms { YearReading.read(Saju.of(it), now) },
            "진짜 인연" to ms { Fates.read(Saju.of(it), now) }, "치명도" to ms { Charm.read(Saju.of(it)) }, "이름" to ms { Naming.read(Saju.of(it), "김") })
        println("SPEED ms $speed"); assertTrue(speed.toString(), speed.values.all { it < 30 })
    }

    @Test fun marksFollowTradition() {
        // 1990-05-15 14:30: 경오 신사 경진 계미. 오년의 도화는 묘, 진일의 도화는 유, 화개는 술과 진
        val s = saju("1990-05-15", "14:30")
        assertEquals(0, Probes.peachCount(s))
        assertEquals(1, Probes.canopyCount(s))
        assertEquals(0, Probes.gwimunCount(s))
    }

    /** 2027년 절입일과 월건 기준표. */
    @Test fun months2027() {
        val y = YearLuck(saju("1990-05-15", "14:30"), 2027)
        assertEquals("정미", y.pillar.ko)
        assertEquals("임인 2/4,계묘 3/6,갑진 4/5,을사 5/6,병오 6/6,정미 7/7,무신 8/8,기유 9/8,경술 10/8,신해 11/8,임자 12/7,계축 1/6",
            y.months.joinToString(",") { "${it.pillar.ko} ${it.start.monthValue}/${it.start.dayOfMonth}" })
        assertEquals("10:46", y.months[0].start.toLocalTime().toString().take(5))
        assertEquals(TenGod.JEONGGWAN, y.stemGod) // 경금에게 정화는 정관, 미토는 정인
        assertEquals(TenGod.JEONGIN, y.branchGod)
        assertEquals(2027, YearLuck.target(LocalDate.of(2026, 12, 28)))
        assertEquals(2027, YearLuck.target(LocalDate.of(2027, 1, 10)))
    }

    @Test fun branchTies() {
        fun t(a: Char, b: Char) = Tie.of(Pillar.BRANCHES_KO.indexOf(a), Pillar.BRANCHES_KO.indexOf(b))
        assertEquals(Tie.CLASH, t('축', '미')); assertEquals(Tie.PUNISH, t('술', '미')); assertEquals(Tie.HARM, t('자', '미'))
        assertEquals(Tie.JOIN, t('오', '미')); assertEquals(Tie.HALF, t('묘', '미')); assertEquals(Tie.HALF, t('해', '묘'))
        assertNull(t('해', '미')); assertNull(t('인', '미')); assertEquals(Tie.PUNISH, t('진', '진')); assertNull(t('미', '미'))
    }

    /** 앞에서 좋다고 한 달을 뒤에서 뒤집지 않는다. 본문에 사주 용어가 새지 않는다. */
    @Test fun yearReadingIsConsistent() {
        val jargon = TenGod.entries.map { it.ko } + listOf("신강", "신약", "일간", "일지", "월지", "반합", "합니다", "입니다")
        (0 until 1500).forEach { i ->
            val s = Saju.of(Birth(LocalDate.of(1955, 1, 1).plusDays(i * 13L), if (i % 6 == 0) null else LocalTime.of(i * 5 % 24, i * 11 % 60), Gender.entries[i % 2]))
            val y = YearLuck(s, 2027)
            assertEquals(listOf(4, 4, 4), Tone.entries.map { t -> y.months.count { it.tone == t } })
            assertTrue((y.moneyIn + y.loveIn + y.workMove).none { it.tone == Tone.CARE })
            assertTrue((y.moneyOut + y.workCare + y.loveCare + y.worst).all { it.tone == Tone.CARE })
            assertTrue(y.best.all { it.tone == Tone.GOOD })
            assertEquals(12, YearReading.read(s, LocalDate.of(2026, 12, 28)).sections.filter { "할 일:" in it.body }.map { it.body }.toSet().size)
            val r = YearReading.read(s, LocalDate.of(2026, 12, 28))
            assertTrue(r.sections.size in 28..29)
            r.sections.forEach { sec ->
                assertTrue(sec.title, sec.basis != null)
                assertTrue(sec.body, "(으)" !in sec.body && "인연가" !in sec.body)
                jargon.forEach { w -> assertTrue("${sec.title}: $w", w !in sec.body) }
            }
        }
    }

    @Test fun boundaryBirthWarns() {
        assertTrue(saju("2000-01-01", "11:50").nearby().isNotEmpty())
        assertTrue(saju("2000-01-01", "12:30").nearby().isEmpty())
        assertTrue(saju("2024-02-04", "17:20").nearby().any { it.year.ko == "갑진" })
    }

    @Test fun josa() {
        assertEquals("진과", "진".josa("과", "와")); assertEquals("오와", "오".josa("과", "와"))
        assertEquals("을로", "을".josa("으로", "로")); assertEquals("임술로", "임술".josa("으로", "로")); assertEquals("갑진으로", "갑진".josa("으로", "로"))
    }

    @Test fun aiQuestionHidesBirthday() {
        val t = AiQuestion.text(saju("1990-05-15", "14:30"), LocalDate.of(2026, 12, 28))
        assertTrue("경진(庚辰)" in t && "정미년" in t)
        assertTrue("1990" !in t && "5월 15" !in t)
    }

    @Test fun everyChoiceHasASting() {
        val face: List<Any> = FaceShape.entries + Zone.entries + EyeType.entries + GapType.entries + NoseType.entries + MouthType.entries
        assertEquals(face.toSet(), Stings.face.keys)
        assertEquals(PalmChoice.entries.toSet(), Stings.palm.keys)
        listOf(Stings.love, Stings.money, Stings.work, Stings.year).forEach { assertEquals(Relation.entries.toSet(), it.keys) }
        assertEquals(10, Stings.selves.size)
    }

    @Test fun tiltedFaceMeasuresTheSame() {
        fun rot(c: FaceContours, deg: Double): FaceContours {
            val r = Math.toRadians(deg); val cs = Math.cos(r).toFloat(); val sn = Math.sin(r).toFloat()
            fun f(l: List<Pt>) = l.map { Pt(it.x * cs - it.y * sn + 500, it.x * sn + it.y * cs + 500) }
            return FaceContours(f(c.face), c.brows.map(::f), c.eyes.map(::f), f(c.noseBottom), f(c.upperLip), f(c.lowerLip))
        }
        fun oval(cx: Float, cy: Float, w: Float, h: Float, n: Int = 72) = List(n) {
            val a = 2 * Math.PI * it / n; Pt(cx + (w / 2 * Math.sin(a)).toFloat(), cy - (h / 2 * Math.cos(a)).toFloat())
        }
        val c = FaceContours(oval(0f, 0f, 200f, 270f), listOf(oval(-45f, -60f, 50f, 6f), oval(45f, -60f, 50f, 6f)),
            listOf(oval(-45f, -35f, 40f, 14f), oval(45f, -35f, 40f, 14f)), listOf(Pt(-24f, 30f), Pt(0f, 34f), Pt(24f, 30f)),
            oval(0f, 66f, 70f, 12f), oval(0f, 74f, 60f, 14f))
        val a = FaceMetrics.of(rot(c, 0.0))!!
        val b = FaceMetrics.of(rot(c, 12.0))!!
        assertEquals(a.lengthRatio, b.lengthRatio, .02f)
        assertEquals(a.jawRatio, b.jawRatio, .02f)
        assertEquals(a.noseWidth, b.noseWidth, .01f)
        assertEquals(1.35f, a.lengthRatio, .01f)
        assertEquals(1f, a.upper + a.middle + a.lower, .001f)
        assertEquals(FaceTraits.of(a), FaceTraits.of(b))
        assertNull(FaceMetrics.of(c.copy(noseBottom = emptyList())))
    }

    /** 사주 세 주제 말고도 모든 점이 길고, 독한 글과 살살 글이 다르고, 같은 제목이나 같은 한마디가 되풀이되지 않는다. */
    @Test fun everyMenuIsLong() {
        val now = LocalDate.of(2026, 12, 31)
        val least = mutableMapOf<String, IntArray>()
        val sample = StringBuilder()
        val mixed = sortedSetOf<String>()
        // 방식과 까닭을 적은 항목은 말투를 나누지 않는다
        val plain = setOf("이 수치가 나온 까닭", "이 순위가 나온 까닭", "가장 붐비는 때", "이 소리를 고른 까닭", "태어난 시각이 경계에 있어요")
        fun check(tag: String, r: Reading, floor: Int, show: Boolean) {
            assertEquals("$tag 제목", r.sections.size, r.sections.map { it.title }.toSet().size)
            r.sections.mapNotNull { it.sting }.let { assertEquals("$tag 한마디 $it", it.size, it.toSet().size) }
            r.sections.forEach { sec ->
                listOfNotNull(sec.title, sec.body, sec.text(true), sec.sting).forEach { x ->
                    assertTrue("$tag $x", x.isNotBlank() && "{" !in x && "|" !in x && "  " !in x && "·" !in x)
                    TenGod.entries.forEach { g -> assertTrue("$tag ${g.ko}: $x", g.ko !in x.replace("상관없", "")) }
                }
                if (sec.title !in plain) Regex("[^\"'.\n]*(세|해|돼|어|아|져|겨|려|워|봐|와|여|쳐|예|에|습니다|니다)(요|)[.](?![\"'])").findAll(sec.text(true)).map { it.value }.filter { Regex("(세요|해요|돼요|[어아져겨려워봐와여쳐예에]요|니다)[.]$").containsMatchIn(it) }.forEach { mixed += it.trim() }
                if (sec.title !in plain) assertTrue("$tag ${sec.title}", sec.rough != null && sec.rough != sec.body)
            }
            val soft = r.sections.sumOf { it.body.length }; val harsh = r.sections.sumOf { it.text(true).length + (it.sting?.length ?: 0) }
            least.getOrPut(tag) { intArrayOf(Int.MAX_VALUE, Int.MAX_VALUE, 0, 0) }.let { it[0] = minOf(it[0], soft); it[1] = minOf(it[1], harsh); it[2] += soft + harsh; it[3] += 2 }
            assertTrue("$tag $soft $harsh", minOf(soft, harsh) >= floor)
            if (show) sample.append("## $tag / ${r.verdict} / ${r.sharp}\n").append(r.sections.joinToString("\n\n") { "[${it.title}] ${it.sting}\n${it.body}\n독: ${it.rough}\n근거: ${it.basis}" }).append("\n\n")
        }
        val floors = mapOf("신년운세" to 4400, "진짜 인연" to 1900, "신기" to 2000, "연애운" to 1900, "남은 이성" to 1850, "치명도" to 1900, "관상" to 1800, "손금" to 1800, "타로" to 850, "이름" to 1850)
        (0 until 400).forEach { i ->
            val s = Saju.of(Birth(LocalDate.of(1955, 1, 1).plusDays(i * 47L), if (i % 6 == 0) null else LocalTime.of(i * 5 % 24, 15), Gender.entries[i % 2]))
            Probe.entries.forEach { p -> check(p.label, Probes.read(p, s, now), floors.getValue(p.label), i == 243) }
            check("신년운세", YearReading.read(s, now), floors.getValue("신년운세"), i == 243)
            check("이름", Naming.read(s, listOf("김", "이", "박", "남궁")[i % 4]), floors.getValue("이름"), i == 243)
            val t = FaceTraits(FaceShape.entries[i % 5], Zone.entries[i % 4], EyeType.entries[i % 3], GapType.entries[i / 3 % 3], NoseType.entries[i / 9 % 3], MouthType.entries[i / 27 % 3])
            check("관상", FaceReading.read(t), floors.getValue("관상"), i == 243)
            check("손금", PalmReading.read(PalmLine.entries.associateWith { l -> PalmReading.choices(l).let { c -> c[(i / (l.ordinal + 1)) % c.size] } }), floors.getValue("손금"), i == 243)
        }
        assertEquals(Tarot.cards.size * 2, TarotMore.faceCount)
        Ask.entries.forEach { a -> repeat(44) { n -> check("타로", Tarot.read(a, a.seats.indices.map { Drawn((n / 2 + it * 7) % 22, (n + it) % 2 == 1) }), floors.getValue("타로"), n == 5) } }
        java.io.File("build/menus.txt").writeText(sample.toString())
        assertTrue("독한 글에 섞인 살살 말끝 ${mixed.size}: " + mixed.take(40), mixed.isEmpty())
        println(least.map { (k, v) -> "LEN $k 최소 살살 ${v[0]} 독하게 ${v[1]} 평균 ${v[2] / v[3]}" }.joinToString("\n"))
    }
}

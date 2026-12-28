package com.dalbam.jeombang.core

import java.time.LocalDate

/** 사람을 끄는 글자로 매기는 치명도. 1950~2007년생 사주와 견준 순위를 상위 몇 퍼센트로 보여 준다. */
object Charm {
    /** 일간마다 정해진 홍염살 지지. 갑오 을신 병인 정미 무진 기진 경술 신유 임자 계신. */
    private val blush = listOf(6, 8, 2, 7, 4, 4, 10, 9, 0, 8)

    fun score(s: Saju): Score {
        var sum = 0
        val reasons = mutableListOf<String>()
        fun add(points: Int, reason: String) { if (points > 0) { sum += points; reasons += reason } }
        val peach = Probes.peachCount(s)
        val red = s.pillars.count { it.branch == blush[s.day.stem] }
        val talk = s.relationCount(Relation.OUTPUT)
        val water = s.counts.getValue(Element.WATER)
        val joins = s.pillars.filter { it !== s.day }.count { Tie.of(s.day.branch, it.branch)?.smooth == true }
        add(peach * 13, "눈길을 끄는 글자, 도화살 ${peach}개")
        add(red * 17, "은근히 홀리는 글자, 홍염살 ${red}개")
        add(minOf(talk, 4) * 5, "표정과 말재주를 뜻하는 식상 ${talk}개")
        add(minOf(water, 4) * 3, "속을 감추는 물 기운 ${water}개")
        add(joins * 6, "가까운 사람을 붙드는 합 ${joins}개")
        if (s.day.branch % 3 == 0) add(8, "내 자리가 자오묘유라 존재감이 셈")
        return Score(sum, reasons)
    }

    /** 점수 i 이상인 사람의 비율(%). 표본으로 셈해 넣은 값이고 CoreTest가 다시 셈해 맞는지 본다. */
    internal val withHour = intArrayOf(
        100, 98, 98, 98, 97, 97, 96, 95, 95, 90, 89, 89, 87, 86, 83, 81, 80, 77, 74, 73, 71, 69, 67, 63, 61,
        59, 56, 54, 51, 49, 47, 44, 42, 40, 37, 36, 33, 31, 29, 27, 25, 24, 22, 21, 19, 18, 16, 15, 14, 13,
        12, 10, 10, 9, 8, 7, 6, 5, 5, 4, 4, 3, 3, 3, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1,
        1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
    )
    internal val withoutHour = intArrayOf(
        100, 96, 96, 96, 92, 92, 90, 87, 87, 80, 78, 77, 73, 72, 68, 64, 63, 60, 57, 55, 53, 51, 48, 44, 42,
        40, 37, 35, 32, 31, 28, 26, 24, 22, 20, 18, 17, 16, 14, 13, 11, 10, 9, 8, 8, 7, 6, 5, 5, 4,
        4, 3, 3, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
    )

    fun top(s: Saju): Int = (if (s.hour == null) withoutHour else withHour).let { it[score(s).value.coerceAtMost(it.lastIndex)] }.coerceIn(1, 99)

    private class Tier(val name: String, val soft: String, val sharp: String, val sting: String, val body: String)

    private val tiers = listOf(
        Tier("달밤의 여우", "가만히 있어도 눈길이 모여요", "여럿 울리고도 모른 척하시오", "흘린 적 없다고? 웃어 준 게 흘린 것이오.",
            "잘해 준 것뿐인데 상대는 이미 고백할 날을 고르고 있어요. 친절과 호감의 선을 말로 그어 주지 않으면 오해가 자꾸 쌓여요."),
        Tier("도깨비", "알수록 빠져드는 사람이에요", "첫눈엔 모르오. 세 번 보면 못 나가오", "본인만 모르오. 그게 제일 얄밉소.",
            "첫인상보다 두 번째, 세 번째 만남에서 힘이 세져요. 말하다가 툭 나오는 표정이나 농담에 상대가 먼저 무너져요."),
        Tier("촛불", "가까이 와야 보이는 매력이에요", "매력은 있는데 포장지를 안 뜯었소", "답장 다 써 놓고 왜 지우시오?",
            "편해진 사람에게만 진짜 재미있는 모습이 나와요. 처음 만난 자리에서는 반도 못 보여 주고 집에 와서 이불을 차요."),
        Tier("새벽안개", "천천히 스며드는 사람이에요", "플러팅을 업무 연락처럼 하시오", "'네 알겠습니다'가 호감 표시였소?",
            "꾸미지 않아서 믿음이 가는 쪽이에요. 다만 좋아하는 티가 전혀 안 나서 상대는 끝까지 몰라요. 좋으면 좋다고 한 번은 소리 내어 말해야 해요."),
    )
    fun tier(top: Int) = when { top <= 7 -> 0; top <= 25 -> 1; top <= 60 -> 2; else -> 3 }

    /** 일간의 오행: 남들이 먼저 보는 것. */
    private val seen = mapOf(
        Element.WOOD to ("꾸밈없이 곧은 눈빛" to "돌려 말하지 않고 바로 쳐다봐요. 관심 없는 척을 못 해서, 좋아하는 사람 앞에서만 말이 빨라져요."),
        Element.FIRE to ("확 바뀌는 표정" to "웃을 때와 아닐 때가 딴사람 같아요. 반응이 커서 상대는 자기가 세상에서 제일 재미있는 사람인 줄 알아요."),
        Element.EARTH to ("기대고 싶은 품" to "말없이 들어 주는 것만으로 사람이 붙어요. 그러다 어느 날 훅 챙겨 주면 상대는 거기서 끝나요."),
        Element.METAL to ("차가운데 나한테만 다정한 것" to "모두에게 선을 긋다가 한 사람에게만 풀어요. 상대는 그 한 번을 두고두고 곱씹어요."),
        Element.WATER to ("속을 알 수 없는 눈" to "다 말해 주지 않아서 자꾸 궁금해져요. 헤어지고 집에 가는 길에 더 생각나는 쪽이에요."),
    )

    /** 일지의 무리: 밀고 당기는 버릇. */
    private val game = listOf(
        Triple("바로 치고 들어가는 쪽", "좋으면 그날 연락해요. 답이 늦으면 세 시간 만에 식은 척하지만, 알림 소리는 켜 두고 있어요.", "직진이 아니라 조급한 것이오."),
        Triple("먼저 오게 만드는 쪽", "먼저 연락하지 않으면서 상대 소식은 다 알고 있어요. 관심을 들키면 진 것 같아서 일부러 한 박자 늦게 답해요.", "기다리는 게 아니라 시험하는 것이잖소."),
        Triple("지켜보다가 한 번에 정하는 쪽", "한참을 재다가 어느 날 갑자기 마음을 굳혀요. 상대는 언제부터였는지 끝까지 몰라요.", "재는 동안 그 사람은 딴 데 갔소."),
    )
    private fun game(s: Saju) = when (s.day.branch % 3) { 2 -> 0; 0 -> 1; else -> 2 } // 인신사해, 자오묘유, 진술축미

    /** 이성을 뜻하는 글자가 많은지 적은지: 무너지는 순간. */
    private fun weak(s: Saju) = when (s.relationCount(Probes.partner(s))) {
        0 -> Section("이런 순간에 무너져요", "나를 오래 지켜봤다는 말에 약해요. 대놓고 들이대면 도망가는데, 사소한 말을 기억해 주면 그날 밤 잠을 못 자요.", "밀어내 놓고 왜 아쉬워하시오?")
        1, 2 -> Section("이런 순간에 무너져요", "일할 때 집중한 옆모습, 내 편을 들어 주는 한마디에 약해요. 겉으로는 괜찮은 척하고 친구에게 바로 전화해요.", "친구들은 벌써 이름까지 다 외웠소.")
        else -> Section("이런 순간에 무너져요", "나를 특별하게 대하는 사람에게 금방 마음이 가요. 문제는 그런 사람이 한 번에 여럿이라 스스로도 헷갈린다는 거예요.", "마음은 하나인데 답장은 셋이오.")
    }.copy(basis = "이성을 뜻하는 ${Probes.partner(s).ko} ${s.relationCount(Probes.partner(s))}개")

    fun read(s: Saju): Reading {
        val top = top(s)
        val t = tiers[tier(top)]
        val (sight, sightBody) = seen.getValue(s.self)
        val (style, styleBody, styleSting) = game[game(s)]
        return Reading(Probe.CHARM.label, t.soft, t.sharp, listOf(
            Section("등급은 ${t.name}", t.body, t.sting),
            Section("남들이 먼저 보는 것, $sight", sightBody, basis = "일간 ${Pillar.STEMS_KO[s.day.stem]}(${s.day.stemHanja}), ${s.self.ko} 기운"),
            Section("밀당은 $style", styleBody, styleSting, "일지 ${Pillar.BRANCHES_KO[s.day.branch]}"),
            weak(s),
            Section("이 순위가 나온 까닭", score(s).reasons.ifEmpty { listOf("점수가 붙는 글자가 없습니다") }.joinToString("\n") +
                "\n1950년부터 2007년 사이에 태어난 사주와 견준 순위입니다" + if (s.hour == null) "\n태어난 시각을 몰라 여섯 글자끼리 견주었습니다" else ""),
        ), "$top%", figureLabel = "내 치명도는 상위")
    }

    /** 연 나이 19세부터 본다. */
    fun allowed(birth: LocalDate, now: LocalDate = LocalDate.now()) = now.year - birth.year >= 19
}

package com.dalbam.jeombang.core

import java.time.LocalDate

/** 진짜 인연과 가짜 인연이 드는 달. 신년운세의 달 판정을 그대로 써서 두 풀이가 어긋나지 않는다. */
data class Fate(val real: YearMonthLuck, val fake: YearMonthLuck, val fakeMet: Boolean)

object Fates {
    fun of(s: Saju, now: LocalDate): Fate {
        val target = YearLuck.target(now)
        val years = (target - 1..target + 1).map { YearLuck(s, it) }
        val today = now.atStartOfDay()

        // 진짜: 연애 문이 열리는 달 가운데 아직 오지 않은 첫 해의 가장 센 달
        val real = years.drop(1).map { y -> y.loveIn.filter { it.start > today } }.first { it.isNotEmpty() }.maxBy { pull(s, it) }

        // 가짜: 지난 다섯 달부터 앞으로 열한 달 사이, 끌리기는 하는데 내 자리와 어긋나는 달
        val open = years.flatMap { it.loveIn }.map { it.start }.toSet()
        val fake = years.flatMap { it.months }
            .filter { it.start > today.minusDays(150) && it.start < today.plusDays(330) }
            .filter { it.start != real.start && it.start !in open && it.tone != Tone.GOOD }
            .maxBy { lure(s, it) + if (it.start <= today) 1 else 0 }
        return Fate(real, fake, fake.start <= today)
    }

    private fun gods(m: YearMonthLuck) = listOf(m.stemGod, m.branchGod)
    private fun dayTie(m: YearMonthLuck) = m.ties.firstOrNull { it.seat == Seat.DAY }?.tie

    private fun pull(s: Saju, m: YearMonthLuck) = gods(m).count { it.relation == Probes.partner(s) } * 3 +
        (dayTie(m)?.let { if (it == Tie.JOIN) 4 else if (it == Tie.HALF) 2 else -4 } ?: 0) + if (m.tone == Tone.GOOD) 2 else 0

    private fun lure(s: Saju, m: YearMonthLuck) = gods(m).count { it.relation == Probes.partner(s) } * 2 +
        (if (m.pillar.branch in Probes.peachMarks(s)) 3 else 0) +
        (if (dayTie(m)?.smooth == false) 4 else 0) + if (m.tone == Tone.CARE) 2 else 0

    private class Who(val place: String, val body: String, val sting: String, val rough: String)

    private val fakes = mapOf(
        Relation.PEER to Who("친구들 사이에서", "친구의 친구, 술자리, 단체 대화방에서 가까워지기 쉬워요. 금방 말이 통해서 오래 안 사이 같아요. 그런데 나에게만 하는 줄 알았던 말을 다른 사람에게도 하고 있어요.", "당신만 특별한 게 아니었소.",
            "단체로 있을 때 유독 당신을 챙기는 사람이오. 옆 사람에게도 똑같이 했소. 친구들은 다 아는데 당신만 모르오."),
        Relation.OUTPUT to Who("취미나 앱에서", "앱, 취미 모임, 답장을 주고받다가 시작되기 쉬워요. 말이 재미있어서 밤새 연락하게 돼요. 그런데 만나자는 약속은 늘 '다음에'예요.", "말만 번지르르한 사람에게 또 넘어갔소.",
            "새벽까지 연락하면서 정작 한 번도 안 만났소. 바쁘다는 말은 만날 마음이 없다는 말이오. 두 번 미루면 끊으시오."),
        Relation.WEALTH to Who("놀러 간 자리에서", "여행지, 모임, 일하다 만난 자리에서 눈이 맞기 쉬워요. 처음에는 선물도 약속도 후해요. 그런데 돈이나 시간 이야기가 나오면 말을 돌려요.", "계산은 저쪽이 더 빠르오.",
            "처음 한 달만 돈을 잘 쓰오. 놀 때는 연락이 빠르고 당신이 힘들 때는 답이 없소. 선물에 넘어가지 마시오."),
        Relation.OFFICER to Who("소개로", "소개나 회사처럼 믿을 만한 자리에서 만나기 쉬워요. 조건이 좋아 보여서 마음을 놓게 돼요. 그런데 갈수록 연락도 만남도 그 사람 형편에만 맞추게 돼요.", "조건에 반한 것이지 사람에 반한 게 아니오.",
            "직장도 좋고 말도 점잖으니 의심을 안 하오. 약속은 늘 그 사람 시간에만 맞추고 있잖소. 그건 배려가 아니라 끌려다니는 것이오."),
        Relation.RESOURCE to Who("다시 온 연락으로", "예전에 알던 사람이나 힘들 때 위로해 준 사람이기 쉬워요. 챙겨 주는 말이 고마워서 기대게 돼요. 그런데 관계를 물으면 대답을 미뤄요.", "외로워서 붙잡은 것을 인연이라 부르지 마시오.",
            "예전에 끝난 이유를 벌써 잊었소? 심심해서 연락한 것을 운명이라 여기고 있소. 무슨 사이냐고 물어보고 대답을 미루면 차단하시오."),
    )
    private val endings = mapOf(
        Tie.CLASH to "두세 달쯤 지나면 연락이 뚝 끊기기 쉬운 흐름이에요.",
        Tie.PUNISH to "같은 문제로 세 번쯤 다투고 지쳐서 끝나기 쉬운 흐름이에요.",
        Tie.HARM to "서운하다는 말을 못 하고 참다가 멀어지기 쉬운 흐름이에요.",
        Tie.JOIN to "쉽게 가까워진 만큼 끝맺음도 없이 흐려지기 쉬운 흐름이에요.",
        Tie.HALF to "좋을 때만 만나는 사이로 남기 쉬운 흐름이에요.",
    )
    private const val FADE = "사귀는 것도 아니고 아닌 것도 아닌 채로 흐지부지되기 쉬운 흐름이에요."

    private val reals = mapOf(
        Relation.PEER to Who("늘 보던 사람들 사이에서", "동창, 동네, 같은 일을 하는 사람처럼 이미 아는 사람 가운데 있어요. 처음에는 친구 같아서 설레지 않을 수 있어요. 힘든 날 말없이 옆에 와 있는 쪽이 그 사람이에요.", "가까이 있는데 왜 멀리서 찾으시오?",
            "친구라서 안 된다며 벌써 한 번 밀어냈소. 이사할 때, 아플 때 온 사람이 누구였소? 그 사람을 심심풀이로 부르지 마시오."),
        Relation.OUTPUT to Who("배우는 곳에서", "운동, 수업, 취미처럼 매주 가는 곳에서 만나요. 내가 신나서 떠들 때 끝까지 들어 주는 사람이에요. 다음에 만나면 지난번 이야기를 기억하고 있어요.", "집에만 있으면 그 사람도 못 찾아오오.",
            "수업만 듣고 바로 집에 오니 아무도 못 만나오. 당신 이야기를 기억하는 사람이 있는데 이름도 안 물어봤소. 다음 주에 먼저 말을 거시오."),
        Relation.WEALTH to Who("일하다가", "거래처, 새 일, 바깥일을 보러 간 자리에서 만나요. 말보다 행동이 빨라서 도와 달라고 하면 이미 와 있어요. 쓸 데와 아낄 데를 아는 사람이에요.", "설레지 않는다고 또 돌려보내면 벌 받소.",
            "말이 없다고 재미없는 사람이라 정했소. 급할 때 제일 먼저 온 사람인데 고맙다는 말도 대충 했소. 이번에는 밥을 사시오."),
        Relation.OFFICER to Who("소개받은 자리에서", "어른이나 믿는 사람이 소개해 줘요. 첫인상은 조금 딱딱해요. 그런데 한 번 한 약속은 작은 것도 지켜서, 만날수록 마음이 놓이는 사람이에요.", "재미없다던 그 사람이 진짜요.",
            "옷이 별로라는 이유로 한 번 보고 끝낼 사람이오. 약속을 안 어긴 사람이 당신 인생에 몇이나 있었소? 세 번은 만나시오."),
        Relation.RESOURCE to Who("도움을 주고받다가", "모르는 것을 묻거나 신세를 지다가 가까워져요. 묻지 않아도 밥은 먹었는지 챙기는 사람이에요. 급하게 다가오지 않아서 내가 먼저 눈치채야 해요.", "잘해 주면 의심부터 하는 그 버릇, 이번엔 접으시오.",
            "잘해 주면 왜 이러지 하고 의심부터 하오. 나쁜 사람에게는 잘만 넘어갔으면서 말이오. 이번에는 밀어내지 말고 고맙다고 하시오."),
    )

    /** 이성을 뜻하는 글자가 들면 그 글자로, 아니면 하늘 글자로 만나는 곳을 본다. */
    private fun place(s: Saju, m: YearMonthLuck) = if (m.branchGod.relation == Probes.partner(s)) m.stemGod.relation else m.branchGod.relation
    private fun date(m: YearMonthLuck) = "${m.start.year}년 ${m.name}"

    fun read(s: Saju, now: LocalDate): Reading {
        val f = of(s, now)
        val bad = fakes.getValue(place(s, f.fake))
        val good = reals.getValue(place(s, f.real))
        val sections = listOf(
            Section("가짜 인연, ${date(f.fake)}쯤 ${bad.place} ${if (f.fakeMet) "만난" else "만날"} 사람",
                "${bad.body} ${dayTie(f.fake)?.let(endings::getValue) ?: FADE}", bad.sting, f.fake.basis, bad.rough),
            Section("진짜 인연, ${date(f.real)}쯤 ${good.place} 만날 사람",
                good.body + when (dayTie(f.real)) {
                    Tie.JOIN -> " 이때 만난 사람과는 금방 깊은 이야기를 하게 돼요."
                    Tie.HALF -> " 같이 하는 일이 하나 생기면 금방 가까워져요."
                    else -> " 천천히 가까워지니 세 번은 만나 보고 정하세요."
                }, good.sting, f.real.basis, good.rough),
        ) + FateMore.sections(s, f, place(s, f.real), place(s, f.fake), now) + ExtraPeople.fate(s, f) + listOf(
            Section("헷갈리면 이렇게 가리세요",
                (if (f.fakeMet) "그때 만난 사람이 없다면 이미 지나간 것이니 걱정하지 마세요. " else "") +
                    "다음 주 약속을 날짜와 시간까지 먼저 말하는지 보세요. 달만 보고 지금 곁에 있는 사람을 가짜로 몰지는 마세요. 사주는 재미로 보고, 사람은 행동으로 보세요.",
                rough = "말 말고 한 일을 보시오. 다음 약속을 날짜와 시간까지 말하는 사람이 진짜요. 언제 한번 보자는 사람은 안 볼 사람이오. 그리고 이 점을 핑계로 지금 옆에 있는 사람을 버리지는 마시오."),
        )
        val month = f.fake.name
        return Reading(Probe.FATE.label, "${f.real.name}의 인연을 기다려 보시오",
            if (f.fakeMet) "${month}에 만난 그 사람은 가짜요" else "${month}에 오는 사람은 돌려보내시오", sections, f.real.name)
    }
}

package com.dalbam.jeombang.core

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object SajuReading {
    private class Self(val image: String, val verdict: String, val body: String)

    private val selves = listOf(
        Self("큰 나무", "한번 정하면 끝까지 밀고 가는 사람이오", "한번 정한 것은 쉽게 바꾸지 않고, 남의 뒤를 따르기보다 앞에 나설 때 힘이 납니다. 틀렸다는 말을 들으면 고치기 전에 화부터 납니다. 부딪힐 때마다 열에 두 번만 먼저 물러서면 사람을 잃지 않습니다."),
        Self("덩굴과 꽃", "약해 보여도 끝내 해내는 사람이오", "순해 보이지만 원하는 것은 결국 얻어 냅니다. 눈치가 빨라 누구에게 부탁해야 할지 잘 압니다. 대신 속마음을 늦게 말해서 상대가 모르고 지나갑니다. 원하는 것이 있으면 서운해지기 전에 먼저 말하세요."),
        Self("한낮의 해", "좋고 싫음이 얼굴에 다 보이는 사람이오", "어디를 가나 눈에 띄고 말을 먼저 겁니다. 기분이 표정에 바로 드러나 거짓말을 못 합니다. 시작은 누구보다 빠르지만 한 달쯤 지나면 싫증을 냅니다. 끝나는 날짜를 정해 두거나 끝까지 챙겨 줄 사람과 같이 하세요."),
        Self("등불", "조용하지만 고집은 센 사람이오", "겉은 조용해도 한번 마음먹은 일은 놓지 않습니다. 가까운 사람의 생일이나 취향을 잘 기억하고 챙깁니다. 대신 서운한 말을 오래 기억합니다. 마음에 걸린 말은 그날 안에 상대에게 물어보세요."),
        Self("큰 산", "쉽게 흔들리지 않는 사람이오", "약속을 지키고 말을 옮기지 않아 사람들이 고민을 털어놓습니다. 다만 결정이 느려서 좋은 기회를 남에게 넘겨줄 때가 있습니다. 칠 할쯤 준비되었으면 나머지는 하면서 고치세요."),
        Self("기름진 밭", "맡은 일은 끝까지 챙기는 사람이오", "꼼꼼하고 실속을 따질 줄 알아서, 사람이든 일이든 맡으면 제대로 키워 냅니다. 부탁을 거절하지 못해 남의 일까지 떠안고 지치는 것이 문제입니다. 일주일에 하루는 부탁을 받지 않는 날로 정하세요."),
        Self("벼리지 않은 쇠", "옳다고 믿으면 물러서지 않는 사람이오", "결정이 빠르고, 내 사람이라고 여기면 끝까지 편을 듭니다. 대신 틀린 것을 보면 바로 지적해서 상대가 상처를 받습니다. 맞는 말일수록 하루 지나서, 둘만 있을 때 하세요."),
        Self("보석", "눈이 높고 까다로운 사람이오", "남들이 모르고 지나치는 차이를 알아봅니다. 물건도 사람도 아무나 고르지 않습니다. 그만큼 자기 실수에도 엄격해서 칭찬을 들어도 못 믿습니다. 하루에 잘한 일 하나는 적어 두세요."),
        Self("큰 강", "변화를 겁내지 않는 사람이오", "생각이 넓고 새로운 일에 금방 적응합니다. 막히면 다른 방법을 바로 찾아냅니다. 대신 관심이 자주 바뀌어 끝까지 해낸 일이 적습니다. 올해 할 일을 하나만 고르고 나머지는 내년으로 미루세요."),
        Self("이슬비", "남의 기분을 먼저 알아채는 사람이오", "말하지 않아도 상대가 어떤 기분인지 압니다. 조용히 챙겨 주어서 시간이 지날수록 고마운 사람으로 남습니다. 대신 옆 사람이 우울하면 같이 우울해집니다. 하루에 삼십 분은 혼자 있으세요."),
    )

    private val yearLuck = mapOf(
        Relation.PEER to "같이 일하자는 사람과 경쟁자가 함께 늘어나는 해입니다. 같이 할 때는 몫부터 정하세요. 돈을 빌려 달라는 부탁도 늘어나니 한도를 미리 정해 두세요.",
        Relation.OUTPUT to "내가 만든 것이나 내가 한 말이 인정받기 쉬운 해입니다. 만들어 둔 것이 있다면 남에게 보여 주세요. 말이 많아지는 만큼 말실수도 늘어나니 화났을 때는 답장을 미루세요.",
        Relation.WEALTH to "일한 만큼 돈이 들어오는 해입니다. 일감과 제안이 평소보다 자주 들어옵니다. 다 받으면 몸이 지치니, 돈을 확실히 받을 수 있는 일부터 고르세요.",
        Relation.OFFICER to "책임이 커지는 해입니다. 자리, 시험, 평가처럼 이름이 걸린 일이 들어옵니다. 부담스러워도 날짜와 약속을 지키면 다음 일을 맡길 사람이 생깁니다.",
        Relation.RESOURCE to "배우기 좋은 해입니다. 도와주는 어른을 만나거나 자격증, 계약 같은 서류 일이 잘 풀립니다. 새 일을 크게 벌이기보다 배우던 것을 끝내세요.",
    )

    private val love = mapOf(
        Relation.PEER to "친구처럼 편한 사이에서 정이 깊어집니다. 자존심이 맞부딪히면 오래 가니, 이기고 지는 이야기로 끌고 가지 마세요. 각자의 시간을 존중해 주는 사람이 잘 맞습니다.",
        Relation.OUTPUT to "표현이 풍부하고 상대를 즐겁게 해 줍니다. 마음이 끌리면 숨기지 못하는 편입니다. 상대의 서툰 점을 짚는 말만 줄이면 관계가 훨씬 부드러워집니다.",
        Relation.WEALTH to "챙겨 주고 움직이는 것으로 사랑을 보여 줍니다. 현실 감각이 좋아 함께 살림을 꾸리기에 든든합니다. 결과보다 마음을 먼저 물어봐 주면 상대가 더 가까이 옵니다.",
        Relation.OFFICER to "진지하고 책임감 있는 사랑을 합니다. 가벼운 만남보다 믿을 수 있는 한 사람을 찾습니다. 상대의 기대에 맞추느라 내 마음을 뒤로 미루지 않는 것이 숙제입니다.",
        Relation.RESOURCE to "나를 이해해 주는 사람 앞에서 가장 편해집니다. 대화가 잘 통하는 사람에게 끌립니다. 기다리기만 하면 아무 일도 생기지 않으니, 먼저 안부를 묻는 쪽이 되어 보세요.",
    )
    private val money = mapOf(
        Relation.PEER to "사람을 통해 돈이 들어오고 사람을 통해 나갑니다. 함께 하는 일에서는 나누는 기준을 글로 남기세요. 자동으로 떼어 두는 저축이 가장 잘 맞습니다.",
        Relation.OUTPUT to "가진 재주로 돈을 버는 사람입니다. 내가 만든 것, 내가 하는 말이 돈이 되기 쉽습니다. 버는 재미만큼 쓰는 재미도 아니, 들어온 날 바로 몫을 나눠 두세요.",
        Relation.WEALTH to "돈의 흐름을 읽는 눈이 있습니다. 기회를 빨리 알아채고 셈이 분명합니다. 한 번에 크게 거는 것보다 작게 여러 번 버는 쪽이 맞습니다.",
        Relation.OFFICER to "꾸준한 자리에서 재물이 쌓입니다. 한 방을 노리는 것보다 오래 다니고 약속을 지켜서 버는 쪽입니다. 체면 때문에 나가는 돈이 없는지만 살펴보세요.",
        Relation.RESOURCE to "아는 것이 재물이 됩니다. 자격증이나 공부한 것으로 돈을 벌기 쉽습니다. 결정이 늦어 기회를 놓칠 수 있으니, 기준을 미리 정해 두면 망설임이 줄어듭니다.",
    )
    private val work = mapOf(
        Relation.PEER to "내 방식대로 할 수 있는 일에서 힘이 납니다. 독립적인 업무나 동료와 나란히 뛰는 일이 맞습니다. 남의 지시에 갇히면 금세 답답해지니 맡은 범위를 분명히 하세요.",
        Relation.OUTPUT to "만들고 설명하고 보여 주는 일이 맞습니다. 틀에 박힌 일보다 새로 짜는 일에서 실력이 드러납니다. 마감과 형식을 지키는 짝이 있으면 성과가 커집니다.",
        Relation.WEALTH to "성과가 눈에 보이는 일이 맞습니다. 사람을 상대하고 자원을 굴리는 데 재주가 있습니다. 일을 많이 벌이는 편이니 접을 일을 먼저 고르는 연습이 필요합니다.",
        Relation.OFFICER to "맡은 책임을 끝까지 지는 일이 맞습니다. 조직 안에서 믿음을 얻고 차근차근 올라갑니다. 혼자 다 하지 말고 일을 나눠 맡을 사람을 정하세요.",
        Relation.RESOURCE to "배우고 정리하고 가르치는 일이 맞습니다. 깊이 파고드는 만큼 전문가로 인정받습니다. 준비가 길어지기 쉬우니 내보이는 날짜를 먼저 정해 두세요.",
    )

    private val helperAdvice = mapOf(
        Element.WOOD to "나무 기운이 힘이 됩니다. 아침 산책을 하거나 새로운 것을 배우면 좋고, 물건은 초록색이 맞습니다. 방향은 동쪽입니다.",
        Element.FIRE to "불 기운이 힘이 됩니다. 햇볕을 쬐고 사람을 자주 만나면 좋고, 물건은 빨간색이 맞습니다. 방향은 남쪽입니다.",
        Element.EARTH to "흙 기운이 힘이 됩니다. 제때 먹고 방을 치우면 좋고, 물건은 노란색이나 갈색이 맞습니다. 방향은 가운데, 곧 머무는 자리입니다.",
        Element.METAL to "쇠 기운이 힘이 됩니다. 안 쓰는 물건을 버리고 미룬 일을 끝내면 좋고, 물건은 흰색이나 금속이 맞습니다. 방향은 서쪽입니다.",
        Element.WATER to "물 기운이 힘이 됩니다. 잠을 충분히 자고 물가를 걸으면 좋고, 물건은 검은색이나 남색이 맞습니다. 방향은 북쪽입니다.",
    )

    private val today = mapOf(
        Relation.PEER to "남과 비교되기 쉬운 날입니다. 고집을 한 번만 꺾으면 내 편이 생깁니다.",
        Relation.OUTPUT to "말과 재주가 잘 풀리는 날입니다. 미뤄 둔 이야기를 꺼내기 좋습니다.",
        Relation.WEALTH to "실속을 챙기기 좋은 날입니다. 작은 돈의 드나듦을 한번 살펴보세요.",
        Relation.OFFICER to "할 일이 또렷해지는 날입니다. 약속 시간만 잘 지켜도 점수를 땁니다.",
        Relation.RESOURCE to "도움을 받기 좋은 날입니다. 모르는 것은 물어보고, 쉬는 시간도 챙기세요.",
    )

    private fun balance(s: Saju): String {
        val most = s.counts.maxBy { it.value }
        val none = s.counts.filterValues { it == 0 }.keys
        val head = "${if (s.hour == null) "여섯" else "여덟"} 글자 가운데 ${most.key.ko} 기운이 ${most.value}개로 가장 많습니다. "
        val lack = if (none.isEmpty()) "다섯 기운이 빠짐없이 들어 있어 어디서든 무난하게 적응합니다. "
        else "${none.joinToString(", ") { it.ko }} 기운은 없어서, 그쪽 일은 남보다 조금 더 신경 써야 합니다. "
        val power = if (s.strong) "나를 돕는 기운이 넉넉한 사주라, 가만히 있을 때보다 일을 벌이고 사람을 만날 때 잘 풀립니다."
        else "내 기운을 밖에 많이 쓰는 사주라, 혼자 버티는 것보다 배우고 도움을 받을 때 잘 풀립니다."
        return head + lack + power
    }

    /** 토픽 풀이는 일간을 뺀 글자 가운데 가장 많은 관계를 따른다. 같으면 월지의 관계가 먼저다. */
    internal fun dominant(s: Saju): Relation {
        val monthRelation = s.relation(s.month.branchElement)
        fun count(r: Relation) = s.relationCount(r) - if (r == Relation.PEER) 1 else 0
        val max = Relation.entries.maxOf(::count)
        return if (count(monthRelation) == max) monthRelation else Relation.entries.first { count(it) == max }
    }

    private fun luckText(s: Saju, now: LocalDate): Section {
        val age = now.year - s.birth.date.year + 1
        val current = s.luck.lastOrNull { it.startAge <= age }
            ?: return Section("지금의 대운", "첫 대운은 ${s.luck.first().startAge}세에 시작됩니다. 그 전까지는 태어난 달의 글자를 봅니다.")
        val r = s.relation(current.pillar.stemElement)
        val mood = when (r) {
            Relation.PEER -> "독립하는 시기입니다. 혼자 정해야 할 일과 경쟁할 일이 늘어납니다."
            Relation.OUTPUT -> "재주로 인정받는 시기입니다. 내가 만든 것을 남에게 보여 줄 일이 늘어납니다."
            Relation.WEALTH -> "돈을 버는 시기입니다. 살림이나 사업처럼 돈에 관한 결정이 많아집니다."
            Relation.OFFICER -> "직함이나 책임을 맡는 시기입니다. 힘든 만큼 남에게 인정도 받습니다."
            Relation.RESOURCE -> "배우고 준비하는 시기입니다. 이때 익힌 것을 다음 십 년에 쓰게 됩니다."
        }
        return Section("지금의 대운", "세는나이 ${current.startAge}세부터 열 해 동안 ${current.pillar.ko} 대운입니다. $mood",
            rough = "세는나이 ${current.startAge}세부터 열 해 동안 ${current.pillar.ko} 대운이오. ${Rough.decade[r]}")
    }

    fun read(s: Saju, concern: Concern, now: LocalDate = LocalDate.now()): Reading {
        val self = selves[s.day.stem]
        val sting = Stings.selves[s.day.stem]
        val dom = dominant(s)
        val domBasis = "내 글자 가운데 ${dom.ko.josa("이", "가")} ${s.relationCount(dom)}개로 가장 두드러짐"
        val nowInstant = now.atTime(LocalTime.NOON).atZone(ZoneId.of("Asia/Seoul")).toInstant()
        val sajuYear = Saju.sajuYear(nowInstant)
        val yearPillar = Saju.yearPillar(sajuYear)
        val nature = Section("타고난 바탕, ${self.image}", self.body, sting.second, "일간 ${Pillar.STEMS_KO[s.day.stem]}(${s.day.stemHanja})", Rough.selves[s.day.stem])
        val topics = listOf(
            Concern.LOVE to Section("연애", love.getValue(dom), Stings.love[dom], domBasis, Rough.love[dom]),
            Concern.MONEY to Section("재물", money.getValue(dom), Stings.money[dom], domBasis, Rough.money[dom]),
            Concern.WORK to Section("일", work.getValue(dom), Stings.work[dom], domBasis, Rough.work[dom]),
        )
        topics.firstOrNull { it.first == concern }?.second?.let { way ->
            val title = when (concern) { Concern.LOVE -> "내가 사랑하는 방식"; Concern.MONEY -> "나에게 맞는 돈벌이"; else -> "나에게 맞는 일" }
            return SajuTopics.read(s, concern, way.copy(title = title), dom, now)
        }
        val yearRelation = s.relation(yearPillar.stemElement)
        val year = Section("${sajuYear}년 ${yearPillar.ko}년 운", yearLuck.getValue(yearRelation), Stings.year[yearRelation], "${yearPillar.ko}년의 ${Pillar.STEMS_KO[yearPillar.stem].toString().josa("은", "는")} 나에게 ${TenGod.ofStem(s.day.stem, yearPillar.stem).ko}", Rough.year[yearRelation])
        val rest = listOf(
            Section("오행의 균형", balance(s)),
            year,
            luckText(s, now),
            Section("기운을 돕는 것", helperAdvice.getValue(s.helper), basis = "${if (s.strong) "신강" else "신약"} 사주에 필요한 ${s.helper.hanja}"),
            Section("오늘의 한마디", today.getValue(s.relation(Saju.dayPillar(now).stemElement)), basis = "오늘은 ${Saju.dayPillar(now).ko}일", rough = Rough.today[s.relation(Saju.dayPillar(now).stemElement)]),
        ) + listOfNotNull(s.boundarySection())
        return Reading("사주", self.verdict, sting.first, listOf(nature) + topics.flatMap { (c, way) -> listOf(way) + SajuTopics.digest(s, c, dom, now) } + rest)
    }
}

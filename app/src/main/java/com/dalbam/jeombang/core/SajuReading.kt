package com.dalbam.jeombang.core

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object SajuReading {
    private class Self(val image: String, val verdict: String, val body: String)

    private val selves = listOf(
        Self("큰 나무", "곧게 자라는 큰 나무로 태어났소", "갑목은 하늘로 곧장 뻗는 큰 나무입니다. 한번 정한 방향은 쉽게 바꾸지 않고, 앞장서서 길을 여는 데 기운이 납니다. 굽히는 일이 서툴러 부딪힐 때가 있으니, 바람 부는 날에는 가지를 조금 흔들어 주는 편이 오래갑니다."),
        Self("덩굴과 꽃", "바위도 타고 넘는 덩굴의 힘이 있소", "을목은 덩굴이고 들꽃입니다. 약해 보여도 어디서든 뿌리를 내리고, 기댈 곳을 찾아 끝내 꼭대기까지 올라갑니다. 사람 사이의 공기를 잘 읽는 대신 속마음을 늦게 꺼내니, 원하는 것은 한 박자 먼저 말해 보세요."),
        Self("한낮의 해", "숨겨도 드러나는 한낮의 해로 태어났소", "병화는 만물을 비추는 해입니다. 있는 자리를 환하게 만들고, 좋고 싫음이 얼굴에 바로 드러납니다. 시작은 누구보다 뜨겁지만 식는 것도 빠르니, 끝맺음을 도와줄 사람이나 약속을 곁에 두면 빛이 오래갑니다."),
        Self("등불", "어두울수록 밝아지는 등불의 사주요", "정화는 밤을 밝히는 등불입니다. 겉은 조용해도 안에는 꺼지지 않는 불씨가 있고, 가까운 사람을 살뜰히 챙깁니다. 작은 말도 오래 품는 편이라, 마음에 남은 일은 그날 안에 털어 내는 습관이 도움이 됩니다."),
        Self("큰 산", "흔들리지 않는 큰 산을 품었소", "무토는 자리를 지키는 산입니다. 믿음직하고 품이 넓어 사람들이 기대러 옵니다. 다만 움직이기까지 시간이 걸려 때를 놓칠 수 있습니다. 칠 할쯤 준비되었다면 먼저 한 걸음을 떼도 괜찮습니다."),
        Self("기름진 밭", "무엇이든 길러 내는 밭의 사주요", "기토는 씨앗을 키우는 밭입니다. 꼼꼼하고 실속 있으며, 사람이든 일이든 맡으면 알차게 키워 냅니다. 남의 씨앗까지 다 받아 키우다 지치기 쉬우니, 내 몫의 이랑은 따로 남겨 두세요."),
        Self("벼리지 않은 쇠", "단련할수록 빛나는 쇠로 태어났소", "경금은 막 캐낸 단단한 쇠입니다. 옳다고 여기면 물러서지 않고, 결단이 빠르며 의리가 두텁습니다. 말이 칼처럼 날카로워질 때가 있으니, 맞는 말일수록 한 번 식혀서 건네면 사람이 남습니다."),
        Self("보석", "스스로 빛을 아는 보석의 사주요", "신금은 잘 다듬은 보석입니다. 감각이 섬세하고 기준이 높아 남들이 못 보는 차이를 알아챕니다. 그만큼 스스로에게도 엄격하니, 흠을 찾는 눈으로 잘된 점도 함께 세어 주세요."),
        Self("큰 강", "막아도 길을 내는 큰 강이 흐르오", "임수는 바다로 가는 큰 강입니다. 생각의 폭이 넓고 변화를 겁내지 않으며, 막히면 돌아서라도 길을 냅니다. 여러 갈래로 흩어지면 깊이가 얕아지니, 한 해에 한 물길만 크게 파 보세요."),
        Self("이슬비", "소리 없이 스며드는 비의 사주요", "계수는 땅을 적시는 이슬비입니다. 조용히 스며들어 사람의 마음을 움직이고, 직감이 남다릅니다. 주변 기분에 쉽게 물드니, 혼자 맑아지는 시간을 하루에 조금이라도 꼭 두는 편이 좋습니다."),
    )

    private val yearLuck = mapOf(
        Relation.PEER to "나와 닮은 기운이 들어오는 해입니다. 동료와 경쟁자가 함께 늘어납니다. 혼자 다 쥐기보다 몫을 먼저 정하고 손잡으면 힘이 배가 되고, 돈을 빌려주는 일은 신중할수록 좋습니다.",
        Relation.OUTPUT to "안에 있던 것이 밖으로 나오는 해입니다. 말과 글, 손재주가 빛을 보기 쉬우니 만들어 둔 것이 있다면 꺼내 보이세요. 말이 앞서 생기는 오해만 조심하면 됩니다.",
        Relation.WEALTH to "움직인 만큼 손에 잡히는 해입니다. 일감과 기회가 눈앞에 자주 보입니다. 욕심껏 다 잡으려 하면 몸이 먼저 지치니, 가장 확실한 것부터 챙기세요.",
        Relation.OFFICER to "책임이 커지는 해입니다. 자리, 시험, 평가처럼 이름이 걸린 일이 들어옵니다. 부담스러워도 약속과 규칙을 지키면 그 무게가 그대로 신용으로 남습니다.",
        Relation.RESOURCE to "배우고 채우는 해입니다. 도와주는 어른이나 좋은 스승, 문서 운이 따릅니다. 서둘러 벌이기보다 익히고 준비할 때 다음 걸음이 커집니다.",
    )

    private val love = mapOf(
        Relation.PEER to "친구처럼 편한 사이에서 정이 깊어집니다. 자존심이 맞부딪히면 오래 가니, 이기고 지는 이야기로 끌고 가지 마세요. 각자의 시간을 존중해 주는 사람이 잘 맞습니다.",
        Relation.OUTPUT to "표현이 풍부하고 상대를 즐겁게 해 줍니다. 마음이 끌리면 숨기지 못하는 편입니다. 상대의 서툰 점을 짚는 말만 줄이면 관계가 훨씬 부드러워집니다.",
        Relation.WEALTH to "챙겨 주고 움직이는 것으로 사랑을 보여 줍니다. 현실 감각이 좋아 함께 살림을 꾸리기에 든든합니다. 결과보다 마음을 먼저 물어봐 주면 상대가 더 가까이 옵니다.",
        Relation.OFFICER to "진지하고 책임감 있는 사랑을 합니다. 가벼운 만남보다 믿을 수 있는 한 사람을 찾습니다. 상대의 기대에 맞추느라 내 마음을 뒤로 미루지 않는 것이 숙제입니다.",
        Relation.RESOURCE to "사랑받고 이해받을 때 가장 빛납니다. 정신적으로 통하는 사람에게 끌립니다. 기다리기만 하면 인연이 지나가니, 먼저 안부를 묻는 쪽이 되어 보세요.",
    )
    private val money = mapOf(
        Relation.PEER to "사람을 통해 돈이 들어오고 사람을 통해 나갑니다. 함께 하는 일에서는 나누는 기준을 글로 남기세요. 자동으로 떼어 두는 저축이 가장 잘 맞습니다.",
        Relation.OUTPUT to "재주가 곧 밑천입니다. 내가 만든 것, 내가 하는 말이 돈이 되기 쉽습니다. 버는 재미만큼 쓰는 재미도 아니, 들어온 날 바로 몫을 나눠 두세요.",
        Relation.WEALTH to "돈의 흐름을 읽는 눈이 있습니다. 기회를 빨리 알아채고 셈이 분명합니다. 한 번에 크게 벌리기보다 여러 번 거두는 방식이 재물을 지켜 줍니다.",
        Relation.OFFICER to "꾸준한 자리에서 재물이 쌓입니다. 요행보다 신용이 돈을 부르는 사주입니다. 체면 때문에 나가는 돈이 없는지만 살펴보세요.",
        Relation.RESOURCE to "아는 것이 재물이 됩니다. 자격과 공부, 문서가 돈길을 엽니다. 결정이 늦어 기회를 놓칠 수 있으니, 기준을 미리 정해 두면 망설임이 줄어듭니다.",
    )
    private val work = mapOf(
        Relation.PEER to "내 방식대로 할 수 있는 일에서 힘이 납니다. 독립적인 업무나 동료와 나란히 뛰는 일이 맞습니다. 남의 지시에 갇히면 금세 답답해지니 맡은 범위를 분명히 하세요.",
        Relation.OUTPUT to "만들고 설명하고 보여 주는 일이 맞습니다. 틀에 박힌 일보다 새로 짜는 일에서 실력이 드러납니다. 마감과 형식을 지키는 짝이 있으면 성과가 커집니다.",
        Relation.WEALTH to "성과가 눈에 보이는 일이 맞습니다. 사람을 상대하고 자원을 굴리는 데 재주가 있습니다. 일을 많이 벌이는 편이니 접을 일을 먼저 고르는 연습이 필요합니다.",
        Relation.OFFICER to "맡은 책임을 끝까지 지는 일이 맞습니다. 조직 안에서 믿음을 얻고 차근차근 올라갑니다. 모든 짐을 혼자 지지 말고 나눌 사람을 키우세요.",
        Relation.RESOURCE to "배우고 정리하고 가르치는 일이 맞습니다. 깊이 파고드는 만큼 전문가로 인정받습니다. 준비가 길어지기 쉬우니 내보이는 날짜를 먼저 정해 두세요.",
    )

    private val helperAdvice = mapOf(
        Element.WOOD to "나무 기운이 힘이 됩니다. 아침 산책, 초록빛 물건, 새로 배우는 일이 기운을 살립니다. 방향은 동쪽입니다.",
        Element.FIRE to "불 기운이 힘이 됩니다. 햇볕을 쬐고 사람을 만나는 일, 붉은빛 소품이 기운을 살립니다. 방향은 남쪽입니다.",
        Element.EARTH to "흙 기운이 힘이 됩니다. 규칙적인 끼니, 정돈된 방, 누런빛 물건이 중심을 잡아 줍니다. 방향은 가운데, 곧 머무는 자리입니다.",
        Element.METAL to "쇠 기운이 힘이 됩니다. 버릴 것을 버리고 끝맺는 일, 흰빛과 금속 소품이 기운을 살립니다. 방향은 서쪽입니다.",
        Element.WATER to "물 기운이 힘이 됩니다. 충분한 잠, 물가 산책, 검은빛이나 짙푸른 물건이 기운을 살립니다. 방향은 북쪽입니다.",
    )

    private val today = mapOf(
        Relation.PEER to "사람과 어깨를 겨누는 날입니다. 고집을 한 번 접으면 편이 생깁니다.",
        Relation.OUTPUT to "말과 재주가 잘 풀리는 날입니다. 미뤄 둔 이야기를 꺼내기 좋습니다.",
        Relation.WEALTH to "실속을 챙기기 좋은 날입니다. 작은 돈의 드나듦을 한번 살펴보세요.",
        Relation.OFFICER to "할 일이 또렷해지는 날입니다. 약속 시간만 잘 지켜도 점수를 땁니다.",
        Relation.RESOURCE to "도움을 받기 좋은 날입니다. 모르는 것은 물어보고, 쉬는 시간도 챙기세요.",
    )

    private fun balance(s: Saju): String {
        val most = s.counts.maxBy { it.value }
        val none = s.counts.filterValues { it == 0 }.keys
        val head = "${if (s.hour == null) "여섯" else "여덟"} 글자 가운데 ${most.key.ko} 기운이 ${most.value}개로 가장 많습니다. "
        val lack = if (none.isEmpty()) "다섯 기운이 빠짐없이 들어 있어 치우쳤을 때 돌아오는 힘이 있습니다. "
        else "${none.joinToString(", ") { it.ko }} 기운은 비어 있어, 그 자리는 습관과 사람으로 채우게 됩니다. "
        val power = if (s.strong) "나를 돕는 기운이 넉넉한 사주라, 쌓아 두기보다 밖으로 쓰고 나눌 때 운이 트입니다."
        else "내 기운을 밖에 많이 쓰는 사주라, 혼자 버티기보다 배우고 기대며 힘을 모을 때 운이 트입니다."
        return head + lack + power
    }

    /** 토픽 풀이는 일간을 뺀 글자 가운데 가장 많은 관계를 따른다. 같으면 월지의 관계가 먼저다. */
    private fun dominant(s: Saju): Relation {
        val monthRelation = s.relation(s.month.branchElement)
        fun count(r: Relation) = s.relationCount(r) - if (r == Relation.PEER) 1 else 0
        val max = Relation.entries.maxOf(::count)
        return if (count(monthRelation) == max) monthRelation else Relation.entries.first { count(it) == max }
    }

    private fun luckText(s: Saju, now: LocalDate): Section {
        val age = now.year - s.birth.date.year + 1
        val current = s.luck.lastOrNull { it.startAge <= age }
            ?: return Section("지금의 대운", "첫 대운은 ${s.luck.first().startAge}세에 시작됩니다. 그 전까지는 타고난 달의 기운 안에서 자랍니다.")
        val r = s.relation(current.pillar.stemElement)
        val mood = when (r) {
            Relation.PEER -> "내 힘으로 서는 시기입니다. 독립과 경쟁이 함께 찾아옵니다."
            Relation.OUTPUT -> "재주를 펼치는 시기입니다. 만들고 표현한 것이 이름이 됩니다."
            Relation.WEALTH -> "거두는 시기입니다. 살림과 사업, 현실의 문제가 중심에 놓입니다."
            Relation.OFFICER -> "자리를 얻는 시기입니다. 책임이 무거워지는 만큼 이름도 서게 됩니다."
            Relation.RESOURCE -> "채우는 시기입니다. 공부와 도움, 쉼이 다음 십 년의 밑천이 됩니다."
        }
        return Section("지금의 대운", "세는나이 ${current.startAge}세부터 열 해 동안 ${current.pillar.ko} 대운입니다. $mood")
    }

    fun read(s: Saju, concern: Concern, now: LocalDate = LocalDate.now()): Reading {
        val self = selves[s.day.stem]
        val sting = Stings.selves[s.day.stem]
        val dom = dominant(s)
        val domBasis = "내 글자 가운데 ${dom.ko.josa("이", "가")} ${s.relationCount(dom)}개로 가장 두드러짐"
        val nowInstant = now.atTime(LocalTime.NOON).atZone(ZoneId.of("Asia/Seoul")).toInstant()
        val sajuYear = Saju.sajuYear(nowInstant)
        val yearPillar = Saju.yearPillar(sajuYear)
        val nature = Section("타고난 바탕, ${self.image}", self.body, sting.second, "일간 ${Pillar.STEMS_KO[s.day.stem]}(${s.day.stemHanja})")
        val topics = listOf(
            Concern.LOVE to Section("연애", love.getValue(dom), Stings.love[dom], domBasis),
            Concern.MONEY to Section("재물", money.getValue(dom), Stings.money[dom], domBasis),
            Concern.WORK to Section("일", work.getValue(dom), Stings.work[dom], domBasis),
        )
        val yearRelation = s.relation(yearPillar.stemElement)
        val year = Section("${sajuYear}년 ${yearPillar.ko}년 운", yearLuck.getValue(yearRelation), Stings.year[yearRelation], "${yearPillar.ko}년의 ${Pillar.STEMS_KO[yearPillar.stem].toString().josa("은", "는")} 나에게 ${TenGod.ofStem(s.day.stem, yearPillar.stem).ko}")
        val rest = listOf(
            Section("오행의 균형", balance(s)),
            year,
            luckText(s, now),
            Section("기운을 돕는 것", helperAdvice.getValue(s.helper), basis = "${if (s.strong) "신강" else "신약"} 사주에 필요한 ${s.helper.hanja}"),
            Section("오늘의 한마디", today.getValue(s.relation(Saju.dayPillar(now).stemElement)), basis = "오늘은 ${Saju.dayPillar(now).ko}일"),
        ) + listOfNotNull(s.boundarySection())
        return Reading("사주", self.verdict, sting.first, arrange(concern, nature, topics, rest))
    }
}

/** 고른 궁금증을 맨 앞에 놓는다. */
internal fun arrange(
    concern: Concern,
    nature: Section,
    topics: List<Pair<Concern, Section>>,
    rest: List<Section>,
): List<Section> {
    val picked = topics.firstOrNull { it.first == concern }?.second
    return listOfNotNull(picked) + nature + rest + topics.filter { it.first != concern }.map { it.second }
}

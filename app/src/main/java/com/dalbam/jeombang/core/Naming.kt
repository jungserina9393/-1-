package com.dalbam.jeombang.core

/**
 * 사주에 필요한 기운을 소리로 채우는 한글 이름을 고른다.
 * 첫소리의 오행은 작명에서 널리 쓰는 기준(ㄱㅋ 나무, ㄴㄷㄹㅌ 불, ㅇㅎ 흙, ㅅㅈㅊ 쇠, ㅁㅂㅍ 물)을 따른다.
 * 한자의 뜻과 획수는 다루지 않는다.
 */
object Naming {
    const val NOTE = "정확한 건 작명소 가시오. 재미로 보는 이름"

    private const val CHO = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"

    fun sound(c: Char): Element = when (CHO[(c - '가') / 588]) {
        'ㄱ', 'ㄲ', 'ㅋ' -> Element.WOOD
        'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅌ' -> Element.FIRE
        'ㅇ', 'ㅎ' -> Element.EARTH
        'ㅁ', 'ㅂ', 'ㅃ', 'ㅍ' -> Element.WATER
        else -> Element.METAL
    }

    private val girls = ("가은 가윤 가온 가연 경서 경민 규리 규린 규나 고은 가빈 가희 나윤 나은 나연 나경 나현 다은 다인 다현 다윤 다경 도연 도희 도은 리아 라온 라희 " +
        "로은 태희 태린 민서 민경 민아 민지 민채 미소 미나 보민 보경 보라 보나 봄이 별하 서윤 서연 서현 서진 서경 서아 서희 세린 세아 소윤 소율 소민 소연 수빈 수민 수경 수아 " +
        "승아 시은 시아 시연 솔비 슬기 아린 아윤 아영 아름 여름 여울 연서 연우 연두 예나 예린 예빈 예서 예진 예지 유나 유림 유진 윤서 윤아 윤슬 은채 은서 은별 은교 인서 " +
        "이든 이서 이나 이솔 재이 정민 주아 주하 주은 지민 지아 지안 지우 지유 지윤 지수 지원 지혜 채린 채원 채윤 채은 초롱 하늘 하린 하윤 하은 하율 하람 하경 한별 한결 혜린 혜원 혜인 희수 현서").split(" ")
    private val boys = ("건우 건호 건율 규민 규현 규빈 강민 가온 경민 경준 도윤 도현 도영 도훈 도하 도겸 다온 다빈 동현 동욱 라온 로운 태민 태양 태오 태윤 태준 태현 태경 민규 민기 민재 민준 민호 민성 " +
        "민혁 범준 범수 병준 보겸 봄결 서준 서진 서우 서율 선규 선우 성민 성준 성현 성호 세준 세현 수호 수현 승민 승현 승우 승기 시우 시온 시윤 시원 은우 은호 은찬 " +
        "연우 연호 영민 영재 예준 예찬 우빈 우주 우진 유건 유준 유찬 윤기 윤우 윤호 이안 이든 이준 인규 재민 재윤 재현 재원 재하 정민 정우 정현 주원 주혁 주호 준서 준영 준우 준호 준혁 준기 " +
        "지호 지환 지훈 지후 지한 진우 진호 찬우 찬영 찬민 하람 하준 하진 하율 한결 한빈 한솔 해솔 현규 현민 현빈 현서 현수 현우 현준 현진 호준 훈민").split(" ")

    /** 성과 붙여 읽을 때 다른 낱말로 들리는 소리. */
    private val odd = listOf("강도", "강간", "고민", "고자", "고소", "고기", "공범", "구더", "나태", "노도", "노숙", "도둑", "도주", "도박", "마약", "문신", "문제", "방귀", "방탕",
        "배고", "배신", "변태", "변기", "사기", "사시", "소개", "신고", "신경", "안가", "안보", "안나", "안아", "안서", "오규", "오라", "오해", "유산", "유서", "이별", "인제", "임신", "전도", "주범", "주정", "지진",
        "피소", "하인", "하녀", "한숨", "한심", "황태", "명태", "원수", "선수", "여우", "연기", "조규", "최고", "천하", "남아", "국수", "제이", "장기", "장미", "정기", "허세", "홍수", "우유", "송이")

    fun validSurname(v: String) = v.length in 1..2 && v.all { it in '가'..'힣' }

    private fun flow(from: Element, to: Element) = when (to) {
        from.generates, from.generatedBy -> 3
        from -> 1
        else -> -3
    }

    /** 점수가 같으면 여덟 글자로 정해지는 순서를 써서 같은 사주는 늘 같은 이름이 나온다. */
    fun pick(s: Saju, surname: String): List<String> {
        val seed = s.pillars.fold(7) { a, p -> a * 31 + p.stem * 12 + p.branch }
        val ranked = (if (s.birth.gender == Gender.MALE) boys else girls)
            .filter { n -> n.any { sound(it) == s.helper } && n[0] != surname.last() && odd.none { it in surname + n } }
            .sortedWith(compareByDescending<String> { score(s, surname, it) }.thenBy { (it.hashCode() xor seed) * -1640531527 })
        val picked = mutableListOf<String>()
        ranked.forEach { n -> if (picked.size < 5 && picked.none { it[0] == n[0] || it[1] == n[1] }) picked += n }
        ranked.forEach { n -> if (picked.size < 5 && n !in picked && picked.count { it[1] == n[1] } < 2) picked += n }
        ranked.forEach { n -> if (picked.size < 5 && n !in picked) picked += n }
        return picked
    }

    fun score(s: Saju, surname: String, name: String): Int {
        val (a, b) = name.map(::sound)
        val breaker = Element.entries.first { it.controls == s.helper }
        return listOf(a, b).sumOf { (if (it == s.helper) 4 else if (it == s.helper.generatedBy) 1 else if (it == breaker) -2 else 0).toInt() } +
            flow(sound(surname.last()), a) + flow(a, b)
    }

    private val feel = mapOf(
        Element.WOOD to "단단하게 여는 소리", Element.FIRE to "혀끝에서 밝게 구르는 소리", Element.EARTH to "둥글고 편안한 소리",
        Element.METAL to "맑고 또렷한 소리", Element.WATER to "입술이 닿는 부드러운 소리",
    )
    private val sharp = mapOf(
        Element.WOOD to "밀고 나갈 힘을 이름에라도 넣으시오", Element.FIRE to "숫기가 없으니 이름이라도 밝게 지으시오",
        Element.EARTH to "진득하질 못하니 이름이라도 묵직하게 지으시오", Element.METAL to "거절을 못 하니 이름이라도 똑 부러지게 지으시오",
        Element.WATER to "융통성이 없으니 이름이라도 부드럽게 지으시오",
    )
    private val letters = mapOf(
        Element.WOOD to "ㄱ, ㅋ", Element.FIRE to "ㄴ, ㄷ, ㄹ, ㅌ", Element.EARTH to "ㅇ, ㅎ", Element.METAL to "ㅅ, ㅈ, ㅊ", Element.WATER to "ㅁ, ㅂ, ㅍ",
    )

    private fun describe(s: Saju, name: String): String {
        val (a, b) = name.map(::sound)
        val shape = if (a == b) "${feel.getValue(a).josa("이", "가")} 두 번 이어져요." else "${feel.getValue(a)}로 열고 ${feel.getValue(b)}로 닫아요."
        val need = if (a == s.helper && b == s.helper) "두 글자 모두 사주에 필요한 ${s.helper.ko} 소리예요."
        else "'${name[if (a == s.helper) 0 else 1]}'에 사주에 필요한 ${s.helper.ko} 소리가 들었어요."
        return "$shape $need"
    }

    private fun basis(surname: String, name: String) = (surname.takeLast(1) + name).map { "$it(${sound(it).hanja})" }.joinToString(" ")

    fun read(s: Saju, surname: String): Reading {
        val names = pick(s, surname)
        val breaker = Element.entries.first { it.controls == s.helper }
        val sections = names.mapIndexed { i, n ->
            val say = NamingMore.line(n)
            Section(surname + n, "${describe(s, n)} ${say.first}", NamingMore.stings[i], "소리 오행 ${basis(surname, n)}", "${describe(s, n).replace("이어져요", "이어지오").replace("닫아요", "닫소").replace("소리예요", "소리요").replace("들었어요", "들었소")} ${say.second}")
        } + NamingMore.sections(s, surname, names) + listOf(
            Section("이 소리를 고른 까닭", "이 사주에는 ${s.helper.ko} 기운이 필요해요. 이름의 첫소리로 치면 ${letters.getValue(s.helper)}이에요. " +
                "반대로 ${letters.getValue(breaker)}은 그 기운을 누르는 소리라 점수를 깎았어요.",
                basis = "${if (s.strong) "신강" else "신약"} 사주에 필요한 ${s.helper.hanja}. ${breaker.hanja}은 ${s.helper.hanja}을 누름".replace("火은", "火는").replace("土은", "土는").replace("水은", "水는").replace("火을", "火를").replace("土을", "土를").replace("水을", "水를")),
            Section("정하기 전에", "성까지 붙여 열 번 소리 내어 불러 보세요. 별명으로 바뀌기 쉬운지, 가족 이름과 헷갈리지 않는지도 보세요. " +
                "여기서는 한글 소리만 봐요. 한자의 뜻과 획수, 이름에 쓸 수 있는 한자인지는 작명소에서 확인하세요.",
                rough = "성까지 붙여 열 번 부르시오. 입이 꼬이면 버리시오. 여기서는 한글 소리만 보오. 한자 뜻과 획수, 써도 되는 한자인지는 작명소에 가서 돈 내고 물으시오."),
        )
        return Reading("이름 추천", "${s.helper.ko} 소리가 든 이름을 골랐소", sharp.getValue(s.helper), sections, names.first(), figureLabel = "으뜸으로 권하는 이름", note = NOTE)
    }
}

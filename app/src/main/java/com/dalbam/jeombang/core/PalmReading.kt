package com.dalbam.jeombang.core

enum class PalmLine(val title: String, val question: String, val hint: String) {
    SHAPE("손 모양", "손바닥과 손가락 생김새는 어떻소?", "손을 펴고 전체 모양을 보세요."),
    LIFE("생명선", "엄지를 감싸 도는 줄은 어떻소?", "엄지와 검지 사이에서 시작해 손목 쪽으로 둥글게 내려갑니다."),
    HEAD("두뇌선", "손바닥 한가운데를 가로지르는 줄은 어떻소?", "생명선과 비슷한 곳에서 시작해 새끼손가락 쪽으로 건너갑니다."),
    HEART("감정선", "손가락 바로 아래 가로줄은 어떻소?", "새끼손가락 아래에서 시작해 검지 쪽으로 올라갑니다."),
    FATE("운명선", "가운뎃손가락으로 올라가는 세로줄은 어떻소?", "없는 사람도 많습니다. 흐리면 없음을 고르세요."),
}

enum class PalmChoice(val line: PalmLine, val label: String, val body: String) {
    EARTH(PalmLine.SHAPE, "네모난 손바닥, 짧은 손가락", "네모난 손바닥에 짧은 손가락은 흙의 손입니다. 말보다 손이 먼저 움직이고, 약속을 지키는 것으로 믿음을 얻습니다. 낯선 변화가 오면 천천히, 그러나 확실하게 내 것으로 만듭니다."),
    AIR(PalmLine.SHAPE, "네모난 손바닥, 긴 손가락", "네모난 손바닥에 긴 손가락은 바람의 손입니다. 생각이 빠르고 말로 풀어내는 재주가 있습니다. 머리가 쉬지 않아 지치기 쉬우니, 몸을 쓰는 취미가 균형을 잡아 줍니다."),
    FIRE(PalmLine.SHAPE, "긴 손바닥, 짧은 손가락", "긴 손바닥에 짧은 손가락은 불의 손입니다. 마음이 동하면 바로 뛰어들고, 주변까지 들뜨게 만듭니다. 시작할 때 끝나는 날도 함께 정해 두면 열정이 결실로 남습니다."),
    WATER(PalmLine.SHAPE, "긴 손바닥, 긴 손가락", "긴 손바닥에 긴 손가락은 물의 손입니다. 느끼는 폭이 넓고 상상력이 풍부합니다. 남의 감정까지 짊어지기 쉬우니, 내 기분과 남의 기분을 나눠 적어 보는 것도 좋습니다."),
    LIFE_LONG(PalmLine.LIFE, "크고 둥글게", "생명선이 크게 돕니다. 손금에서는 기력과 활동 범위가 넓다고 봅니다. 사람과 장소를 가리지 않고 뛰어드는 힘이 있으니, 무대를 넓힐수록 살아납니다."),
    LIFE_CLOSE(PalmLine.LIFE, "엄지 가까이 좁게", "생명선이 엄지 가까이 돕니다. 손금에서는 힘을 아껴 쓰는 신중한 사람으로 봅니다. 줄의 길이는 수명과 상관없으니 염려 마세요. 쉬는 날을 먼저 정해 두면 꾸준함이 무기가 됩니다."),
    LIFE_BROKEN(PalmLine.LIFE, "끊기거나 갈라짐", "생명선이 중간에 갈라집니다. 손금에서는 삶의 터전이나 방식이 한 번 크게 바뀐다고 봅니다. 나쁜 뜻이 아니라 새 길로 갈아타는 표시이니, 변화가 오면 피하지 말고 골라 타세요."),
    HEAD_STRAIGHT(PalmLine.HEAD, "곧고 길게", "두뇌선이 곧게 뻗었습니다. 손금에서는 셈이 정확하고 현실을 보는 눈이 밝다고 봅니다. 숫자와 절차가 있는 일에서 강합니다. 정답이 없는 문제에서는 남의 느낌도 자료로 삼아 보세요."),
    HEAD_CURVED(PalmLine.HEAD, "아래로 휘어짐", "두뇌선이 아래로 휘었습니다. 손금에서는 상상력과 감수성이 풍부하다고 봅니다. 글, 그림, 기획처럼 없는 것을 떠올리는 일이 맞습니다. 떠오른 생각은 그 자리에서 적어 두세요."),
    HEAD_SHORT(PalmLine.HEAD, "짧고 또렷하게", "두뇌선이 짧고 또렷합니다. 손금에서는 결정이 빠르고 군더더기가 없다고 봅니다. 현장에서 바로 판단하는 일이 맞습니다. 큰 결정만은 하룻밤 재워 두면 실수가 줄어듭니다."),
    HEART_INDEX(PalmLine.HEART, "검지까지 길게", "감정선이 검지 쪽까지 닿습니다. 손금에서는 사랑에 이상이 높고 한결같다고 봅니다. 마음을 주면 오래갑니다. 상대가 완벽하지 않아도 괜찮다고 여길 때 인연이 깊어집니다."),
    HEART_MIDDLE(PalmLine.HEART, "중지 아래에서 휘어 오름", "감정선이 중지 아래로 휘어 오릅니다. 손금에서는 끌림에 솔직하고 표현이 뜨겁다고 봅니다. 시작이 빠른 만큼, 상대의 속도를 한 번 물어봐 주면 더 오래갑니다."),
    HEART_FLAT(PalmLine.HEART, "짧고 곧게", "감정선이 짧고 곧습니다. 손금에서는 감정에 휘둘리지 않고 행동으로 마음을 보인다고 봅니다. 담백함이 매력이지만, 가끔은 좋아한다는 말을 소리 내어 해 주세요."),
    FATE_CLEAR(PalmLine.FATE, "또렷하게 올라감", "운명선이 또렷합니다. 손금에서는 한 길을 꾸준히 걸어 재물과 자리를 쌓는다고 봅니다. 방향을 자주 바꾸기보다 깊이 파는 쪽이 이롭고, 신용이 곧 재산이 됩니다."),
    FATE_BROKEN(PalmLine.FATE, "끊기며 이어짐", "운명선이 끊기며 이어집니다. 손금에서는 여러 일을 거치며 재주를 모은다고 봅니다. 돈줄도 하나보다 여럿이 맞습니다. 옮길 때마다 남는 것을 하나씩 챙기면 빈손이 되지 않습니다."),
    FATE_NONE(PalmLine.FATE, "없거나 아주 흐림", "운명선이 보이지 않습니다. 손금에서는 정해진 길 없이 스스로 만들어 간다고 봅니다. 틀에 매이지 않는 만큼 자유롭습니다. 재물은 규칙이 지켜 주니 저축하는 날만은 정해 두세요."),
}

object PalmReading {
    fun choices(line: PalmLine) = PalmChoice.entries.filter { it.line == line }

    private val verdicts = mapOf(
        PalmChoice.EARTH to "묵묵히 쌓아 끝내 이루는 손이오",
        PalmChoice.AIR to "말 한마디로 길을 여는 손이오",
        PalmChoice.FIRE to "먼저 불을 지피는 손이오",
        PalmChoice.WATER to "남의 마음을 읽어 내는 손이오",
    )

    fun read(picks: Map<PalmLine, PalmChoice>, concern: Concern): Reading {
        fun section(title: String, l: PalmLine) = picks.getValue(l).let { Section(title, it.body, Stings.palm[it]) }
        val shape = picks.getValue(PalmLine.SHAPE)
        return Reading(
            "손금", verdicts.getValue(shape), Stings.palm.getValue(shape),
            arrange(
                concern,
                nature = Section("타고난 손", shape.body),
                topics = listOf(
                    Concern.LOVE to section("감정선으로 본 연애", PalmLine.HEART),
                    Concern.MONEY to section("운명선으로 본 재물", PalmLine.FATE),
                    Concern.WORK to section("두뇌선으로 본 일", PalmLine.HEAD),
                ),
                rest = listOf(section("생명선", PalmLine.LIFE)),
            ),
        )
    }
}

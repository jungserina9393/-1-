package com.dalbam.jeombang.core

/**
 * 독하게 말할 때 쓰는 한마디. 버릇과 선택만 찌르고, 생김새를 깎아내리거나 병, 죽음, 사고를 점치지 않는다.
 */
object Stings {
    /** 부적에 적는 말과 그 아래 '들킨 속마음'. 일간 순서(갑~계). */
    val selves = listOf(
        "고집을 소신이라 우기고 있소" to "틀린 걸 알고도 물러서지 않은 적, 한두 번이 아닐 것이오.",
        "착한 척하지만 계산은 다 끝났소" to "괜찮다고 웃으면서 속으로는 누가 뭘 했는지 다 적어 두었소.",
        "시작만 요란하고 끝은 남이 냈소" to "벌여 놓고 식어 버린 일, 지금 세 개는 떠오를 것이오.",
        "잊은 척하지만 하나도 안 잊었소" to "몇 해 전 그 말, 토씨까지 기억하고 있지 않소.",
        "신중한 게 아니라 겁이 난 것이오" to "생각해 보겠다던 그 일, 답은 진작 알고 있었소.",
        "남 챙기다 정작 제 밥은 굶었소" to "거절 못 해 떠안고는, 알아주지 않는다고 서운해하고 있소.",
        "솔직한 게 아니라 말이 센 것이오" to "맞는 말 하고 사람 잃은 적, 분명히 있소.",
        "눈은 높은데 티를 안 내고 있소" to "속으로 점수 매기는 그 버릇, 상대도 슬슬 눈치챘소.",
        "자유로운 게 아니라 도망친 것이오" to "답답해지면 사라지고, 연락은 나중에 하겠다 하지 않소.",
        "혼자 소설 쓰고 혼자 상처받았소" to "답장 한 줄로 결말까지 지어 본 밤이 많을 것이오.",
    )

    val love = mapOf(
        Relation.PEER to "사랑싸움도 이기려 드니 옆자리가 비는 것이오.",
        Relation.OUTPUT to "잘해 주고 말 한마디로 다 까먹고 있소.",
        Relation.WEALTH to "사 주고 챙겨 주면 다 된 줄 아오. 마음은 물어봤소?",
        Relation.OFFICER to "괜찮다는 말, 사실은 하나도 안 괜찮았소.",
        Relation.RESOURCE to "기다리면 온다고 믿는 사이, 그 사람은 이미 지나갔소.",
    )
    val money = mapOf(
        Relation.PEER to "빌려준 돈 떠오르는 사람, 하나 있지 않소.",
        Relation.OUTPUT to "버는 재주는 있는데 통장이 증거를 못 대고 있소.",
        Relation.WEALTH to "돈 냄새는 잘 맡으면서 나가는 문은 활짝 열어 두었소.",
        Relation.OFFICER to "체면값으로 나간 돈만 모았어도 진작 달라졌소.",
        Relation.RESOURCE to "알아보기만 백 번, 산 것은 하나도 없소.",
    )
    val work = mapOf(
        Relation.PEER to "윗사람이 답답한 게 아니라 누구 밑에도 있기 싫은 것이오.",
        Relation.OUTPUT to "아이디어는 넘치는데 마감은 늘 남의 이야기요.",
        Relation.WEALTH to "일을 잘하는 게 아니라 못 버리는 것이오.",
        Relation.OFFICER to "책임감이라 부르지만, 남에게 맡기질 못하는 것이오.",
        Relation.RESOURCE to "준비가 덜 된 게 아니라 평가받기 싫은 것이오.",
    )
    val year = mapOf(
        Relation.PEER to "올해는 친한 사람과 돈 얘기 하다 틀어지기 쉽소.",
        Relation.OUTPUT to "올해는 입이 복도 부르고 화도 부르오.",
        Relation.WEALTH to "올해 다 잡으려 들면 다 놓치오.",
        Relation.OFFICER to "올해는 미뤄 둔 책임이 제 발로 찾아오오.",
        Relation.RESOURCE to "올해도 배우기만 하고 써먹지 않을 셈이오?",
    )

    val face = mapOf<Any, String>(
        FaceShape.LONG to "생각이 깊은 게 아니라 너무 많은 것이오",
        FaceShape.TAPERED to "눈길은 끌어 놓고 책임은 안 지오",
        FaceShape.BALANCED to "좋은 사람 노릇에 지쳐 있소",
        FaceShape.SQUARE to "사과하느니 연을 끊을 사람이오",
        FaceShape.ROUND to "웃고 있지만 싫은 사람은 다 정해 두었소",
        Zone.UPPER to "계획은 완벽한데 시작한 게 없소.",
        Zone.MIDDLE to "일단 지르고 수습은 내일의 나에게 맡기오.",
        Zone.LOWER to "버티는 건 잘하는데, 버틸 자리인지는 안 따져 보았소.",
        Zone.EVEN to "두루 잘하니 아무도 무엇을 제일 잘하는지 모르오.",
        EyeType.WIDE to "표정 관리, 한 번도 성공한 적 없소.",
        EyeType.CALM to "다 보고도 모른 척한 일이 여럿이오.",
        EyeType.LONG to "아무렇지 않은 척, 혼자 다 지켜보고 있었소.",
        GapType.WIDE to "너그러운 게 아니라 귀찮은 것이오.",
        GapType.EVEN to "어느 편이냐 물으면 늘 말을 돌리오.",
        GapType.CLOSE to "하나에 꽂히면 곁의 사람은 안 보이오.",
        NoseType.BROAD to "기분 좋으면 지갑부터 여니 돈이 앉을 새가 없소.",
        NoseType.EVEN to "크게 잃은 적 없다고 자랑하지만, 크게 건 적도 없소.",
        NoseType.SLIM to "아낀 돈으로 결국 비싼 것 하나를 사고 말았소.",
        MouthType.FULL to "정 주고 상처받기를 취미처럼 하고 있소.",
        MouthType.WIDE to "큰소리친 약속, 아직 안 지킨 게 있소.",
        MouthType.NEAT to "말 안 하면 모르오. 그래 놓고 서운해하지 마시오.",
    )

    val palm = mapOf(
        PalmChoice.EARTH to "변한 게 없는 게 아니라 변하기 싫은 것이오",
        PalmChoice.AIR to "말로는 벌써 세 번 성공했소",
        PalmChoice.FIRE to "불같이 사랑하고 재같이 식었소",
        PalmChoice.WATER to "남의 고민 들어 주다 제 인생을 미뤘소",
        PalmChoice.LIFE_LONG to "기운이 넘치니 쉬는 법을 모르오.",
        PalmChoice.LIFE_CLOSE to "나갈 약속 잡아 놓고 취소되길 빌었소.",
        PalmChoice.LIFE_BROKEN to "갈아엎고 싶은 마음, 지금도 들고 있소.",
        PalmChoice.HEAD_STRAIGHT to "이겨 놓고도 상대가 왜 화났는지 모르오.",
        PalmChoice.HEAD_CURVED to "머릿속에서는 이미 사장이오. 출근은 언제 하오?",
        PalmChoice.HEAD_SHORT to "빨리 정하고 천천히 후회하오.",
        PalmChoice.HEART_INDEX to "그런 사람은 없소. 눈을 조금만 낮추시오.",
        PalmChoice.HEART_MIDDLE to "사흘 만에 빠지고 석 달을 앓았소.",
        PalmChoice.HEART_FLAT to "표현 안 하는 게 멋인 줄 아는데, 상대는 식고 있소.",
        PalmChoice.FATE_CLEAR to "한 우물 파느라 옆에 샘이 솟는 걸 못 보았소.",
        PalmChoice.FATE_BROKEN to "이번엔 다르다는 말, 지난번에도 했소.",
        PalmChoice.FATE_NONE to "자유롭게 산 값을 통장이 치르고 있소.",
    )
}

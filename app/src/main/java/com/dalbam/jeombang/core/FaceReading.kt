package com.dalbam.jeombang.core

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class Pt(val x: Float, val y: Float)

/** 얼굴 인식이 돌려준 윤곽점. 왼쪽, 오른쪽은 사진에서 보이는 쪽과 상관없다. */
data class FaceContours(
    val face: List<Pt>,
    val brows: List<List<Pt>>,
    val eyes: List<List<Pt>>,
    val noseBottom: List<Pt>,
    val upperLip: List<Pt>,
    val lowerLip: List<Pt>,
) {
    val complete
        get() = face.size >= 8 && brows.size == 2 && eyes.size == 2 && brows.all { it.size >= 3 } &&
            eyes.all { it.size >= 4 } && noseBottom.size >= 2 && upperLip.size >= 3 && lowerLip.size >= 3
}

data class FaceMetrics(
    val lengthRatio: Float,
    val jawRatio: Float,
    val upper: Float,
    val middle: Float,
    val lower: Float,
    val eyeOpen: Float,
    val eyeWidth: Float,
    val eyeGap: Float,
    val noseWidth: Float,
    val mouthWidth: Float,
    val lipFullness: Float,
) {
    companion object {
        /** 두 눈을 잇는 선이 수평이 되게 돌린 다음 잰다. 고르지 못한 점이면 null. */
        fun of(raw: FaceContours): FaceMetrics? {
            if (!raw.complete) return null
            fun center(p: List<Pt>) = Pt(p.map { it.x }.average().toFloat(), p.map { it.y }.average().toFloat())
            val (a, b) = raw.eyes.map(::center).sortedBy { it.x }
            val angle = -atan2(b.y - a.y, b.x - a.x)
            fun List<Pt>.level() = map {
                Pt((it.x - a.x) * cos(angle) - (it.y - a.y) * sin(angle), (it.x - a.x) * sin(angle) + (it.y - a.y) * cos(angle))
            }
            fun List<Pt>.w() = maxOf { it.x } - minOf { it.x }
            fun List<Pt>.h() = maxOf { it.y } - minOf { it.y }

            val face = raw.face.level()
            val eyes = raw.eyes.map { it.level() }.sortedBy { e -> e.minOf { it.x } }
            val width = face.w()
            val height = face.h()
            if (width <= 0 || height <= 0) return null
            val top = face.minOf { it.y }
            val chin = face.maxOf { it.y }
            val brow = raw.brows.flatMap { it.level() }.map { it.y }.average().toFloat()
            val nose = raw.noseBottom.level()
            val noseY = nose.maxOf { it.y }
            val mouth = (raw.upperLip + raw.lowerLip).level()
            val mouthY = mouth.map { it.y }.average().toFloat()
            val eyeW = eyes.map { it.w() }.average().toFloat()
            if (eyeW <= 0 || mouth.w() <= 0 || !(top < brow && brow < noseY && noseY < chin)) return null
            return FaceMetrics(
                lengthRatio = height / width,
                jawRatio = widthAt(face, mouthY) / width,
                upper = (brow - top) / height,
                middle = (noseY - brow) / height,
                lower = (chin - noseY) / height,
                eyeOpen = eyes.map { it.h() / it.w() }.average().toFloat(),
                eyeWidth = eyeW / width,
                eyeGap = (eyes[1].minOf { it.x } - eyes[0].maxOf { it.x }) / eyeW,
                noseWidth = nose.w() / width,
                mouthWidth = mouth.w() / width,
                lipFullness = mouth.h() / mouth.w(),
            )
        }

        /** 닫힌 윤곽이 높이 y의 가로선과 만나는 두 끝 사이 거리. */
        private fun widthAt(outline: List<Pt>, y: Float): Float {
            val xs = outline.indices.mapNotNull { i ->
                val p = outline[i]
                val q = outline[(i + 1) % outline.size]
                if ((p.y <= y) == (q.y <= y)) null
                else p.x + (q.x - p.x) * (y - p.y) / (q.y - p.y)
            }
            return if (xs.size < 2) 0f else xs.max() - xs.min()
        }
    }
}

enum class FaceShape(val label: String, val verdict: String, val body: String) {
    LONG("긴 얼굴", "생각이 깊고 배우기를 좋아하는 상이오", "위아래로 긴 얼굴을 관상에서는 나무의 상이라고 합니다. 생각이 깊고 목표가 높으며, 나이가 들어도 배우는 일을 놓지 않습니다. 대신 자기 생각을 잘 굽히지 않습니다. 쉬는 날을 미리 정해 두지 않으면 지칠 때까지 일합니다."),
    TAPERED("갸름한 얼굴", "어디서나 눈에 띄는 상이오", "턱으로 갈수록 갸름해지는 얼굴을 관상에서는 불의 상이라고 합니다. 감각이 빠르고 표현이 분명해서 사람들의 눈에 잘 띕니다. 쉽게 흥분하고 쉽게 지치는 편이니, 처음부터 힘을 다 쓰지 말고 끝까지 할 만큼만 나눠 쓰세요."),
    BALANCED("고른 얼굴", "사람들이 믿고 의논하러 오는 상이오", "길이와 너비가 비슷한 얼굴을 관상에서는 흙의 상이라고 합니다. 한쪽으로 치우치지 않고 믿음을 주어, 사람들이 어려운 일을 의논하러 옵니다. 중간에서 다 받아 주다 지치기 쉬우니 싫은 것은 싫다고 말하세요."),
    SQUARE("각진 얼굴", "맡은 일은 끝까지 해내는 상이오", "턱선이 분명한 얼굴을 관상에서는 쇠의 상이라고 합니다. 의지가 강하고 할 일과 안 할 일을 확실히 나눕니다. 말이 짧아 고집스럽게 보일 수 있으니, 왜 그렇게 정했는지 이유를 한마디 덧붙이세요."),
    ROUND("둥근 얼굴", "사람이 많이 따르는 상이오", "부드럽게 둥근 얼굴을 관상에서는 물의 상이라고 합니다. 처음 보는 사람과도 금방 친해지고 도와주는 사람이 많습니다. 좋은 게 좋다고 넘기다 손해를 보기 쉬우니, 돈과 시간만은 어디까지 내줄지 정해 두세요."),
}

enum class Zone(val title: String, val body: String) {
    UPPER("이마로 본 일", "세 구역 가운데 이마 쪽이 넉넉합니다. 관상에서는 이른 운과 생각하는 힘을 이마에서 봅니다. 기획하고 배우고 방향을 잡는 일에서 먼저 인정받습니다. 생각한 것을 남에게 설명하는 연습을 하면 기회가 늘어납니다."),
    MIDDLE("얼굴 가운데로 본 일", "눈썹에서 코끝까지, 얼굴 가운데가 힘차게 자리 잡았습니다. 관상에서는 한창때의 추진력을 여기서 봅니다. 직접 부딪치며 성과를 내는 일이 맞고, 앞장설수록 운이 붙습니다."),
    LOWER("턱으로 본 일", "코 아래에서 턱까지가 든든합니다. 관상에서는 뒤로 갈수록 커지는 운과 지구력을 여기서 봅니다. 오래 쌓는 일, 사람을 거느리는 일이 맞습니다. 초반 속도가 더디다고 조급해하지 않아도 됩니다."),
    EVEN("고른 세 구역으로 본 일", "이마, 가운데, 턱의 길이가 고르게 나뉘었습니다. 관상에서 말하는 균형 잡힌 상으로, 어느 때에 치우치지 않고 꾸준히 풀립니다. 여러 일을 두루 맡아도 무너지지 않으니, 조율하는 자리가 잘 맞습니다."),
}

enum class EyeType(val body: String) {
    WIDE("동그랗게 열린 눈입니다. 호기심이 많고 감정이 눈에 그대로 비칩니다. 사람들이 쉽게 마음을 열지만, 속내도 쉽게 읽히니 중요한 자리에서는 한 박자 쉬고 답하세요."),
    CALM("알맞게 열린 눈입니다. 보고 듣는 것과 드러내는 것의 균형이 좋습니다. 상황을 정확히 읽고 필요한 만큼만 말하니, 곁에 두고 싶은 사람으로 기억됩니다."),
    LONG("가늘고 긴 눈입니다. 멀리 보고 오래 지켜보는 눈으로, 쉽게 들뜨지 않습니다. 무심해 보인다는 오해를 받기 쉬우니, 반가울 때는 말로 한 번 더 표현해 주세요."),
}

enum class GapType(val body: String) {
    WIDE("눈과 눈 사이가 넓은 편입니다. 마음이 트여 있고 작은 일에 매이지 않습니다. 너그러운 만큼 마감이 느슨해질 수 있으니 날짜만은 꼭 적어 두세요."),
    EVEN("눈과 눈 사이가 알맞습니다. 넓게 보는 힘과 파고드는 힘이 고루 있어, 때에 따라 바꿔 쓸 줄 압니다."),
    CLOSE("눈과 눈 사이가 가까운 편입니다. 한 가지에 깊이 몰두하는 힘이 있고 눈썰미가 정확합니다. 가끔은 멈추고 다른 방법이 없는지도 살펴보세요."),
}

enum class NoseType(val body: String) {
    BROAD("콧방울이 넉넉합니다. 관상에서는 코로 돈복을 보는데, 콧방울이 넉넉하면 크게 버는 상으로 봅니다. 버는 만큼 남에게 잘 쓰기도 하니, 한 달에 쓸 돈을 정해 두면 모입니다."),
    EVEN("콧방울이 얼굴에 알맞습니다. 관상에서는 버는 힘과 지키는 힘이 고르다고 봅니다. 무리한 한 방보다 해마다 조금씩 늘려 가는 길이 가장 잘 맞습니다."),
    SLIM("콧방울이 날렵합니다. 관상에서는 허투루 새는 돈이 적고 셈이 섬세하다고 봅니다. 좋은 물건을 잘 알아보니, 싸게 여럿보다 좋은 것 하나를 고르세요."),
}

enum class MouthType(val body: String) {
    FULL("입술이 도톰합니다. 관상에서는 정이 깊고 애정 표현이 넉넉하다고 봅니다. 같이 밥 먹고 노는 시간이 많을수록 사이가 좋아집니다. 서운한 일은 쌓아 두지 말고 바로 말하세요."),
    WIDE("입매가 시원하게 넓습니다. 관상에서는 마음이 크고 사람을 끄는 힘이 있다고 봅니다. 연애도 솔직하고 화통합니다. 약속을 크게 하기 쉬우니 작은 약속부터 지켜 주면 믿음이 깊어집니다."),
    NEAT("입매가 단정합니다. 관상에서는 말을 아끼고 한 사람에게 진심을 다한다고 봅니다. 천천히 가까워져 오래 갑니다. 말하지 않아도 알겠지 싶은 마음은 꼭 말로 전하세요."),
}

/** 기준값은 ML Kit이 정면 사진에서 잰 값의 가운데쯤에 맞춰 이 앱이 정한 것이며, 의학이나 통계에 근거한 수치가 아니다. */
data class FaceTraits(
    val shape: FaceShape, val zone: Zone, val eye: EyeType, val gap: GapType, val nose: NoseType, val mouth: MouthType,
) {
    companion object {
        fun of(m: FaceMetrics) = FaceTraits(
            shape = when {
                m.lengthRatio > 1.32f -> FaceShape.LONG
                m.jawRatio < 0.80f -> FaceShape.TAPERED
                m.jawRatio > 0.89f -> if (m.lengthRatio < 1.20f) FaceShape.ROUND else FaceShape.SQUARE
                m.lengthRatio < 1.15f -> FaceShape.ROUND
                else -> FaceShape.BALANCED
            },
            zone = run {
                val offsets = listOf(
                    Zone.UPPER to m.upper - 0.215f, Zone.MIDDLE to m.middle - 0.39f, Zone.LOWER to m.lower - 0.395f,
                )
                offsets.maxBy { it.second }.takeIf { it.second > 0.015f }?.first ?: Zone.EVEN
            },
            eye = if (m.eyeOpen > 0.36f) EyeType.WIDE else if (m.eyeOpen < 0.25f) EyeType.LONG else EyeType.CALM,
            gap = if (m.eyeGap > 1.4f) GapType.WIDE else if (m.eyeGap < 1.2f) GapType.CLOSE else GapType.EVEN,
            nose = if (m.noseWidth > 0.27f) NoseType.BROAD else if (m.noseWidth < 0.225f) NoseType.SLIM else NoseType.EVEN,
            mouth = if (m.lipFullness > 0.42f) MouthType.FULL else if (m.mouthWidth > 0.42f) MouthType.WIDE else MouthType.NEAT,
        )
    }
}

object FaceReading {
    fun read(t: FaceTraits) = Reading(
        "관상", t.shape.verdict, Stings.face.getValue(t.shape),
        listOf(
            Section(t.shape.label, t.shape.body, rough = Rough.look[t.shape]),
            Section("입매로 본 연애", t.mouth.body, Stings.face[t.mouth], rough = Rough.look[t.mouth]),
            Section("코로 본 재물", t.nose.body, Stings.face[t.nose], rough = Rough.look[t.nose]),
            Section(t.zone.title, t.zone.body, Stings.face[t.zone], rough = Rough.look[t.zone]),
            Section("눈", t.eye.body, Stings.face[t.eye], rough = Rough.look[t.eye]),
            Section("눈 사이", t.gap.body, Stings.face[t.gap], rough = Rough.look[t.gap]),
        ) + FaceMore.sections(t),
    )
}

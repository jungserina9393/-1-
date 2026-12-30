package com.dalbam.jeombang.core

enum class Concern(val label: String) { OVERALL("총운"), LOVE("연애"), MONEY("재물"), WORK("일") }

/**
 * @param sting 독하게 들을 때만 본문 위에 크게 보이는 한마디
 * @param rough 독하게 들을 때 body 대신 보이는 본문. 없으면 body를 그대로 쓴다
 * @param basis 어떤 글자 때문인지 적는 근거. 사주 용어는 여기에만 쓴다
 */
data class Section(val title: String, val body: String, val sting: String? = null, val basis: String? = null, val rough: String? = null) {
    fun text(harsh: Boolean) = if (harsh) rough ?: body else body
}

/**
 * @param verdict 부적에 적히는 부드러운 한마디
 * @param sharp 부적에 적히는 독한 한마디
 * @param note 결과값 밑에 붙는 단서
 * @param figure 숫자 점의 결과값. 예: 64%
 */
data class Reading(val name: String, val verdict: String, val sharp: String, val sections: List<Section>, val figure: String? = null, val months: List<YearMonthLuck> = emptyList(),
    val figureLabel: String = "내 $name", val note: String = Probes.DISCLAIMER,
    val cards: List<Drawn> = emptyList()) {
    fun headline(harsh: Boolean) = if (harsh) sharp else verdict

    fun shareText(harsh: Boolean) = buildString {
        appendLine("달밤 점방에서 $name 보고 들은 말")
        figure?.let { appendLine("$figureLabel $it") }
        appendLine(headline(harsh))
        sections.first().let { append(if (harsh) it.sting ?: it.body else it.body) }
        if (figure != null) append("\n($note)")
    }
}

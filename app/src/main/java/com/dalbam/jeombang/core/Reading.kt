package com.dalbam.jeombang.core

enum class Concern(val label: String) { OVERALL("총운"), LOVE("연애"), MONEY("재물"), WORK("일") }

data class Section(val title: String, val body: String)

/** @param verdict 부적에 크게 적히는 한마디 */
data class Reading(val name: String, val verdict: String, val sections: List<Section>) {
    fun shareText() = buildString {
        appendLine("달밤 점방에서 본 내 $name")
        appendLine()
        appendLine(verdict)
        appendLine()
        append(sections.first().title).append('\n').append(sections.first().body)
    }
}

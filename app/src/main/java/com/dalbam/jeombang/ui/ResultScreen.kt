package com.dalbam.jeombang.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dalbam.jeombang.ShareCard
import com.dalbam.jeombang.core.AiQuestion
import com.dalbam.jeombang.core.Charm
import com.dalbam.jeombang.core.Element
import com.dalbam.jeombang.core.Pillar
import com.dalbam.jeombang.core.Probe
import com.dalbam.jeombang.core.Reading
import com.dalbam.jeombang.core.Saju
import com.dalbam.jeombang.core.Tone
import com.dalbam.jeombang.core.YearMonthLuck

@Composable
fun ResultScreen(r: Reading, harsh: Boolean, saju: Saju?, probe: Probe?, yearly: Boolean, onBack: () -> Unit, onHome: () -> Unit, onProbe: (Probe) -> Unit, onTone: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Ink.Base).systemBarsPadding().verticalScroll(key(probe, harsh) { rememberScrollState() })) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            TextAction("뒤로", onBack)
            TextAction(if (harsh) "살살 듣기" else "독하게 듣기", onTone)
        }
        // 부적: 누런 종이에 주사로 쓴 한마디
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 8.dp).fillMaxWidth().background(Ink.Paper)
                .padding(8.dp).border(2.dp, Ink.Cinnabar).padding(horizontal = 20.dp, vertical = 28.dp),
        ) {
            if (r.cards.isNotEmpty()) Row(Modifier.padding(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                r.cards.forEach { Box(Modifier.weight(1f, fill = false).widthIn(max = 88.dp).aspectRatio(0.6f).background(Ink.Cinnabar).padding(2.dp).testTag("card")) { CardFront(it) } }
            }
            r.figure?.let {
                Text(r.figureLabel, style = MaterialTheme.typography.titleLarge, color = Ink.Base)
                Text(it, style = MaterialTheme.typography.displayLarge.copy(fontSize = 104.sp, lineHeight = 116.sp), color = Ink.Cinnabar)
                Text(r.note, Modifier.padding(bottom = 20.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Base)
            }
            Text(r.headline(harsh), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, color = Ink.Cinnabar)
            saju?.let {
                Spacer(Modifier.height(28.dp))
                Pillars(it)
            }
        }
        Column(Modifier.padding(horizontal = 24.dp)) {
            if (r.months.isNotEmpty()) MonthGrid(r.months)
            r.sections.forEachIndexed { i, s ->
                if (i > 0) Rule()
                Text(s.title, Modifier.padding(top = 26.dp).semantics { heading() },
                    style = if (i == 0 && !harsh) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge, color = Ink.Text)
                if (harsh && s.sting != null) Text(s.sting, Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.headlineMedium, color = Ink.Paper)
                Text(s.text(harsh), Modifier.padding(top = 10.dp, bottom = if (s.basis == null) 26.dp else 10.dp), style = MaterialTheme.typography.bodyLarge,
                    color = if (i == 0) Ink.Text else Ink.Sub)
                s.basis?.let {
                    Text("근거: $it", Modifier.padding(bottom = 26.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
                }
            }
            if (r.name == "사주") saju?.let { LuckRow(it) }
            Text("전통 풀이를 바탕으로 한 재미용 점사입니다. 건강, 돈, 법률처럼 중요한 결정은 전문가와 상의하세요.",
                Modifier.padding(vertical = 20.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
            MainButton(if (harsh) "이 독설 친구에게 보내기" else "친구에게 보내기") {
                context.startActivity(Intent.createChooser(ShareCard.intent(context, r, harsh), null))
            }
            Spacer(Modifier.height(10.dp))
            if (yearly && saju != null) {
                QuietButton("내 GPT에게 더 깊이 묻기") {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, AiQuestion.text(saju))
                    context.startActivity(Intent.createChooser(send, null))
                }
                Text("여덟 글자와 성별을 채운 질문지를 보냅니다. 생년월일은 넣지 않지만 여덟 글자로 어림할 수는 있습니다. 하는 일과 궁금한 것은 보내기 전에 적어 주세요.",
                    Modifier.padding(top = 8.dp, bottom = 16.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
            }
            QuietButton(if (harsh) "살살 다시 듣기" else "독하게 다시 듣기", onTone)
            Spacer(Modifier.height(10.dp))
            if (probe != null) Probe.entries.filter { it != probe && (it != Probe.CHARM || saju == null || Charm.allowed(saju.birth.date)) }.forEach {
                QuietButton("내 ${it.label}도 보기") { onProbe(it) }
                Spacer(Modifier.height(10.dp))
            }
            QuietButton("다른 점 보기", onHome)
            Spacer(Modifier.height(28.dp))
        }
    }
}

/** 열두 달을 네 칸씩 세 줄로. 색에만 기대지 않게 말로도 적는다. */
@Composable
private fun MonthGrid(months: List<YearMonthLuck>) = Column(Modifier.padding(top = 24.dp, bottom = 8.dp)) {
    months.chunked(4).forEach { row ->
        Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            row.forEach { m ->
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                    Text(m.name, style = MaterialTheme.typography.titleLarge,
                        color = when (m.tone) { Tone.GOOD -> Ink.Paper; Tone.PLAIN -> Ink.Text; Tone.CARE -> Ink.Warn })
                    Text(when (m.tone) { Tone.GOOD -> "좋음"; Tone.PLAIN -> "무난"; Tone.CARE -> "조심" },
                        style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
                }
            }
        }
    }
}

private val hanja = TextStyle(fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 38.sp)

@Composable
private fun Pillars(s: Saju) {
    // 전통 표기대로 오른쪽부터 년, 월, 일, 시
    val cols: List<Pair<String, Pillar?>> = listOf("시" to s.hour, "일" to s.day, "월" to s.month, "년" to s.year)
    Row(Modifier.fillMaxWidth()) {
        cols.forEach { (name, p) ->
            Column(
                Modifier.weight(1f).clearAndSetSemantics { contentDescription = "${name}주 ${p?.ko ?: "모름"}" },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(name, style = MaterialTheme.typography.bodyMedium, color = Ink.Cinnabar)
                Text(p?.stemHanja ?: "?", style = hanja, color = Ink.Base)
                Text(p?.branchHanja ?: "?", style = hanja, color = Ink.Base)
                Text(p?.ko ?: "모름", style = MaterialTheme.typography.bodyMedium, color = Ink.Cinnabar)
            }
        }
    }
    Text(
        Element.entries.joinToString("  ") { "${it.ko} ${s.counts.getValue(it)}" },
        Modifier.padding(top = 20.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Base,
    )
}

@Composable
private fun LuckRow(s: Saju) {
    Rule()
    Text("열 해마다 바뀌는 대운", Modifier.padding(top = 26.dp, bottom = 14.dp).semantics { heading() },
        style = MaterialTheme.typography.titleLarge, color = Ink.Text)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(26.dp)) {
        s.luck.forEach {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${it.startAge}세", style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
                Text(it.pillar.ko, style = MaterialTheme.typography.titleLarge, color = Ink.Text)
            }
        }
    }
}

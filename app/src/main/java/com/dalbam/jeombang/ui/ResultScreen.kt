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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dalbam.jeombang.core.Element
import com.dalbam.jeombang.core.Pillar
import com.dalbam.jeombang.core.Reading
import com.dalbam.jeombang.core.Saju

@Composable
fun ResultScreen(r: Reading, saju: Saju?, onBack: () -> Unit, onHome: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Ink.Base).systemBarsPadding().verticalScroll(rememberScrollState())) {
        TextAction("뒤로", onBack, Modifier.padding(start = 12.dp))
        // 부적: 누런 종이에 주사로 쓴 한마디
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 8.dp).fillMaxWidth().background(Ink.Paper)
                .padding(8.dp).border(2.dp, Ink.Cinnabar).padding(horizontal = 20.dp, vertical = 28.dp),
        ) {
            Text(r.verdict, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, color = Ink.Cinnabar)
            saju?.let {
                Spacer(Modifier.height(28.dp))
                Pillars(it)
            }
        }
        Column(Modifier.padding(horizontal = 24.dp)) {
            r.sections.forEachIndexed { i, s ->
                if (i > 0) Rule()
                Text(s.title, Modifier.padding(top = 26.dp).semantics { heading() },
                    style = if (i == 0) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge, color = Ink.Text)
                Text(s.body, Modifier.padding(top = 10.dp, bottom = 26.dp), style = MaterialTheme.typography.bodyLarge,
                    color = if (i == 0) Ink.Text else Ink.Sub)
            }
            saju?.let { LuckRow(it) }
            Text("전통 풀이를 바탕으로 한 재미용 점사입니다. 건강, 돈, 법률처럼 중요한 결정은 전문가와 상의하세요.",
                Modifier.padding(vertical = 20.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
            MainButton("친구에게 보내기") {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, r.shareText())
                context.startActivity(Intent.createChooser(send, null))
            }
            Spacer(Modifier.height(10.dp))
            QuietButton("다른 점 보기", onHome)
            Spacer(Modifier.height(28.dp))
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

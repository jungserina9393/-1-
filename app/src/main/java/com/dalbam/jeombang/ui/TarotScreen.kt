package com.dalbam.jeombang.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dalbam.jeombang.core.Ask
import com.dalbam.jeombang.core.Drawn
import com.dalbam.jeombang.core.Tarot

@Composable
fun TarotScreen(m: AppModel) {
    val ask = m.ask
    if (ask == null) Page("무엇을 물으시겠소?", m::back) {
        Ask.entries.forEach { a ->
            Rule()
            Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { m.askTarot(a) }.padding(vertical = 18.dp)) {
                Text(a.label, style = MaterialTheme.typography.headlineMedium, color = Ink.Paper)
                Text(a.about, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
            }
        }
    } else {
        val left = ask.seats.size - m.picked.size
        Page(if (left == 0) "뽑았소. 이제 듣겠소?" else if (ask.seats.size == 1) "떠올리며 한 장 뽑으시오" else "${ask.seats[m.picked.size]}, 한 장 뽑으시오", m::back,
            footer = { if (left == 0) MainButton("풀이 듣기", onClick = m::readTarot) }) {
            m.deck.indices.chunked(4).forEach { row ->
                Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { i ->
                        val open = i in m.picked
                        PickCard(m.deck[i], open, i, Modifier.weight(1f).then(if (open || left == 0) Modifier else Modifier.clickable { m.pickCard(i) }))
                    }
                }
            }
            if (left == 0) Text(m.picked.joinToString("\n") { m.deck[it].title }, Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.titleLarge, color = Ink.Text)
        }
    }
}

/** 누르면 뒤집힌다. 시스템에서 애니메이션을 끄면 바로 앞면이 보인다. */
@Composable
private fun PickCard(d: Drawn, open: Boolean, index: Int, modifier: Modifier) {
    val turn by animateFloatAsState(if (open) 180f else 0f, tween(420), label = "flip")
    Box(modifier.aspectRatio(0.6f).graphicsLayer { rotationY = turn; cameraDistance = 14f * density }.clearCard(if (open) d.title else "엎어진 카드 ${index + 1}")) {
        if (turn < 90f) CardBack() else Box(Modifier.fillMaxSize().graphicsLayer { rotationY = 180f }) { CardFront(d) }
    }
}

private fun Modifier.clearCard(text: String) = clearAndSetSemantics { contentDescription = text }

@Composable
private fun CardBack() = Canvas(Modifier.fillMaxSize().background(Ink.Raised).border(1.dp, Ink.Outline)) {
    // 초승달 하나
    val r = size.width * 0.24f
    drawCircle(Ink.Paper, r, center)
    drawCircle(Ink.Raised, r, center + Offset(r * 0.55f, -r * 0.2f))
}

/** GPT 그림이 오면 글자 대신 그림을 넣을 자리. */
@Composable
fun CardFront(d: Drawn, modifier: Modifier = Modifier) = Box(
    modifier.fillMaxSize().background(Ink.Paper).padding(4.dp).border(1.5.dp, Ink.Cinnabar)
        .graphicsLayer { rotationZ = if (d.reversed) 180f else 0f }.padding(4.dp),
) {
    Text("${d.number}", Modifier.align(Alignment.TopCenter), style = MaterialTheme.typography.bodyMedium, color = Ink.Base)
    Text(d.card.name.replace(" ", "\n").let { if (it.length == 4 && '\n' !in it) it.chunked(2).joinToString("\n") else it },
        Modifier.align(Alignment.Center), style = MaterialTheme.typography.titleLarge, color = Ink.Cinnabar, textAlign = TextAlign.Center)
}

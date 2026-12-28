package com.dalbam.jeombang.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dalbam.jeombang.R
import com.dalbam.jeombang.core.Probe
import com.dalbam.jeombang.core.Saju
import com.dalbam.jeombang.core.YearLuck
import java.time.LocalDate

@Composable
fun HomeScreen(newYear: () -> Unit, naming: () -> Unit, open: (Screen, Probe?) -> Unit) = Column(
    Modifier.fillMaxSize().background(Ink.Base).systemBarsPadding().verticalScroll(rememberScrollState()),
) {
    Text(
        "달밤 점방", Modifier.padding(start = 24.dp, top = 28.dp).semantics { heading() },
        style = MaterialTheme.typography.displayLarge, color = Ink.Text,
    )
    // GPT로 만든 그림으로 바꾸려면 drawable의 teller.xml을 지우고 teller.png를 넣는다.
    Image(
        painterResource(R.drawable.teller), null,
        Modifier.fillMaxWidth().padding(top = 8.dp).aspectRatio(360f / 384f),
        contentScale = ContentScale.Crop, alignment = Alignment.TopCenter,
    )
    Text(
        "찔려도 난 모르오", Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp),
        style = MaterialTheme.typography.headlineMedium, color = Ink.Text,
    )
    val year = YearLuck.target(LocalDate.now())
    Method("신년운세", "${year}년 ${Saju.yearPillar(year).ko}년, 열두 달을 짚습니다", newYear)
    Method("타로", "카드를 직접 뒤집어 물어봅니다") { open(Screen.TAROT, null) }
    Probe.entries.forEach { p -> Method(p.label, p.about) { open(Screen.SAJU, p) } }
    Text(
        "제대로 보려면", Modifier.padding(start = 24.dp, top = 28.dp, bottom = 12.dp),
        style = MaterialTheme.typography.headlineMedium, color = Ink.Text,
    )
    Method("사주", "타고난 버릇과 올해 조심할 것을 짚습니다") { open(Screen.SAJU, null) }
    Method("관상", "사진 한 장으로 숨긴 속마음을 읽습니다") { open(Screen.FACE, null) }
    Method("손금", "손바닥 줄에서 미련과 돈버릇을 찾습니다") { open(Screen.PALM, null) }
    Method("이름 추천", "사주에 모자란 소리로 고릅니다", naming)
    TextAction("앱 정보와 개인정보", { open(Screen.ABOUT, null) }, Modifier.padding(start = 12.dp, top = 12.dp, bottom = 16.dp))
}

@Composable
private fun Method(name: String, about: String, onClick: () -> Unit) {
    Box(Modifier.padding(horizontal = 24.dp)) { Rule() }
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, Modifier.widthIn(min = 124.dp), style = MaterialTheme.typography.headlineMedium, color = Ink.Paper)
        Text(about, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
    }
}

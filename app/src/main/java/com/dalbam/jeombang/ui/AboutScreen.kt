package com.dalbam.jeombang.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(onBack: () -> Unit, onForget: () -> Unit) {
    var done by remember { mutableStateOf(false) }
    Page("앱 정보와 개인정보", onBack) {
        Part("개인정보", "이 앱은 인터넷 권한이 없습니다. 사진과 생년월일이 폰 밖으로 나가지 않습니다. 사진은 풀이에만 쓰고 저장하지 않으며, 사주 입력값은 다음에 다시 적지 않도록 이 폰에만 저장합니다.")
        QuietButton(if (done) "지웠습니다" else "저장된 사주 정보 지우기") { onForget(); done = true }
        Spacer(Modifier.height(28.dp))
        Part("풀이 기준", "사주는 절기와 동경 127.5도 태양시를 기준으로 세우고, 밤 11시 30분께(자시)부터 다음 날로 봅니다. 음력은 한국천문연구원 기준입니다. 관상은 사진에서 잰 얼굴 비율을 나눠 풀이하며, 기준값은 이 앱이 정한 것입니다.")
        Part("재미로 봐 주세요", "전통 풀이를 바탕으로 한 오락용 앱입니다. 의료, 투자, 법률 조언이 아닙니다.")
        Part("쓰인 것들", "송명, 고운돋움 글꼴 (SIL Open Font License 1.1)\n음력 자료 korean_lunar_calendar, Copyright Jinil Lee (MIT License)\n얼굴 윤곽 인식 Google ML Kit\n화면 Jetpack Compose (Apache License 2.0)")
    }
}

@Composable
private fun Part(title: String, body: String) {
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Ink.Text)
    Text(body, Modifier.padding(top = 8.dp, bottom = 24.dp), style = MaterialTheme.typography.bodyLarge, color = Ink.Sub)
}

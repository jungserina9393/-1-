package com.dalbam.jeombang.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dalbam.jeombang.core.Gender

@Composable
fun SajuScreen(m: AppModel) {
    val f = m.form
    Page(if (m.naming) "이름을 지어 봅시다.\n누구의 이름이오?" else m.probe?.question ?: if (m.yearly) "새해에 누가 찾아오나 봅시다.\n언제 태어나셨소?" else "언제 태어나셨소?", m::back, footer = {
        m.formError?.let { ErrorText(it) }
        MainButton(if (m.naming) "이름 보기" else m.probe?.let { "${it.label} 보기" } ?: if (m.yearly) "신년운세 보기" else "사주 보기", onClick = m::readSaju)
    }) {
        if (m.naming) {
            OutlinedTextField(
                m.surname, { if (it.length <= 4) { m.surname = it; m.formError = null } }, Modifier.fillMaxWidth(),
                label = { Text("성", style = MaterialTheme.typography.bodyMedium) }, singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(color = Ink.Text),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Ink.Outline, unfocusedLabelColor = Ink.Sub),
            )
            Label("이름 주인이 태어난 날")
        }
        Choices(listOf(0, 1, 2), if (!f.lunar) 0 else if (f.leap) 2 else 1,
            { listOf("양력", "음력", "음력 윤달")[it] }) { m.form = f.copy(lunar = it > 0, leap = it == 2) }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(f.year, "년", 4, Modifier.weight(1.4f)) { m.form = f.copy(year = it) }
            NumberField(f.month, "월", 2, Modifier.weight(1f)) { m.form = f.copy(month = it) }
            NumberField(f.day, "일", 2, Modifier.weight(1f)) { m.form = f.copy(day = it) }
        }
        Label("태어난 시각")
        Choices(listOf(false, true), f.timeUnknown, { if (it) "몰라요" else "알아요" }) { m.form = f.copy(timeUnknown = it) }
        if (!f.timeUnknown) {
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(f.hour, "시 (0~23)", 2, Modifier.weight(1f)) { m.form = f.copy(hour = it) }
                NumberField(f.minute, "분", 2, Modifier.weight(1f), last = true) { m.form = f.copy(minute = it) }
            }
        }
        Label(if (m.naming) "성별" else "성별 (대운과 인연 글자를 정합니다)")
        Choices(listOf(Gender.FEMALE, Gender.MALE), f.gender, { if (it == Gender.FEMALE) "여성" else "남성" }) { m.form = f.copy(gender = it) }
        if (m.probe == null && !m.naming && !m.yearly) ConcernPicker(m.concern) { m.concern = it }
        Text(if (m.naming) "여기 적은 내용은 저장하지 않습니다." else "적은 내용은 이 폰에만 저장됩니다.", Modifier.padding(top = 24.dp),
            style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
    }
}

@Composable
private fun NumberField(value: String, label: String, max: Int, modifier: Modifier, last: Boolean = false, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value, { v ->
            val n = v.filter { it in '0'..'9' }
            if (n.length <= max) {
                onChange(n)
                if (n.length == max && n.length > value.length && !last) focus.moveFocus(FocusDirection.Next)
            }
        },
        modifier, label = { Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1) }, singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge.copy(color = Ink.Text),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = if (last) ImeAction.Done else ImeAction.Next),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Ink.Outline, unfocusedLabelColor = Ink.Sub),
    )
}

@Composable
fun ErrorText(text: String) = Text(
    text, Modifier.padding(bottom = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
    style = MaterialTheme.typography.bodyMedium, color = Ink.Warn,
)

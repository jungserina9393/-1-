package com.dalbam.jeombang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dalbam.jeombang.core.Concern

private val corner = RoundedCornerShape(6.dp)

/** 뒤로 가기, 큰 물음, 스크롤 본문, 아래 고정 버튼. */
@Composable
fun Page(
    question: String,
    onBack: () -> Unit,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) = Column(Modifier.fillMaxSize().background(Ink.Base).systemBarsPadding().imePadding()) {
    TextAction("뒤로", onBack, Modifier.padding(start = 12.dp))
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Text(
            question, Modifier.padding(top = 12.dp, bottom = 24.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineLarge, color = Ink.Text,
        )
        content()
        Spacer(Modifier.height(32.dp))
    }
    footer?.let { Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp), content = it) }
}

@Composable
fun TextAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) = Box(
    modifier.clip(corner).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 12.dp),
    contentAlignment = Alignment.Center,
) { Text(label, style = MaterialTheme.typography.labelLarge, color = Ink.Sub) }

@Composable
fun MainButton(label: String, enabled: Boolean = true, onClick: () -> Unit) = Box(
    Modifier.fillMaxWidth().alpha(if (enabled) 1f else .38f).clip(corner).background(Ink.Paper)
        .clickable(enabled, role = Role.Button, onClick = onClick).heightIn(min = 56.dp),
    contentAlignment = Alignment.Center,
) { Text(label, style = MaterialTheme.typography.labelLarge, color = Ink.Base) }

@Composable
fun QuietButton(label: String, onClick: () -> Unit) = Box(
    Modifier.fillMaxWidth().clip(corner).border(1.dp, Ink.Outline, corner)
        .clickable(role = Role.Button, onClick = onClick).heightIn(min = 56.dp),
    contentAlignment = Alignment.Center,
) { Text(label, style = MaterialTheme.typography.labelLarge, color = Ink.Text) }

@Composable
fun Label(text: String) = Text(
    text, Modifier.padding(top = 24.dp, bottom = 10.dp).semantics { heading() },
    style = MaterialTheme.typography.labelLarge, color = Ink.Sub,
)

/** 한 줄에서 하나를 고른다. */
@Composable
fun <T> Choices(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) =
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            val on = o == selected
            Box(
                Modifier.weight(1f).clip(corner)
                    .background(if (on) Ink.Text else Ink.Raised)
                    .selectable(on, role = Role.RadioButton) { onSelect(o) }
                    .heightIn(min = 48.dp).padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label(o), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                    color = if (on) Ink.Base else Ink.Text)
            }
        }
    }

@Composable
fun ConcernPicker(selected: Concern, onSelect: (Concern) -> Unit) {
    Label("가장 궁금한 것")
    Choices(Concern.entries, selected, { it.label }, onSelect)
}

@Composable
fun Rule() = Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.Line))

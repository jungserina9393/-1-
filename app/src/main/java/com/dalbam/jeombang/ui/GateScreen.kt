package com.dalbam.jeombang.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dalbam.jeombang.R

/** 결과를 펴기 전, 점쟁이가 눈을 맞추고 각오를 묻는다. */
@Composable
fun GateScreen(onBack: () -> Unit, tell: (harsh: Boolean) -> Unit) =
    Column(Modifier.fillMaxSize().background(Ink.Base).systemBarsPadding()) {
        TextAction("뒤로", onBack, Modifier.padding(start = 12.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
            // 그림(360×400)에서 눈높이(y 187)가 칸 가운데 오도록 크게 당긴다.
            val w = maxWidth * 2.3f
            Image(
                painterResource(R.drawable.teller), null,
                Modifier.align(Alignment.TopCenter).wrapContentSize(Alignment.TopCenter, unbounded = true)
                    .offset(y = maxHeight * 0.5f - w * (187f / 360f)).requiredSize(w, w * (400f / 360f)),
            )
        }
        Column(Modifier.background(Ink.Base).padding(horizontal = 24.dp, vertical = 20.dp)) {
            Text("다 보았소.\n들을 각오는 되었소?", Modifier.padding(bottom = 20.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineLarge, color = Ink.Text)
            MainButton("독하게 말해 주시오") { tell(true) }
            Spacer(Modifier.height(10.dp))
            QuietButton("살살 말해 주시오") { tell(false) }
        }
    }

package com.dalbam.jeombang.ui

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dalbam.jeombang.Photos
import com.dalbam.jeombang.core.PalmLine
import com.dalbam.jeombang.core.PalmReading

/** 카메라 앱과 사진 선택기를 빌려 쓰므로 카메라나 저장소 권한이 필요 없다. */
@Composable
private fun PhotoButtons(onPhoto: (Uri) -> Unit, primary: Boolean) {
    val context = LocalContext.current
    var pending by rememberSaveable { mutableStateOf<Uri?>(null) }
    var noCamera by remember { mutableStateOf(false) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) pending?.let(onPhoto) else Photos.clear(context)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { it?.let(onPhoto) }
    val shoot = {
        val uri = Photos.newCaptureUri(context)
        pending = uri
        try { camera.launch(uri) } catch (_: ActivityNotFoundException) { noCamera = true }
    }
    val pick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    if (noCamera) ErrorText("카메라 앱을 찾지 못했소. 사진첩에서 골라 주시오.")
    if (primary) {
        MainButton("사진 찍기", onClick = shoot)
        Spacer(Modifier.height(10.dp))
        QuietButton("사진첩에서 고르기", pick)
    } else Row {
        TextAction("다시 찍기", shoot)
        TextAction("다른 사진 고르기", pick)
    }
}

@Composable
fun FaceScreen(m: AppModel) {
    val photo = m.photo
    Page(if (photo == null) "얼굴을 보여 주시오" else if (m.scanning) "가만히 살펴보는 중이오" else "이 얼굴을 봐 드리리까?", m::back, footer = {
        m.faceError?.let { ErrorText(it) }
        if (photo == null) PhotoButtons(m::loadPhoto, primary = true)
        else MainButton(if (m.scanning) "살펴보는 중" else "관상 보기", enabled = !m.scanning, onClick = m::readFace)
    }) {
        if (photo == null) {
            Text("이마와 눈썹이 드러나게, 정면을 보고 찍어 주세요. 안경과 마스크는 벗고 밝은 곳에서 찍으면 더 정확합니다.",
                style = MaterialTheme.typography.bodyLarge, color = Ink.Text)
            Spacer(Modifier.height(20.dp))
            Rule()
            Text("얼굴은 이 폰 안에서만 살펴봅니다. 사진을 저장하거나 어디로 보내지 않습니다. 다른 사람의 사진은 허락을 받고 봐 주세요.",
                Modifier.padding(top = 20.dp), style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
        } else {
            Image(photo.asImageBitmap(), "고른 얼굴 사진",
                Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(6.dp)).background(Ink.Raised),
                contentScale = ContentScale.Fit)
            if (!m.scanning) PhotoButtons(m::loadPhoto, primary = false)
            ConcernPicker(m.concern) { m.concern = it }
        }
    }
}

@Composable
fun PalmScreen(m: AppModel) {
    if (m.palmStep < 0) return Page("손을 펴 보시오", m::back, footer = {
        m.faceError?.let { ErrorText(it) }
        if (m.photo == null) {
            PhotoButtons(m::loadPhoto, primary = true)
            TextAction("사진 없이 손을 직접 보며 하기", { m.palmStep = 0 }, Modifier.fillMaxWidth())
        } else MainButton("줄 짚어 보기", onClick = { m.palmStep = 0 })
    }) {
        val photo = m.photo
        if (photo == null) Text("자주 쓰는 손의 손바닥을 밝은 곳에서 찍어 주세요. 사진을 크게 보면서 내 줄과 닮은 모양을 다섯 번 고르면 됩니다. 사진은 저장하지 않습니다.",
            style = MaterialTheme.typography.bodyLarge, color = Ink.Text)
        else {
            ZoomPhoto(photo, 340)
            PhotoButtons(m::loadPhoto, primary = false)
        }
        ConcernPicker(m.concern) { m.concern = it }
    }

    val line = PalmLine.entries[m.palmStep]
    key(line) {
        Page(line.question, m::back) {
            Text("${line.title} (${m.palmStep + 1}/${PalmLine.entries.size}). ${line.hint}", Modifier.padding(bottom = 16.dp),
                style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
            m.photo?.let {
                ZoomPhoto(it, 260)
                Text("두 손가락으로 벌리면 커집니다.", Modifier.padding(top = 6.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.bodyMedium, color = Ink.Sub)
            }
            PalmReading.choices(line).forEach { c ->
                Rule()
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) { m.pickPalm(c) }
                        .background(if (m.palm[line] == c) Ink.Raised else Ink.Base).padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Canvas(Modifier.size(84.dp, 104.dp)) { drawPalm(c) }
                    Text(c.label, Modifier.padding(start = 20.dp), style = MaterialTheme.typography.titleLarge, color = Ink.Text)
                }
            }
        }
    }
}

@Composable
private fun ZoomPhoto(photo: Bitmap, height: Int) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(Modifier.fillMaxWidth().height(height.dp).clip(RoundedCornerShape(6.dp)).background(Ink.Raised).clipToBounds()) {
        val w = constraints.maxWidth; val h = constraints.maxHeight
        val state = rememberTransformableState { _, zoom, pan, _ ->
            scale = (scale * zoom).coerceIn(1f, 5f)
            val mx = w * (scale - 1) / 2; val my = h * (scale - 1) / 2
            offset = Offset((offset.x + pan.x).coerceIn(-mx, mx), (offset.y + pan.y).coerceIn(-my, my))
        }
        Image(photo.asImageBitmap(), "내 손바닥 사진",
            Modifier.fillMaxSize().transformable(state, canPan = { scale > 1f })
                .graphicsLayer { scaleX = scale; scaleY = scale; translationX = offset.x; translationY = offset.y },
            contentScale = ContentScale.Fit)
    }
}

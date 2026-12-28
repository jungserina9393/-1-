package com.dalbam.jeombang.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.dalbam.jeombang.core.PalmChoice
import com.dalbam.jeombang.core.PalmChoice.*
import com.dalbam.jeombang.core.PalmLine

private val skin = Color(0xFFD9C49A)
private val faint = Color(0xFFA98F63)

/** 오른손바닥 그림(엄지가 왼쪽). 100×124 좌표에서 손바닥은 x 24~80, 줄은 긴 손바닥 기준. */
fun DrawScope.drawPalm(c: PalmChoice) {
    val k = size.width / 100f
    scale(k, k, Offset.Zero) {
        val longPalm = c == FIRE || c == WATER || c.line != PalmLine.SHAPE
        val longFingers = c == AIR || c == WATER || c.line != PalmLine.SHAPE
        val top = if (longPalm) 47f else 65f
        val bottom = 118f
        val reach = if (longFingers) 46f else 28f
        listOf(0.86f, 1f, 0.92f, 0.72f).forEachIndexed { i, r ->
            val h = reach * r
            drawRoundRect(skin, Offset(24f + i * 14.3f, top - h), Size(12.6f, h + 14f), CornerRadius(6.3f))
        }
        rotate(-38f, Offset(30f, 100f)) {
            drawRoundRect(skin, Offset(20f, 62f), Size(14f, 44f), CornerRadius(7f))
        }
        drawRoundRect(skin, Offset(24f, top), Size(56f, bottom - top), CornerRadius(13f))
        if (c.line == PalmLine.SHAPE) return@scale

        val basics = mapOf(PalmLine.LIFE to LIFE_LONG, PalmLine.HEAD to HEAD_STRAIGHT, PalmLine.HEART to HEART_INDEX)
        basics.forEach { (line, basic) -> if (line != c.line) strokes(basic).forEach { ink(it, faint, 1.4f) } }
        strokes(c).forEach { ink(it, Ink.Cinnabar, 4f) }
    }
}

private fun DrawScope.ink(p: Path, color: Color, width: Float) =
    drawPath(p, color, style = Stroke(width, cap = StrokeCap.Round))

private fun path(x: Float, y: Float, vararg c: Float) = Path().apply {
    moveTo(x, y)
    for (i in c.indices step 6) cubicTo(c[i], c[i + 1], c[i + 2], c[i + 3], c[i + 4], c[i + 5])
}

private fun strokes(c: PalmChoice): List<Path> = when (c) {
    LIFE_LONG -> listOf(path(27f, 80f, 44f, 80f, 52f, 98f, 45f, 115f))
    LIFE_CLOSE -> listOf(path(27f, 80f, 36f, 82f, 40f, 94f, 36f, 106f))
    LIFE_BROKEN -> listOf(path(27f, 80f, 38f, 80f, 45f, 87f, 46f, 95f), path(40f, 97f, 43f, 104f, 42f, 110f, 39f, 115f))
    HEAD_STRAIGHT -> listOf(path(27f, 79f, 42f, 81f, 58f, 84f, 73f, 87f))
    HEAD_CURVED -> listOf(path(27f, 79f, 46f, 80f, 62f, 88f, 70f, 106f))
    HEAD_SHORT -> listOf(path(27f, 79f, 35f, 80f, 43f, 82f, 50f, 84f))
    HEART_INDEX -> listOf(path(77f, 77f, 62f, 78f, 42f, 74f, 32f, 63f))
    HEART_MIDDLE -> listOf(path(77f, 77f, 64f, 79f, 50f, 76f, 46f, 63f))
    HEART_FLAT -> listOf(path(77f, 76f, 68f, 76f, 58f, 75f, 50f, 74f))
    FATE_CLEAR -> listOf(path(53f, 114f, 52f, 98f, 51f, 80f, 47f, 65f))
    FATE_BROKEN -> listOf(path(54f, 114f, 54f, 108f, 53f, 102f, 53f, 97f), path(48f, 92f, 48f, 82f, 47f, 74f, 46f, 65f))
    else -> emptyList()
}

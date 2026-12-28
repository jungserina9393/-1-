package com.dalbam.jeombang.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp
import com.dalbam.jeombang.R

object Ink {
    val Base = Color(0xFF12211F)
    val Raised = Color(0xFF1B302C)
    val Line = Color(0xFF3B524C)
    val Outline = Color(0xFF7C938B)
    val Text = Color(0xFFEFE8D4)
    val Sub = Color(0xFFB3BFB3)
    val Paper = Color(0xFFE8C55A)
    val Cinnabar = Color(0xFF8A2318)
    val Warn = Color(0xFFF0A08C)
}

val Title = FontFamily(Font(R.font.song_myung))
val Body = FontFamily(Font(R.font.gowun_dodum))

private fun style(family: FontFamily, size: Int, line: Int) =
    TextStyle(fontFamily = family, fontSize = size.sp, lineHeight = line.sp, lineBreak = LineBreak.Heading)

/** 한글이 낱말 가운데에서 끊기지 않게 한다. */
private val byWord = LineBreak(LineBreak.Strategy.HighQuality, LineBreak.Strictness.Normal, LineBreak.WordBreak.Phrase)

private val type = Typography(
    displayLarge = style(Title, 52, 58),
    headlineLarge = style(Title, 34, 44),
    headlineMedium = style(Title, 27, 37),
    titleLarge = style(Title, 22, 30),
    bodyLarge = style(Body, 17, 28).copy(lineBreak = byWord),
    bodyMedium = style(Body, 15, 23).copy(lineBreak = byWord),
    labelLarge = style(Body, 17, 24),
)

@Composable
fun DalbamTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = darkColorScheme(
        primary = Ink.Paper, onPrimary = Ink.Base, background = Ink.Base, onBackground = Ink.Text,
        surface = Ink.Base, onSurface = Ink.Text, onSurfaceVariant = Ink.Sub, outline = Ink.Outline, error = Ink.Warn,
    ),
    typography = type,
    content = content,
)

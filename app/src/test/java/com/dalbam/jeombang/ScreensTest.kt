package com.dalbam.jeombang

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 화면을 실제로 눌러 가며 build/screens에 그림으로 남긴다. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ko-w411dp-h800dp-xxhdpi")
class ScreensTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        rule.waitForIdle()
        rule.runOnUiThread {
            val v = rule.activity.window.decorView
            val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(b))
            File("build/screens").mkdirs()
            File("build/screens/$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun tap(text: String) = rule.onNodeWithText(text).performScrollTo().performClick()
    private fun button(text: String) = rule.onNodeWithText(text).performClick()

    @Test fun sajuFlow() {
        shot("home")
        tap("사주")
        button("사주 보기")
        rule.onNodeWithText("태어난 해와 달과 날을 모두 적어 주시오.").assertExists()
        listOf("년" to "1990", "월" to "5", "일" to "15", "시 (0~23)" to "14", "분" to "30").forEach { (l, v) ->
            rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v)
        }
        tap("재물")
        shot("saju")
        button("사주 보기")
        rule.onAllNodesWithText("재물").onFirst().assertExists()
        shot("saju_result")
        rule.onNodeWithText("열 해마다 바뀌는 대운").performScrollTo()
        shot("saju_result_end")
        tap("다른 점 보기")
        rule.onNodeWithText("무엇으로 봐 드릴까").assertExists()
    }

    @Test fun lunarDateThatDoesNotExist() {
        tap("사주")
        tap("음력 윤달")
        listOf("년" to "1990", "월" to "3", "일" to "1").forEach { (l, v) ->
            rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v)
        }
        tap("몰라요")
        button("사주 보기")
        rule.onNodeWithText("음력에 없는 날이오. 윤달인지 다시 살펴 주시오.").assertExists()
        shot("saju_error")
    }

    @Test fun palmFlow() {
        tap("손금")
        tap("연애")
        shot("palm")
        button("사진 없이 손을 직접 보며 하기")
        shot("palm_shape")
        tap("네모난 손바닥, 긴 손가락")
        shot("palm_life")
        tap("크고 둥글게")
        tap("아래로 휘어짐")
        shot("palm_heart")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        tap("아래로 휘어짐")
        tap("검지까지 길게")
        shot("palm_fate")
        tap("또렷하게 올라감")
        rule.onNodeWithText("감정선으로 본 연애").assertExists()
        shot("palm_result")
    }

    @Test fun faceAndAbout() {
        tap("관상")
        shot("face")
        button("뒤로")
        tap("앱 정보와 개인정보")
        shot("about")
        tap("저장된 사주 정보 지우기")
        rule.onNodeWithText("지웠습니다").assertExists()
    }
}

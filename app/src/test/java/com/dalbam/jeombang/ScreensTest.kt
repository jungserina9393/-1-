package com.dalbam.jeombang

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.dalbam.jeombang.core.*
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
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

    /** 저장된 사주가 다음 테스트로 넘어가지 않게 비운다. 모델은 첫 테스트의 앱 객체를 계속 쓰므로 모델을 통해 지운다. */
    @org.junit.After fun forget() {
        rule.runOnUiThread { androidx.lifecycle.ViewModelProvider(rule.activity)[com.dalbam.jeombang.ui.AppModel::class.java].forget() }
    }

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
        shot("gate")
        button("독하게 말해 주시오")
        rule.onNodeWithText("돈 앞에서의 나").assertExists()
        rule.onNodeWithText("연애할 때의 나").assertDoesNotExist()
        shot("saju_result")
        tap("살살 다시 듣기"); rule.onNodeWithText("독하게 다시 듣기").assertExists(); shot("saju_soft")
        tap("다른 점 보기"); tap("사주"); tap("연애"); button("사주 보기"); button("독하게 말해 주시오")
        rule.onNodeWithText("연애할 때의 나").assertExists(); shot("saju_love")
        tap("다른 점 보기"); tap("사주"); tap("총운"); button("사주 보기"); button("독하게 말해 주시오")
        rule.onNodeWithText("열 해마다 바뀌는 대운").performScrollTo()
        shot("saju_result_end")
        tap("다른 점 보기")
        rule.onNodeWithText("찔려도 난 모르오").assertExists()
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
        button("살살 말해 주시오")
        rule.onNodeWithText("말솜씨로 먹고살 손이오").assertExists()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        tap("또렷하게 올라감")
        button("독하게 말해 주시오")
        rule.onNodeWithText("말로는 벌써 세 번 성공했소").assertExists()
        rule.onNodeWithText("감정선으로 본 연애").assertExists()
        shot("palm_result")
    }

    @Test fun newYearFlow() {
        tap("신년운세")
        listOf("년" to "1990", "월" to "5", "일" to "15", "시 (0~23)" to "14", "분" to "30").forEach { (l, v) ->
            rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v)
        }
        button("신년운세 보기")
        button("독하게 말해 주시오")
        shot("year")
        rule.onNodeWithText("일").performScrollTo()
        shot("year_money")
        rule.onNodeWithText("9월, ", substring = true).performScrollTo()
        shot("year_months")
        rule.onNodeWithText("내 GPT에게 더 깊이 묻기").performScrollTo()
        shot("year_end")
        rule.onNodeWithText("내 GPT에게 더 깊이 묻기").performClick()
        rule.waitForIdle()
        val chooser = org.robolectric.Shadows.shadowOf(rule.activity.application).nextStartedActivity
        assertEquals(android.content.Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val sent = chooser.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)!!
        assertTrue("정미년" in sent.getStringExtra(android.content.Intent.EXTRA_TEXT)!!)
        val s = Saju.of(Birth(java.time.LocalDate.of(1990, 5, 15), java.time.LocalTime.of(14, 30), Gender.FEMALE))
        File("build/screens/year.txt").writeText(YearReading.read(s).let { r ->
            r.sharp + "\n\n" + r.sections.joinToString("\n\n") { "[${it.title}] ${it.sting.orEmpty()}\n${it.body}\n근거: ${it.basis}" }
        } + "\n\n=====\n" + AiQuestion.text(s))
    }

    @Test fun fateFlow() {
        tap("진짜 인연")
        listOf("년" to "1997", "월" to "2", "일" to "11").forEach { (l, v) ->
            rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v)
        }
        tap("몰라요")
        button("진짜 인연 보기")
        button("독하게 말해 주시오")
        shot("fate")
        rule.onNodeWithText("헷갈리면", substring = true).performScrollTo()
        shot("fate_more")
        val s = Saju.of(Birth(java.time.LocalDate.of(1997, 2, 11), null, Gender.FEMALE))
        ShareCard.intent(rule.activity, Probes.read(Probe.FATE, s), true)
        File(rule.activity.cacheDir, "share/dalbam.png").copyTo(File("build/screens/card_fate.png"), true)
    }

    @Test fun namingFlow() {
        fun fill(vararg v: Pair<String, String>) = v.forEach { (l, t) -> rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(t) }
        tap("사주")
        fill("년" to "1990", "월" to "5", "일" to "15"); tap("몰라요"); button("사주 보기"); button("뒤로"); button("뒤로")
        tap("이름 추천")
        button("이름 보기")
        rule.onNodeWithText("성을 한글로 한두 글자 적어 주시오.").assertExists()
        fill("성" to "김", "년" to "2026", "월" to "11", "일" to "20"); tap("몰라요")
        shot("name_form")
        button("이름 보기"); button("독하게 말해 주시오")
        shot("name")
        rule.onNodeWithText("이 소리를 고른 까닭").performScrollTo()
        shot("name_more")
        val s = Saju.of(Birth(java.time.LocalDate.of(2026, 11, 20), null, Gender.FEMALE))
        ShareCard.intent(rule.activity, Naming.read(s, "김"), true)
        File(rule.activity.cacheDir, "share/dalbam.png").copyTo(File("build/screens/card_name.png"), true)
        // 아기 생일을 적어도 저장된 내 사주는 그대로다
        tap("다른 점 보기"); tap("사주")
        rule.onNode(hasSetTextAction() and hasText("1990")).assertExists()
    }

    @Test fun charmFlow() {
        fun year(y: String) = rule.onNode(hasSetTextAction() and hasText("년")).performScrollTo().performTextReplacement(y)
        tap("치명도")
        year("2015")
        listOf("월" to "2", "일" to "11").forEach { (l, v) -> rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v) }
        tap("몰라요")
        button("치명도 보기")
        rule.onNodeWithText("이건 열아홉은 넘어야 봐 주오. 다른 점을 보시오.").assertExists()
        year("1997")
        button("치명도 보기"); button("독하게 말해 주시오")
        shot("charm")
        rule.onNodeWithText("밀당은", substring = true).performScrollTo()
        shot("charm_more")
        val s = Saju.of(Birth(java.time.LocalDate.of(1997, 2, 11), null, Gender.FEMALE))
        ShareCard.intent(rule.activity, Probes.read(Probe.CHARM, s), true)
        File(rule.activity.cacheDir, "share/dalbam.png").copyTo(File("build/screens/card_charm.png"), true)
    }

    @Test fun tarotFlow() {
        fun pick(n: Int) = rule.onNodeWithContentDescription("엎어진 카드 $n").performClick()
        tap("타로"); shot("tarot_ask")
        tap("연애 세 장"); shot("tarot_back"); pick(2); pick(5); pick(8); shot("tarot_open")
        button("풀이 듣기"); button("독하게 말해 주시오"); shot("tarot")
        rule.onNodeWithText("앞으로, ", substring = true).performScrollTo(); shot("tarot_more")
        tap("다른 점 보기"); tap("타로"); tap("오늘 하루"); pick(3)
        val model = androidx.lifecycle.ViewModelProvider(rule.activity)[com.dalbam.jeombang.ui.AppModel::class.java]
        val first = model.deck[model.picked[0]]
        button("뒤로"); tap("오늘 하루")
        assertEquals(first, model.deck[model.picked[0]])
        rule.onNodeWithText("풀이 듣기").assertExists()
    }

    /** 좁은 폰에서도 카드 세 장이 같은 크기로 다 보이고 결과 숫자가 잘리지 않는다. */
    private fun narrow(tag: String) {
        fun pick(n: Int) = rule.onNodeWithContentDescription("엎어진 카드 $n").performClick()
        shot("${tag}_home")
        tap("타로"); tap("연애 세 장"); pick(1); pick(4); pick(6); shot("${tag}_open")
        button("풀이 듣기"); button("독하게 말해 주시오"); shot("${tag}_tarot")
        val sizes = rule.onAllNodesWithTag("card").fetchSemanticsNodes().map { it.size }
        assertEquals(3, sizes.size); assertTrue(sizes.toString(), sizes.maxOf { it.width } - sizes.minOf { it.width } <= 1)
        tap("다른 점 보기"); tap("치명도")
        listOf("년" to "1997", "월" to "2", "일" to "11").forEach { (l, v) -> rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v) }
        shot("${tag}_form"); tap("몰라요"); button("치명도 보기"); shot("${tag}_gate"); button("독하게 말해 주시오"); shot("${tag}_charm")
    }
    @Test @Config(qualifiers = "ko-w320dp-h640dp-xhdpi") fun narrow320() = narrow("n320")
    @Test @Config(qualifiers = "ko-w360dp-h740dp-xxhdpi") fun narrow360() = narrow("n360")

    @Test fun probeFlow() {
        tap("신기")
        listOf("년" to "1995", "월" to "11", "일" to "3", "시 (0~23)" to "21", "분" to "10").forEach { (l, v) ->
            rule.onNode(hasSetTextAction() and hasText(l)).performScrollTo().performTextInput(v)
        }
        shot("probe_form")
        button("신기 보기")
        button("독하게 말해 주시오")
        shot("probe_spirit")
        tap("내 남은 이성도 보기")
        shot("probe_remaining")
        tap("내 연애운도 보기")
        shot("probe_romance")
        rule.onNodeWithText("이 수치가 나온 까닭").performScrollTo()
        shot("probe_reason")
        val s = Saju.of(Birth(java.time.LocalDate.of(1995, 11, 3), java.time.LocalTime.of(21, 10), Gender.FEMALE))
        ShareCard.intent(rule.activity, Probes.read(Probe.SPIRIT, s), true)
        File(rule.activity.cacheDir, "share/dalbam.png").copyTo(File("build/screens/card_probe.png"), true)
    }

    @Test fun shareCards() {
        val face = com.dalbam.jeombang.core.FaceTraits(FaceShape.ROUND, Zone.EVEN, EyeType.LONG, GapType.EVEN, NoseType.SLIM, MouthType.NEAT)
        val i = ShareCard.intent(rule.activity, FaceReading.read(face), true)
        org.junit.Assert.assertEquals("image/png", i.type)
        val out = File("build/screens").apply { mkdirs() }
        File(rule.activity.cacheDir, "share/dalbam.png").copyTo(File(out, "card.png"), true)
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

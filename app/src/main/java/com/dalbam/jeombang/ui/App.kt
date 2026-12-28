package com.dalbam.jeombang.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dalbam.jeombang.FaceResult
import com.dalbam.jeombang.FaceScan
import com.dalbam.jeombang.Photos
import com.dalbam.jeombang.core.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class Screen { HOME, SAJU, TAROT, FACE, PALM, GATE, RESULT, ABOUT }

/** 폰에 저장하는 것은 사주 입력값과 오늘 뽑은 타로 한 장뿐이다. 사진은 저장하지 않는다. */
data class SajuForm(
    val year: String = "", val month: String = "", val day: String = "",
    val lunar: Boolean = false, val leap: Boolean = false,
    val timeUnknown: Boolean = false, val hour: String = "", val minute: String = "",
    val gender: Gender = Gender.FEMALE,
) {
    fun birth(): Result<Birth> = runCatching {
        val y = year.toIntOrNull(); val m = month.toIntOrNull(); val d = day.toIntOrNull()
        require(y != null && m != null && d != null) { "태어난 해와 달과 날을 모두 적어 주시오." }
        require(y in LunarCalendar.MIN_YEAR..LunarCalendar.MAX_YEAR) { "해는 1900년부터 볼 수 있소. 네 자리로 적어 주시오." }
        val date = if (lunar) LunarCalendar.toSolar(y, m, d, leap)
        else runCatching { java.time.LocalDate.of(y, m, d) }.getOrNull()
        requireNotNull(date) { if (lunar) "음력에 없는 날이오. 윤달인지 다시 살펴 주시오." else "달력에 없는 날이오. 다시 살펴 주시오." }
        require(!date.isAfter(java.time.LocalDate.now())) { "아직 오지 않은 날이오." }
        val time = if (timeUnknown) null else {
            val h = hour.toIntOrNull(); val min = if (minute.isEmpty()) 0 else minute.toIntOrNull()
            require(h != null && h in 0..23 && min != null && min in 0..59) { "시각은 0시부터 23시 59분까지로 적어 주시오. 모르면 '몰라요'를 누르시오." }
            java.time.LocalTime.of(h, min)
        }
        Birth(date, time, gender)
    }
}

class AppModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("saju", Context.MODE_PRIVATE)

    var screen by mutableStateOf(Screen.HOME)
    var concern by mutableStateOf(Concern.OVERALL)
    private var formState by mutableStateOf(loadForm())
    var form: SajuForm
        get() = formState
        set(v) { formState = v; formError = null }
    var formError by mutableStateOf<String?>(null)
    var photo by mutableStateOf<Bitmap?>(null)
    var scanning by mutableStateOf(false)
    var faceError by mutableStateOf<String?>(null)
    var palm by mutableStateOf(mapOf<PalmLine, PalmChoice>())
    var palmStep by mutableIntStateOf(-1)
    var reading by mutableStateOf<Reading?>(null)
    var probe by mutableStateOf<Probe?>(null)
    /** 신년운세를 보는 중인지. */
    var yearly by mutableStateOf(false)
    /** 이름을 짓는 중인지. 남의 생일을 적는 일이 많아 저장된 내 사주를 쓰지도 덮지도 않는다. */
    var naming by mutableStateOf(false)
    var surname by mutableStateOf("")
    var ask by mutableStateOf<Ask?>(null)
    var deck by mutableStateOf(listOf<Drawn>())
    /** 뽑은 순서대로 deck의 자리 번호. */
    var picked by mutableStateOf(listOf<Int>())
    private val tarotPrefs = app.getSharedPreferences("tarot", Context.MODE_PRIVATE)
    var harsh by mutableStateOf(true)
    var saju by mutableStateOf<Saju?>(null)
    private var from = Screen.HOME
    private var job: Job? = null

    fun open(s: Screen, p: Probe? = null, newYear: Boolean = false, naming: Boolean = false) {
        probe = p; yearly = newYear
        if (naming) { form = SajuForm(); surname = "" } else if (this.naming) form = loadForm()
        this.naming = naming
        photo = null; faceError = null; formError = null
        palm = emptyMap(); palmStep = -1
        ask = null; picked = emptyList()
        screen = s
    }

    fun back() {
        when {
            screen == Screen.PALM && palmStep >= 0 -> palmStep--
            screen == Screen.TAROT && ask != null -> { ask = null; picked = emptyList() }
            screen == Screen.GATE || screen == Screen.RESULT -> { screen = from; if (from == Screen.PALM) palmStep = PalmLine.entries.lastIndex }
            else -> { job?.cancel(); scanning = false; photo = null; screen = Screen.HOME }
        }
    }

    fun tell(harsh: Boolean) { this.harsh = harsh; screen = Screen.RESULT }

    fun home() { photo = null; screen = Screen.HOME }

    private fun show(r: Reading, s: Saju? = null) {
        reading = r; saju = s; from = screen; screen = Screen.GATE
    }

    fun readSaju() {
        if (naming && !Naming.validSurname(surname.trim())) { formError = "성을 한글로 한두 글자 적어 주시오."; return }
        form.birth().onSuccess {
            if (probe == Probe.CHARM && !Charm.allowed(it.date)) { formError = "이건 열아홉은 넘어야 봐 주오. 다른 점을 보시오."; return }
            formError = null
            if (!naming) saveForm()
            val s = Saju.of(it)
            show(if (naming) Naming.read(s, surname.trim()) else probe?.let { p -> Probes.read(p, s) } ?: if (yearly) YearReading.read(s, concern) else SajuReading.read(s, concern), s)
        }.onFailure { formError = it.message }
    }

    /** 숫자 점 결과에서 다른 숫자로 바로 넘어간다. */
    fun switchProbe(p: Probe) {
        val s = saju ?: return
        probe = p
        reading = Probes.read(p, s)
    }

    fun loadPhoto(uri: android.net.Uri) {
        job?.cancel()
        faceError = null
        job = viewModelScope.launch {
            val b = Photos.load(getApplication(), uri)
            Photos.clear(getApplication())
            photo = b
            if (b == null) faceError = "사진을 열지 못했소. 다른 사진을 골라 주시오."
        }
    }

    fun readFace() {
        val b = photo ?: return
        if (scanning) return
        scanning = true
        faceError = null
        job = viewModelScope.launch {
            try {
                when (val r = FaceScan.scan(b)) {
                    is FaceResult.Found -> show(FaceReading.read(r.traits, concern))
                    is FaceResult.Retry -> faceError = r.reason
                }
            } finally {
                scanning = false
            }
        }
    }

    fun pickPalm(c: PalmChoice) {
        palm = palm + (c.line to c)
        if (palmStep < PalmLine.entries.lastIndex) palmStep++ else show(PalmReading.read(palm, concern))
    }

    /** 오늘의 카드는 하루에 한 장이라, 이미 뽑았으면 그 카드를 다시 보여 준다. */
    fun askTarot(a: Ask) {
        val today = java.time.LocalDate.now().toString()
        val kept = if (a == Ask.TODAY && tarotPrefs.getString("day", null) == today) Drawn(tarotPrefs.getInt("card", 0), tarotPrefs.getBoolean("reversed", false)) else null
        deck = Tarot.shuffle().filter { it.number != kept?.number }.take(Tarot.SPREAD - if (kept == null) 0 else 1).let { if (kept == null) it else listOf(kept) + it }
        picked = if (kept == null) emptyList() else listOf(0)
        ask = a
    }

    fun pickCard(i: Int) {
        val a = ask ?: return
        if (i in picked || picked.size >= a.seats.size) return
        picked = picked + i
        if (a == Ask.TODAY) tarotPrefs.edit().putString("day", java.time.LocalDate.now().toString())
            .putInt("card", deck[i].number).putBoolean("reversed", deck[i].reversed).apply()
    }

    fun readTarot() { ask?.let { show(Tarot.read(it, picked.map(deck::get))) } }

    fun forget() {
        tarotPrefs.edit().clear().apply()
        prefs.edit().clear().apply()
        form = SajuForm()
        Photos.clear(getApplication())
    }

    private fun saveForm() = with(form) {
        prefs.edit().putString("y", year).putString("m", month).putString("d", day).putBoolean("lunar", lunar)
            .putBoolean("leap", leap).putBoolean("unknown", timeUnknown).putString("h", hour).putString("min", minute)
            .putString("gender", gender.name).apply()
    }

    private fun loadForm(): SajuForm {
        fun s(k: String) = prefs.getString(k, "").orEmpty()
        return SajuForm(s("y"), s("m"), s("d"), prefs.getBoolean("lunar", false), prefs.getBoolean("leap", false),
            prefs.getBoolean("unknown", false), s("h"), s("min"),
            Gender.entries.firstOrNull { it.name == s("gender") } ?: Gender.FEMALE)
    }
}

@Composable
fun App(m: AppModel = viewModel()) {
    BackHandler(m.screen != Screen.HOME, m::back)
    Crossfade(m.screen, label = "screen") {
        when (it) {
            Screen.HOME -> HomeScreen({ m.open(Screen.SAJU, newYear = true) }, { m.open(Screen.SAJU, naming = true) }) { s, p -> m.open(s, p) }
            Screen.SAJU -> SajuScreen(m)
            Screen.TAROT -> TarotScreen(m)
            Screen.FACE -> FaceScreen(m)
            Screen.PALM -> PalmScreen(m)
            Screen.GATE -> GateScreen(m::back, m::tell)
            Screen.RESULT -> m.reading?.let { r -> ResultScreen(r, m.harsh, m.saju, m.probe, m.yearly, m::back, m::home, m::switchProbe) }
            Screen.ABOUT -> AboutScreen(m::back, m::forget)
        }
    }
}

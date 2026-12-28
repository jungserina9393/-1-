package com.dalbam.jeombang

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.dalbam.jeombang.core.Probes
import com.dalbam.jeombang.core.Reading
import java.io.File

/** 부적 한 장을 그림으로 만들어 공유한다. 생년월일과 사진은 넣지 않는다. */
object ShareCard {
    private const val W = 1080
    private const val H = 1350
    private const val PAPER = 0xFFE8C55A.toInt()
    private const val CINNABAR = 0xFF8A2318.toInt()
    private const val INK = 0xFF12211F.toInt()

    fun draw(c: Context, r: Reading, harsh: Boolean): Bitmap {
        val bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(PAPER)
        canvas.drawRect(36f, 36f, W - 36f, H - 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 8f; color = CINNABAR
        })
        val title = c.resources.getFont(R.font.song_myung)
        val body = c.resources.getFont(R.font.gowun_dodum)
        fun block(text: String, size: Float, ink: Int, face: android.graphics.Typeface): StaticLayout {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; color = ink; typeface = face }
            val wrapped = wrapWords(text, paint, W - 200)
            return StaticLayout.Builder.obtain(wrapped, 0, wrapped.length, paint, W - 200)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0f, 1.18f).build()
        }
        fun put(l: StaticLayout, y: Float) = canvas.run { save(); translate(100f, y); l.draw(this); restore() }

        put(block(if (r.figure == null) "${r.name}에서 들은 말" else "내 ${r.name}", 44f, INK, body), 110f)
        var y = 220f
        r.figure?.let {
            val figure = block(it, 300f, CINNABAR, title)
            put(figure, 170f)
            y = 170f + figure.height + 20f
        }
        val head = block(r.headline(harsh), if (r.figure == null) 122f else 92f, CINNABAR, title)
        put(head, y)
        if (harsh) r.sections.first().sting?.let { put(block(it, 54f, INK, title), y + head.height + 60f) }
        if (r.figure != null) put(block(Probes.DISCLAIMER, 34f, INK, body), H - 100f - 34f)
        put(block("달밤 점방", 64f, INK, title), if (r.figure == null) H - 190f else H - 230f)
        return bitmap
    }

    /** 한글이 낱말 가운데에서 끊기지 않게 띄어쓰기에서만 줄을 바꾼다. */
    private fun wrapWords(text: String, paint: TextPaint, width: Int): String {
        val lines = mutableListOf("")
        text.split(" ").forEach { word ->
            val next = if (lines.last().isEmpty()) word else "${lines.last()} $word"
            if (paint.measureText(next) <= width) lines[lines.lastIndex] = next else lines += word
        }
        return lines.joinToString("\n")
    }

    fun intent(c: Context, r: Reading, harsh: Boolean): Intent {
        val send = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, r.shareText(harsh))
        val uri = runCatching {
            val file = File(File(c.cacheDir, "share").apply { mkdirs() }, "dalbam.png")
            file.outputStream().use { draw(c, r, harsh).compress(Bitmap.CompressFormat.PNG, 100, it) }
            FileProvider.getUriForFile(c, "${c.packageName}.files", file)
        }.getOrNull() ?: return send.setType("text/plain")
        return send.setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).apply { clipData = ClipData.newRawUri(null, uri) }
    }
}

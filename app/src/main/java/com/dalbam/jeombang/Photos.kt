package com.dalbam.jeombang

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.dalbam.jeombang.core.FaceContours
import com.dalbam.jeombang.core.FaceMetrics
import com.dalbam.jeombang.core.FaceTraits
import com.dalbam.jeombang.core.Pt
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs

object Photos {
    private fun dir(c: Context) = File(c.cacheDir, "photo").apply { mkdirs() }

    /** 카메라 앱이 찍은 사진을 받을 임시 파일. 읽고 나면 [clear]로 지운다. */
    fun newCaptureUri(c: Context): Uri =
        FileProvider.getUriForFile(c, "${c.packageName}.files", File(dir(c), "shot.jpg").apply { delete() })

    fun clear(c: Context) { dir(c).listFiles()?.forEach { it.delete() } }

    /** 긴 변 1600px 안쪽으로 줄이고 바로 세운다. 못 읽으면 null. */
    suspend fun load(c: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val open = { c.contentResolver.openInputStream(uri)!! }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            open().use { BitmapFactory.decodeStream(it, null, bounds) }
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            if (longest <= 0) return@runCatching null
            var sample = 1
            while (longest / (sample * 2) >= 1600) sample *= 2
            val raw = open().use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null
            val exif = open().use { ExifInterface(it) }
            val scale = minOf(1f, 1600f / maxOf(raw.width, raw.height))
            val m = Matrix().apply {
                postScale(scale, scale)
                if (exif.isFlipped) postScale(-1f, 1f)
                postRotate(exif.rotationDegrees.toFloat())
            }
            if (m.isIdentity) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
        }.getOrNull()
    }
}

sealed interface FaceResult {
    data class Found(val traits: FaceTraits) : FaceResult
    data class Retry(val reason: String) : FaceResult
}

object FaceScan {
    suspend fun scan(bitmap: Bitmap): FaceResult {
        val faces = runCatching { detect(bitmap) }
            .getOrElse { return FaceResult.Retry("사진을 살피다 멈췄소. 다시 한번 해 보시오.") }
        val face = faces.singleOrNull() ?: return FaceResult.Retry(
            if (faces.isEmpty()) "얼굴이 보이지 않소. 밝은 곳에서 얼굴이 크게 나온 사진을 주시오."
            else "여러 사람이 보이오. 한 사람만 나온 사진을 주시오.",
        )
        if (abs(face.headEulerAngleY) > 16 || abs(face.headEulerAngleX) > 18)
            return FaceResult.Retry("고개가 돌아가 있소. 정면을 바라본 사진을 주시오.")
        val metrics = FaceMetrics.of(face.contours())
            ?: return FaceResult.Retry("얼굴 윤곽이 또렷하지 않소. 앞머리나 마스크를 치우고 다시 찍어 보시오.")
        return FaceResult.Found(FaceTraits.of(metrics))
    }

    suspend fun detect(bitmap: Bitmap): List<Face> {
        val detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                .setMinFaceSize(0.2f)
                .build(),
        )
        return try {
            suspendCancellableCoroutine { k ->
                detector.process(InputImage.fromBitmap(bitmap, 0))
                    .addOnSuccessListener { k.resume(it) }
                    .addOnFailureListener { k.resumeWithException(it) }
            }
        } finally {
            detector.close()
        }
    }

    fun Face.contours(): FaceContours {
        fun p(vararg types: Int) = types.flatMap { t -> getContour(t)?.points.orEmpty().map { Pt(it.x, it.y) } }
        return FaceContours(
            face = p(FaceContour.FACE),
            brows = listOf(
                p(FaceContour.LEFT_EYEBROW_TOP, FaceContour.LEFT_EYEBROW_BOTTOM),
                p(FaceContour.RIGHT_EYEBROW_TOP, FaceContour.RIGHT_EYEBROW_BOTTOM),
            ),
            eyes = listOf(p(FaceContour.LEFT_EYE), p(FaceContour.RIGHT_EYE)),
            noseBottom = p(FaceContour.NOSE_BOTTOM),
            upperLip = p(FaceContour.UPPER_LIP_TOP),
            lowerLip = p(FaceContour.LOWER_LIP_BOTTOM),
        )
    }
}

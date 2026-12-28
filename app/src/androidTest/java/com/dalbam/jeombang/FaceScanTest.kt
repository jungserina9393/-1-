package com.dalbam.jeombang

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dalbam.jeombang.FaceScan.contours
import com.dalbam.jeombang.core.FaceMetrics
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** 실제 기기에서 ML Kit으로 얼굴을 잰다. astronaut.png는 NASA 공개 사진. */
@RunWith(AndroidJUnit4::class)
class FaceScanTest {
    private val assets = InstrumentationRegistry.getInstrumentation().context.assets

    @Test fun measuresFaces() = runBlocking {
        val names = assets.list("")!!.filter { it.endsWith(".png") || it.endsWith(".jpg") }
        assertTrue(names.isNotEmpty())
        names.forEach { n ->
            val b = assets.open(n).use(BitmapFactory::decodeStream)!!
            val f = FaceScan.detect(b).firstOrNull()
            Log.i("FACE", "$n yaw=${f?.headEulerAngleY} pitch=${f?.headEulerAngleX} ${f?.contours()?.let(FaceMetrics::of)} ${FaceScan.scan(b)}")
            if (n == "astronaut.png") assertTrue(f != null && FaceMetrics.of(f.contours()) != null)
        }
    }

    @Test fun blankPictureAsksAgain() = runBlocking {
        val r = FaceScan.scan(Bitmap.createBitmap(600, 800, Bitmap.Config.ARGB_8888))
        assertTrue(r is FaceResult.Retry)
    }
}

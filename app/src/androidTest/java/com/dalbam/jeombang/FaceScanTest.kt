package com.dalbam.jeombang

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** 실제 기기에서 ML Kit으로 얼굴을 잰다. astronaut.png는 NASA 공개 사진. */
@RunWith(AndroidJUnit4::class)
class FaceScanTest {
    @Test fun readsAFace() = runBlocking {
        val photo = InstrumentationRegistry.getInstrumentation().context.assets.open("astronaut.png").use(BitmapFactory::decodeStream)!!
        val r = FaceScan.scan(photo)
        assertTrue(r.toString(), r is FaceResult.Found)
    }

    @Test fun blankPictureAsksAgain() = runBlocking {
        val r = FaceScan.scan(Bitmap.createBitmap(600, 800, Bitmap.Config.ARGB_8888))
        assertTrue(r.toString(), r is FaceResult.Retry)
    }
}

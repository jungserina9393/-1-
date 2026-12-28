package com.dalbam.jeombang.core

import java.time.Duration
import java.time.Instant
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** 태양의 겉보기 황경과 절입 시각. 식은 Reingold & Dershowitz, Calendrical Calculations. */
object SolarTerms {
    private val x = doubleArrayOf(403406.0, 195207.0, 119433.0, 112392.0, 3891.0, 2819.0, 1721.0, 660.0, 350.0, 334.0,
        314.0, 268.0, 242.0, 234.0, 158.0, 132.0, 129.0, 114.0, 99.0, 93.0, 86.0, 78.0, 72.0, 68.0, 64.0, 46.0, 38.0,
        37.0, 32.0, 29.0, 28.0, 27.0, 27.0, 25.0, 24.0, 21.0, 21.0, 20.0, 18.0, 17.0, 14.0, 13.0, 13.0, 13.0, 12.0,
        10.0, 10.0, 10.0, 10.0)
    private val z = doubleArrayOf(0.9287892, 35999.1376958, 35999.4089666, 35998.7287385, 71998.20261, 71998.4403,
        36000.35726, 71997.4812, 32964.4678, -19.4410, 445267.1117, 45036.8840, 3.1008, 22518.4434, -19.9739,
        65928.9345, 9038.0293, 3034.7684, 33718.148, 3034.448, -2280.773, 29929.992, 31556.493, 149.588, 9037.750,
        107997.405, -4444.176, 151.771, 67555.316, 31556.080, -4561.540, 107996.706, 1221.655, 62894.167, 31437.369,
        14578.298, -31931.757, 34777.243, 1221.999, 62894.511, -4442.039, 107997.909, 119.066, 16859.071, -4.578,
        26895.292, -39.127, 12297.536, 90073.778)
    private val y = doubleArrayOf(270.54861, 340.19128, 63.91854, 331.26220, 317.843, 86.631, 240.052, 310.26, 247.23,
        260.87, 297.82, 343.14, 166.79, 81.53, 3.50, 132.75, 182.95, 162.03, 29.8, 266.4, 249.2, 157.6, 257.8, 185.1,
        69.9, 8.0, 197.1, 250.4, 65.3, 162.7, 341.5, 291.6, 98.5, 146.7, 110.0, 5.2, 342.6, 230.9, 256.1, 45.3, 242.9,
        115.2, 151.8, 285.3, 53.3, 126.6, 205.7, 85.9, 146.1)

    private fun rad(d: Double) = Math.toRadians(d)
    private fun mod360(d: Double) = d - 360 * floor(d / 360)

    /** 지구 자전 보정(초). 1900~2050년에서 몇 초 안쪽이면 충분하다. */
    private fun deltaT(year: Double): Double = when {
        year < 1920 -> -3 + (year - 1900) * 1.2
        year < 1950 -> 21 + (year - 1920) * 0.27
        year < 2000 -> 29 + (year - 1950) * 0.7
        else -> 64 + (year - 2000) * 0.3
    }

    fun longitude(t: Instant): Double {
        val days = (t.epochSecond - 946728000L) / 86400.0
        val c = (days + deltaT(2000 + days / 365.25) / 86400) / 36525
        var sum = 0.0
        for (i in x.indices) sum += x[i] * sin(rad(y[i] + z[i] * c))
        val lambda = 282.7771834 + 36000.76953744 * c + 0.000005729577951308232 * sum
        val aberration = 0.0000974 * cos(rad(177.63 + 35999.01848 * c)) - 0.005575
        val a = 124.90 - 1934.134 * c + 0.002063 * c * c
        val b = 201.11 + 72001.5377 * c + 0.00057 * c * c
        return mod360(lambda + aberration - 0.004778 * sin(rad(a)) - 0.0003667 * sin(rad(b)))
    }

    /** near에서 가장 가까운, 황경이 target도가 되는 순간. */
    fun crossing(target: Double, near: Instant): Instant {
        var t = near
        repeat(20) {
            val diff = mod360(target - longitude(t) + 180) - 180
            if (abs(diff) < 1e-7) return t
            t = t.plusMillis((diff * 365.2422 / 360 * 86_400_000).toLong())
        }
        return t
    }

    /** 태어난 순간에서 다음(또는 이전) 절입까지 걸리는 날수. */
    fun daysToJeol(t: Instant, forward: Boolean): Double {
        val into = mod360(longitude(t) - 315).mod(30.0)
        val gap = if (forward) 30 - into else -into
        val near = t.plusMillis((gap * 365.2422 / 360 * 86_400_000).toLong())
        val target = mod360(longitude(t) + gap)
        return abs(Duration.between(t, crossing(target, near)).toMillis()) / 86_400_000.0
    }
}

package app.lichvannien.core.lunar

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Astronomical & Julian Day Number core following Hồ Ngọc Đức / Jean Meeus algorithms
 * anchored to Vietnam Standard Time (UTC+7, Asia/Ho_Chi_Minh).
 */
object LunarMath {
    const val VIETNAM_TZ_HOURS: Double = 7.0
    private const val DR: Double = PI / 180.0

    /**
     * Exact Fliegel–Van Flandern / Hồ Ngọc Đức Julian Day Number.
     */
    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Inverse of [jdFromDate].
     */
    fun jdToDate(jd: Int): IsoDate {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return IsoDate(year = year, month = month, day = day)
    }

    /**
     * Julian Day (UT) of the k-th New Moon (Sóc) after 1900-01-01 (Meeus Ch. 49).
     */
    fun newMoonJulianDay(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * DR)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * DR) + 0.0021 * sin(2 * DR * m)
        c1 = c1 - 0.4068 * sin(mpr * DR) + 0.0161 * sin(DR * 2 * mpr)
        c1 -= 0.0004 * sin(DR * 3 * mpr)
        c1 = c1 + 0.0104 * sin(DR * 2 * f) - 0.0051 * sin(DR * (m + mpr))
        c1 = c1 - 0.0074 * sin(DR * (m - mpr)) + 0.0004 * sin(DR * (2 * f + m))
        c1 = c1 - 0.0004 * sin(DR * (2 * f - m)) - 0.0006 * sin(DR * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(DR * (2 * f - mpr)) + 0.0005 * sin(DR * (2 * mpr + m))
        val deltaT = if (t < -11.0) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltaT
    }

    /**
     * Local integer JDN of the k-th New Moon in the given timezone (default UTC+7).
     */
    fun getNewMoonDay(k: Int, timeZone: Double = VIETNAM_TZ_HOURS): Int =
        floor(newMoonJulianDay(k) + 0.5 + timeZone / 24.0).toInt()

    /**
     * Apparent Solar Longitude in degrees [0, 360) at exact Julian Day (UT) [jdn].
     */
    fun sunLongitudeDegrees(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(DR * m)
        dl += (0.019993 - 0.000101 * t) * sin(DR * 2 * m) + 0.000290 * sin(DR * 3 * m)
        var l = l0 + dl
        l -= 360.0 * floor(l / 360.0)
        return l
    }

    /**
     * Major solar term sector index [0..11] (30° per Trung Khí) at local midnight of [dayNumber].
     */
    fun getSunLongitudeSector(dayNumber: Int, timeZone: Double = VIETNAM_TZ_HOURS): Int {
        val deg = sunLongitudeDegrees(dayNumber - 0.5 - timeZone / 24.0)
        return floor(deg / 30.0).toInt()
    }

    /**
     * 24 solar-term sector index [0..23] (15° per Tiết Khí) at local noon of [dayNumber].
     */
    fun getSolarTermIndex(dayNumber: Int, timeZone: Double = VIETNAM_TZ_HOURS): Int {
        val deg = sunLongitudeDegrees(dayNumber - timeZone / 24.0)
        return floor(deg / 15.0).toInt().coerceIn(0, 23)
    }

    /**
     * JDN of the start of Lunar Month 11 (which always contains Đông Chí / Winter Solstice) in [yy].
     */
    fun getLunarMonth11(yy: Int, timeZone: Double = VIETNAM_TZ_HOURS): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitudeSector(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    /**
     * Offset (1..13) of the leap month following [a11] (Lunar Month 11 start JDN).
     */
    fun getLeapMonthOffset(a11: Int, timeZone: Double = VIETNAM_TZ_HOURS): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }
}

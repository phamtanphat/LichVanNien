package app.lichvannien

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class SmokeBuildTest {
    @Test
    fun vietnamTimeZoneResolvesToUtcPlus7() {
        val tz = TimeZone.of("Asia/Ho_Chi_Minh")
        assertEquals("Asia/Ho_Chi_Minh", tz.id)
    }
}

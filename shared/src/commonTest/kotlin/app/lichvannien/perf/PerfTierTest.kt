package app.lichvannien.perf

import kotlin.test.Test
import kotlin.test.assertEquals

class PerfTierTest {

    @Test
    fun detect_below35GiB_returnsLowTier() {
        // Arrange
        val justBelowThreshold = PerfTierDetector.LOW_RAM_THRESHOLD_BYTES - 1L
        val lowDeviceRam = 2L * 1024 * 1024 * 1024

        // Act & Assert
        assertEquals(PerfTier.LOW, PerfTierDetector.detect(justBelowThreshold))
        assertEquals(PerfTier.LOW, PerfTierDetector.detect(lowDeviceRam))
    }

    @Test
    fun detect_atOrAbove35GiBOrUnknownZero_returnsStandardTier() {
        // Arrange
        val exactThreshold = PerfTierDetector.LOW_RAM_THRESHOLD_BYTES
        val highDeviceRam = 8L * 1024 * 1024 * 1024

        // Act & Assert
        assertEquals(PerfTier.STANDARD, PerfTierDetector.detect(exactThreshold))
        assertEquals(PerfTier.STANDARD, PerfTierDetector.detect(highDeviceRam))
        assertEquals(PerfTier.STANDARD, PerfTierDetector.detect(0L))
    }
}

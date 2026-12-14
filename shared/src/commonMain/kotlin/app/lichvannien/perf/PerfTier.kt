package app.lichvannien.perf

import app.lichvannien.platform.physicalRamBytes

enum class PerfTier {
    LOW,
    STANDARD,
}

object PerfTierDetector {
    /** 3.5 GiB RAM threshold separating low-RAM devices from standard devices. */
    const val LOW_RAM_THRESHOLD_BYTES: Long = 3_758_096_384L

    fun detect(ramBytes: Long = physicalRamBytes): PerfTier =
        if (ramBytes in 1L until LOW_RAM_THRESHOLD_BYTES) PerfTier.LOW else PerfTier.STANDARD
}

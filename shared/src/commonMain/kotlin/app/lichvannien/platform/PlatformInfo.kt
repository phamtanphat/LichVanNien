package app.lichvannien.platform

/** Platform name, e.g. "Android 35" or "iOS 18". */
expect val platformName: String

/** Physical RAM in bytes, used for the PerfTier threshold (3.5 GiB). */
expect val physicalRamBytes: Long

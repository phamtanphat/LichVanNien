package app.lichvannien.platform

import android.os.Build

actual val platformName: String = "Android ${Build.VERSION.SDK_INT}"

// Real value needs a Context (ActivityManager.MemoryInfo); wired in Phase 04.
actual val physicalRamBytes: Long = Runtime.getRuntime().maxMemory()

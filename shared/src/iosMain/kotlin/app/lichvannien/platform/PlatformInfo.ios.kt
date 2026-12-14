package app.lichvannien.platform

import platform.Foundation.NSProcessInfo
import platform.UIKit.UIDevice

actual val platformName: String = "iOS ${UIDevice.currentDevice.systemVersion}"

actual val physicalRamBytes: Long = NSProcessInfo.processInfo.physicalMemory.toLong()

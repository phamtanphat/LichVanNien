package app.lichvannien.platform

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

actual fun createPlatformShareSheet(): PlatformShareSheet = IosPlatformShareSheet()

private class IosPlatformShareSheet : PlatformShareSheet {
    override fun shareText(subject: String, text: String) {
        dispatch_async(dispatch_get_main_queue()) {
            val controller = UIActivityViewController(
                activityItems = listOf(text),
                applicationActivities = null,
            )
            @Suppress("DEPRECATION")
            val root = UIApplication.sharedApplication.keyWindow?.rootViewController
            root?.presentViewController(controller, animated = true, completion = null)
        }
    }
}

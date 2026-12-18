package app.lichvannien.platform

import android.content.Context
import android.content.Intent

private var shareSheetAppContext: Context? = null

fun initPlatformShareSheet(context: Context) {
    shareSheetAppContext = context.applicationContext
}

actual fun createPlatformShareSheet(): PlatformShareSheet = AndroidPlatformShareSheet()

private class AndroidPlatformShareSheet : PlatformShareSheet {
    override fun shareText(subject: String, text: String) {
        val ctx = shareSheetAppContext ?: return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(chooser) }
    }
}

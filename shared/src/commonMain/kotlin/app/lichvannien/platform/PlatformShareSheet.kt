package app.lichvannien.platform

interface PlatformShareSheet {
    fun shareText(subject: String, text: String)
}

expect fun createPlatformShareSheet(): PlatformShareSheet

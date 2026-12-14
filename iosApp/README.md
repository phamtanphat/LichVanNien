# iosApp

SwiftUI host for the shared Compose UI. `iOSApp.swift` calls `MainViewController()` from the `Shared` framework.

The `.xcodeproj` is not committed from Windows. On macOS: create a new iOS App target named `iosApp` (bundle id `app.lichvannien`), add the sources in `iosApp/iosApp/`, and add a Run Script phase `./gradlew :shared:embedAndSignAppleFrameworkForXcode` before Compile Sources.

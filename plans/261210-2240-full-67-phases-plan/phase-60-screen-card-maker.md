# Phase 60 — Screen 59: Greeting Card Designer & Bitmap Export (`CardMakerDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 59 Design Spec (created in this phase): `design-system/lich-van-nien/pages/59-card-maker.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-59-card-maker.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 59
- **Blocks:** Phase 61
- **Scope:** **1 Screen Only (`CardMakerScreen`)** providing an interactive Greeting Card canvas (8 art styles, palette switcher, SIL OFL calligraphy/serif font selector, greeting picker from `GreetingsRepository` / `Quotes` / optional `AiClient` per **Decision D6**, optional local photo frame crop) + high-resolution (`1080×1350`) PNG bitmap export & native image share (`PlatformImageSharer`).

## Key Insights
- **Multiplatform Offscreen PNG Bake (`CardBitmapExporter`):** Uses Compose `rememberGraphicsLayer()` (`toImageBitmap()`) + `PlatformImageSharer` (`expect/actual`: Android `FileProvider` `cacheDir/shared_cards/*.png` + `Intent.ACTION_SEND` `image/png` & `MediaStore` save; iOS `UIImagePNGRepresentation` + `UIActivityViewController`).
- **Bonus Upgrade to Today Share:** Also unlocks optional image-card sharing for `TodayScreen` / `QuotesScreen` via the shared `PlatformImageSharer`!

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\59-card-maker.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-59-card-maker.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: `4:5` live interactive postcard stage, style/palette/font toolbar, `Chọn lời chúc mẫu` drawer, optional circular/arch photo inset (`CardPhotoCrop`), sender signature line + vermilion seal stamp, and `Xuất ảnh HD / Chia sẻ ngay` primary CTA.
- **Design Sign-Off Checklist:**
  - [ ] Exported `1080×1350` PNG renders crisp typography regardless of device screen density.

## Requirements
### Functional
1. **Bitmap & Share Slice:** `CardPhotoCrop` (pan/zoom normalized crop rect), `CardBitmapExporter`, and `PlatformImageSharer` (`expect/actual` with Android `FileProvider` configured in `AndroidManifest.xml` + `res/xml/file_paths.xml`).
2. **Screen 59 UI (`ui.card.CardMakerScreen`):** `CardMakerViewModel(templateId?, initialQuoteOrGreeting?)` + `CardStageComposable` + `CardMakerScreen`.

### Non-Functional
- PNG export completes in `< 300ms` off the main thread (`Dispatchers.IO`), cleaning up stale cached PNGs `> 24h`.

## Architecture & Data Flow
``mermaid
flowchart LR
    STG["CardStageComposable (8 Art Styles + Text + Optional Photo Crop)"] --> GL["GraphicsLayer.toImageBitmap() (1080x1350)"]
    GL --> PIS["PlatformImageSharer (Android FileProvider / iOS UIActivityViewController)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (add `androidx.core.content.FileProvider` for `shared_cards/`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\59-card-maker.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-59-card-maker.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\card\CardPhotoCrop.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformImageSharer.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformImageSharer.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformImageSharer.ios.kt`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\res\xml\file_paths.xml`
- **Create (Screen 59 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\card\{CardStageComposable,CardMakerUiState,CardMakerViewModel,CardMakerScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\card\CardPhotoCropTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\card\CardMakerViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/59-card-maker.md` and `preview/screen-59-card-maker.html`.
2. **Implement `CardPhotoCrop` & `PlatformImageSharer`:** Configure Android `FileProvider` (`FLAG_GRANT_READ_URI_PERMISSION`) and iOS share sheet.
3. **Build `CardStageComposable`, `CardMakerViewModel` & `CardMakerScreen`:** Connect from `CardHubScreen`, `GreetingsScreen`, and `QuotesScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-59-card-maker.html`); refine `pages/59-card-maker.md` only if edge cases arise during coding
- [ ] Configure `FileProvider` (`file_paths.xml`) and implement `PlatformImageSharer` (`androidMain` / `iosMain`)
- [ ] Implement `CardPhotoCrop`, `CardStageComposable`, `CardMakerViewModel`, and `CardMakerScreen`
- [ ] Pass `CardPhotoCropTest`, `CardMakerViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CardPhotoCropTest` and `CardMakerViewModelTest`.
- `:androidApp:assembleDebug` succeeds; designing and tapping `Chia sẻ ảnh` launches the Android share sheet with a valid `content://` PNG URI.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| `FileUriExposedException` when sharing `file://` URI on Android | High × High | Always wrap `cacheDir/shared_cards` files through `FileProvider.getUriForFile` with `FLAG_GRANT_READ_URI_PERMISSION`. |

## Security Considerations
- Scope `file_paths.xml` exclusively to `<cache-path name="shared_cards" path="shared_cards/"/>` — never expose root files or SQLite DB.

## Next Steps
- Proceed to **Phase 61** (`phase-61-screen-countdown-card.md`) for Screen 60 (`CountdownCardScreen`) + **5-Phase Scope Review Gate #12 (Phases 57–61)**.

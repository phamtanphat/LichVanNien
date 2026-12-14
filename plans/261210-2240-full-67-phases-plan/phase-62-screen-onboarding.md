# Phase 62 — Screen 61: First-Run Heritage Onboarding (`OnboardingDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 61 Design Spec (created in this phase): `design-system/lich-van-nien/pages/61-onboarding.md`
- [Cluster Technical Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-61-onboarding.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 16, Phase 33
- **Blocks:** Phase 63
- **Scope:** **1 Screen Only (`OnboardingScreen`)** integrated with `StartGate` on fresh installs (`!AppSettings.onboardingCompleted`), guiding new users through 3 optional 10-second steps: (1) Live Paper Theme taste (*Giấy Dó / Lịch Bloc / Mực Đêm*), (2) Optional Birth Year / Personal Profile, and (3) Optional `Mùng 1 & Rằm` reminder toggle — with a top-right `Bỏ qua` button on every slide.

## Key Insights
- **Zero-Friction Offline-First Onboarding:** Never force account creation or permissions! Tapping `Bỏ qua` or `Bắt đầu xem lịch` sets `onboardingCompleted = true` in `SettingsRepository` and transitions straight to `TodayScreen` without flashing on subsequent cold starts (`StartGate` waits for initial DataStore emission `< 15ms`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\61-onboarding.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-61-onboarding.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 3-slide pager with heritage tear-off paper visual, instant live theme switch when tapping *Giấy Dó / Lịch Bloc / Mực Đêm* on Slide 1, optional birth year & gender picker on Slide 2, `Nhắc lịch Mùng 1 & Hôm Rằm` toggle on Slide 3, `Bỏ qua` top-right button, and `Bắt đầu` CTA.
- **Design Sign-Off Checklist:**
  - [ ] `Bỏ qua` button is always visible (`>= 48×48dp`) on Slide 1..3; zero dark patterns.

## Requirements
### Functional
1. **`StartGate` Integration:** Update `SettingsRepository.setOnboardingCompleted(true)` and `StartGate` to route first-run sessions cleanly to `OnboardingScreen` (and allow re-viewing from `SettingsScreen` help section).
2. **Screen 61 UI (`ui.onboarding.OnboardingScreen`):** `OnboardingViewModel` + `OnboardingScreen`.

### Non-Functional
- Returning users (`onboardingCompleted == true`) experience `0` frame flash of `OnboardingScreen` on cold start.

## Architecture & Data Flow
``mermaid
flowchart LR
    DS["SettingsRepository (onboardingCompleted)"] --> SG["StartGate"]
    SG -->|false| OB["OnboardingScreen (Theme + Optional Birth Year + Optional Mùng 1/Rằm)"]
    SG -->|true| MAIN["TodayScreen (LichVanNienNavHost)"]
    OB -->|Complete / Skip| DS
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\settings\SettingsRepository.kt (add `setOnboardingCompleted`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{StartGate,Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\61-onboarding.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-61-onboarding.html`
- **Create (Screen 61 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\onboarding\{OnboardingUiState,OnboardingViewModel,OnboardingScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\onboarding\OnboardingViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/61-onboarding.md` and `preview/screen-61-onboarding.html`.
2. **Build `OnboardingViewModel` & `OnboardingScreen`:** Connect to `SettingsRepository`, `ProfileRepository`, and `AlarmRepository` (`Mùng 1 & Rằm` preset).
3. **Wire `StartGate`:** Ensure flash-free startup gating and re-open entry in `SettingsScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-61-onboarding.html`); refine `pages/61-onboarding.md` only if edge cases arise during coding
- [ ] Implement `OnboardingViewModel` and `OnboardingScreen`
- [ ] Wire `StartGate` first-run check without cold-start flash
- [ ] Pass `OnboardingViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `OnboardingViewModelTest` (complete + skip paths).
- `:androidApp:assembleDebug` succeeds; fresh install shows `OnboardingScreen` once, subsequent launches open `TodayScreen` directly.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Initial default `AppSettings()` emission flashing Onboarding for 1 frame on returning user | High × Medium | Model `StartGateState` as `Loading | NeedsOnboarding | Ready` holding warm `paper` background until first DataStore emission completes. |

## Security Considerations
- All fields optional; zero analytics tracking.

## Next Steps
- Proceed to **Phase 63** (`phase-63-screen-account-and-sync.md`) for Screen 62 (`AccountAndSyncScreen`).

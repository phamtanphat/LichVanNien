# Phase 33 — Screen 32: Settings: Personal Birth Profile (`SettingsSectionDestination(section = "profile")`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 32 Design Spec (created in this phase): `design-system/lich-van-nien/pages/32-personal-profile.md`
- [Cluster Technical Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-32-personal-profile.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 06
- **Blocks:** Phase 34, Phase 38, Phase 39, Phase 41, Phase 43, Phase 44, Phase 45, Phase 52, Phase 62
- **Scope:** **1 Screen Only (`PersonalProfileScreen` — slice 1 of `SettingsSectionDestination`)** capturing the user's optional personal birth profile (`HoSoCuaToi`: display name, Solar/Lunar birth date, birth 2-hour *Can Chi*, biological gender for Bát Trạch/Tử Vi) and displaying computed 4-Pillar *Bát Tự*, *Nạp Âm*, and *Cung Phi Bát Trạch*.

## Key Insights
- **Single Source of Truth for Phases 34–52:** Storing `PersonalProfile` in `ProfileRepository` (DataStore `NoBackup` + saved `acquaintance` quick-profiles) lets every downstream Feng Shui, Tử Vi, Horoscope, and Numerology screen autofill the user's birth data in 1 tap while remaining 100% optional.
- **Instant Identity Summary Card:** As soon as birth date/time/gender are entered, the screen computes and previews: Lunar birth date, 4 Pillars (*Năm/Tháng/Ngày/Giờ*), *Mệnh Nạp Âm* (e.g., *Hải Trung Kim*), and *Cung Phi* (*Đông Tứ Mệnh / Tây Tứ Mệnh*).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\32-personal-profile.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-32-personal-profile.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Name input, Solar vs Lunar birth-date entry toggle, 12-branch birth hour picker (`Không rõ giờ sinh` + `Tý..Hợi`), Gender selector (`Nam` / `Nữ`), live *Bản Mệnh & Bát Tự* preview card, and `Xóa hồ sơ trên thiết bị` button.
- **Design Sign-Off Checklist:**
  - [x] Privacy note explicitly reassures users that birth data stays encrypted/local on device by default.
  - [x] Supports `Không rõ giờ sinh` gracefully without blocking save.

## Requirements
### Functional
1. **Domain & Data Slice:** `PersonalProfile` model, `BatTrachCungPhi` calculator (`Khảm, Ly, Cấn, Đoài, Càn, Khôn, Tốn, Chấn` + *Đông/Tây Tứ Mệnh* by Lunar birth year & gender), and `ProfileRepository` (DataStore persistence).
2. **Screen 32 UI (`ui.settings.PersonalProfileScreen`):** `PersonalProfileViewModel` + `PersonalProfileScreen` wired to `SettingsSectionDestination("profile")` and linked from `SettingsScreen` top card.

### Non-Functional
- Live Bát Tự + Cung Phi recomputation `< 1ms` on field edit.

## Architecture & Data Flow
``mermaid
flowchart LR
    UI["PersonalProfileScreen (Name, Solar/Lunar DOB, Birth Hour, Gender)"] --> VM["PersonalProfileViewModel"]
    CORE["LunarCalendar + CanChi + NapAm + BatTrachCungPhi"] --> VM
    VM --> PR["ProfileRepository (DataStore NoBackup)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\SettingsScreen.kt (add Personal Profile entry card)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt (add `SettingsSectionDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\32-personal-profile.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-32-personal-profile.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\BatTrachCungPhi.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\profile\{PersonalProfile,ProfileRepository}.kt`
- **Create (Screen 32 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{PersonalProfileUiState,PersonalProfileViewModel,PersonalProfileScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\fengshui\BatTrachCungPhiTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\PersonalProfileViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/32-personal-profile.md` and `preview/screen-32-personal-profile.html`.
2. **Implement `BatTrachCungPhi` & `ProfileRepository`:** Verify *Cung Trung -> Khôn/Cấn* (number 5 substitution rule for male -> Khôn, female -> Cấn).
3. **Build `PersonalProfileViewModel` & `PersonalProfileScreen`:** Wire from `SettingsScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-32-personal-profile.html`); refine `pages/32-personal-profile.md` only if edge cases arise during coding
- [x] Implement `BatTrachCungPhi` (including digit-5 Male->Khôn / Female->Cấn rule) and `ProfileRepository`
- [x] Pass `BatTrachCungPhiTest` across 1950..2050 golden birth years
- [x] Implement `PersonalProfileViewModel` and `PersonalProfileScreen`
- [x] Pass `PersonalProfileViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `BatTrachCungPhiTest` and `PersonalProfileViewModelTest`.
- `:androidApp:assembleDebug` succeeds; saving a personal profile persists across restarts.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Bát Trạch remainder 5 (*Trung Cung*) unhandled | Medium × High | Explicitly map remainder `5 -> KHON` for Male and `5 -> CAN` for Female per classical Bát Trạch Minh Cảnh and test both genders. |

## Security Considerations
- Store birth profile inside `NoBackup` DataStore (`NSURLIsExcludedFromBackupKey` on iOS, `noBackupFilesDir` on Android).

## Next Steps
- Proceed to **Phase 34** (`phase-34-screen-age-compatibility.md`) for Screen 33 (`XemTuoiScreen`).

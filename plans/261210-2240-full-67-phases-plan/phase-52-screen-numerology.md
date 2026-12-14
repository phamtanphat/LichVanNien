# Phase 52 — Screen 51: Pythagorean Numerology Profile (`ThanSoHocDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 51 Design Spec (created in this phase): `design-system/lich-van-nien/pages/51-numerology.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-51-numerology.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 11, Phase 33
- **Blocks:** None
- **Scope:** **1 Screen Only (`ThanSoHocScreen`)** computing Pythagorean Numerology indicators (*Con số Chủ đạo / Life Path `2..11, 22, 33`*, *Sứ mệnh*, *Linh hồn*, *Nhân cách*, *Năm cá nhân*, *4 Đỉnh cao đời người*, and `3×3` *Biểu đồ Ngày sinh & Mũi tên cá tính*) backed by **100% rewritten original Vietnamese readings** (**Decision D7**).

## Key Insights
- **Mandatory Content Rewrite (`Decision D7`):** Per `starter-kit/README.md` §2.3, prose inside `numerology_readings.json` & `numerology_meanings.json` is reference copy; author `files/numerology_authored.json` with 100% original Vietnamese interpretations and ignore the reference prose.
- **Vietnamese Name Normalization for Pythagorean Table (`A=1..I=9`):** Strip Vietnamese tones & map `Đ -> D`, classify `Y` contextually (vowel when standalone/nucleus as in *Vy, My, Quyên*, consonant when leading glide before vowel if standard rule selected), and preserve Master Numbers `11`, `22` (and `33` for Life Path).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\51-numerology.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-51-numerology.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Full Name + Solar DOB form (autofilled from `ProfileRepository`), Hero *Con số Chủ đạo* seal badge (`Số 11/2`), 4 core indicator cards (*Sứ mệnh, Linh hồn, Nhân cách, Năm cá nhân 2026*), `3×3` Birth Chart Canvas with *Mũi tên Quyết tâm / Trống* arrows, 4 Life Pinnacles timeline, and step-by-step calculation breakdown.
- **Design Sign-Off Checklist:**
  - [ ] Calculation breakdown (`1 + 9 + 9 + 4 = 23 -> 5`) uses `tabular-nums` so users can verify how every number was derived.

## Requirements
### Functional
1. **Authored Content & Domain Slice:** `ThanSoHocEngine` (Pythagorean letter table, Master Number reduction, `3×3` birth grid + 16 strength/empty arrows, 4 Pinnacles, Personal Year) + original `files/numerology_authored.json`.
2. **Screen 51 UI (`ui.thansohoc.ThanSoHocScreen`):** `ThanSoHocViewModel` + `BirthGrid3x3Canvas` + `ThanSoHocScreen` wired into `ThanSoHocDestination` and `ToolRegistry`.

### Non-Functional
- Full numerology profile computes in `< 1ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    PROF["Full Name + Solar DOB (ProfileRepository)"] --> ENG["ThanSoHocEngine (Pythagorean + 3x3 Grid + 4 Pinnacles)"]
    NJ["files/numerology_authored.json (Rewritten D7)"] --> ENG
    ENG --> VM["ThanSoHocViewModel"] --> UI["ThanSoHocScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `than-so-hoc`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\51-numerology.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-51-numerology.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\numerology_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\astrology\ThanSoHocEngine.kt`
- **Create (Screen 51 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\thansohoc\{BirthGrid3x3Canvas,ThanSoHocUiState,ThanSoHocViewModel,ThanSoHocScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\core\astrology\ThanSoHocEngineAndIpTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\thansohoc\ThanSoHocViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/51-numerology.md`, `preview/screen-51-numerology.html`, and 100% original `files/numerology_authored.json`.
2. **Implement `ThanSoHocEngine`:** Test Vietnamese full names (`Nguyễn Văn An`, Master Numbers `11, 22, 33`, `3×3` arrow detection).
3. **Build `BirthGrid3x3Canvas`, `ThanSoHocViewModel` & `ThanSoHocScreen`:** Wire into `ThanSoHocDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-51-numerology.html`); refine `pages/51-numerology.md` only if edge cases arise during coding
- [ ] Author original `files/numerology_authored.json` (Decision D7)
- [ ] Implement `ThanSoHocEngine` and pass `ThanSoHocEngineAndIpTest`
- [ ] Implement `BirthGrid3x3Canvas`, `ThanSoHocViewModel`, and `ThanSoHocScreen`
- [ ] Pass `ThanSoHocViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `ThanSoHocEngineAndIpTest` and `ThanSoHocViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `ThanSoHocScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Prematurely reducing component sums and missing Master Number `11` or `22` | Medium × Medium | Reduce month, day, and year separately preserving `11/22`, then sum and preserve `11, 22, 33` per standard Pythagorean Life Path method. |

## Security Considerations
- Local computation only; cap name input to `120` chars.

## Next Steps
- Proceed to **Phase 53** (`phase-53-screen-palmistry.md`) for Screen 52 (`TuongTayScreen`).

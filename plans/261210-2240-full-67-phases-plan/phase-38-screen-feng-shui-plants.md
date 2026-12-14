# Phase 38 — Screen 37: Five-Element Feng Shui Plants (`CayDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 37 Design Spec (created in this phase): `design-system/lich-van-nien/pages/37-feng-shui-plants.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-37-feng-shui-plants.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 11, Phase 33
- **Blocks:** None
- **Scope:** **1 Screen Only (`FengShuiPlantScreen`)** recommending indoor/desk/balcony plants tailored to the user's *Ngũ Hành Nạp Âm* element (*Kim, Mộc, Thủy, Hỏa, Thổ*) from an original authored botanical catalog (`files/feng_shui_plants_authored.json` per **Decision D7**).

## Key Insights
- **Tương Sinh + Bản Mệnh Matching:** For e.g. *Mệnh Thủy*, highlights both *Hành Kim* (*Kim sinh Thủy* — *Tương Sinh*) and *Hành Thủy* (*Tương Hợp*) plants while flagging *Hành Thổ* plants to avoid on the main work desk.
- **Practical Care & Pet Safety Metadata:** Every authored plant entry includes light requirement, watering interval, auspicious desk direction, and a pet-safety warning (*Lưu ý thú cưng* for plants like *Kim Tiền / Phú Quý* containing calcium oxalate).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\37-feng-shui-plants.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-37-feng-shui-plants.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Auto-detected user *Mệnh* banner (`1994 Giáp Tuất — Sơn Đầu Hỏa · Hợp cây hành Mộc & Hỏa`), 5-element filter pills (`Kim`, `Mộc`, `Thủy`, `Hỏa`, `Thổ`), placement chips (`Bàn làm việc`, `Phòng khách`, `Ban công`), custom botanical vector badge, and plant detail sheet.
- **Design Sign-Off Checklist:**
  - [ ] 5-element chips pair distinct vector icons + Vietnamese text labels with semantic palette harmony.

## Requirements
### Functional
1. **Authored Content & Domain Slice:** Original `files/feng_shui_plants_authored.json` (35+ common Vietnamese ornamental plants) + `FengShuiPlantsRepository` + `MauTheoMenh` (*Tương Sinh / Tương Hợp / Tương Khắc* element colors & numbers).
2. **Screen 37 UI (`ui.cay.FengShuiPlantScreen`):** `FengShuiPlantViewModel` + `FengShuiPlantScreen` wired into `CayDestination` and `ToolRegistry`.

### Non-Functional
- Cold JSON load `< 15ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    PROF["ProfileRepository (User Nạp Âm Element)"] --> VM["FengShuiPlantViewModel"]
    PJ["files/feng_shui_plants_authored.json + MauTheoMenh"] --> VM --> UI["FengShuiPlantScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `cay-phong-thuy`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\37-feng-shui-plants.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-37-feng-shui-plants.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\feng_shui_plants_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\MauTheoMenh.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\fengshui\FengShuiPlantsRepository.kt`
- **Create (Screen 37 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\cay\{FengShuiPlantUiState,FengShuiPlantViewModel,FengShuiPlantScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\fengshui\FengShuiPlantsRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\cay\FengShuiPlantViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/37-feng-shui-plants.md`, `preview/screen-37-feng-shui-plants.html`, and `files/feng_shui_plants_authored.json`.
2. **Implement `MauTheoMenh` & `FengShuiPlantsRepository`:** Element compatibility ranking + search.
3. **Build `FengShuiPlantViewModel` & `FengShuiPlantScreen`:** Wire into `CayDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-37-feng-shui-plants.html`); refine `pages/37-feng-shui-plants.md` only if edge cases arise during coding
- [ ] Author original `files/feng_shui_plants_authored.json` (35+ Vietnamese plants across all 5 elements)
- [ ] Implement `MauTheoMenh`, `FengShuiPlantsRepository`, `FengShuiPlantViewModel`, and `FengShuiPlantScreen`
- [ ] Pass `FengShuiPlantsRepositoryTest`, `FengShuiPlantViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `FengShuiPlantsRepositoryTest` and `FengShuiPlantViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `FengShuiPlantScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| User hasn't set Personal Profile yet | High × Low | Default cleanly to `Tất cả 5 mệnh` with quick inline birth-year selector chip. |

## Security Considerations
- Static read-only JSON.

## Next Steps
- Proceed to **Phase 39** (`phase-39-screen-compass.md`) for Screen 38 (`CompassScreen`).

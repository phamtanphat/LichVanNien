# Phase 34 — Screen 33: Age Compatibility (Pair & Group) (`XemTuoiDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 33 Design Spec (created in this phase): `design-system/lich-van-nien/pages/33-age-compatibility.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-33-age-compatibility.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** L
- **Blocked By:** Phase 11, Phase 13, Phase 33
- **Blocks:** Phase 35
- **Scope:** **1 Screen Only (`XemTuoiScreen`)** evaluating traditional Vietnamese age harmony across 3 contexts (`Vợ chồng · Tình duyên`, `Hợp tác làm ăn`, `Nhóm nhiều người / XemNhom`) using transparent 5-pillar scoring (**Decision D3**).

## Key Insights
- **Decision D3 Must Be Locked First:** Define and document our transparent scoring rubric in `openspec/specs/phong-thuy-chon-ngay/spec.md`: `100`-point transparent breakdown (`Ngũ hành Nạp Âm 30pt` + `Cung Phi Bát Trạch 25pt` + `Địa Chi Tam Hợp/Lục Hợp/Tứ Hành Xung/Lục Hại 25pt` + `Thiên Can Tương Hợp/Tương Phá 10pt` + `Cung Mệnh Thiên Mệnh 10pt`) plus a user-visible toggle for **Ranh giới năm tuổi: Tết Nguyên Đán (mặc định dân gian Việt) vs Tiết Lập Xuân**.
- **Saved Acquaintances Picker:** Users autofill Person A from `ProfileRepository` and save/pick partners or business teammates from the SQLDelight `acquaintance` table (up to 6 members in `XemNhom` pairwise harmony matrix).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\33-age-compatibility.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-33-age-compatibility.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 3 mode tabs (`Đôi lứa`, `Làm ăn`, `Nhóm 3–6 người`), Tết vs Lập Xuân year-boundary pill, autofill from `Hồ sơ của tôi` + `Danh bạ tuổi đã lưu`, circular/bar 5-factor breakdown card (`82/100 · Tương Sinh Đại Cát`) with plain-Vietnamese explanation per factor, and Group pairwise matrix.
- **Design Sign-Off Checklist:**
  - [ ] Frame low scores gently and constructively (*Cần dung hòa / Hóa giải*) rather than fatalistic alarmism.
  - [ ] Group matrix cells meet `>= 44×44dp` with clear text scores (`tabular-nums`).

## Requirements
### Functional
1. **Domain & Data Slice:** `SoTuoiEngine` (5-factor Pair evaluator + `YearBoundaryMode.TET | LAP_XUAN`), `NhomSoTuoiEngine` (N-person pairwise average & bottleneck detector), reusing `AcquaintanceRepository` (created in Phase 13 for `acquaintance` SQLDelight CRUD).
2. **Screen 33 UI (`ui.xemtuoi`):** `XemTuoiViewModel` + `XemTuoiScreen` + `XemNhomPane` wired into `XemTuoiDestination` and `ToolRegistry`.

### Non-Functional
- 6-person group matrix (`15` pairs × 5 factors) computes in `< 2ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    PROF["ProfileRepository + AcquaintanceRepository"] --> VM["XemTuoiViewModel"]
    ENG["SoTuoiEngine + NhomSoTuoiEngine (Decision D3)"] --> VM
    VM --> UI["XemTuoiScreen (Pair Breakdown + Group Matrix)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\openspec\specs\phong-thuy-chon-ngay\spec.md (record locked Decision D3 rubric & year boundary)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\FamilyAndPeople.sq (add `acquaintance` queries)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `xem-tuoi`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\33-age-compatibility.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-33-age-compatibility.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\{YearBoundaryMode,SoTuoiEngine,NhomSoTuoiEngine}.kt`
- **Create (Screen 33 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\xemtuoi\{XemTuoiUiState,XemTuoiViewModel,XemNhomPane,XemTuoiScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\fengshui\SoTuoiEngineTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\xemtuoi\XemTuoiViewModelTest.kt`

## Implementation Steps
1. **Lock Decision D3 & Design First:** Document D3 in `openspec/specs/phong-thuy-chon-ngay/spec.md`, author `pages/33-age-compatibility.md` and `preview/screen-33-age-compatibility.html`.
2. **Implement `SoTuoiEngine`, `NhomSoTuoiEngine` & `AcquaintanceRepository`:** Support both Tết and Lập Xuân boundaries.
3. **Build `XemTuoiViewModel` & `XemTuoiScreen`:** Wire Pair + Group tabs and acquaintance quick-save.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Record locked Decision D3 in `openspec/specs/phong-thuy-chon-ngay/spec.md`
- [x] Approved HTML mockup ready (`preview/screen-33-age-compatibility.html`); refine `pages/33-age-compatibility.md` only if edge cases arise during coding
- [x] Implement `SoTuoiEngine`, `NhomSoTuoiEngine`, and `AcquaintanceRepository`
- [x] Pass `SoTuoiEngineTest` (Tam Hợp, Tứ Hành Xung, Tết vs Lập Xuân Jan/Feb birth dates)
- [x] Implement `XemTuoiViewModel`, `XemNhomPane`, and `XemTuoiScreen` and pass `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `SoTuoiEngineTest` and `XemTuoiViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `XemTuoiScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Early-February births differing between Tết and Lập Xuân year stem-branch | High × Medium | Expose the `Tết / Lập Xuân` boundary toggle clearly and test `2026-02-10` (after Lập Xuân, before Tết Bính Ngọ) in `SoTuoiEngineTest`. |

## Security Considerations
- Soft-delete `acquaintance` rows (`deleted = 1, updated_at = now`) for future sync parity.

## Next Steps
- Proceed to **Phase 35** (`phase-35-screen-auspicious-date-picker.md`) for Screen 34 (`ChonNgayScreen`).

# Phase 51 — Screen 50: I Ching Coin Toss & 64 Hexagrams (`GieoQueDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 50 Design Spec (created in this phase): `design-system/lich-van-nien/pages/50-i-ching.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-50-i-ching.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 11
- **Blocks:** None
- **Scope:** **1 Screen Only (`GieoQueScreen`)** implementing traditional 6-line **Gieo Quẻ Kinh Dịch** (3-bronze-coin toss `DongXu` from *Hào Sơ* bottom up to *Hào Thượng* top, computing *Quẻ Bản* + changing lines *Hào Động 6/9* -> *Quẻ Biến* across all **64 King Wen Hexagrams**, plus a searchable 64-hexagram lookup tab).

## Key Insights
- **Exact 3-Coin Probabilities & Bottom-Up Line Building:** Tossing 3 coins (`Ngửa = 3`, `Sấp = 2` or classical *Dương = 3, Âm = 2*) yields `6` (*Lão Âm — — ×*, prob `1/8`, mutates to Dương), `7` (*Thiếu Dương ———*, prob `3/8`), `8` (*Thiếu Âm — —*, prob `3/8`), `9` (*Lão Dương ——— ○*, prob `1/8`, mutates to Âm). Lines MUST stack bottom-to-top (`Hào 1` at bottom -> `Hào 6` at top) mapping `(upperTrigram, lowerTrigram)` to the canonical **64 King Wen (*Văn Vương*) table**.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\50-i-ching.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-50-i-ching.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 2 tabs (`Gieo quẻ 3 đồng xu` & `Tra cứu 64 Quẻ Dịch`), interactive 3-bronze-coin `DongXu` Canvas toss (`Lần 1/6..6/6` or `Gieo nhanh 6 hào`), bottom-up `TrigramArt` hexagram renderer marking changing *Hào Động* (`○ / ×`), side-by-side *Quẻ Bản → Quẻ Biến* comparison, and *Thoán Từ / Đại Tượng / Lời bàn ứng dụng* cards.
- **Design Sign-Off Checklist:**
  - [ ] Solid (*Dương*) vs Broken (*Âm*) hexagram bars use crisp `Canvas` geometry (`6dp` bar height, `vermilion` accent + `○/×` marker on *Hào Động*).

## Requirements
### Functional
1. **Authored Content & Domain Slice:** `BaguaTrigram` (`Càn, Đoài, Ly, Chấn, Tốn, Khảm, Cấn, Khôn`), `KingWenHexagramTable` (`8×8 -> 1..64`), `CoinTossEngine` (`6, 7, 8, 9` line values -> primary & transformed hexagrams), and public-domain/original authored `files/kinh_dich_64_authored.json`.
2. **Screen 50 UI (`ui.gieoque.GieoQueScreen`):** `GieoQueViewModel` + `DongXuCanvas` + `HexagramArt` + `GieoQueScreen` wired into `GieoQueDestination` and `ToolRegistry`.

### Non-Functional
- 64-hexagram lookup and transformation `< 1ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    TOSS["3-Coin Toss x6 (Hào 1..Hào 6)"] --> CTE["CoinTossEngine + KingWenHexagramTable (1..64)"]
    KD["files/kinh_dich_64_authored.json"] --> CTE
    CTE --> VM["GieoQueViewModel"] --> UI["GieoQueScreen (DongXuCanvas + Quẻ Bản / Quẻ Biến)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `gieo-que`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\50-i-ching.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-50-i-ching.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\kinh_dich_64_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\divination\{BaguaTrigram,KingWenHexagramTable,CoinTossEngine}.kt`
- **Create (Screen 50 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\gieoque\{DongXuCanvas,HexagramArt,GieoQueUiState,GieoQueViewModel,GieoQueScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\domain\divination\KingWenHexagramTableTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\gieoque\GieoQueViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/50-i-ching.md`, `preview/screen-50-i-ching.html`, and `files/kinh_dich_64_authored.json`.
2. **Implement `KingWenHexagramTable` & `CoinTossEngine`:** Verify all 64 `(upper, lower)` trigram pairs (`1 = Thuần Càn`, `2 = Thuần Khôn`, `11 = Địa Thiên Thái`, `63 = Thủy Hỏa Ký Tế`, `64 = Hỏa Thủy Vị Tế`).
3. **Build `DongXuCanvas`, `HexagramArt` & `GieoQueScreen`:** Wire into `GieoQueDestination` and `ToolRegistry`.
4. **Verify & Run Review Gate #10:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 47–51 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-50-i-ching.html`); refine `pages/50-i-ching.md` only if edge cases arise during coding
- [ ] Author `files/kinh_dich_64_authored.json` covering all 64 King Wen hexagrams
- [ ] Implement `BaguaTrigram`, `KingWenHexagramTable`, and `CoinTossEngine`
- [ ] Pass `KingWenHexagramTableTest` (bijection across all 64 hexagrams + changing-line mutation)
- [ ] Implement `DongXuCanvas`, `HexagramArt`, `GieoQueViewModel`, and `GieoQueScreen` and pass Review Gate #10

## Success Criteria
- `:shared:testDebugUnitTest` passes `KingWenHexagramTableTest` and `GieoQueViewModelTest`.
- `:androidApp:assembleDebug` succeeds with interactive 3-coin toss & 64-hexagram dictionary.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Drawing lines top-down instead of traditional bottom-up (*Hào Sơ* at bottom) inverting *Thái* vs *Bĩ* | High × Critical | Explicitly assert `lines[0]` = bottom line (*Hào Sơ*, lower trigram bit 0) and verify `Địa Thiên Thái (#11: lower=Càn 111, upper=Khôn 000)` in `KingWenHexagramTableTest`. |

## Security Considerations
- Static bundled read-only JSON.

## Next Steps
- After Review Gate #10 sign-off, proceed to **Phase 52** (`phase-52-screen-numerology.md`) for Screen 51 (`ThanSoHocScreen`).

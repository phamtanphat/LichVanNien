# Screen 35 — House-Building Age Check (`LamNhaDestination`)

## Design Intent
Calm Modern Heritage screen for Vietnamese house-building age verification (`Xem tuổi làm nhà`) checking **Tam Tai**, **Kim Lâu**, and **Hoang Ốc** by *Tuổi Mụ*, displaying a 10-year auspicious build-year forecast, and recommending compatible *Mượn tuổi* birth years when the chosen year is unfavorable.

## Layout Hierarchy
1. **Top App Bar:** Back chevron, title `Xem tuổi làm nhà`, and `Chọn ngày động thổ` shortcut (`ChonNgayDestination`).
2. **Owner & Target Build Year Card:**
   - Birth year input (autofilled from `ProfileRepository`) + Can Chi & Nạp Âm caption.
   - Target build year stepper (`- 1 năm` / `2026 · Bính Ngọ` / `+ 1 năm`) + *Tuổi Mụ* badge (`tabular-nums`).
3. **Overall Verdict Banner:** `Thuận lợi khởi công` (`jade`) vs `Nên mượn tuổi hoặc chọn năm khác` (`vermilion`) with clear text + icon.
4. **3 Classical Verdict Cards:**
   - `Tam Tai` (`Không phạm` / `Phạm Tam Tai năm X`)
   - `Kim Lâu` (`Không phạm` / `Phạm Kim Lâu Thân / Thê / Tử / Lục Súc`)
   - `Hoang Ốc` (`Nhất Cát / Nhì Nghi / Tứ Tấn Tài` vs `Tam Địa Sát / Ngũ Thọ Tử / Lục Hoang Ốc`)
5. **10-Year Forecast Strip:** Clickable year pills showing upcoming clear build years (`1`-tap jumps target year).
6. **Borrowed Age Recommender (`Gợi ý mượn tuổi làm nhà`):** Birth years (`1960..2008`) passing all 3 checks in the selected build year.

## Design Rules
- Zero raw `Color(0x...)` literals; use `LocalLichTheme.current.colors`.
- Zero emojis; use `LichIcons`.
- Clamp birth/build years to `1900..2199`.

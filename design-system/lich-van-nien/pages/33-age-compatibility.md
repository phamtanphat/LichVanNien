# Screen 33 — Age Compatibility (Pair & Group) (`XemTuoiDestination`)

## Design Intent
Calm Modern Heritage screen for Vietnamese age compatibility (`Xem tuổi hợp`) supporting couple/marriage (`Đôi lứa`), business partnership (`Làm ăn`), and multi-person team evaluation (`Nhóm 3–6 người`).

## Layout Hierarchy
1. **Top App Bar:** Back arrow, title `Xem tuổi hợp`, year-boundary toggle pill (`Tết Âm lịch` / `Tiết Lập Xuân`).
2. **Mode Segmented Control:** 3 soft pills (`Đôi lứa`, `Làm ăn`, `Nhóm 3–6`).
3. **Pair Mode:**
   - Two compact person cards (Person A autofilled from `Hồ sơ của tôi`, Person B editable + quick-pick from `Danh bạ tuổi đã lưu` + `Lưu vào danh bạ`).
   - **Hero Score Card:** Large `tabular-nums` score (`XX/100`), constructive verdict badge (`Tương Sinh Đại Cát`, `Hài Hòa Tốt Đẹp`, `Trung Bình · Cần Dung Hòa`, or `Cần Lưu Ý · Gợi Ý Hóa Giải`), and a short harmonizing note.
   - **5-Factor Transparent Breakdown (Decision D3):** Progress bars + plain-Vietnamese explanations for `Ngũ hành Nạp Âm (30đ)`, `Cung Phi Bát Trạch (25đ)`, `Địa Chi (25đ)`, `Thiên Can (10đ)`, and `Cung Mệnh Thiên Mệnh (10đ)`.
4. **Group Mode (`XemNhomPane`):**
   - Member chips (`3..6` members) with add-from-saved / add-manual controls and remove button.
   - **Group Hero Summary:** Average score across all `N*(N-1)/2` pairs, strongest pair highlight, and bottleneck pair constructive advice.
   - **Pairwise Harmony Matrix:** Touch-safe `>= 44×44dp` cells with `tabular-nums` scores tinted via semantic `jade` / `gold` / `vermilion` tokens.

## Design Rules
- Zero raw `Color(0x...)` literals; use `LocalLichTheme.current.colors`.
- Zero emojis; use `LichIcons` vector icons.
- Gentle, constructive Vietnamese framing for low scores.

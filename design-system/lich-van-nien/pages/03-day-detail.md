# Screen 03 — Day Detail Almanac (`DayDetailDestination`)

> Inherits all tokens and rules from [MASTER.md](../MASTER.md). Organizes the 16 traditional Almanac (*Lịch Pháp & Ngọc Hạp*) blocks from `openspec/specs/lich-van-nien/spec.md` without cognitive overload.

## 1. Purpose & Primary User Jobs
- Deep-dive traditional Vietnamese Almanac lookup for any date in `1900–2199`: **Can Chi & Ngũ Hành Nạp Âm**, **12 Hours (Hoàng/Hắc Đạo) & 6 Lục Nhâm Palaces**, **12 Trực**, **28 Mansions (*Nhị Thập Bát Tú*)**, **Good/Bad Stars (*Sao Tốt / Sao Xấu*)**, **Taboo Days (*Ngày Kỵ*)**, **Auspicious Travel Directions (*Hướng Xuất Hành*)**, and **Clashing Ages (*Tuổi Xung*)**.

## 2. Layout Anatomy (Scrollable Grouped Almanac Cards)

### A. Sticky Top App Bar
- Back button (`←`, `48×48dp`), Date switcher (`‹ 09/12/2026 ›` allowing 1-tap day stepping without returning to Month), and Share / Pin actions.

### B. Block 1 — Dual Hero Summary Card (`surface` card with `divider` border)
- **Two-Column Split:**
  - **Dương Lịch (Left):** Weekday, `09` (`Inter Bold 44sp` `vermilion` / active theme font), `Tháng 12, 2026`, Julian Day `JDN 2461384`.
  - **Âm Lịch (Right):** `Mùng 01` (`Inter Bold 44sp` `ink` / active theme font), `Tháng 11 (Đủ) • Bính Ngọ`, Moon Phase SVG icon + label (`Sóc / Trăng mới`).
- **Status Banner Strip:** Day Officer badge (`Ngày Hoàng Đạo — Thanh Long`) in `jade` tint + Solar Term (`Tiết Đại Tuyết`) in `gold` tint + Taboo check (`Không phạm Tam Nương / Nguyệt Kỵ` or specific warning chip).

### C. Block 2 — Can Chi, Ngũ Hành Nạp Âm & Xung Hợp
- **4-Pillar Row (Năm / Tháng / Ngày / Giờ Tý):**
  - Day pillar emphasized: e.g., **Ngày Giáp Tý** — *Hải Trung Kim* (Vàng trong biển), Hành **Kim**.
- **Tuổi Xung / Hợp Grid:**
  - *Lục hợp:* Sửu · *Tam hợp:* Thân, Thìn (`jade` tags)
  - *Xung tuổi:* Mậu Ngọ, Nhâm Ngọ, Canh Dần, Canh Thân (`seal` tags)
- **Hướng Xuất Hành:** *Hỷ Thần:* Đông Bắc · *Tài Thần:* Đông Nam.

### D. Block 3 — 12 Giờ Hoàng Đạo / Hắc Đạo & Lục Nhâm
- Filter toggle: **`Tất cả 12 giờ`** vs **`Chỉ 6 Giờ Hoàng Đạo`** (default shows 6 Hoàng Đạo expanded + toggle for all 12).
- Each hour tile (`2-column` responsive grid) displays:
  - Earthly Branch + Can (`Giáp Tý`), Time span (`23:00 – 01:00`, `tabular-nums`), 12-Deity name (`Thanh Long` / ` Thiên Hình`), `jade` check badge for Hoàng Đạo, and Lục Nhâm tag (`Đại An`, `Tốc Hỷ`, `Tiểu Cát`...).

### E. Block 4 — Trực & Nhị Thập Bát Tú (`nhi_thap_bat_tu.json`)
- Structured card showing:
  - **Trực:** `Trực Kiến` (Nên/Kỵ summary).
  - **Sao Nhị Thập Bát Tú:** Mansion name (`Sao Giác — Giác Mộc Giao`), verdict badge (`Tốt` in `jade` or `Hung` in `seal`), and collapsible classical commentary.

### F. Block 5 — Sao Tốt & Sao Xấu (`sao_tot.json` / `sao_xau.json`)
- Side-by-side 2-column card (`surface`):
  - **Cát Tinh (Sao Tốt)** header in `jade` (`Thiên Đức`, `Nguyệt Ân`, `Thiên Hỷ`...)
  - **Hung Tinh (Sao Xấu)** header in `seal` (`Thiên Lại`, `Cô Thần`...)
- Long star lists collapse beyond 5 items behind `"Xem tất cả (N sao)"` progressive disclosure button.

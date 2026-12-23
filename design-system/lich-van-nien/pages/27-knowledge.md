# Screen 27 — Calendar & Cultural Knowledge (`KienThucDestination`)

## Purpose
Calm, book-like Vietnamese reference reader explaining Lunar-Solar astronomy (*Sóc, Vọng, Trung khí, Tháng nhuận*), the 24 *Tiết khí*, *Can Chi & Ngũ hành*, and traditional Vietnamese customs in clear, approachable prose.

## Visual & Typography Rules
- **Palette:** Calm Modern Heritage (`colors.paper`, `colors.surface`, `colors.ink`, `colors.inkFaint`, `colors.vermilion`, `colors.gold`, `colors.divider`). Zero hardcoded hex colors or emojis.
- **Catalog Mode:**
  - Top bar with back action (`44dp` target) and title `Kiến thức Lịch & Văn hóa`.
  - Search field supporting accent-insensitive Vietnamese queries.
  - Horizontal topic segmented chips: `Tất cả`, `Lịch pháp & Thiên văn`, `24 Tiết khí`, `Can Chi & Ngũ hành`, `Phong tục Việt`, `Đã lưu`.
  - Article cards with topic label, reading-time badge (`X phút đọc`), title, 2-line summary, and bookmark status.
- **Book Reader Mode (Single-Destination State):**
  - System back gesture (`BackHandler`) returns from the open article to the catalog before exiting `KnowledgeScreen`.
  - Reader toolbar provides `A-` / `A+` font-scale controls (`16..20.sp`), bookmark toggle, and plain-text share action.
  - Long-form body uses `16..20.sp` `Inter` with `1.65x` line-height and `<= 620dp` (`~65ch`) max column width on tablets.
  - Ends with a highlighted `Điểm cốt lõi` takeaway card on `paperShade`.

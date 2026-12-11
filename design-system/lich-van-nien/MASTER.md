# Lich Van Nien — Master Design System (Approved v3 — Calm Modern Heritage)

> **Source of Truth** for Compose Multiplatform (`androidMain` + `iosMain`) UI implementation. Harmonizes `ui-design` calm mobile UX rules with the Data-Driven Theme Engine v2 specification (`starter-kit/data/spec/slots.v2.json` and `theme-rules.json`).
> Approved Interactive Mockups: [app-simulator.html](./preview/app-simulator.html) · [screen-flow-mindmap.md](./preview/screen-flow-mindmap.md) · 66 standalone `preview/screen-01..66.html` files.

---

## 1. Visual Direction & Brand Philosophy

- **Concept:** **Calm Modern Vietnamese Heritage ("Giấy Dó Tĩnh Tại")** — warm ivory *giấy dó* paper (`#F7F2E7`), soft vermilion ink (`#B5453A`), generous breathing whitespace, soft `20.dp` elevated surfaces (no harsh nested borders), and modern uncluttered typography.
- **Core Principles:**
  1. **Calm Focal Hierarchy (Anti-Clutter):** Every screen presents **1 clear Focal Hero** + at most **2–3 calm sections** with generous vertical spacing (`16..20.dp`), hairline translucent dividers (`16%` opacity), and soft Segmented Controls instead of noisy chip walls.
  2. **Natural Short Vietnamese Copy (Zero Dev Jargon):** All screen titles are 2–4 natural Vietnamese words (`Hôm nay`, `Lịch tháng`, `Chi tiết ngày`, `Đổi ngày`, `Văn khấn`, `Sao lưu dữ liệu`). Never expose internal terms (`OkLab`, `NoBackup`, `dayNotes`, `PBKDF2`, `FLAG_SECURE`, `E2EE`) in consumer-facing labels.
  3. **Token-Driven Everything:** Zero hardcoded hex values in `@Composable` screens. Every surface, text, border, and accent resolves through the **11 Semantic Theme Tokens** (`slots.v2.json`).
  4. **Vector-Only Iconography:** 24dp crisp vector icons (`1.75.dp` uniform stroke). Never use emojis as structural UI icons.

---

## 2. Semantic Color Tokens (`slots.v2.json` ↔ Compose Theme)

All 49 builtin themes and custom `.lunayatheme` packages supply these **11 canonical color tokens**. Normal text contrast MUST meet **WCAG AA `>= 4.5:1`** (`WARN_CONTRAST_LOW` below `4.5`, `WARN_CONTRAST_VERY_LOW` below `3.0`); non-text controls and dividers meet **`>= 3.0:1`**.

| Token (`slots.v2.json`) | Role & Usage | Preset 1: **Giấy Dó** (`giay-do`, Default Light) | Preset 2: **Lịch Bloc** (`lich-bloc`, Classic Light) | Preset 3: **Mực Đêm** (`muc-dem`, Default Dark) |
|---|---|---|---|---|
| `paper` | Root screen canvas / calendar sheet background | `#F6F0E2` | `#FBF8F1` | `#1A1714` |
| `paperShade` | Secondary container, subtle chips, inactive segments | `#EAE2CF` | `#EFE9DC` | `#221E1A` |
| `surface` | Elevated cards, modals, bottom sheets, input fields | `#FBF7EC` | `#FFFFFF` | `#211C18` |
| `onSurface` | Primary text/icons sitting on `surface` cards | `#33302A` | `#1D1B19` | `#EDE4D3` |
| `ink` | Primary text on `paper` (weekdays, lunar dates, body) | `#33302A` | `#1D1B19` | `#EDE4D3` |
| `inkFaint` | Secondary/caption text, muted labels, inactive tabs | `#716B60` | `#5F5A53` | `#9A9086` |
| `vermilion` | Primary brand accent, Solar Hero Day, Holidays, Sunday, CTAs | `#B5453A` | `#C0302A` | `#D7715F` |
| `seal` | Stamp badges, pressed vermilion state, taboo/warning tags | `#8E3229` | `#9A2620` | `#D76E70` |
| `jade` | Auspicious indicator (*Hoàng Đạo* dots/hours, *Sao Tốt*, Can Chi) | `#627156` | `#2F6B45` | `#7FA88C` |
| `gold` | Solar terms (*Tiết Khí*), special milestones, star highlights | `#B39247` | `#9A7B2E` | `#C9A227` |
| `divider` | Hairline rules, calendar cell borders, card outlines | `#D8CDB4` | `#D9D2C4` | `#3A332C` |

### Paper Texture & Surface Effects (Clamped by `theme-rules.json`)
- `grainAlpha`: `0.05` (range `[0.0, 0.25]`) — subtle procedural noise overlay on `Today` sheet.
- `stainAlpha`: `0.02–0.03` (range `[0.0, 0.25]`) — warm edge vignette on heritage themes.
- `pattern`: `hoi-van` | `song-nuoc` | `tram-cham` | `mat-vai` | `hoa-thi` (`patternAlpha` clamped `[0.0, 0.12]`).
- `tornEdge`: Top serrated bloc-calendar tear strip on `lich-bloc` / `giay-do` presets.

---

## 3. Typography System (Approved Default: Inter Modern Sans)

- **Default Primary Font (Headings & UI):** **`Inter`** (`400 Regular`, `500 Medium`, `600 SemiBold`, `700 Bold`, SIL OFL) — crisp, balanced strokes and clean Vietnamese diacritics across Android, iOS, and desktop displays without spindly serif hairlines.
- **Optional Theme Font Pairings (Customizable in Theme Engine / Phase 56):** **`Nunito`** (soft rounded), **`Noto Sans`** (crisp Google Vietnamese), **`Lora`** (classic editorial serif), plus bundled `Be Vietnam Pro` & `Playfair Display` for heritage theme manifests.
- **Numeric Discipline:** Apply `fontFeatureSettings = "tnum"` (`tabular-nums`) to all calendar grids, hour ranges (`23:00–01:00`), JDN numbers, and date inputs.

| Scale Token | Font Family | Size / Line Height | Weight | Primary Usage |
|---|---|---|---|---|
| `heroSolar` | Inter (or Theme Display) | `96sp / 100sp` (scalable `[0.7..1.4]`) | `700 Bold` | Tear-off sheet Solar Day (`01..31`) |
| `heroLunar` | Inter (or Theme Display) | `28sp / 34sp` | `600 SemiBold` | Tear-off sheet Lunar Day (`01..30`) |
| `headlineLg` | Inter (or Theme Display) | `22sp / 28sp` | `700 Bold` | Screen titles, Day Detail header |
| `titleMd` | Inter | `16sp / 22sp` | `600 SemiBold` | Section headers, Top App Bar title |
| `bodyLg` | Inter | `15sp / 24sp` | `400 Regular` | Quotes, Almanac descriptions, Notes |
| `bodyMd` | Inter | `14sp / 22sp` | `400 / 500` | List items, Event rows, Star names |
| `labelMd` | Inter | `12sp / 16sp` | `600 SemiBold` | Segmented tabs, quiet pills, badges |
| `gridLunar` | Inter | `10sp / 12sp` *(hard floor)* | `500 Medium` | Lunar subscript inside 7-col Month cells |

> **Hard Floor Invariant (`slots.v2.json`):** Never shrink any auto-sized text below **`10sp`**. In Month cells (`gridLunar`), `10sp` is reserved strictly for the 2-digit lunar subscript paired with `15sp` Solar numerals.

---

## 4. Layout, Grid & Spacing Rhythm

- **Spacing Scale (`4dp / 8dp` rhythm):** `4dp` (tight inline), `8dp` (chip/cell gap), `12dp` (card internal compact), `16dp` (standard screen horizontal gutter & card padding), `24dp` (section gap), `32dp` (major block separation).
- **Responsive Content Width (`targets`):**
  - **Phone (`Compact`):** Full width with `16dp` gutters; `Today` canvas max width **`560dp`**.
  - **Tablet (`Medium / Expanded`):** Switch bottom bar to **`SideRail`**; center-constrain `560dp` unless a theme explicitly provides `layout.tablet`.
- **Today Screen `12×24` Declarative Grid (`slots.v2.json`):**
  - `12 columns` × up to `24 rows` (`rowMinHeightDp = 16dp`), max `12` active components.
  - **Forbidden Top Corners:** `{col: 0..1, row: 0..1}` (`☰` Tools/Lookup Hub button) and `{col: 10..11, row: 0..1}` (`↑` Share Card button). Each floating button is `40×40dp` visual inside a **`48×48dp`** hit target at `12dp` inset.
- **Touch Targets & Safe Areas:**
  - Minimum interactive hit target: **`48×48dp` (Android) / `44×44pt` (iOS)**.
  - Respect `WindowInsets.safeDrawing`: top status bar / Dynamic Island clearance and bottom gesture bar inset (`+72dp` bottom scroll padding above floating navigation pill).

---

## 5. Navigation Chrome & Motion

- **4 Top-Level Destinations (`TopDestination`):**
  1. `Today` (*Hôm nay*) — Tear-off daily bloc sheet
  2. `Month` (*Tháng*) — Monthly dual Solar–Lunar grid + day events panel
  3. `Events` (*Sự kiện*) — Events, todos, & countdowns *(Phase P1; placeholder/entry in P0)*
  4. `Settings` (*Cài đặt*) — Theme picker, profile, preferences
- **P0 Drill-Down & Utility Destinations:**
  - `DayDetailDestination` (*Chi tiết ngày*) — Opened by tapping Solar/Lunar date or Can Chi on `Today`, or double-tapping / tapping "Xem chi tiết" on `Month`.
  - `ConvertDestination` (*Đổi ngày Âm ↔ Dương*) — Accessible from `☰` Tools Hub on `Today`, top action on `Month`, and Home Quick Action (`CONVERT`).
- **Motion Tokens (Respecting `prefers-reduced-motion` / Animator scale):**
  - Press feedback: `100ms` opacity/color shift (no layout-shifting scale transforms).
  - Day swipe / Tear-off transition: `220ms` cubic-bezier `(0.2, 0, 0, 1)` horizontal pager slide.
  - Sheet / Screen drill-down: `260ms` shared-axis vertical/horizontal fade-slide.

---

## 6. Page Overrides Index (Phase P0)

- [pages/01-today.md](./pages/01-today.md) — `TopDestination.Today` (Tear-off Sheet & `12×24` Theme Grid)
- [pages/02-month.md](./pages/02-month.md) — `TopDestination.Month` (Dual Calendar Grid & Day Panel)
- [pages/03-day-detail.md](./pages/03-day-detail.md) — `DayDetailDestination` (16-Block Almanac & Auspicious Hours)
- [pages/04-convert.md](./pages/04-convert.md) — `ConvertDestination` (Lunar ↔ Solar Converter & Date Math)

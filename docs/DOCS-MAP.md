# Lich Van Nien — Documentation Map (3-Pillar AI Vibe-Coding Guide)

> **Single Source of Truth** organized into exactly **3 clean pillars** (**Business · Design · Logic**).
> Redundant legacy iOS reverse-engineering notes (`app.lunaya.lichviet`, Apple Watch, third-party vendor URLs) have been removed so AI agents never mix conflicting specs.

---

## Pillar 1 — BUSINESS (What to Build, Rules & Scope)
| Document | Purpose |
|---|---|
| [docs/roadmap-all-screens.md](./roadmap-all-screens.md) | Master 67-Phase Roadmap (`1 Phase = 1 Screen`), 5-phase Scope Review Gate, and Open Decisions (`D1..D7`). |
| [openspec/specs/overview/spec.md](../openspec/specs/overview/spec.md) | Global architecture, KMP module boundaries, and cross-cutting product invariants. |
| `openspec/specs/<domain>/spec.md` (**11 domain specs**) | Authoritative business logic per cluster: `lich-van-nien`, `su-kien-ke-hoach`, `dong-bo-lich-ngoai`, `ghi-chu-memory-ai`, `gia-pha`, `phong-thuy-chon-ngay`, `tu-vi-huyen-hoc`, `van-hoa-thiep`, `theme-engine`, `tai-khoan-e2ee-sync-backup`, `ha-tang-nen-tang`. |
| [starter-kit/README.md](../starter-kit/README.md) | IP & licensing rules (what JSON/schema data is safe vs must be authored fresh under `D7`). |

---

## Pillar 2 — DESIGN (Visual System, Tokens & Screen Mockups)
| Document | Purpose |
|---|---|
| [design-system/lich-van-nien/MASTER.md](../design-system/lich-van-nien/MASTER.md) | Global visual tokens (11 semantic colors, `Inter` default sans-serif + heritage presets, `10sp` floor, `48dp` targets, zero emojis). |
| [design-system/lich-van-nien/preview/screen-flow-mindmap.md](../design-system/lich-van-nien/preview/screen-flow-mindmap.md) | Visual Mermaid **Mind Map** of entry flows + links to all **66 standalone screen HTML mockups** (`screen-01..66.html`). |
| `design-system/lich-van-nien/pages/*.md` | Per-screen design spec overrides (authored/refined when implementing each phase). |

---

## Pillar 3 — LOGIC & EXECUTION (Navigation, Database & Step-by-Step Plans)
| Document | Purpose |
|---|---|
| [docs/screen-navigation-flow.md](./screen-navigation-flow.md) | Authoritative Navigation Flow logic: `StartGate`, Deep Links, `DateJumpState`, Back-stack rules, and 66-screen Transition Matrix. |
| [docs/shared-components-registry.md](./shared-components-registry.md) | Index of already-implemented shared modules (`AutoLayout`, Theme, `LichIcons`, Lunar engine, Data/DI) to reuse across all phases. |
| [plans/261210-2240-full-67-phases-plan/plan.md](../plans/261210-2240-full-67-phases-plan/plan.md) | Active 67-Phase Technical Execution Plan (`phase-01`..`phase-67`, verified 0 dependency/schema defects). |
| [starter-kit/db/schema-latest.sql](../starter-kit/db/schema-latest.sql) | Canonical SQLite / SQLDelight v36 schema (27 tables, 1 view `event_meta_full`, 11 indexes). |

---

## Quick Rule for AI Vibe-Coding Any Phase `N`
1. Read **only** `plans/261210-2240-full-67-phases-plan/phase-NN-*.md` + its cited `openspec/specs/<domain>/spec.md`.
2. Check visual layout in `design-system/lich-van-nien/MASTER.md` + `preview/screen-<N-1>-*.html`.
3. Check navigation contract in `docs/screen-navigation-flow.md` and existing reusable classes in `docs/shared-components-registry.md` (always reuse `LocalAutoLayout`, `LocalLichTheme`, `LichIcons`, `core.lunar`, etc. instead of duplicating).
4. Build **strictly that 1 screen**, update `docs/shared-components-registry.md` if you added new shared modules, run `.\gradlew.bat detekt :shared:testAndroidHostTest :androidApp:assembleDebug`, and stop.

---

## Git Commit & Branching Convention
- **Branches:** `phase/XX-<slug>` → PR (Squash & Merge) → `develop` → PR (Merge Commit) → `main` (triggers APK + iOS IPA/APP release build).
- **Commit & PR Title:** `<type>(<scope>): [P<XX>] <short English summary>` (`feat`, `fix`, `test`, `refactor`, `build`, `ci`, `docs`, `perf`, `chore`), enforced automatically by `.github/workflows/ci-verify.yml`.
- **PR Size Limit:** `<= 100` changed files and `<= 10,000` changed lines per PR, enforced by `CI / PR Size` (`allow-large-pr` label exempts bootstrap/release PRs only).

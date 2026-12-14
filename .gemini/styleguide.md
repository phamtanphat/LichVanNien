# Lịch Vạn Niên — KMP / Compose Multiplatform Review Styleguide

## Architecture & Scope
- **1 Phase = 1 Screen:** Flag unrelated screen scaffolding or premature features outside the PR's phase scope.
- **Offline-first KMP:** Keep business logic, lunar calculations, theme resolution, and state in `shared/src/commonMain`; limit `androidMain`/`iosMain` to thin platform bridges.
- **File modularity:** Prefer cohesive files under ~500 lines and small composable helpers (Detekt `maxIssues: 0`).

## Lunar & Almanac Accuracy
- All astronomical / lunar calculations MUST anchor to **Vietnam Standard Time (UTC+7, `Asia/Ho_Chi_Minh`)** across `1900..2199` (`109,573` days).
- Leap months MUST NOT duplicate regular non-leap lunar holidays.
- Handle 29-day *tháng Chạp thiếu* (*Giao Thừa* sentinel `day == 0` or `30 → 29` fallback) cleanly.

## Design System & Theme Engine
- **Zero hardcoded colors** (`Color(0x...)`) inside `ui/today/` and feature screens; always read from `LocalLichTheme.current.colors`.
- **Zero hardcoded screen/widget dimensions:** always read responsive spacing, radii, touch targets, `contentMaxWidth`, and font scaling from `LocalAutoLayout.current` (`ui/layout/AutoLayout.kt`).
- **Reuse existing shared modules:** check `docs/shared-components-registry.md` before creating new helpers, icons, lunar calculations, or repositories; append new shared primitives there in the same PR.
- Respect `slots.v2.json` forbidden `2×2` top-corner zones (`(0..1, 0..1)` & `(10..11, 0..1)`), `>= 48.dp` touch targets, vector icons only (no emojis as UI icons), and dynamic row growth so Vietnamese diacritics never clip at `fontScale >= 1.3x`.
- Default UI typography is **Inter** (`inter` registered in `slots.v2.json`), with tabular numerals (`tnum`) for calendar numbers.

## Data, Privacy & IP Hygiene
- Never leak `"source": "app-cu"` entries from `quotes.json` into UI or repositories.
- Never commit secrets, keystores, `.env`, or `local.properties`.
- Persist user settings/databases in `NoBackup` paths (`noBackupFilesDir` on Android, `NSURLIsExcludedFromBackupKey` on iOS).

## Testing (AAA Standard)
- Unit tests MUST follow strict **Arrange – Act – Assert** structure with isolated, single-behavior test cases covering boundary conditions, invalid inputs, and edge cases.

## Git Commit & PR History Rules
- Follow Conventional Commits: `<type>(<scope>): [P<XX>] <short English summary>` (allowed types: `feat`, `fix`, `test`, `refactor`, `build`, `ci`, `docs`, `perf`, `chore`; omit `[P<XX>]` for cross-phase infra/CI).
- **PR Size Limit:** Keep every PR `<= 100` changed files and `<= 10,000` changed lines (`+additions/-deletions`); split larger work into smaller PRs (only bootstrap/release PRs with `allow-large-pr` label are exempt).
- Merge `phase/XX-*` → `develop` using **Squash and merge** (1 clean commit per phase on `develop`).
- Merge `develop` → `main` using **Create a merge commit** to preserve release milestones.

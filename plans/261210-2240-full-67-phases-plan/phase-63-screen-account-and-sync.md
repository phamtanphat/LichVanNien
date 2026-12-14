# Phase 63 — Screen 62: Settings: Account & Cloud Sync (`SettingsSectionDestination(section = "account")`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 62 Design Spec (created in this phase): `design-system/lich-van-nien/pages/62-account-and-sync.md`
- [Cluster Technical Spec](../../openspec/specs/tai-khoan-e2ee-sync-backup/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-62-account-and-sync.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 30, Phase 62
- **Blocks:** Phase 64
- **Scope:** **1 Screen Only (`AccountAndSyncScreen` — slice 2 of `SettingsSectionDestination`)** managing optional Cloud Account sign-in, multi-entity two-way Sync Engine (`DocSyncService` with LWW `updated_at` + `deleted = 1` tombstones + `sync_state` cursors), profile conflict resolution, and `AccountDeletionGuard` (**Decisions D1 & D6**).

## Key Insights
- **Decision D1 Locked (`dayNotes` Canonical AAD Name):** Resolve the spec discrepancy in `openspec/specs/tai-khoan-e2ee-sync-backup/spec.md` in favor of **`dayNotes`** as the collection & AES-GCM AAD entity string across all sync & crypto envelopes.
- **Decision D6 Clean Architecture (`AuthPort` & `RemoteDocStore` Interfaces):** Never bundle or connect to any third-party `GoogleService-Info.plist` / `google-services.json` from the reference app! Provide clean multiplatform `AuthPort` & `RemoteDocStore` interfaces: when no project-owned Firebase config is present, `AccountAndSyncScreen` displays a crisp **Chế độ Ngoại tuyến & Sao lưu cục bộ (Offline-Only)** card pointing to `.lunayabackup` (Phase 66); when project-owned credentials are supplied, `DocSyncService` syncs all 9 entity collections (`events, categories, checklists, todos, dayNotes, family, acquaintances, prayers, profile`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\62-account-and-sync.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-62-account-and-sync.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Signed-out / Local-Only privacy status card vs Signed-in Account card, per-collection sync status & `last_sync_utc` timestamp (`sync_state` table), `Đồng bộ ngay` manual trigger, E2EE encryption status banner (`Thiết lập Mã khôi phục →` Phase 64), conflict resolution dialog, and 2-step `Xóa tài khoản & dữ liệu đám mây` (`AccountDeletionGuard`).
- **Design Sign-Off Checklist:**
  - [ ] Local-Only mode looks intentional, trustworthy, and complete — never like a broken crash screen when Firebase config is absent.

## Requirements
### Functional
1. **Sync Engine Slice (`domain.auth` & `domain.sync`):** `AuthPort`, `RemoteDocStore`, `SyncStateRepository` (`sync_state` SQLDelight table), `MergePlan` (deterministic LWW `updated_at` tie-broken lexicographically by ciphertext/hash + soft-delete tombstone win), `DocSyncService` (9 entity adapters using `dayNotes` per **D1**), and `AccountDeletionGuard`.
2. **Screen 62 UI (`ui.settings.AccountAndSyncScreen`):** `AccountAndSyncViewModel` + `AccountAndSyncScreen` wired to `SettingsSectionDestination("account")` from `SettingsScreen`.

### Non-Functional
- Incremental delta sync queries only rows with `updated_at > sync_state.last_sync_utc`.

## Architecture & Data Flow
``mermaid
flowchart TD
    LOCAL["9 Local SQLite / Profile Stores"] <--> DSS["DocSyncService + MergePlan (LWW + Tombstones, 'dayNotes' D1)"]
    DSS <--> REM["RemoteDocStore + AuthPort (Offline No-Op or Project Firebase D6)"]
    DSS --> SS["SyncStateRepository (sync_state)"] --> UI["AccountAndSyncScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\openspec\specs\tai-khoan-e2ee-sync-backup\spec.md & openspec\specs\ghi-chu-memory-ai\spec.md (unify Decision D1 collection name = `dayNotes`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\TraditionAndTools.sq (add `sync_state` queries)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\SettingsScreen.kt (link Account & Sync section)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\62-account-and-sync.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-62-account-and-sync.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\auth\{AuthPort,AccountDeletionGuard}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\sync\{RemoteDocStore,SyncStateRepository,MergePlan,DocSyncService}.kt`
- **Create (Screen 62 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{AccountAndSyncUiState,AccountAndSyncViewModel,AccountAndSyncScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\sync\{MergePlanLwwTest,DocSyncServiceInMemoryRemoteTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\AccountAndSyncViewModelTest.kt`

## Implementation Steps
1. **Unify Decision D1/D6 & Design First:** Update `openspec/` for `dayNotes` (`D1`), author `pages/62-account-and-sync.md` and `preview/screen-62-account-and-sync.html`.
2. **Implement `MergePlan`, `SyncStateRepository` & `DocSyncService`:** Test full 2-device bidirectional sync & soft-delete propagation against an in-memory `RemoteDocStore`.
3. **Build `AccountAndSyncViewModel` & `AccountAndSyncScreen`:** Wire into `SettingsSectionDestination("account")`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [ ] Record unified Decision D1 (`dayNotes`) in `openspec/`
- [x] Approved HTML mockup ready (`preview/screen-62-account-and-sync.html`); refine `pages/62-account-and-sync.md` only if edge cases arise during coding
- [ ] Implement `AuthPort`, `RemoteDocStore`, `SyncStateRepository`, `MergePlan`, and `DocSyncService`
- [ ] Pass `MergePlanLwwTest` and `DocSyncServiceInMemoryRemoteTest` (2-client convergence + delete tombstone)
- [ ] Implement `AccountAndSyncViewModel` and `AccountAndSyncScreen` and pass `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `MergePlanLwwTest`, `DocSyncServiceInMemoryRemoteTest`, and `AccountAndSyncViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `AccountAndSyncScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Clock skew causing stale edit to overwrite newer edit | Medium × Medium | Clamp outgoing `updated_at = max(systemClockNow, existingLocalUpdatedAt + 1)` so monotonic progression is guaranteed. |

## Security Considerations
- Never commit Firebase API keys or `google-services.json` to Git; enforce `AccountDeletionGuard` confirmation phrase before remote wipe.

## Next Steps
- Proceed to **Phase 64** (`phase-64-screen-recovery-code.md`) for Screen 63 (`RecoveryCodeScreen`).

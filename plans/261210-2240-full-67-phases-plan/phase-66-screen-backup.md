# Phase 66 — Screen 65: Encrypted .lunayabackup Export & Restore (`BackupDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 65 Design Spec (created in this phase): `design-system/lich-van-nien/pages/65-backup.md`
- [Cluster Technical Spec](../../openspec/specs/tai-khoan-e2ee-sync-backup/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-65-backup.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 19, Phase 41, Phase 64
- **Blocks:** None
- **Scope:** **1 Screen Only (`BackupScreen`)** implementing password-encrypted offline `.lunayabackup` archive export & restore (`29`-byte binary header + `600,000`-iteration `PBKDF2-HMAC-SHA256` + `AES-256-GCM` StoredZip payload covering all user SQLite tables & portable settings) with pre-restore entity count preview and `Gộp dữ liệu (Merge)` vs `Thay thế toàn bộ (Replace)` modes.

## Key Insights
- **Byte-Exact `.lunayabackup` Wire Format (`openspec/specs/tai-khoan-e2ee-sync-backup/spec.md`):**
  - **29-byte Header:** Magic bytes + version (`1` byte) + 16-byte random Salt + 12-byte random AES-GCM IV (`1 + 16 + 12 = 29` bytes, or exact spec header layout verified by byte-exact golden test).
  - **KDF:** `PBKDF2-HMAC-SHA256` with **600,000 iterations** (OWASP 2023+ recommendation) -> 256-bit AES key.
  - **Payload:** AES-256-GCM encrypted ZIP (`StoredZip.kt`) containing JSON tables (`events`, `checklists`, `todos`, `dayNotes`, `family`, `acquaintances`, `prayers`, `tarotDraws`, `portableSettings`).
- **Atomic SQLite Transaction on Restore:** Decrypt & validate the entire archive in memory/temp buffer FIRST; only after AES-GCM authentication tag & schema validation pass, apply `Merge` (LWW `updated_at`) or `Replace` inside a single SQLDelight transaction so a wrong password or truncated file can NEVER corrupt existing user data.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\65-backup.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-65-backup.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 2 tabs (`Tạo bản sao lưu .lunayabackup` & `Khôi phục từ file`), live local data summary (`42 Sự kiện · 18 Ghi chú · 35 Thành viên Gia phả · 4 Bài khấn`), password + confirm password strength meter, `600k PBKDF2` progress indicator, pre-restore archive summary card, `Gộp thông minh (Khuyên dùng)` vs `Ghi đè toàn bộ` radio cards, and file export/open launch.
- **Design Sign-Off Checklist:**
  - [ ] Destructive `Ghi đè toàn bộ` mode requires explicit confirmation dialog styled with `seal` warning token.

## Requirements
### Functional
1. **Backup Engine Slice (`domain.backup`):** `StoredZip` (bounded zip reader/writer), `BackupHeader29` (29-byte header codec), `BackupService` (`600_000`-iteration PBKDF2 + AES-256-GCM + 10 table adapters + atomic `Merge` & `Replace` restore), and platform `.lunayabackup` document creator/picker (`CreateDocument` / `OpenDocument` + `AndroidManifest.xml` `.lunayabackup` file association).
2. **Screen 65 UI (`ui.settings.BackupScreen`):** `BackupViewModel` + `BackupScreen` wired from `SettingsScreen`, `AccountAndSyncScreen`, and `.lunayabackup` external file open intent.

### Non-Functional
- `600,000`-iteration PBKDF2 executes on `Dispatchers.Default` (`~350–700ms` on modern ARM/x86) without dropping UI frames.

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["All User SQLDelight Tables + PortableSettings"] --> BS["BackupService (StoredZip + 29-Byte Header + 600k PBKDF2 + AES-256-GCM)"]
    BS <--> FILE[".lunayabackup File (CreateDocument / OpenDocument)"]
    BS --> UI["BackupScreen (Export + Pre-Restore Preview + Merge/Replace)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (register `.lunayabackup` document view intent)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\SettingsScreen.kt (enable `BackupDestination` row)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\65-backup.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-65-backup.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\backup\{StoredZip,BackupHeader29,BackupTables,BackupService}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformBackupDocumentLauncher.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformBackupDocumentLauncher.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformBackupDocumentLauncher.ios.kt`
- **Create (Screen 65 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{BackupUiState,BackupViewModel,BackupScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\domain\backup\BackupByteExactAndRoundTripTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\BackupViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/65-backup.md` and `preview/screen-65-backup.html`.
2. **Implement `BackupHeader29`, `StoredZip` & `BackupService`:** Verify 29-byte header layout, `600,000`-iteration PBKDF2, wrong-password GCM tag rejection, and atomic full-DB round-trip.
3. **Build `BackupViewModel` & `BackupScreen`:** Wire SAF `CreateDocument`/`OpenDocument` and `.lunayabackup` launch intent.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-65-backup.html`); refine `pages/65-backup.md` only if edge cases arise during coding
- [ ] Implement `BackupHeader29`, `StoredZip`, `BackupTables`, and `BackupService` (600k PBKDF2 + AES-256-GCM)
- [ ] Pass `BackupByteExactAndRoundTripTest` (29-byte header check, 1-bit flip tamper rejection, full multi-table Merge & Replace round-trip)
- [ ] Implement `PlatformBackupDocumentLauncher`, `BackupViewModel`, and `BackupScreen`
- [ ] Pass `BackupViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `BackupByteExactAndRoundTripTest` and `BackupViewModelTest`.
- `:androidApp:assembleDebug` succeeds; exporting `.lunayabackup` and restoring on a wiped DB recovers 100% of events, notes, family tree, and prayers.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Corrupted archive wiping DB mid-restore in `Replace` mode | Low × Critical | Authenticate & parse all JSON tables completely BEFORE opening the SQLDelight `transactionWithResult` that clears and inserts rows. |

## Security Considerations
- 600,000 PBKDF2-HMAC-SHA256 iterations, fresh 16-byte salt & 12-byte GCM IV per export, `<= 50 MiB` uncompressed zip cap, zeroize password `CharArray` after derivation.

## Next Steps
- Proceed to **Phase 67** (`phase-67-screen-oss-licenses.md`) for the final screen (`LicensesScreen`) + **Final 67-Phase Roadmap Completion Gate**.

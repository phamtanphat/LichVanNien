# Phase 65 — Screen 64: E2EE Recovery Code Unlock Entry (`CodeEntryDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 64 Design Spec (created in this phase): `design-system/lich-van-nien/pages/64-code-entry.md`
- [Cluster Technical Spec](../../openspec/specs/tai-khoan-e2ee-sync-backup/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-64-code-entry.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 64
- **Blocks:** None
- **Scope:** **1 Screen Only (`CodeEntryScreen`)** allowing a user signing in on a second/new device to enter their Recovery Code, validate the Crockford Base32 checksum instantaneously offline, unwrap the remote `KeyDoc` KEK into local `PlatformSecureKeyStore`, and resume encrypted sync.

## Key Insights
- **Instant Checksum Typo Feedback Before PBKDF2:** Crockford Base32 normalization (`o/O -> 0`, `i/I/l/L -> 1`, auto-hyphen grouping every 4 chars) + checksum validation catches typos in `< 0.1ms` before running heavy PBKDF2 key derivation.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\64-code-entry.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-64-code-entry.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Auto-hyphenating monospace Recovery Code input (`XXXX-XXXX-...`), paste-and-normalize button, live checksum indicator (`Định dạng mã hợp lệ` vs `Sai ký tự kiểm tra ở nhóm 3`), PBKDF2 unwrap progress spinner, and `FLAG_SECURE` privacy shield.
- **Design Sign-Off Checklist:**
  - [ ] Keyboard sets `KeyboardType.Ascii` / `Capitalization.Characters`, auto-correct disabled, with `>= 48dp` Unlock CTA.

## Requirements
### Functional
1. **Domain Slice (`KeyDocUnwrapper`):** Derives wrapping key from Recovery Code via `PBKDF2-HMAC-SHA256`, unwraps `KeyDoc` AES-256-GCM payload, persists KEK in `PlatformSecureKeyStore`, and triggers `DocSyncService`.
2. **Screen 64 UI (`ui.settings.CodeEntryScreen`):** `CodeEntryViewModel` + `CodeEntryScreen` (`FLAG_SECURE`) wired to `CodeEntryDestination`.

### Non-Functional
- PBKDF2 derivation runs strictly on `Dispatchers.Default` keeping UI spinner responsive at 60fps.

## Architecture & Data Flow
``mermaid
flowchart LR
    IN["User Recovery Code Input"] --> CHK["RecoveryCodeFormat (Crockford Normalize + Checksum)"]
    CHK --> KDU["KeyDocUnwrapper (PBKDF2 + AES-GCM Unwrap)"]
    KDU --> KS["PlatformSecureKeyStore -> DocSyncService"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\crypto\EncryptionService.kt (add `unwrapAndInstallKeyDoc`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\64-code-entry.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-64-code-entry.html`
- **Create (Screen 64 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{CodeEntryUiState,CodeEntryViewModel,CodeEntryScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\CodeEntryViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/64-code-entry.md` and `preview/screen-64-code-entry.html`.
2. **Build `CodeEntryViewModel` & `CodeEntryScreen`:** Wire Crockford Base32 normalization, checksum feedback, `FLAG_SECURE`, and `unwrapAndInstallKeyDoc`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-64-code-entry.html`); refine `pages/64-code-entry.md` only if edge cases arise during coding
- [ ] Implement `unwrapAndInstallKeyDoc` in `EncryptionService`
- [ ] Implement `CodeEntryViewModel` and `CodeEntryScreen` (`FLAG_SECURE`)
- [ ] Pass `CodeEntryViewModelTest` (valid unwrap, typo checksum error, wrong code auth tag error) and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CodeEntryViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `CodeEntryScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Confusable characters `0/O` or lowercase paste failing validation | High × Low | Canonicalize input via Crockford Base32 uppercase mapping and strip spaces/hyphens before checksum evaluation. |

## Security Considerations
- `FLAG_SECURE`, `autoCorrect = false`, `KeyboardType.Password`/`Ascii` preventing IME dictionary learning, zeroize char/byte buffers on dispose.

## Next Steps
- Proceed to **Phase 66** (`phase-66-screen-backup.md`) for Screen 65 (`BackupScreen`).

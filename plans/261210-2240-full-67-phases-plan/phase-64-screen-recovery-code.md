# Phase 64 — Screen 63: E2EE Recovery Code & Biometric Setup (`RecoveryCodeDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 63 Design Spec (created in this phase): `design-system/lich-van-nien/pages/63-recovery-code.md`
- [Cluster Technical Spec](../../openspec/specs/tai-khoan-e2ee-sync-backup/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-63-recovery-code.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 63
- **Blocks:** Phase 65, Phase 66
- **Scope:** **1 Screen Only (`RecoveryCodeScreen`)** folding in the complete cross-platform **End-to-End Encryption (`domain.crypto`)** stack (`AES-256-GCM` envelope `lunaya/kek/v1`, `PBKDF2-HMAC-SHA256`, startup `CryptoSelfTest`, Android Keystore + `BiometricPrompt` / iOS Keychain + Face ID) and presenting the Recovery Code generation, copy/save acknowledgement, and biometric reveal screen.

## Key Insights
- **Startup `CryptoSelfTest` Gate (`openspec/specs/tai-khoan-e2ee-sync-backup/spec.md`):** Before encrypting any user record or `.lunayabackup`, run deterministic RFC/NIST Known-Answer Tests (`PBKDF2-HMAC-SHA256` + `AES-256-GCM` tag & AAD tamper rejection). If self-test fails, refuse encryption rather than writing corrupt ciphertext.
- **Platform Mapping (Keychain + Face ID → Android Keystore + `BiometricPrompt`):** Wrap the 256-bit local KEK inside Android hardware-backed Keystore (`EncryptedSharedPreferences` / AES-GCM MasterKey) gated by `androidx.biometric:biometric` `BiometricPrompt` (or device credential fallback) before revealing the Recovery Code.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\63-recovery-code.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-63-recovery-code.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Biometric unlock gate card, high-contrast grouped Recovery Code display (`XXXX-XXXX-XXXX-XXXX-XXXX-XXXX` in monospace `tabular-nums`), explicit warning callout (`Nếu mất mã khôi phục, máy chủ cũng không thể giải mã dữ liệu của bạn`), `Tôi đã lưu mã an toàn` confirmation checkbox, and `Sao chép tạm thời (tự xóa clipboard sau 60s)` button.
- **Design Sign-Off Checklist:**
  - [ ] Recovery code groups use monospace `tabular-nums` distinguishing `0/O` and `1/I/L` (using unambiguous Base32 Crockford alphabet).

## Requirements
### Functional
1. **Crypto & Biometric Slice (`domain.crypto`):**
  1. `PlatformCrypto` (`expect/actual`: JVM/Android `javax.crypto` `PBKDF2WithHmacSHA256` + `AES/GCM/NoPadding` 12-byte IV + 128-bit tag; iOS CommonCrypto / CryptoKit).
  2. `CryptoSelfTest` (NIST KAT + AAD tamper rejection).
  3. `EnvelopeCodec` (`lunaya/kek/v1`, AAD `<collection>:<docId>` using `dayNotes` per **D1**) & `RecoveryCodeFormat` (Crockford Base32 + checksum).
  4. `PlatformSecureKeyStore` & `PlatformBiometricGate` (`expect/actual`: Android Keystore + `BiometricPrompt`, iOS Keychain + `LAContext`).
2. **Screen 63 UI (`ui.settings.RecoveryCodeScreen`):** `RecoveryCodeViewModel` + `RecoveryCodeScreen` wired into `RecoveryCodeDestination` from `AccountAndSyncScreen`.

### Non-Functional
- `FLAG_SECURE` enabled on Android `Window` while `RecoveryCodeScreen` is visible so screenshots/recents thumbnails never leak the recovery code!

## Architecture & Data Flow
``mermaid
flowchart LR
    KAT["CryptoSelfTest (PBKDF2 + AES-256-GCM KAT)"] --> ENC["EncryptionService + EnvelopeCodec (lunaya/kek/v1)"]
    BIO["PlatformBiometricGate (BiometricPrompt / Face ID)"] --> UI["RecoveryCodeScreen (FLAG_SECURE + 60s Clipboard Clear)"]
    ENC --> KS["PlatformSecureKeyStore (Android Keystore / iOS Keychain)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\gradle\libs.versions.toml & shared\build.gradle.kts (add `androidx.biometric:biometric` to `androidMain`)`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\kotlin\app\lichvannien\android\MainActivity.kt (use `FragmentActivity` base if required by `BiometricPrompt`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\63-recovery-code.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-63-recovery-code.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\crypto\{PlatformCrypto,CryptoSelfTest,EnvelopeCodec,RecoveryCodeFormat,EncryptionService}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\domain\crypto\{PlatformCrypto.android,PlatformSecureKeyStore.android,PlatformBiometricGate.android}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\domain\crypto\{PlatformCrypto.ios,PlatformSecureKeyStore.ios,PlatformBiometricGate.ios}.kt`
- **Create (Screen 63 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{RecoveryCodeUiState,RecoveryCodeViewModel,RecoveryCodeScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\crypto\{CryptoSelfTestAndEnvelopeTest,RecoveryCodeFormatTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\RecoveryCodeViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/63-recovery-code.md` and `preview/screen-63-recovery-code.html`.
2. **Implement `domain.crypto` & Biometric Bridges:** Build `PlatformCrypto`, `CryptoSelfTest`, `EnvelopeCodec`, `RecoveryCodeFormat`, `PlatformSecureKeyStore`, and `PlatformBiometricGate`.
3. **Build `RecoveryCodeScreen`:** Enforce Android `FLAG_SECURE`, biometric reveal, and auto-expiring clipboard copy.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-63-recovery-code.html`); refine `pages/63-recovery-code.md` only if edge cases arise during coding
- [ ] Implement `PlatformCrypto`, `CryptoSelfTest`, `EnvelopeCodec`, and `RecoveryCodeFormat`
- [ ] Pass `CryptoSelfTestAndEnvelopeTest` (NIST KAT, unique 12-byte IV, AAD mismatch failure) and `RecoveryCodeFormatTest`
- [ ] Implement `PlatformSecureKeyStore`, `PlatformBiometricGate`, and `RecoveryCodeScreen` (`FLAG_SECURE`)
- [ ] Pass `RecoveryCodeViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CryptoSelfTestAndEnvelopeTest`, `RecoveryCodeFormatTest`, and `RecoveryCodeViewModelTest`.
- `:androidApp:assembleDebug` succeeds with hardware-backed E2EE key setup and `RecoveryCodeScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Nonce/IV reuse under same AES-GCM key breaking confidentiality | Low × Critical | Generate fresh 12-byte `SecureRandom` IV on every single `encrypt()` call and zeroize plaintext `ByteArray` buffers after use. |

## Security Considerations
- `FLAG_SECURE` window protection, zero logging of KEK/recovery codes, `ClipDescription.EXTRA_IS_SENSITIVE` on Android 13+ clipboard.

## Next Steps
- Proceed to **Phase 65** (`phase-65-screen-code-entry.md`) for Screen 64 (`CodeEntryScreen`).

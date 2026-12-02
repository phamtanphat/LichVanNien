# Cụm 10: Tài Khoản, Mã Hóa Đầu Cuối (E2EE), Đồng Bộ Đám Mây & Sao Lưu

> **Phạm vi & Phương pháp**: Phân tích tĩnh dựa trên `sql.txt`, `utf16-full.txt`, `symbols-by-package.md`, `objc-shared-classes.txt`, `strings-vi-strings.tsv` và `lunaya-strings.txt` của **Lunaya Lịch Việt** (`app.lunaya.lichviet` v1.0.16, build 498). Không chạy app, không decompile thân hàm; mọi nhận định được phân tách rõ giữa **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

- **Quan sát** (`strings-vi-strings.tsv`, `objc-shared-classes.txt`):
  - **Đăng nhập / Tài khoản**: Hỗ trợ đăng nhập bằng Google (`account_sign_in`) và Apple (`account_sign_in_apple`) qua Firebase Auth. Khi đăng xuất (`SignOutDialog`), người dùng chọn **Giữ dữ liệu** (`account_sign_out_keep`) hoặc **Xoá dữ liệu** (`account_sign_out_wipe`) trên máy; dữ liệu đã đồng bộ trên tài khoản vẫn được giữ.
  - **Chuyển tài khoản & Chống ghi đè (`AccountDeletionGuard`)**: Khi đăng nhập tài khoản khác trong khi máy vẫn còn dữ liệu của tài khoản trước (`account-switch-pending`), đồng bộ bị tạm dừng (`account_switch_pending`) và hiển thị `AccountSwitchDialog` cho phép **Gộp vào tài khoản này** (`account_switch_merge`) hoặc **Xoá khỏi máy** (`account_switch_wipe`).
  - **Xoá tài khoản (`account-deletion-requested`)**: Xác thực lại (re-auth Google/Apple qua `ReauthCredential`); nếu chọn nhầm tài khoản hiện tại sẽ báo `account_delete_wrong_account`. Khi xoá thành công, toàn bộ dữ liệu trên máy chủ bị xoá vĩnh viễn, thiết bị khác ngừng đồng bộ, **dữ liệu trên máy hiện tại vẫn giữ nguyên** (`account_delete_confirm`).
  - **Mã hoá đầu-cuối (E2EE)**: Người dùng có thể bật mã hoá (`encryption_enable`), tạo/xem **Mã khôi phục** (`RecoveryCodeScreen`) có bảo vệ bằng sinh trắc học Face ID / Touch ID (`encryption_auth_reason`: *"Xác thực để xem mã khôi phục"*, `encryption_reset_auth_reason`: *"Xác thực để đặt lại mã hoá"*). Thiết bị mới phải nhập mã khôi phục (`CodeEntryScreen`, trạng thái `NEEDS_CODE` / `encryption_sync_needs_code`). Nếu mất mã khôi phục (`KEY_MISSING` / `encryption_status_key_missing`), có thể **Đặt lại mã hoá** (`encryption_reset`): ghi đè dữ liệu trên mây bằng dữ liệu máy hiện tại và vô hiệu hoá mã cũ (`encryption_reset_confirm_lost`).
  - **Đồng bộ đám mây**: Đồng bộ 2 chiều theo từng thực thể (Sự kiện, Việc/Todo, Ghi chú ngày & Sổ ghi nhanh, Danh mục, Mục chuẩn bị, Bài văn khấn, Người quen, Gia phả, Hồ sơ cá nhân). Khi có xung đột hồ sơ ngày/giờ sinh giữa máy và bản sao lưu, hiển thị `ProfileConflictDialog` cho chọn **Dùng bản sao lưu** (`profile_conflict_use_backup`) hoặc **Dùng máy này** (`profile_conflict_use_local`).
  - **Sao lưu ngoại tuyến (`.lunayabackup`)**: Xuất/nhập tệp `.lunayabackup` được mã hoá bằng mật khẩu người dùng tự đặt (tối thiểu 8 ký tự — `backup_password`). Khi nhập hỗ trợ 2 chế độ: **Gộp** (`backup_merge`, LWW theo `updated_at`) và **Thay toàn bộ** (`backup_replace`, xoá dữ liệu không có trong tệp kể cả trên các máy đồng bộ). Không bao gồm lịch sử rút bài, ảnh thiệp, tranh/bộ bài tải về và tài khoản đăng nhập (`backup_help_body`).

---

## 2. Kiến trúc kỹ thuật

### 2.1. Phân tầng & Các lớp cốt lõi (**Quan sát** từ `symbols-by-package.md`, `objc-shared-classes.txt`, `lunaya-strings.txt`)
- **Auth & Remote (`domain.auth`, `data.remote`, `platform`)**:
  - Kotlin: `AuthService`, `AuthPort_ios.kt`, `GoogleSignIn_ios.kt`, `AppleSignIn_ios.kt`, `AppCheckTokens`, `AppCheckSource`, `RemoteAccountStore_ios.kt`, `RemoteDocStore_ios.kt`, `RemoteKeyStore_ios.kt`, `RemoteProfileStore_ios.kt`, cùng 8 `Remote*Store` (`Acquaintance`, `Category`, `Checklist`, `Event`, `Family`, `Note`, `Prayer`, `Todo`).
  - Swift Bridges (`iosApp`): `AuthBridgeImpl`, `GoogleSignInBridgeImpl`, `AppleSignInBridgeImpl`, `FirestoreBridgeImpl`, `AppCheckSourceImpl`, `LunayaAppCheckProviderFactory`.
- **Crypto & E2EE (`domain.crypto`, `platform`)**:
  - Kotlin: `EncryptionService`, `EncryptionActions`, `EncryptionFlagsStore`, `CryptoSession`, `Envelope`, `KeyDoc`, `RecoveryCode`, `BridgeKeyStore`, `DeviceKeyStore`, `CryptoSelfTest`, `PlatformCrypto_ios.kt`, `SecureBlobs_ios.kt`, `ShareSecretStore`.
  - Swift Bridges (`iosApp`): `CryptoBridgeImpl`, `KeychainBridgeImpl`, `KeyDocBridgeImpl`.
- **Cloud Sync (`domain.sync`)**:
  - `DocSyncService`, `PlanDocSync`, `ForegroundSyncGate`, `SyncStateRepository`, `LocalSyncedStore`, `MergePlan`, `NoteMergePlan`, `ProfileConflict`, `AccountDeletionGuard`, và 9 `*SyncService` (`Acquaintance`, `Category`, `Checklist`, `Event`, `Family`, `Note`, `Prayer`, `Profile`, `Todo`).
- **Offline Backup (`domain.backup`, `ui.settings`)**:
  - `BackupService`, `BackupTables.kt`, `StoredZip.kt`, `BackupScreen.kt`, `SettingsBackupTable`, `ProfileBackupTable`, `PinnedHolidaysBackupTable`, `ThemeBackupTable` + 8 `*BackupAdapter` (`Acquaintance`, `Category`, `Checklist`, `Event`, `Family`, `Note`, `Prayer`, `Todo`).

```mermaid
flowchart LR
    UI["UI Settings / EncryptionScreens / BackupScreen"] --> ES["EncryptionService"]
    UI --> BS["BackupService"]
    UI --> SYNC["DocSyncService + 9 *SyncService"]
    ES --> CS["CryptoSession (Envelope / lunaya/kek/v1)"]
    ES --> KDS["KeyDoc / RemoteKeyStore"]
    CS --> CB["CryptoBridgeImpl (CryptoKit AES-GCM / HKDF / PBKDF2)"]
    CS --> KB["KeychainBridgeImpl (Keychain + LAContext Face ID)"]
    SYNC --> CS
    SYNC --> FB["FirestoreBridgeImpl + AppCheck"]
    BS --> CB
    BS --> SZ["StoredZip (.lunayabackup)"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Bảng SQLDelight `sync_state` (**Quan sát** từ `sql.txt` dòng 1182–1188, 799–814)
```sql
CREATE TABLE sync_state (
    target          TEXT    NOT NULL PRIMARY KEY,  -- 'system_calendar' | '<loại>:<uid>' | '<loại>-full:<uid>'
    last_sync_utc   INTEGER,
    last_error      TEXT,
    cursor          TEXT
)
```
- **Tiền tố `target` quan sát được** (`utf16-full.txt` dòng 90558–90589): `acquaintances:`, `categories:`, `checklist:`, `checklist-full:`, `itemPeople-full:`, `cloud:`, `cloud-full:`, `family:`, `notes:`, `notes-full:`, `prayers:`, `todos:`, `todos-full:`.
- **Quy tắc LWW & Xoá mềm** (`sql.txt` dòng 991–992): Các bảng đồng bộ (như `event`) đều có `updated_at INTEGER NOT NULL` (*"last-write-wins khi đồng bộ"*) và `deleted INTEGER NOT NULL DEFAULT 0` (*"xoá mềm, để đồng bộ được việc xoá"*).

### 3.2. Cấu trúc `KeyDoc`, `Envelope` & `Remote*Doc` (**Quan sát** từ `utf16-full.txt` dòng 89396–89500, 90169–90177)
- `KeyDoc(kid=, nonce=, cipher=, createdAt=, prevKid=)` — trạng thái đọc `KeyDocRead`: `Found`, `Absent`, `Failed`.
- Tiền tố / nhãn mật mã trong `utf16-full.txt`:
  - `|e1|` (prefix nhận diện ciphertext phiên bản 1 — **Suy luận**)
  - `lunaya/kek/v1` (Key Encryption Key v1)
  - `lunaya/dek/v1/` và `lunaya/keys/dek|v1|` (Data Encryption Key v1)
  - `dek-wrap` (nhãn HKDF/AAD khi bọc DEK — **Suy luận**)
- Các DTO Firestore (`data.remote`): `AcquaintanceDoc`, `CategoryDoc`, `ChecklistItemDoc`, `FamilyMemberDoc`, `FamilyRelationDoc`, `FamilyTreeDoc`, `FamilySelfDoc`, `PrayerDoc` (đều có `id`, `updatedAt`, `deleted`, `v`).
- Tập thực thể / collection đồng bộ quan sát trong `utf16-full.txt` dòng 89409–89435: `events`, `dayNotes`, `categories`, `checklistItems`, `prayers`, `acquaintances`, `todos`, `familyTrees`, `familyMembers`, `familyRelations`, `familySelf`, `familyFields`, `profile`, `themes`, `settings`, `pinnedHolidays`.

### 3.3. Định dạng tệp `.lunayabackup` (**Quan sát** từ `utf16-full.txt` dòng 90110–90119)
- Phần mở rộng: `.lunayabackup` (UTI `app.lunaya.backup` trong `Info.plist`).
- Chuỗi header/magic & trường metadata: `LUNAYABK`, `format`, `tables`, `createdAt`, kèm thông báo vượt giới hạn *"tệp sao lưu vượt trần"*.
- Đóng gói qua `StoredZip.kt` (**Suy luận**: tệp ZIP có cấu trúc chứa bảng dữ liệu mã hoá + metadata phiên bản).
- Kết quả đọc (`objc-shared-classes.txt` dòng 107–117):
  - `BackupFileOpened`: `Ok`, `WrongPassword`, `Damaged`, `NewerVersion`, `TooLarge`
  - `BackupRead`: `Ok`, `WrongPassword`, `Damaged`, `NewerVersion`

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

### 4.1. Nguyên thuỷ mật mã (Crypto Primitives) (**Quan sát** từ `lunaya-strings.txt` & `utf16-full.txt`)
- **Swift `CryptoBridgeImpl` (Apple CryptoKit)**:
  - `aesGcmSealKey:nonce:plaintext:aad:` & `aesGcmOpenKey:nonce:ciphertextAndTag:aad:` → **AES-GCM** (authenticated encryption với AAD).
  - `hkdfSha256Ikm:salt:info:length:` → **HKDF-SHA256**.
  - `PBKDF2 lỗi ` (`utf16-full.txt` dòng 103815) → **PBKDF2** (dùng dẫn xuất khoá từ mật khẩu `.lunayabackup` hoặc recovery code — **Suy luận**).
  - `Sha256` (`utf16-full.txt` dòng 54589, 90073).
- **Bảng chữ cái mã khôi phục** (`utf16-full.txt` dòng 90178): `0123456789ABCDEFGHJKMNPQRSTVWXYZ` → **Crockford Base32** (32 ký tự, loại bỏ I, L, O, U để tránh gõ nhầm, khớp với lỗi `BAD_FORMAT` / `encryption_code_typo`).
- **Tự kiểm tra mật mã lúc khởi động (`CryptoSelfTest.kt`)** (**Quan sát** từ `utf16-full.txt` dòng 90120–90147):
  - Chạy test vector chuẩn RFC/NIST ngay trong binary:
    - `hkdf-1` (`3cb25f25...`, RFC 5869 Test Case 1) & `hkdf-3` (`8da4e775...`, RFC 5869 Test Case 3)
    - `gcm-13` (`530f8afbc74536b9a963b4f1c4cb738b`, NIST GCM Test Case 13) & `gcm-14` (`cea7403d...`, NIST GCM Test Case 14)
    - Kiểm tra lỗi: `gcm-16-ma`, `gcm-16-giai`, `gcm-aad-sai`, `gcm-ngan-`, `gcm-nonce-sai-co`, `niem-phong`, `nonce-lap`, `ngau-nhien`, `dek-wrap` (`user-123`, `KID0`, `CODE`).

### 4.2. Trạng thái E2EE & Đồng bộ (**Quan sát** từ `utf16-full.txt` dòng 90153–90167, 90567–90585)
- **Trạng thái E2EE (`EncryptionState`)**: `SIGNED_OUT`, `NEEDS_CODE`, `KEY_MISSING`, `ENABLED`, `ALREADY_ENCRYPTED`, `IN_PROGRESS`, `BAD_FORMAT`, `WRONG_CODE`.
- **Chặn đồng bộ khi chưa mở khoá**: `EncryptionService.$allowSyncCOROUTINE$11` / `$syncBlockCOROUTINE$12` trả lỗi `encryption-needs-code` hoặc `encryption-unavailable`.
- **Kiểm tra phiên bản envelope mới hơn**: `NewerEnvelopes` / `NewerEnvelopes.Seen` — phát hiện dữ liệu trên cloud được mã hoá bởi bản app mới hơn.
- **Kết quả đồng bộ (`CloudSyncResult`)**: `Synced(pulled=, pushed=)`, `SignedOut`, `Failed`.
- **Xung đột & Gộp (`MergePlan`, `NoteMergePlan`, `ProfileConflict`)**:
  - `MergePlan(applyLocally=, pushToRemote=, newCursor=)`
  - `ProfileConflict(local=, remote=, remoteUpdatedAt=, mismatch=)`
  - Xác thực toàn vẹn: `thiếu updatedAt:` và `phiên mã hoá không thuộc tài khoản này`.

---

## 5. Tích hợp ngoài / nền tảng

- **Firebase Auth**: Google Sign-In (`GoogleSignIn` 8.0.0, `AppAuth` 1.7.6, URL scheme `com.googleusercontent.apps.1046785419287-qiionvri1krl6ojj1iarso9d99q9lfn0`) & Sign in with Apple (`apple.com`, `rawNonce`, `authorizationCode`).
- **Firebase AppCheck**: `LunayaAppCheckProviderFactory` sử dụng `FIRAppAttestProvider` (`AppAttest`) và `FIRDeviceCheckProvider` (`DeviceCheck`), gắn header `X-Firebase-AppCheck`.
- **Firebase Firestore**: `firebase-ios-sdk` 11.15.0 + `FirebaseFirestoreInternal.framework` + gRPC (`FirestoreBridgeImpl`).
- **iOS Security & LocalAuthentication**: Keychain (`KeychainBridgeImpl`, `DeviceKeyStore`) và Face ID / Touch ID (`LAContext` cho `encryption_auth_reason` và `encryption_reset_auth_reason`).
- **iOS Document Types**: Đăng ký mở trực tiếp file `.lunayabackup` (`app.lunaya.backup`) qua `SceneDelegate`.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Chưa rõ** cấu trúc đường dẫn collection/document chính xác trong `FirestoreBridgeImpl` (ví dụ `users/{uid}/...`) vì chuỗi đường dẫn bị biên dịch rải rác trong Swift `FirestoreBridgeImpl` hoặc nối động.
2. **Chưa rõ** số vòng lặp (iterations) của PBKDF2 và kích thước file tối đa của `.lunayabackup` (*"tệp sao lưu vượt trần"*).
3. **Đề xuất**: Dùng disassembler (Hopper/IDA) kiểm tra hàm `CryptoBridgeImpl` và `FirestoreBridgeImpl` để xác nhận chính xác thông số PBKDF2, kích thước nonce AES-GCM (12 bytes theo vector `cafebabefacedbaddecaf888`), và schema Firestore Rules.

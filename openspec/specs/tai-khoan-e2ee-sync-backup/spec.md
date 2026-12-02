# Tài Khoản, Mã Hóa Đầu Cuối (E2EE), Đồng Bộ Đám Mây & Sao Lưu

## Context & Entry

- **Phạm vi**: Phân hệ xác thực, mã hóa đầu cuối (E2EE), đồng bộ Firestore hai chiều và sao lưu ngoại tuyến của **Lunaya Lịch Việt** (`app.lunaya.lichviet` v1.0.16, build 498) thuộc các package `domain.auth`, `domain.crypto`, `domain.sync`, `domain.backup`, `data.remote`, `platform`, `ui.settings`.
- **Routes & Màn hình (`ui.nav.*`, `ui.settings/*`)**:
  - `SettingsSectionDestination` (`ui.settings/SettingsScreen.kt`): điều hướng tới các mục Tài khoản, Đồng bộ đám mây và Mã hóa E2EE.
  - `BackupDestination` (`ui.settings/BackupScreen.kt`): màn hình xuất/nhập tệp sao lưu `.lunayabackup`.
  - Overlay & Dialogs (`ui.settings/EncryptionScreens.kt`, `LunayaApp.kt`): `EncryptionOverlayHost`, `RecoveryCodeScreen`, `CodeEntryScreen`, `SignOutDialog`, `AccountSwitchDialog`, `ProfileConflictDialog`.
  - Document Open Entry: `SceneDelegate` (`_TtC6iosApp13SceneDelegate`) tiếp nhận mở trực tiếp tệp `.lunayabackup` (UTI `app.lunaya.backup` trong `Info.plist`).
- **Tệp Kotlin & Swift Bridges (`iosApp` — đã truy vết selector ObjC qua `otool`/`strings`)**:
  - **Auth & Remote (Kotlin)**: `AuthService`, `AuthPort_ios.kt`, `GoogleSignIn_ios.kt`, `AppleSignIn_ios.kt`, `AppCheckTokens`, `AppCheckSource`, `RemoteAccountStore_ios.kt`, `RemoteDocStore_ios.kt`, `RemoteKeyStore_ios.kt`, `RemoteProfileStore_ios.kt`, cùng 8 `Remote*Store_ios.kt` (`Acquaintance`, `Category`, `Checklist`, `Event`, `Family`, `Note`, `Prayer`, `Todo`).
  - **Auth & Remote (Swift Bridges)**: `AuthBridgeImpl` (`signInWithAppleIdToken:rawNonce:displayName:onResult:`, `reauthenticateCredential:`), `GoogleSignInBridgeImpl`, `AppleSignInBridgeImpl`, `FirestoreBridgeImpl` (`casWriteDocUid:collection:pathId:incoming:current:error:`, `isCasCollectionCollection:`, `shouldReplaceFamilyDocumentCollection:incoming:current:`, `changedSinceUserId:collection:field:sinceUtc:onResult:`, `pushUserId:collection:docs:onDone:`, `deleteUid:collection:ids:onResult:`, `deleteAllUserId:collection:onDone:`, `plainDocsUid:collection:after:limit:onResult:`), `AppCheckSourceImpl`, `LunayaAppCheckProviderFactory`.
  - **Crypto & E2EE (Kotlin)**: `EncryptionService.kt` (`allowSyncUid:`, `syncBlockUid:`, `enableUid:`, `enterCodeUid:input:`, `doNewCodeUid:`, `rewrapUid:kid:nonce:cipher:onResult:`, `replaceKidUid:prevKid:doc:onResult:`, `markDoneUid:kid:onResult:`, `reencryptUid:collection:refs:onResult:`, `staleEnvelopeIdsUid:collection:kid:limit:onResult:`, `hasEnvelopeUid:collections:onResult:`, `sealForWriteUid:collection:plaintext:error:`, `openAfterReadUid:collection:pathId:doc:`, `plainReadAllowedUid:`), `EncryptionActions.kt`, `EncryptionFlagsStore`, `CryptoSession`, `Envelope.kt`, `KeyDoc`, `RecoveryCode`, `BridgeKeyStore.kt`, `DeviceKeyStore`, `CryptoSelfTest.kt`, `PlatformCrypto_ios.kt`, `SecureBlobs_ios.kt`, `ShareSecretStore`.
  - **Crypto & E2EE (Swift Bridges)**: `CryptoBridgeImpl` (`aesGcmSealKey:nonce:plaintext:aad:`, `aesGcmOpenKey:nonce:ciphertextAndTag:aad:`, `hkdfSha256Ikm:salt:info:length:`), `KeychainBridgeImpl` (`putDekUid:key:`, `dekUid:kid:`, `deleteDekUid:kid:`, `putUnsavedCodeUid:kid:code:`, `unsavedCodeUid:kid:`, `clearUnsavedCodeUid:kid:`), `KeyDocBridgeImpl` (`readUid:onResult:`, `createUid:doc:onResult:`, `doneSeenUid:kid:`, `lastKidUid:`).
  - **Cloud Sync (Kotlin)**: `DocSyncService` (`initWithCollection:repo:part:wrap:keyOf:updatedAtOf:compareOf:encode:decode:`), `SyncDocuments.kt`, `PlanDocSync`, `ForegroundSyncGate.kt` (`beforeForegroundSyncUid:`), `SyncStateRepository`, `LocalSyncedStore`, `MergePlan.kt`, `NoteMergePlan.kt`, `ProfileConflict.kt`, `AccountDeletionGuard.kt` (`clearPendingUid:`, `clampUid:old:proposed:collections:`), cùng 9 `*SyncService` (`Acquaintance`, `Category`, `Checklist`, `Event`, `Family`, `Note`, `Prayer`, `Profile`, `Todo`).
  - **Offline Backup (Kotlin)**: `BackupService` (`initWithTables:now:iterations:syncState:signedInUid:`, `initWithMilestones:templates:people:eventMeta:alarms:customCountdowns:holidayPins:`), `BackupTables.kt`, `StoredZip.kt`, `SettingsBackupTable`, `ProfileBackupTable`, `PinnedHolidaysBackupTable`, `ThemeBackupTable`, cùng 8 `*BackupAdapter` (`Acquaintance`, `Category`, `Checklist`, `Event`, `Family`, `Note`, `Prayer`, `Todo`).
- **Tích hợp nền tảng & mạng**:
  - Firebase Auth: Google Sign-In (`GoogleSignIn` 8.0.0, `AppAuth` 1.7.6, URL scheme `com.googleusercontent.apps.1046785419287-qiionvri1krl6ojj1iarso9d99q9lfn0`) và Sign in with Apple (`apple.com`, `rawNonce`, `authorizationCode`).
  - Firebase AppCheck: `LunayaAppCheckProviderFactory` dùng `FIRAppAttestProvider` (`AppAttest`) và `FIRDeviceCheckProvider` (`DeviceCheck`), gắn header `X-Firebase-AppCheck`.
  - Firebase Firestore: `firebase-ios-sdk` 11.15.0 + `FirebaseFirestoreInternal.framework` + gRPC (`FirestoreBridgeImpl`).
  - iOS Security: Keychain (`KeychainBridgeImpl`, `DeviceKeyStore`) và sinh trắc học Face ID / Touch ID (`LAContext`).

## Workflow & Rules

- **Vòng đời Tài khoản & Chống ghi đè**:
  - Đăng nhập qua Google (`account_sign_in`) hoặc Apple (`account_sign_in_apple`).
  - Đăng xuất (`SignOutDialog`): chọn **Giữ dữ liệu** (`account_sign_out_keep`) hoặc **Xoá dữ liệu** (`account_sign_out_wipe`) trên thiết bị; dữ liệu đã đồng bộ trên tài khoản cloud vẫn giữ nguyên.
  - Chuyển tài khoản (`AccountDeletionGuard.kt`): khi đăng nhập tài khoản khác trong lúc máy còn dữ liệu tài khoản cũ (`account-switch-pending`), đồng bộ bị tạm dừng (`account_switch_pending`) và hiển thị `AccountSwitchDialog` với 2 lựa chọn: **Gộp vào tài khoản này** (`account_switch_merge`) hoặc **Xoá khỏi máy** (`account_switch_wipe`).
  - Xoá tài khoản (`account-deletion-requested`): yêu cầu re-auth Google/Apple qua `ReauthCredential`; nếu chọn nhầm tài khoản hiện tại thì báo lỗi `account_delete_wrong_account`. Khi thành công, toàn bộ dữ liệu server bị xoá vĩnh viễn, các thiết bị khác ngừng sync, dữ liệu trên máy hiện tại được giữ nguyên (`account_delete_confirm`).
- **Quy tắc Mã hóa Đầu cuối (E2EE)**:
  - Nguyên thuỷ mật mã trong `CryptoBridgeImpl` (Apple CryptoKit): AES-GCM (`aesGcmSealKey:nonce:plaintext:aad:`, `aesGcmOpenKey:nonce:ciphertextAndTag:aad:`), HKDF-SHA256 (`hkdfSha256Ikm:salt:info:length:`), PBKDF2 (`PBKDF2 lỗi `) và `Sha256`.
  - Mã khôi phục (`RecoveryCode`): dùng bảng chữ cái Crockford Base32 `0123456789ABCDEFGHJKMNPQRSTVWXYZ` (32 ký tự, loại bỏ `I, L, O, U` để tránh nhầm lẫn); sai định dạng trả `BAD_FORMAT` / `encryption_code_typo`.
  - Xem/đặt lại mã khôi phục (`RecoveryCodeScreen`): yêu cầu xác thực sinh trắc học `LAContext` với lý do `encryption_auth_reason` (*"Xác thực để xem mã khôi phục"*) và `encryption_reset_auth_reason` (*"Xác thực để đặt lại mã hoá"*).
  - Thiết bị mới phải nhập mã khôi phục tại `CodeEntryScreen` (`NEEDS_CODE` / `encryption_sync_needs_code`). Khi mất mã (`KEY_MISSING` / `encryption_status_key_missing`), người dùng có thể **Đặt lại mã hoá** (`encryption_reset`): ghi đè cloud bằng dữ liệu máy hiện tại và vô hiệu hoá mã cũ (`encryption_reset_confirm_lost`).
  - Chặn đồng bộ khi chưa mở khoá: `EncryptionService.$allowSyncCOROUTINE$11` / `$syncBlockCOROUTINE$12` trả lỗi `encryption-needs-code` hoặc `encryption-unavailable`.
  - Tự kiểm tra lúc khởi động (`CryptoSelfTest.kt`): chạy vector chuẩn RFC 5869 (`hkdf-1`, `hkdf-3`) và NIST GCM (`gcm-13`, `gcm-14`) cùng các test lỗi (`gcm-16-ma`, `gcm-16-giai`, `gcm-aad-sai`, `gcm-ngan-`, `gcm-nonce-sai-co`, `niem-phong`, `nonce-lap`, `ngau-nhien`, `dek-wrap` với `user-123`, `KID0`, `CODE`).
- **Đồng bộ Đám mây & Giải quyết Xung đột**:
  - Đồng bộ 2 chiều theo từng thực thể dựa trên quy tắc Last-Write-Wins (`updated_at INTEGER NOT NULL`) và xoá mềm (`deleted INTEGER NOT NULL DEFAULT 0`).
  - Kiểm tra phiên bản & toàn vẹn: `NewerEnvelopes` / `NewerEnvelopes.Seen` phát hiện dữ liệu trên cloud được mã hoá bởi bản app mới hơn; kiểm tra lỗi `thiếu updatedAt:` và `phiên mã hoá không thuộc tài khoản này`.
  - Xung đột hồ sơ ngày/giờ sinh (`ProfileConflict`): hiển thị `ProfileConflictDialog` để chọn **Dùng bản sao lưu** (`profile_conflict_use_backup`) hoặc **Dùng máy này** (`profile_conflict_use_local`).
- **Sao lưu Ngoại tuyến (`.lunayabackup`)**:
  - Xuất/nhập tệp `.lunayabackup` qua `BackupService` và `StoredZip.kt`, mã hoá bằng mật khẩu tối thiểu 8 ký tự (`backup_password`).
  - Khi nhập hỗ trợ 2 chế độ: **Gộp** (`backup_merge`, LWW theo `updated_at`) và **Thay toàn bộ** (`backup_replace`, xoá dữ liệu không có trong tệp kể cả trên các máy đồng bộ).
  - Loại trừ (`backup_help_body`): không bao gồm lịch sử rút bài, ảnh thiệp, tranh/bộ bài tải về và tài khoản đăng nhập.

## Data & State

- **Bảng SQLDelight `sync_state`**:
  - Cột: `target TEXT NOT NULL PRIMARY KEY` (`'system_calendar'` | `'<loại>:<uid>'` | `'<loại>-full:<uid>'`), `last_sync_utc INTEGER`, `last_error TEXT`, `cursor TEXT`.
  - Tiền tố `target` quan sát được: `acquaintances:`, `categories:`, `checklist:`, `checklist-full:`, `itemPeople-full:`, `cloud:`, `cloud-full:`, `family:`, `notes:`, `notes-full:`, `prayers:`, `todos:`, `todos-full:`.
- **Cấu trúc Mật mã (`KeyDoc`, `Envelope` — đã xác thực qua mã máy `arm64`)**:
  - **HKDF-SHA256 dẫn xuất KEK** (`0x10192d318..0x10192d3e8`): yêu cầu hạt giống giải mã từ `RecoveryCode` (Crockford Base32) dài đúng **`16 bytes`** (`cmp w8, #0x10`); gọi `hkdfSha256(ikm = seed[16], salt = UTF8("lunaya/dek/v1/" + uid), info = UTF8("lunaya/kek/v1"), length = 32)`.
  - **KeyDoc trên Firestore** (`KeyDocBridgeImpl` @ `0x10000f6e0..0x10000f794`): đường dẫn cố định **`users/{uid}/keys/dek`**, lưu `KeyDoc(kid=, nonce=, cipher=, createdAt=, prevKid=)`. AAD khi bọc/mở DEK (`0x10192d178..0x10192d1bc`): **`UTF8("lunaya/keys/dek|v1|" + uid + "|" + kid)`**.
  - **Bố cục byte AES-GCM & bản ghi `|e1|`** (`0x10192a310..0x10192dd20`): gói mã hoá nối **`nonce (12 bytes) || ciphertext || tag (16 bytes)`** (kiểm tra tối thiểu `28 bytes` tại `0x10192dc40: cmp w8, #0x1c`). Bản ghi trên cloud gắn tiền tố `|e1|` với AAD = **`UTF8(uid + "/" + collection + "|e1|" + pathId)`**.
- **DTO & Đường dẫn Collections Firestore (`data.remote` & `FirestoreBridgeImpl` @ `0x10002f090..0x10002f10c`)**:
  - Đường dẫn thực thể: **`users/{uid}/{collection}/{pathId}`** (chuỗi `"users"` được nhúng dạng Swift Small String `0x7573657273`).
  - DTOs: `AcquaintanceDoc`, `CategoryDoc`, `ChecklistItemDoc`, `FamilyMemberDoc`, `FamilyRelationDoc`, `FamilyTreeDoc`, `FamilySelfDoc`, `PrayerDoc` (chứa `id`, `updatedAt`, `deleted`, `v`).
  - Tập collection đồng bộ: `events`, `dayNotes`, `categories`, `checklistItems`, `prayers`, `acquaintances`, `todos`, `familyTrees`, `familyMembers`, `familyRelations`, `familySelf`, `familyFields`, `profile`, `themes`, `settings`, `pinnedHolidays`.
- **Định dạng nhị phân tệp `.lunayabackup` (`BackupService` @ `0x10190c6c0..0x10190f070` & hằng số `0x103ebee30`)**:
  - **Hằng số `BackupService.Companion` (`0x103ebee30`)**: PBKDF2-HMAC-SHA256 (`kCCPRFHmacAlgSHA256 = 3`, `keyLen = 32` @ `0x1029c491c..0x1029c4944`) mặc định **`600.000` vòng**; miền chấp nhận khi đọc **`1 .. 5.000.000` vòng** (`0x10190ecfc`); kích thước tệp tối đa **`16 MiB` (`16.777.216` bytes = `0x1000000`, vượt ngưỡng trả `TooLarge`)**; độ dài `salt` = **`16 bytes`**.
  - **Header nhị phân 29 bytes**: `[0..7]` ASCII `"LUNAYABK"` (8B) · `[8]` version `0x01` (1B; `> 1` trả `NewerVersion`, `< 1` trả `Damaged`) · `[9..12]` Big-Endian `uint32` `iterations` (4B) · `[13..28]` random `salt` (16B) · `[29..end]` gói `AES-GCM(nonce[12] || ciphertext || tag[16])` bọc dữ liệu ZIP (`StoredZip` gồm `format`, `tables`, `createdAt`) với **AAD = toàn bộ 29 bytes header `[0..28]`**.
- **State Enums & Result Types**:
  - `EncryptionState`: `SIGNED_OUT`, `NEEDS_CODE`, `KEY_MISSING`, `ENABLED`, `ALREADY_ENCRYPTED`, `IN_PROGRESS`, `BAD_FORMAT`, `WRONG_CODE`.
  - `KeyDocRead`: `Found`, `Absent`, `Failed`.
  - `CloudSyncResult`: `Synced(pulled=, pushed=)`, `SignedOut`, `Failed`.
  - `MergePlan(applyLocally=, pushToRemote=, newCursor=)`, `NoteMergePlan`, `ProfileConflict(local=, remote=, remoteUpdatedAt=, mismatch=)`.
  - `BackupFileOpened`: `Ok`, `WrongPassword`, `Damaged`, `NewerVersion`, `TooLarge`.
  - `BackupRead`: `Ok`, `WrongPassword`, `Damaged`, `NewerVersion`.

## Open Questions

- **Đã xác thực 100% ở mức mã máy `arm64` (`xcrun objdump`)**: Đã giải mã đầy đủ đường dẫn Firestore (`users/{uid}/keys/dek` và `users/{uid}/{collection}/{pathId}`), tham số `HKDF-SHA256` / `AES-GCM` (`12B nonce + 16B tag`, AAD của `KeyDoc` và bản ghi `|e1|`), số vòng `PBKDF2-HMAC-SHA256` (`600.000`, miền hợp lệ `1..5.000.000`), trần `16 MiB` và cấu trúc 29-byte header của `.lunayabackup`.
- **Điểm chỉ tồn tại phía Server**: Quy tắc phân quyền Firestore Security Rules trên Firebase project thực tế và hạn mức quota ghi/đọc phía server.

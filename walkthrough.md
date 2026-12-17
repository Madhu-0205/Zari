# Security Summary

A full top-to-bottom review of StyleSaathi's codebase, Firebase Firestore backend, privacy controls, Android manifest, backup rules, external intents, and local storage lifecycle was completed and verified.

### Issues Resolved

1. **Email PII Removed from Error Diagnostics (`app/src/main/java/com/example/core/FirestoreErrorHandler.kt`)**
   - Removed `currentUser?.email` and `provider.email` from `handleFirestoreError`, leaving only non-PII technical metadata (`userId`, `emailVerified`, `tenantId`, `providerId`).
   - Restricted full diagnostic JSON logging to `BuildConfig.DEBUG` builds; release builds emit only the operation type and exception class name.

2. **Network Transport & Cloud Backup Hardening (`AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml`)**
   - Added `android:usesCleartextTraffic="false"` to `<application>` in `AndroidManifest.xml` so Android 7.0+ (`minSdk = 24`) blocks unencrypted HTTP requests.
   - Configured `backup_rules.xml` and `data_extraction_rules.xml` to exclude `sharedpref` (App Check stores and tokens) and `file/datastore/` (local consent and mode flags) from cloud backup and device-to-device transfer.

3. **Firestore Rules & Client Payload Parity (`firestore.rules`, `Models.kt`, `WardrobeDataSource.kt`)**
   - Added `isValidId(userId)` enforcement to all `allow list` rules (`users`, `garments`, `outfits`, `planner`, `wishlist`, `feedback`) in `firestore.rules` and deployed the updated rules.
   - Added `toUpdateMap()` helpers for `SavedOutfit`, `PlannerEntry`, and `WishlistEntry`, plus `sanitizeFirestoreDocId()` and `isValidFirestoreId()` in `Models.kt`, ensuring partial updates enforce non-blank required strings, numeric bounds (`wearCount` in `0..100_000`, prices in `0..10_000_000`), and trimmed string limits matching `firestore.rules`.

4. **Guest-to-Google Migration Integrity & Cancellation Safety (`ProfileYouScreen.kt`, `AppNavigation.kt`, `WardrobeDataSource.kt`)**
   - Moved `onMigrateGuestToGoogle()` into `onAuthSuccess` in `ProfileYouScreen.kt` and added `onAuthCancelled` feedback so cancelling or dismissing Google Sign-In never arms a pending migration.
   - Updated `FirestoreWardrobeDataSource.migrateGuestSnapshot` to remap guest garment IDs and outfit IDs to newly created Firestore document IDs, include guest `planner` records alongside `profile`, `garments`, `outfits`, and `wishlist`, and propagate write failures so `GuestWardrobeDataSource.clearAfterMigration()` only clears local guest data after confirmed cloud persistence.

5. **External URL & Image URI Validation (`SecurityUtils.kt`, `ProductDetailScreen.kt`, `EditorialComponents.kt`)**
   - Added `isSafeExternalHttpsUrl` validation in `ProductDetailScreen.kt` before launching `Intent.ACTION_VIEW` for external affiliate offers, blocking `http://`, `javascript:`, `intent://`, `file://`, and malformed URIs.
   - Added `isAllowedGarmentImageUri` validation in `GarmentVisualThumbnail` (`EditorialComponents.kt`), restricting `file://` URIs to the canonical `filesDir/wardrobe/` directory and permitting only `content://` (with authority) or `https://` (with host).

6. **Defense-in-Depth AI Photo Consent Enforcement (`MainViewModel.kt`)**
   - Enforced `preferences.value.aiPhotoConsent` inside `MainViewModel.analyzeGarmentBitmap` before calling `StyleSaathiAiService`, transitioning to `RecognitionUiState.Failed` if consent is disabled.

7. **Complete Data Export, Binder-Safe Sharing & Full Account Deletion Cleanup (`WardrobeDataSource.kt`, `ProfileYouScreen.kt`, `UserPreferencesStore.kt`, `AddGarmentScreen.kt`, `file_paths.xml`)**
   - Upgraded `exportUserDataJson` (both Firestore and Guest modes) to export `profile`, `garments`, `outfits`, `planner`, `wishlist`, and `feedback` (with ISO-8601 UTC timestamp formatting).
   - Replaced raw `Intent.EXTRA_TEXT` JSON sharing with `writeExportJsonToCacheFile` (`FileProvider` `cacheDir/exports/` URI via `Intent.EXTRA_STREAM` and `FLAG_GRANT_READ_URI_PERMISSION`) to prevent `TransactionTooLargeException` on large wardrobes.
   - Updated `deleteAllUserData` and `deleteAccountData` to wipe `filesDir/wardrobe`, `cacheDir/captures`, `cacheDir/exports`, and `UserPreferencesStore` (`clearAll()`), delete temporary camera capture files immediately after compression in `AddGarmentScreen.kt`, and remove orphaned internal image files on `deleteGarment`.
   - Surfaced explicit error banners in `MainViewModel` for outfit, planner, wishlist, and batch wardrobe mutations.

### Safeguards Verified

- **Authentication**: Uses Jetpack `CredentialManager` (`GetSignInWithGoogleOption` and `GetGoogleIdOption`) with `GetCredentialCancellationException` handling and `NonCancellable` sign-out; zero anonymous or password-based authentication flows exist.
- **Firebase AI Logic & App Check**: Uses `Firebase.ai(appCheck = Firebase.appCheck)` with `RecaptchaAppCheckProviderFactory` (release) / `DebugAppCheckProviderFactory` (debug) initialized in `MainActivity.onCreate` prior to `setContent`. No hardcoded API keys or `.env` `GEMINI_API_KEY` credentials are present.
- **Permissions & Play Policy Compliance**: Requests only `INTERNET`, `ACCESS_NETWORK_STATE`, and optional `CAMERA` (`required="false"`), uses the zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), requests runtime `CAMERA` permission properly, and contains no `WebView` or dynamic code loading.

---

## PoC Verification

Every resolved issue is verified by reproducible code traces and automated checks covering unit tests, Robolectric UI/security tests, and local Firestore Security Rules emulator assertions.

### 1. Email PII Stripped from Firestore Error Logs
- **Scenario**: A Firestore operation fails while a Google user is signed in.
- **Trace**: `FirestoreWardrobeDataSource` invokes `handleFirestoreError(exception, operationType, path)` (`FirestoreErrorHandler.kt:21-65`). `providerInfoList` (`lines 36-40`) records only `providerId`, and `authInfoJson` (`lines 42-47`) records only `userId`, `emailVerified`, `tenantId`, and `providerInfo`. `Log.e` emits full JSON only when `BuildConfig.DEBUG` is true (`lines 56-62`).

### 2. Cleartext Network & Cloud Backup Exclusions
- **Scenario**: App runs on Android 7.0+ (`minSdk = 24`) with Auto Backup enabled.
- **Trace**: `AndroidManifest.xml:21` sets `android:usesCleartextTraffic="false"`, blocking plain HTTP traffic at the platform network layer. `backup_rules.xml:8-11` and `data_extraction_rules.xml:6-14` explicitly exclude `sharedpref` and `file/datastore/` from cloud backup and device transfer.

### 3. Firestore Rules & Client Payload Parity
- **Scenario**: Invalid document IDs, empty required fields, out-of-range prices/wear counts, or unauthorized reads/writes are attempted.
- **Trace**:
  - `firestore.rules:138-334` requires `isOwner(userId) && isValidId(userId)` on both `get` and `list`, and `isValid*` helpers validate lengths, types, enum allowlists, and numeric bounds.
  - `Models.kt:144-365` normalizes and clamps `Garment`, `SavedOutfit`, `PlannerEntry`, `WishlistEntry`, and `RecommendationFeedback` on both create and update paths.
- **Automated Verification**:
  - `FIRESTORE_EMULATOR_HOST=127.0.0.1:8085 node --test firestore.test.js` passed **5 / 5** test cases against `cloud-firestore-emulator-v1.22.0.jar`, verifying unauthenticated denial, cross-user isolation, `@DocumentId` field rejection, future timestamp rejection, blank category rejection, negative wear count / oversized price rejection, invalid enum rejection, immutable feedback enforcement, and invalid UID rejection on `list`.
  - `SecurityAndBackendAuditTest.Firestore payload maps enforce schema parity, non-blank defaults, and numeric bounds` passed under Robolectric.

### 4. Guest-to-Google Migration & Cancellation Race
- **Scenario**: Guest user has created garments, outfits referencing those garments, planner entries, and wishlist alerts, then clicks Sign In and either cancels or completes authentication.
- **Trace**:
  - In `ProfileYouScreen.kt:277-293`, `onMigrateGuestToGoogle()` is called strictly inside `onAuthSuccess`. Cancelling Google Sign-In triggers `onAuthCancelled` without setting `pendingGuestMigration`.
  - On auth success, `AppNavigation.kt:190-198` executes `migrateGuestSnapshot` (`WardrobeDataSource.kt:717-769`), mapping guest garment IDs to newly created Firestore IDs, mapping outfit IDs, migrating `outfits`, `planner`, and `wishlist` with `.getOrThrow()`, and clearing guest state only inside `.onSuccess`.

### 5. External Affiliate URL & Garment Image URI Validation
- **Scenario**: An offer contains a `javascript:`, `http://`, or `file://` URI, or a `Garment.imageUri` attempts path traversal (`../`) outside `filesDir/wardrobe/`.
- **Trace**:
  - `ProductDetailScreen.kt:365-374` checks `isSafeExternalHttpsUrl(offer.affiliateUrl)` (`SecurityUtils.kt:8-13`) and rejects non-HTTPS or whitespace-containing URLs with a user banner before calling `startActivity`.
  - `EditorialComponents.kt:400-412` filters `garment.imageUri` through `isAllowedGarmentImageUri(it, context.filesDir)` (`SecurityUtils.kt:15-33`), verifying canonical path confinement inside `filesDir/wardrobe/` for `file://` URIs.
- **Automated Verification**: `SecurityAndBackendAuditTest` URL and URI confinement test methods passed under Robolectric.

### 6. AI Photo Consent Enforcement, Complete Export, & Deletion Cleanup
- **Scenario**: User disables AI photo consent and attempts recognition; user exports a large wardrobe; user deletes account data.
- **Trace**:
  - `MainViewModel.analyzeGarmentBitmap` (`MainViewModel.kt:640-646`) checks `preferences.value.aiPhotoConsent` before calling `aiService`.
  - `ProfileYouScreen.kt:564-580` writes JSON to `cacheDir/exports/` via `writeExportJsonToCacheFile` (`SecurityUtils.kt:35-43`) and shares via `FileProvider` `Intent.EXTRA_STREAM`.
  - `MainViewModel.deleteAccountData` (`MainViewModel.kt:837-839`) invokes `deleteAllUserData` (wiping Firestore subcollections plus `filesDir/wardrobe`, `cacheDir/captures`, and `cacheDir/exports` via `cleanupAllLocalWardrobeFiles`) followed by `prefsStore.clearAll()`.
- **Automated Verification**: `SecurityAndBackendAuditTest` consent-gate, export, and account deletion cleanup tests passed under Robolectric (`./gradlew :app:testDebugUnitTest --console=plain`), alongside `compile_applet` and `lint_applet` succeeding with zero errors.

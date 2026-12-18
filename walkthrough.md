# Security Summary

A comprehensive backend, identity, AI, network, and device-privacy hardening audit of **Zari** was completed and verified across Firebase Security Rules, Google Sign-In verification, client repositories, prompt pipelines, network security configuration, and device storage hygiene.

### Issues Resolved

1. **Firestore Rules Hardening: Anonymous/Unverified Account Rejection, `imageUri` Allowlisting & Anti-Tamper Bounds (`firestore.rules`)**
   - Hardened `isSignedIn()` to reject anonymous auth providers (`sign_in_provider != 'anonymous'`) and require `email_verified == true` whenever an `email` claim is present on the token.
   - Added `isValidImageUri(uri)` to enforce strict scheme allowlisting (`https://`, `content://`, or internal `file:///data/...`, with no whitespace) on garment writes, blocking `javascript:`, `http://`, and arbitrary `file:///etc/...` payloads at the backend rule layer.
   - Added element-length validation (`<= 80` chars) in `isStringList` and monotonic `wearCount` enforcement (`incoming().wearCount >= existing().wearCount`) on `garments` and `outfits` updates to block wear-history rollback tampering.
   - Deployed the updated rules to the configured Firestore database.

2. **Google ID Token & Session Restoration Verification (`AuthHelper.kt`, `SecurityUtils.kt`, `WardrobeDataSource.kt`)**
   - Strengthened `validateGoogleIdTokenClaims()` to reject unverified Google email claims (`email_verified != true`), invalid `iat` timestamps, and premature `nbf` claims alongside `iss`, `aud`, `sub`, `exp`, and SHA-256 `nonce` checks.
   - Upgraded `validateRestoredSession()` to execute a forced token refresh (`user.getIdToken(true)`) + `user.reload()` (while gracefully preserving offline launches on `FirebaseNetworkException`) and immediately clear anonymous or revoked sessions.
   - Enforced `isValidFirestoreId()` checks across every remaining Firestore document path (`updateGarment`, `toggleGarmentFlags`, `deleteWishlistEntry`, `SavedOutfit.garmentIds`, `PlannerEntry.outfitId` / `garmentIds`) plus `sanitizeGarmentImageUri()` in `Models.kt` and `GuestWardrobeDataSource` to block path traversal and unsafe URIs.

3. **Network Security & Anti-MITM Configuration (`res/xml/network_security_config.xml`, `AndroidManifest.xml`)**
   - Added an explicit `network_security_config.xml` referenced via `android:networkSecurityConfig="@xml/network_security_config"`, enforcing `cleartextTrafficPermitted="false"` and trusting only system Certificate Authorities in release builds (blocking user-installed proxy CAs from intercepting encrypted traffic).

4. **Cloud Backup, Device Transfer & Local Photo/Cache Privacy (`backup_rules.xml`, `data_extraction_rules.xml`, `SecurityUtils.kt`, `AddGarmentScreen.kt`)**
   - Updated both `backup_rules.xml` and `data_extraction_rules.xml` (`<cloud-backup>` and `<device-transfer>`) to exclude `sharedpref`, `file/datastore/`, and `file/wardrobe/` so user wardrobe photographs, preferences, and session metadata never leak to backups or device transfers.
   - Updated `cleanupAllLocalWardrobeFiles()` to wipe `cacheDir/lookbook` alongside `filesDir/wardrobe`, `cacheDir/captures`, and `cacheDir/exports` on full data deletion.
   - Hardened `AddGarmentScreen` photo ingestion to dispose unsubmitted camera capture files on exit and avoid persisting raw external picker URIs if internal EXIF-stripping compression fails.

5. **Screen Privacy Lock (`UserPreferencesStore.kt`, `MainViewModel.kt`, `ProfileYouScreen.kt`, `AppNavigation.kt`)**
   - Added a user-controlled **Screen Privacy Lock** setting in Profile & Preferences that dynamically applies `WindowManager.LayoutParams.FLAG_SECURE` to the Activity window when enabled, preventing screenshots and hiding wardrobe previews in the Android app switcher.

6. **External URL SSRF/Phishing Protection (`SecurityUtils.kt`, `ProductDetailScreen.kt`)**
   - Tightened `isSafeExternalHttpsUrl()` to reject embedded `userInfo` (`https://user:pass@host`), `localhost`, `.local`/`.internal` domains, single-label hosts, IPv6 literals, and loopback/private/link-local IPv4 ranges (`127.0.0.0/8`, `10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`, `169.254.0.0/16`, `100.64.0.0/10`).

7. **AI Prompt-Injection Mitigation & Error Sanitization (`ZariAiService.kt`, `MainViewModel.kt`, `ProfileYouScreen.kt`, `AppNavigation.kt`)**
   - Added `sanitizeAiPromptInput()` to strip control characters and structured output spoofing directives (`OUTFIT_IDS:`, `MISSING_PIECES:`, `COMPARE_PRODUCT:`, `FOLLOW_UPS:`, `SYSTEM:`, `INSTRUCTIONS:`) and cap lengths across user prompts, profile fields, wardrobe attributes, chat history, and blouse customization inputs.
   - Added `safeUserErrorMessage()` across `MainViewModel`, `AuthHelper`, `ProfileYouScreen`, and `AppNavigation` so raw exception internals never leak into user-facing error banners in release builds, and aligned bespoke blouse field limits (`50` / `40` / `120`) with Firestore rules.

---

## PoC Verification

Every security and privacy safeguard is backed by code-level enforcement and automated test verification:

### 1. Firestore Rules Enforcement & Deployment
- **Scenario**: Anonymous sessions, unverified email accounts, `javascript:` / `http://` / `file:///etc/passwd` garment URIs, oversized list items, or `wearCount` rollback tampering attempt to read or write Firestore.
- **Automated Verification**:
  - `FIRESTORE_EMULATOR_HOST=127.0.0.1:8085 node --test firestore.test.js` passed **6 / 6** suites against the local Firestore emulator, proving denial for unauthenticated clients, anonymous sign-ins, unverified email claims, cross-user reads/writes, path traversal IDs, unsafe `imageUri` schemes, oversized list items, and `wearCount` rollback tampering.
  - Hardened `firestore.rules` was deployed via `DeployRules`.

### 2. Google ID Token & Session Validation
- **Scenario**: An attacker or tampered client presents a Google ID token with `email_verified: false`, missing `email_verified`, future `iat`/`nbf`, wrong `nonce`, or attempts an anonymous Firebase session.
- **Automated Verification**:
  - `SecurityAndBackendAuditTest.validateGoogleIdTokenClaims enforces issuer, audience, subject, expiry, and nonce binding` verified rejection of `email_verified=false`, missing `email_verified` alongside an `email` claim, future `iat`/`nbf`, bad `iss`/`aud`, missing `sub`, expired `exp`, and bad `nonce`.

### 3. Client URI/URL & ID Traversal Filtering
- **Scenario**: External affiliate links target `https://user:pass@ogaan.com`, `https://127.0.0.1`, `https://169.254.169.254`, or garment fields contain `javascript:alert(1)` or `../` IDs.
- **Automated Verification**:
  - `SecurityAndBackendAuditTest.external affiliate URL validation permits only clean public HTTPS URLs`, `garment image URI validation confines file URIs to internal wardrobe dir`, and `Firestore payload maps enforce schema parity, non-blank defaults, and numeric bounds` passed under Robolectric.

### 4. AI Prompt-Injection Sanitization, Cache Wipe & Screen Privacy Lock
- **Scenario**: Prompt text contains injected `SYSTEM:` / `OUTFIT_IDS:` directives or control bytes; user deletes account data; user toggles Screen Privacy Lock.
- **Automated Verification**:
  - `SecurityAndBackendAuditTest.sanitizeAiPromptInput strips directive injection and control chars while bounding length`, `JSON export includes full archive and deleteAccountData wipes local files and preferences`, `writeLookbookSpreadImageToCache renders FileProvider JPEG URI and rotates old shares`, and `privacyScreenShield preference persists across toggles` all passed inside `./gradlew :app:testDebugUnitTest --console=plain`, and `compile_applet` succeeded cleanly.

# GymTracker — Static Security Audit (OWASP MASVS-aligned)

- Repository: `C:\Users\alexn\Desktop\APPS/gymapp`
- Branch / revision: `main` @ `166334c` ("Add sync recovery runner, steps math and onboarding validation (3.11.0-beta.8)") for the audit itself; fixes were applied on top in `3.11.0-beta.9` (versionCode 52) — see §7.
- Version audited: `3.11.0-beta.8` (versionCode 51), `minSdk 26`, `targetSdk 36`, applicationId `com.luisnzx.gymtracker`
- Scope: static review of manifest, resources, Kotlin sources, Gradle build config, Firestore rules, and git history. No runtime, emulator, or deployed-environment testing was performed.
- Status: audit complete. All five findings were fixed in `3.11.0-beta.9` (code + rules + CI). `firebase deploy` was intentionally NOT run; rules still need a deploy and a Rules Playground pass before production.

## 1. Method and tooling

Tools actually available/used:

- `git` (tracked-file grep, history `-S` searches, deleted-file inventory)
- Shell `grep`/`find` over `app/src/main_minimal/java`, `app/src/main/res`, `firestore.rules`, `app/build.gradle.kts`
- Manual MASVS-style review (storage, crypto, network, communication, authentication, code quality)

Tools **missing / not run** (report as gaps, not as clean results):

| Tool | Status | Consequence |
|---|---|---|
| `gitleaks` | not installed | Secret scanning done with targeted `git grep` + `git log -S` instead |
| `semgrep` | not installed | No semantic/taint rules; manual review only |
| `trivy` | not installed | No dependency/FS vulnerability scan; dependency review is version-based only |
| `aapt2`/`apkanalyzer` | not used | Manifest/permissions read from source, not from a built APK |

Skills: `hermes skills install` failed for `Priyanshu845438/security-agent-skills` and `semgrep/skills`, so those two were skipped. Shallow clones were fetched and used instead: `mobile-app-security`, `r8-analyzer`, `android-permissions-security` (under `/tmp/skills`). The `android-permissions-security` guidance about revoking URI grants/PendingIntent sender identity is modern (API 26+ `revokeUriPermission`, never authenticate senders via `getCreatorPackage()`); this app uses neither pattern, so no legacy advice was applied.

## 2. Findings summary

| # | Severity | Finding | Location |
|---|---|---|---|
| 1 | Medium | Firestore rules have no `users/{uid}/routines` rule, but `SyncManager` writes routines there — writes are denied, so routine sync silently fails (rule drift) | `firestore.rules` (no match) vs `SyncManager.kt:150` |
| 2 | Low | Shared report PNGs are written to app cache and never deleted; PII (workout summary) persists until the system clears cache | `ReportRenderer.kt:198-214` |
| 3 | Low | WebView security settings only disable JS; file/content access and mixed content are not explicitly set (defaults differ on API 26–29), and it loads a remote image from a third-party host | `ExerciseVideoOverlay.kt:178-181` |
| 4 | Low | Backup/data-extraction rules include `root path="."` (entire app data) while `allowBackup="false"` makes them inert today; fragile if the flag is ever changed | `backup_rules.xml:6`, `data_extraction_rules.xml:7,15` |
| 5 | Low | Firestore profile rules accept client-supplied `email`/`provider` and `updatedAt` without binding them to the authenticated token | `firestore.rules` (`validBase`) |
| 6 | Info | Dependency set contains older/unmaintained artifacts; no `androidx.security:security-crypto`/`EncryptedSharedPreferences` (good). No CVE/OSV scan was possible (tool missing) | `app/build.gradle.kts:130-194` |
| 7 | Info | Positive/negative hardening inventory: no secrets/keystores tracked, no `Log.*` calls, release refuses debug-key fallback, minify/shrink on | see §5 |

No Critical findings. No evidence of exposed keys, exported components beyond the launcher/protected alias, cleartext traffic, or URI-path traversal in the voice archive extractor.

## 3. Detailed findings

### 3.1 Medium — Firestore rules do not cover the routines subcollection (fail-closed drift)

- `firestore.rules` defines `match /users/{uid}` with nested `match /sets/{setId}` only. There is no `match /users/{uid}/routines/{routineId}` (verified: `grep -n routines firestore.rules` → no match).
- `SyncManager.kt:150` writes routines: `db.collection("users").document(uid).collection("routines")` and commits a batched write.
- Effect: Firestore denies the write by default (default deny). Routine edits survive locally but never reach other devices; the UI already surfaces `routineSyncError` (`HomeScreen.kt` `persistRoutines`), so this is a correctness/availability issue rather than data exposure. It also indicates the rules and the client have drifted.
- Impact: silent sync loss for custom routines; if someone later "fixes" it with a broad rule (`allow write: if request.auth != null`), the risk jumps sharply.
- Fix (recommended, needs your approval): add a tight rule, e.g.
  ```
  match /users/{uid}/routines/{routineId} {
    allow read, delete: if signedIn() && request.auth.uid == uid;
    allow create, update: if signedIn() && request.auth.uid == uid
      && request.resource.data.keys().hasOnly(['name','exercises','updatedAt'])
      && request.resource.data.name is string && request.resource.data.name.size() > 0 && request.resource.data.name.size() <= 120
      && request.resource.data.exercises is list
      && request.resource.data.exercises.size() <= 100
      && request.resource.data.exercises.all(f hasOnly ['string'] && f.size() <= 120)
      && request.resource.data.updatedAt is int && request.resource.data.updatedAt > 0;
  }
  ```
  Alternatively remove routine syncing if cross-device routines are not required. Also confirm the rules file is the one deployed (`firebase.json` points to `firestore.rules`; no deploy was run for this audit).

### 3.2 Low — Report images cached and never deleted

- `ReportRenderer.kt:198-214`: `share()` writes `${cacheDir}/reports/<timestamp>-report.png`, grants `FLAG_GRANT_READ_URI_PERMISSION` to the chooser target, and does not delete the file. `saveToGallery()` (line ~175) writes to MediaStore Pictures/GymTracker only on explicit user action.
- Impact: each shared summary leaves a PNG containing workout volume/selection data in app cache until the OS clears it. Cache is app-private, so the exposure is other apps on the device (no, cache is not readable by other apps) and any backup/backup-like extraction if backup were enabled — currently `allowBackup="false"` — plus residual data on a rooted/shared device.
- Fix: delete the temp file after the share activity/result (e.g., `registerActivityResult`/onDone cleanup or `file.delete()` in a `finally` after the chooser is used), or use a `FileProvider` grant with an immediate cleanup; keep `cachePath` scoped to `reports/` (already the case in `file_paths.xml`).

### 3.3 Low — WebView hardening incomplete

- `ExerciseVideoOverlay.kt:178-181`: `javaScriptEnabled = false` (good), `mediaPlaybackRequiresUserGesture = false`, plain `WebViewClient`, `loadDataWithBaseURL(null, html, ...)` with an `<img src="$url">`.
- Gaps: `allowFileAccess`, `allowContentAccess`, `allowFileAccessFromFileURLs`, `allowUniversalAccessFromFileURLs`, and `mixedContentMode` are not set. On API 26–29 the WebView defaults allow file access, which is unnecessary here. The URL is a constant `https://kiebak3r.github.io/exercise-tutorials/media/$slug.gif` (`ExerciseVideos.kt:9`), so there is no current injection path, but a compromised/repointed host would load arbitrary remote imagery into the app UI.
- Impact: Low. No JS interface, no JS execution, no file access from the page in practice; main risk is remote content trust and older-OS defaults.
- Fix: explicitly set `allowFileAccess = false`, `allowContentAccess = false`, `mixedContentMode = MIXED_CONTENT_NEVER_ALLOW`, and keep JS off; prefer bundling animations as assets/rove or restricting image loads to the known host via a `WebViewClient.shouldInterceptRequest` allowlist. Reload this if the URL ever becomes user/remote-config driven (then HTML-encode and validate the scheme/host).

### 3.4 Low — Backup rules are broader than the (currently disabled) backup flag

- `AndroidManifest.xml:17` sets `android:allowBackup="false"`. `backup_rules.xml:4-6` and `data_extraction_rules.xml:5-7,13-15` include `database`, `sharedpref`, `file` and `root path="."` (everything except `cache`/`code_cache`).
- Impact: today backup/device-transfer is disabled, so the broad includes are inert. They are a landmine: flipping `allowBackup` to true (or a future refactor) would upload Room databases, prefs, and report files to Google/cloud and to another device.
- Fix: keep `allowBackup="false"` and either delete the rules files or narrow them to exclude sensitive domains/paths; if cloud backup is ever required, exclude `sharedpref`/databases or encrypt them, and re-test device transfer.

### 3.5 Low — Profile rules do not bind identity fields to the token

- `firestore.rules` `validBase` requires `email` (string, ≤254) and `provider` in `['email','google']` but does not compare them with `request.auth.token`; `updatedAt` is any int `> 0`.
- Impact: a signed-in user can write another user's email/provider string into their own profile (display/metadata spoofing), and can choose `updatedAt` values that influence client-side pull/push ordering (LWW). This is not an auth bypass: all writes remain `request.auth.uid == uid`, and health fields still require consent (`validConsent`/`validHealth`).
- Fix: on create/update, require `request.resource.data.email == request.auth.token.email` (when present) and `provider` to match the sign-in provider — the stored value is `'google'` while the token claim is `'google.com'`, and the stored value is `'email'` while the token claim is `'password'` (or `'email'`) — and use `request.time`/a server-validated timestamp instead of a client int, or at minimum reject `updatedAt` moves that contradict `resource.data.updatedAt` on updates.

### 3.6 Info — Dependencies and the missing crypto library

- `app/build.gradle.kts:130-194`: core-ktx 1.12.0, activity-compose 1.8.2, Compose BOM 2024.02.00, lottie-compose 6.2.0, OkHttp 4.12.0, vosk-android 0.3.75, Firebase BOM 32.7.0, credentials 1.3.0 (+ play-services-auth), googleid 1.1.1, Health Connect client 1.1.0.
- `androidx.security:security-crypto` / `EncryptedSharedPreferences` are **not** used (verified: no matches in Gradle or sources). That is the right call today: `EncryptedSharedPreferences` is deprecated in favor of DataStore + Tink or Android Keystore-backed encryption. If token/PII storage is added later, prefer DataStore with Keystore-wrapped keys or Jetpack Security only after re-evaluating its maintenance status, and never store Firebase refresh tokens in plain prefs.
- Maintenance: vosk-android 0.3.75 is old (2021) and unmaintained; the rest are older but not confirmed vulnerable. No OSV/Trivy/GitHub Advisory scan was possible (tools absent). Recommended: add `osv-scanner`/Dependabot and upgrade in a dedicated branch; re-check Health Connect and Credentials versions against current docs.
- Note: `HttpURLConnection` is used for the Vosk model download (`VoiceStt.kt:32`, `https://alphacephei.com/...`) with default TLS; no certificate pinning, which is acceptable for a model blob but worth a note if the app handles other sensitive URLs.

## 4. What was checked and is clean (evidence)

- **Secrets**: `git grep` for `AIza...`, `sk_live_...`, `BEGIN ... PRIVATE KEY`, `password = "..."`, `client_secret` over tracked files (excluding binaries) → no matches. History `-S` searches for `AIza`, `BEGIN PRIVATE KEY`, `client_secret` → no added secret lines; no deleted `.jks`/`.keystore`/`google-services.json`/`serviceAccount`/`.env` files in history. No keystore, `google-services.json`, or `local.properties` is tracked (`git ls-files`).
- **Manifest** (`AndroidManifest.xml`): `allowBackup="false"` (17); no `android:debuggable` in release (default false); no `usesCleartextTraffic` (blocked by default for targetSdk 28+); only `exported="true"` on the launcher activity (26) and the `VIEW_PERMISSION_USAGE` alias which is protected by `android:permission="android.permission.START_VIEW_PERMISSION_USAGE"` (45-47); `RestTimerService` and `FileProvider` are `exported="false"` (56, 66). FileProvider paths are narrow: `cache-path`/`files-path` under `reports/` only (`file_paths.xml`).
- **Permissions**: INTERNET, RECORD_AUDIO, POST_NOTIFICATIONS, FOREGROUND_SERVICE, FOREGROUND_SERVICE_SPECIAL_USE, and the Health Connect `android.permission.health.READ_STEPS`; `<queries>` only for the Health Connect package. No storage/contact/location/SMS permissions.
- **Logging**: zero `Log.d/i/w/e` calls in `main_minimal/java`; no user data in logs.
- **Voice input**: `ArchiveExtractor` validates zip entries (no absolute paths, drive letters, `..`/`.` segments, canonical containment) and caps entries/file/total/download sizes while streaming (`ArchiveExtractor.kt`); `UnsafeArchiveException` is documented and callers must not fall back to unverified downloads. This is a strong implementation.
- **Release build**: `isMinifyEnabled`/`isShrinkResources` true (67-68), ProGuard/R8 rules file wired, and a `doFirst` guard throws if no upload key is configured instead of falling back to a debug key (84-85). Signing material comes from env vars/`build/no-upload.keystore` (not committed).
- **Sync/auth**: `SyncManager.isAvailable()` requires a current Firebase user; rules require `request.auth`; `SyncRunner`/`SyncState` handle timeouts and always clear `isSyncing`. No token logging or custom token storage found.

## 5. Recommendations (prioritized, not applied)

1. **Decide the routines sync intent and align rules** (Medium). Either add the narrow `users/{uid}/routines` rule above or remove routine syncing; then deploy rules and verify with the emulator/emulator-free rules test harness. Do not broaden to `request.auth != null`.
2. **Clean up report temp files** (Low). Delete the cached PNG after the share completes; keep the FileProvider path narrow.
3. **Harden the WebView explicitly** (Low). Set file/content access false and mixed content to never allow; consider bundling animations or allowlisting the image host.
4. **Tighten backup rules or remove them** (Low). Keep `allowBackup="false"`; narrow or delete the include-everything rules to avoid a future data-export mistake.
5. **Bind `email`/`provider` to auth token claims and stop trusting client `updatedAt`** (Low) in `firestore.rules`.
6. **Add automated scanning to CI** (Info): gitleaks (or `git secrets`), Semgrep with `kotlin`/`android` rules, Trivy/OSV for dependencies and FS, and a Firestore rules test suite; run `./gradlew` release build to validate R8 with the real rules.
7. **Upgrade/unmaintained deps** (Info): start with vosk-android 0.3.75 and the Compose/Firebase/Health Connect lines; schedule, don't mix with security fixes.
8. **If storage grows**: consider SQLCipher/Keystore-backed encryption for local Room data only if the threat model includes rooted/shared devices; otherwise document that device sandbox + `allowBackup=false` + FBE is the control.

## 6. Untested / remaining verification

- Runtime behavior on API 26–29 (WebView defaults), API 34+ (permission rationale alias), and Health Connect permission flows were not exercised (no emulator/device checks per instructions).
- The deployed Firestore rules were not verified against the repo file; `firebase deploy` was not run.
- No release APK was inspected with `aapt2`/`apkanalyzer`; manifest findings are from source.
- Dependency CVE status was not retrieved (no Trivy/OSV/network scan).

## 7. Fixes applied in 3.11.0-beta.9 (versionCode 52)

| # | Finding | Fix | Verification |
|---|---|---|---|
| 1 | No `users/{uid}/routines` rule (Medium) | Added `match /users/{uid}/routines/{routineId}` with owner-only read/delete, create/update through a shared `validRoutine()` validator (name length caps, list size cap 1–100, first-element string/length check, immutable key set via `diff().affectedKeys()`), plus `updatedAtSane()` (int, > 0, ≤ year 2100). `SyncManager.deleteAccount()` now deletes the routines subcollection before the profile document, so account deletion leaves no orphaned routines. | `firestore.rules` compile-checked with the Firestore emulator (Firebase CLI 13.35.1, emulator 1.19.8); rules NOT deployed — see below |
| 2 | Shared PNG never deleted (Low) | New pure `ReportCleanup.isStaleReport/pruneStaleReports` (24 h retention, `.png` only) called at the start of `ReportRenderer.share()` before writing the new file. `saveToGallery()` (MediaStore) untouched. The in-flight file is never deleted before the chooser reads it. | `ReportCleanupTest` (6 tests: recent/old/boundary/prune filtering/missing dir/non-directory) |
| 3 | WebView hardening incomplete (Low) | `ExerciseVideoOverlay` now sets `javaScriptEnabled=false`, `allowFileAccess=false`, `allowContentAccess=false`, `allowFileAccessFromFileURLs=false`, `allowUniversalAccessFromFileURLs=false`, `mixedContentMode=MIXED_CONTENT_NEVER_ALLOW`, and refuses to load a URL that is not `https://` (no http fallback). | Static review; no runtime/WebView test (no emulator per instructions) |
| 4 | Broad backup includes (Low) | `backup_rules.xml` and `data_extraction_rules.xml` no longer include `root path="."`; they only exclude `cache`, `code_cache`, `app_webview`, `file/reports`, `file/tmp`. `android:allowBackup="false"` remains in the manifest. | Static review |
| 5 | `email`/`provider`/`updatedAt` not bound to token (Low) | `validBase` now requires `email == request.auth.token.email`, `provider` to match `firebase.sign_in_provider` — stored `'google'` maps to token `'google.com'`, stored `'email'` maps to token `'password'` (the `'email'` claim entry was removed) — and `updatedAt` to a sane int instead of trusting any positive int. Health fields still require `healthConsentAt > 0`; the app has no anonymous sign-in, so a missing email claim is rejected rather than treated as "any email". | `firestore.rules` parse check; emulator compile; needs Rules Playground/deploy. Fixed the original `'google'` literal (would have rejected every Google user) in commit `37384cb` follow-up. |
| 6 | No CI scanning (Info) | New `.github/workflows/security.yml`: `permissions: contents: read`, `pull_request` (never `pull_request_target`), `persist-credentials: false`, gitleaks (SHA-pinned), Trivy fs `HIGH,CRITICAL` with `ignore-unfixed` (SHA-pinned v0.36.0, not `latest`), Semgrep 1.95.0 with `p/default`, `p/kotlin`, `p/yaml` and `--error`. Every action is pinned to a full 40-char SHA resolved via the GitHub API. | YAML written; workflow not run (no Actions execution here) |

### Deploy and validation steps (not run)

```
firebase deploy --only firestore
```

Rules Playground cases to run before deploying: (a) owner create/update of a routine with valid fields → allowed; (b) owner write with an unknown extra field or `exercises: []` → denied; (c) user A writing `users/B/routines/x` → denied; (d) profile update with `email` not equal to the token email → denied; (e) profile update with `updatedAt` as a string → denied; (f) owner delete of `sets/{id}` → allowed.

### Remaining risks / notes

- Rules were not deployed, so production still lacks the `routines` rule until the deploy above is run.
- Rules compile check: `firebase emulators:exec --only firestore --project demo-gymtracker` (Firebase CLI 13.35.1, Firestore emulator 1.19.8) started and loaded the rules successfully, which compiles them. No rule was exercised with a real authenticated request, and no deploy was run.
- Rules limitation: Firestore rules have no lambdas or list iteration, so `validRoutine()` enforces the 1–100 item cap and validates `exercises[0]` only; elements 1..n-1 are not individually type/length checked server-side. The client sends strings and the item cap bounds the payload; if full element validation is required, the client must sanitize before write or the routine schema needs a different shape.
- No emulator/device run: WebView API 26–29 defaults, Health Connect flows, and the share flow were not exercised.
- Dependency upgrades (vosk-android 0.3.75, Compose/Firebase BOMs, Health Connect client) remain deferred per instruction; Trivy in CI will surface any high/critical advisory on future runs.

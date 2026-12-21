# GymTracker — Play Store / real-client release checklist

Status legend: [ ] todo, [x] done, [?] needs your input, [!] blocker.

## Phase 0 — Freeze the product identity [?]
1. Confirm the final applicationId `com.luisnzx.gymtracker` is permanent (it is; do not change after first upload).
2. Decide publisher account: personal vs organisation (organisation may need D-U-N-S). [?]
3. Decide where the app is published: your account or a client's, and who owns the Play Console, Firebase, GitHub and signing key. [?]
4. Confirm target markets and supported languages (currently ES/EN only). [?]
5. Freeze the feature set for the first release; list anything that is post-launch.

## Phase 1 — Release engineering
1. Provide the upload keystore + passwords (or create a new key and plan migration from 3.2.1). [?]
2. Enable Play App Signing in Play Console; upload the AAB, let Google re-sign, and register the Play app-signing SHA-1/SHA-256 in Firebase for Google Sign-In. [?]
3. Release build now fails loudly if the upload key is missing (implemented). Build `bundleRelease` (AAB) and `assembleRelease` (APK for testers).
4. Keep R8/minify + resource shrinking on for release (implemented). Add keep rules if any library needs them; verify crashes/reflective lookups.
5. Inspect the AAB with bundletool: package, versionCode/versionName, min/target SDK, debuggable=false, ABIs, google-services client, assets.
6. Verify the signer with apksigner (upload certificate) and, after the first Play upload, the app-signing certificate.
7. Version policy: increment versionCode every upload; versionName per release; keep release notes.
8. Keep signing keys, local.properties and build outputs out of git; back up the keystore offline.

## Phase 2 — Legal and privacy gates
1. Host privacy.html, terms.html, delete-account.html and licenses.html on a public URL (Firebase Hosting or GitHub Pages) and verify they load without login. [ ] (currently the GitHub Pages URLs 404)
2. Align the in-app links and the store listing with the live URLs.
3. Review privacy.html against actual behavior: Firebase Auth/Firestore, optional health data, Android backup, no analytics/ads, retention, deletion, international transfers, children/16+ rule.
4. Add/confirm a "not medical advice" disclaimer and the 16+ / health-data handling text.
5. Account deletion: verify in-app and web deletion clears Firebase Auth user, Firestore documents/subcollections and local Room/prefs; fail closed on cloud errors; return to sign-in. Test with data in every table.
6. Legal review by a qualified lawyer/privacy professional before public launch (not legal advice here).

## Phase 3 — Store listing and declarations
1. Prepare: 512px icon, 1024x500 feature graphic, at least 2 phone screenshots (real device), optional tablet/screenshots, short description (≤80 chars), full description, release notes.
2. Provide English and Spanish listings (current draft is Spanish only). [?]
3. Fill Content Rating, target audience, ads declaration (none), data safety (see data-safety.md), government/news/apps category if applicable.
4. Add the app's support email/URL, privacy policy URL, and account deletion URL in the Console.
5. Pricing/availability, internal/closed testing tracks, and (for new personal accounts) any current Play closed-testing requirement — verify in Play Console.

## Phase 4 — Data safety and Firebase production
1. Map every data type and purpose (account, profile/health optional, workout sets/plans, device/backup) and whether it is collected/shared/encrypted/deletable.
2. Review firestore.rules for the release (deny-by-default, user scoping, validation, 16+ and health-consent rules); fix and deploy.
3. Firebase: OAuth consent screen published for Google Sign-In; release/upload/Play SHAs registered; no debug-only configuration; monitoring/crash reporting (add Crashlytics if wanted); Firestore usage/costs and indexes.
4. Decide on analytics/crash reporting and update the privacy policy/data safety to match (or keep none).
5. Backups/export: document how users can export data and how accounts are deleted; Android Auto Backup behavior if enabled.

## Phase 5 — Quality and real-device testing
1. Internal/closed track with the AAB (bundletool or Play), not just a debug APK.
2. Test: first-run onboarding (new account and reinstall), email and Google sign-in, plan/profile editing, logging sets, rest timer/foreground service on Android 14+, offline/online sync, permission denied/revoked, Health Connect, voice, backup/restore, upgrade from the previous released version, dark/light and all four designs, font scaling, tablet/small screens.
3. Accessibility: content descriptions, contrast (especially Mono), touch targets, scaling.
4. Performance: cold start, scroll/list performance, APK/AAB size and download size.
5. Fix issues, bump version, repeat; keep a test log.

## Phase 6 — Submission and post-launch
1. Submit to internal → closed → production (staged rollout), monitor review and crashes.
2. Prepare support: email/URL, response process, bug reporting, data/deletion requests.
3. Post-launch: monitor reviews/crashes, ship fixes with version bumps, keep the upload key and legal pages current, plan the next feature/design iteration.

## Current status
- [x] Core app features, offline data, Firebase sync, health consent, account deletion UI, EN/ES, four designs.
- [x] Release build fails loudly without an upload key; R8/minify enabled.
- [!] Upload keystore/passwords and Play Console ownership/inputs.
- [!] Live legal URLs (currently 404).
- [ ] Signed AAB, store assets, data safety, content rating, real-device tests, closed testing.
# GymTracker — Data Safety form mapping (draft)

Fill the Play Console Data Safety form to match this. Verify every line against the build and privacy policy before submission.

## How data is collected
- Account info: name, email, provider (Google/email), account ID — collected when the user signs up/logs in, stored on the device and in Firebase Auth/Firestore when sync is used.
- Health info (optional, explicit consent): weight, height, age — used for the plan/progress; stored locally and synced to Firestore only when the user consents and sync is on. Can be withdrawn/deleted.
- Workout data: routines, plans, sets/reps/weight, sessions, progress — stored locally and synced to Firestore when sync is on.
- Device/usage: no analytics or crash reporting currently; Android Auto Backup may back up app data to the user's Google account if enabled by the OS/settings.
- No ads, no data sale, no sharing with third parties except Firebase/Google services (authentication/database) and the OS backup.

## Disclosure questions (answers to confirm in Console)
- Do you collect data? Yes (account, app data, optional health).
- Is data encrypted in transit? Yes (HTTPS/Firebase).
- Can users request data deletion? Yes (in-app and web account deletion).
- Must users verify data deletion? Note the in-app/web flow.
- Is data shared with third parties? Only service processors (Google/Firebase) for the app's function; no ad/analytics partners.
- Build type/security: measures used (Firebase security rules, HTTPS), no sensitive data in logs (verify).

## Notes
- Health data is sensitive: declare it accurately and only if it is collected/sync; if it stays device-only, say so.
- If you add Crashlytics/analytics later, update this form and the privacy policy before release.
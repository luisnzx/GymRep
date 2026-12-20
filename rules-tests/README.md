# Firestore rules tests (GymTracker design/3.10)

Runs the real `../firestore.rules` against the Firestore emulator with the
Firebase Rules Unit Testing library. It covers the exact `SyncManager.pushProfile`
payload (including `onboardingCompleted`, `sex`, `activityLevel` and the
`Double` `weightKg`), the health-consent gate, the revocation payload and the
under-16 purge.

## Run

```bash
# 1. start the emulator (separate terminal)
firebase emulators:start --only firestore --project demo-gymtracker

# 2. run the suite
cd rules-tests
npm install
npm test
```

Optional overrides: `FIRESTORE_EMULATOR_HOST=127.0.0.1:8080`.

Expected `PERMISSION_DENIED` emulator logs are passes — they come from the
negative assertions (other-user writes, anonymous writes, consent 0 with health
fields, under-16 name-only edits, extra fields, wrong types).

The suite is not part of the Gradle build; it is a separate Node project so it
can be re-run whenever `firestore.rules` changes.
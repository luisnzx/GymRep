# Firestore rules tests (GymTracker design/3.10)

Runs the real `../firestore.rules` against the Firestore emulator with the
Firebase Rules Unit Testing library. It covers the exact `SyncManager.pushProfile`
payload (including `onboardingCompleted`, `sex`, `activityLevel` and the
`Double` `weightKg`), the health-consent gate, the revocation payload and the
under-16 purge.

## Run

One shot (starts the emulator, runs the suite, stops it):

```bash
firebase emulators:exec --only firestore --project demo-gymtracker "cd rules-tests && npm test"
```

Or split:

```bash
firebase emulators:start --only firestore --project demo-gymtracker   # terminal 1
cd rules-tests && npm install && npm test                             # terminal 2
```

Optional override: `FIRESTORE_EMULATOR_HOST=127.0.0.1:8080`.

The suite has 22 assertions/tests covering the full `pushProfile` create/update
payload, `onboardingCompleted`, consent-gated `sex`/`activityLevel`, the revoke
payload, the under-16 purge, and negatives (other user, anonymous, extra
fields, wrong types, age without consent).

Expected `PERMISSION_DENIED` emulator logs are passes — they come from the
negative assertions (other-user writes, anonymous writes, consent 0 with health
fields, under-16 name-only edits, extra fields, wrong types).

The suite is not part of the Gradle build; it is a separate Node project so it
can be re-run whenever `firestore.rules` changes.
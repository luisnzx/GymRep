/*
 * Firestore rules tests for GymTracker.
 *
 * These exercise the real SyncManager.pushProfile payload shape (including the
 * Double weightKg and the health/sex/activityLevel/onboardingCompleted keys),
 * the health-consent gate, the revocation payload and the under-16 purge.
 *
 * Run:
 *   firebase emulators:start --only firestore --project demo-gymtracker
 *   cd rules-tests && npm install && npm test
 *
 * Expected PERMISSION_DENIED emulator logs are passes for the negative tests.
 */
const fs = require('fs');
const path = require('path');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');
const { doc, setDoc, updateDoc, getDoc, deleteField } = require('firebase/firestore');

const RULES = fs.readFileSync(path.join(__dirname, '..', 'firestore.rules'), 'utf8');
const HOST = process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8080';
const PROJECT_ID = 'demo-gymtracker';

// Mirrors SyncManager.pushProfile(): always writes onboardingCompleted, always
// writes sex/activityLevel (possibly "") when consent is active, and writes
// weightKg as a Double (UserEntity.weightKg is a Double).
function baseProfile(over = {}) {
  return {
    name: 'Alex',
    email: 'alex@example.com',
    provider: 'google',
    phone: '',
    fitnessGoal: 'Build muscle',
    experienceLevel: 'intermediate',
    daysPerWeek: 3,
    sessionMinutes: 60,
    avatarUrl: '',
    useRoundsSystem: false,
    onboardingCompleted: true,
    updatedAt: 1760000000000,
    ...over,
  };
}

function profileWithHealth(over = {}) {
  return baseProfile({
    heightCm: 175,
    weightKg: 72.5, // Double, exactly as the client sends it
    age: 30,
    sex: 'male',
    activityLevel: 'moderate',
    healthConsentAt: 1750000000000,
    ...over,
  });
}

// SyncManager.revokeHealthConsent()/under-16 purge payload: every health key is
// deleted and consent is reset to 0, while the base profile is written back.
function revocationPayload(over = {}) {
  return {
    name: 'Alex',
    email: 'alex@example.com',
    provider: 'google',
    phone: '',
    fitnessGoal: 'Build muscle',
    experienceLevel: 'intermediate',
    daysPerWeek: 3,
    sessionMinutes: 60,
    avatarUrl: '',
    useRoundsSystem: false,
    onboardingCompleted: true,
    updatedAt: 1760000000001,
    healthConsentAt: 0,
    heightCm: deleteField(),
    weightKg: deleteField(),
    age: deleteField(),
    sex: deleteField(),
    activityLevel: deleteField(),
    ...over,
  };
}

let env;

async function seed(uid, data) {
  await env.withSecurityRulesDisabled(async (context) => {
    await setDoc(doc(context.firestore(), `users/${uid}`), data);
  });
}

async function clear() {
  await env.clearFirestore();
}

const tests = [];
function test(name, fn) {
  tests.push({ name, fn });
}

test('create: full pushProfile payload with health, sex, activityLevel and onboardingCompleted succeeds', async () => {
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(setDoc(doc(db, 'users/alice'), profileWithHealth()));
});

test('update: full pushProfile merge payload succeeds and can set onboardingCompleted=false', async () => {
  await seed('alice', profileWithHealth());
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), profileWithHealth({
    onboardingCompleted: false,
    weightKg: 73.25,
  })));
});

test('create: payload missing onboardingCompleted is denied (hasAll contract)', async () => {
  const db = env.authenticatedContext('alice').firestore();
  const { onboardingCompleted, ...withoutFlag } = profileWithHealth();
  await assertFails(setDoc(doc(db, 'users/alice'), withoutFlag));
});

test('update: adding sex with consent 0 is denied', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 0 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), { sex: 'male' }));
});

test('update: adding activityLevel with consent 0 is denied', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 0 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), { activityLevel: 'active' }));
});

test('update: sex/activityLevel with valid values and consent > 0 is allowed', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 1750000000000 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), {
    sex: 'female',
    activityLevel: 'active',
  }));
});

test('update: empty sex/activityLevel with consent > 0 is allowed (client writes "" when null)', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 1750000000000 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), { sex: '', activityLevel: '' }));
});

test('update: unknown sex enum is denied', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 1750000000000 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), { sex: 'enby' }));
});

test('update: unknown activityLevel enum is denied', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 1750000000000 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), { activityLevel: 'athlete' }));
});

test('update: weightKg as a Double with consent is allowed (regression: rules required int)', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 1750000000000 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), { weightKg: 72.5 }));
});

test('update: weightKg sent as a string is denied', async () => {
  await seed('alice', baseProfile({ healthConsentAt: 1750000000000 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), { weightKg: '72.5' }));
});

test('revoke: deleting all health fields and resetting consent to 0 is allowed', async () => {
  await seed('alice', profileWithHealth());
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), revocationPayload()));
});

test('revoke: partial revoke that leaves sex with consent 0 is denied', async () => {
  await seed('alice', profileWithHealth());
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), {
    healthConsentAt: 0,
    heightCm: deleteField(),
    weightKg: deleteField(),
    age: deleteField(),
  }));
});

test('under-16 purge: full health purge + consent 0 on a legacy under-16 doc is allowed', async () => {
  await seed('alice', baseProfile({
    age: 15,
    heightCm: 170,
    weightKg: 60,
    sex: 'male',
    activityLevel: 'light',
    healthConsentAt: 0,
  }));
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), revocationPayload()));
});

test('under-16: name-only update keeping age 15 is denied (tightened rule)', async () => {
  await seed('alice', baseProfile({
    age: 15,
    heightCm: 170,
    weightKg: 60,
    sex: 'male',
    activityLevel: 'light',
    healthConsentAt: 0,
  }));
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(updateDoc(doc(db, 'users/alice'), { name: 'Alex B.' }));
});

test('under-16: aging up to 16 with consent and health is allowed', async () => {
  await seed('alice', baseProfile({ age: 15, healthConsentAt: 0 }));
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(updateDoc(doc(db, 'users/alice'), profileWithHealth({ age: 18 })));
});

test('create: age 15 is denied, and age without consent is denied', async () => {
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(setDoc(doc(db, 'users/alice'), profileWithHealth({ age: 15 })));
  // age is health data: it cannot be stored without consent
  await assertFails(setDoc(doc(env.authenticatedContext('bob').firestore(), 'users/bob'), baseProfile({ age: 16, healthConsentAt: 0 })));
});

test('create: age 16 with consent and health is allowed', async () => {
  const db = env.authenticatedContext('alice').firestore();
  await assertSucceeds(setDoc(doc(db, 'users/alice'), profileWithHealth({ age: 16 })));
});

test('create/update: unexpected extra field is denied', async () => {
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(setDoc(doc(db, 'users/alice'), profileWithHealth({ isAdmin: true })));
  await seed('alice', profileWithHealth());
  await assertFails(updateDoc(doc(db, 'users/alice'), { isAdmin: true }));
});

test('create/update: wrong types and out-of-range values are denied', async () => {
  const db = env.authenticatedContext('alice').firestore();
  await assertFails(setDoc(doc(db, 'users/alice'), profileWithHealth({ name: 42 })));
  await assertFails(setDoc(doc(db, 'users/alice'), profileWithHealth({ daysPerWeek: 8 })));
  await assertFails(setDoc(doc(db, 'users/alice'), profileWithHealth({ updatedAt: 0 })));
  await assertFails(setDoc(doc(db, 'users/alice'), profileWithHealth({ heightCm: 999 })));
  await seed('alice', profileWithHealth());
  await assertFails(updateDoc(doc(db, 'users/alice'), { daysPerWeek: 8 }));
});

test('access: other user cannot write or read the profile; anonymous cannot write', async () => {
  await seed('alice', profileWithHealth());
  const bob = env.authenticatedContext('bob').firestore();
  const anon = env.unauthenticatedContext().firestore();
  await assertFails(updateDoc(doc(bob, 'users/alice'), { name: 'Bob' }));
  await assertFails(getDoc(doc(bob, 'users/alice')));
  await assertFails(setDoc(doc(anon, 'users/alice'), baseProfile()));
});

test('sets: valid set is allowed and syncId mismatch is denied', async () => {
  const db = env.authenticatedContext('alice').firestore();
  const set = {
    syncId: 'set-1',
    machineName: 'Press de banca',
    machineCategory: 'pecho',
    machineIcon: 'bench',
    weightKg: 80,
    reps: 10,
    setsCompleted: 3,
    repsPerSetCsv: '10,10,10',
    date: 1760000000000,
    roundNumber: 1,
    isPersonalRecord: false,
    updatedAt: 1760000000000,
  };
  await assertSucceeds(setDoc(doc(db, 'users/alice/sets/set-1'), set));
  await assertFails(setDoc(doc(db, 'users/alice/sets/other-id'), { ...set, syncId: 'set-1' }));
});

(async () => {
  env = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules: RULES, host: HOST.split(':')[0], port: Number(HOST.split(':')[1]) },
  });
  let failed = 0;
  try {
    for (const { name, fn } of tests) {
      await clear();
      try {
        await fn();
        console.log(`PASS ${name}`);
      } catch (e) {
        failed++;
        console.log(`FAIL ${name}\n     ${e.message}`);
      }
    }
  } finally {
    await env.cleanup();
  }
  console.log(`\n${tests.length - failed}/${tests.length} passed`);
  process.exit(failed === 0 ? 0 : 1);
})();
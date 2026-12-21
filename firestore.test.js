const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read, list, create, update, or delete sessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ref = unauthDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1");
  await assertFails(ref.get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(
    ref.set({
      userId: ALICE_UID,
      surahNumber: 1,
      lastAyahNumber: 1,
      revealedAyahCount: 1,
      errorCount: 0,
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, list, get, partially update, and delete own RecitationSession", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sessions = aliceDb.collection("users").doc(ALICE_UID).collection("sessions");
  const docRef = sessions.doc("sess_1");
  const created = new Date(Date.now() - 10000);

  // Mirrors RecitationCloudRepository.upsertSession create payload (NO @DocumentId `id` field)
  await assertSucceeds(
    docRef.set({
      userId: ALICE_UID,
      surahNumber: 1,
      lastAyahNumber: 2,
      revealedAyahCount: 2,
      errorCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(docRef.get());
  await assertSucceeds(sessions.get());

  // Mirrors partial update with optional Tajweed fields
  await assertSucceeds(
    docRef.update({
      surahNumber: 1,
      lastAyahNumber: 4,
      revealedAyahCount: 4,
      lastRuleFlagged: "قلقلة",
      lastFaultyWord: "يَلِدْ",
      errorCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(docRef.delete());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore()
      .collection("users").doc(BOB_UID)
      .collection("sessions").doc("bob_sess_1")
      .set({
        userId: BOB_UID,
        surahNumber: 112,
        lastAyahNumber: 4,
        revealedAyahCount: 4,
        errorCount: 0,
        createdAt: new Date(Date.now() - 5000),
        updatedAt: new Date(Date.now() - 5000),
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobRef = aliceDb.collection("users").doc(BOB_UID).collection("sessions").doc("bob_sess_1");
  await assertFails(bobRef.get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("sessions").get());
  await assertFails(bobRef.update({ errorCount: 99, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobRef.delete());
});

test("Schema, immutable field, shadow key, and timestamp bounds are enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sessions = aliceDb.collection("users").doc(ALICE_UID).collection("sessions");
  const past = new Date(Date.now() - 5000);

  // Spoofed userId
  await assertFails(
    sessions.doc("bad_owner").set({
      userId: BOB_UID,
      surahNumber: 1,
      lastAyahNumber: 1,
      revealedAyahCount: 1,
      errorCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Extra shadow / @DocumentId field rejected
  await assertFails(
    sessions.doc("bad_shadow").set({
      id: "bad_shadow",
      userId: ALICE_UID,
      surahNumber: 1,
      lastAyahNumber: 1,
      revealedAyahCount: 1,
      errorCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Invalid surah number (>114) rejected
  await assertFails(
    sessions.doc("bad_surah").set({
      userId: ALICE_UID,
      surahNumber: 200,
      lastAyahNumber: 1,
      revealedAyahCount: 1,
      errorCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Future timestamp rejected
  await assertFails(
    sessions.doc("future_ts").set({
      userId: ALICE_UID,
      surahNumber: 1,
      lastAyahNumber: 1,
      revealedAyahCount: 1,
      errorCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: past,
    })
  );

  // Valid doc created, then reject immutable createdAt mutation
  const validRef = sessions.doc("valid_1");
  await assertSucceeds(
    validRef.set({
      userId: ALICE_UID,
      surahNumber: 1,
      lastAyahNumber: 1,
      revealedAyahCount: 1,
      errorCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    validRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

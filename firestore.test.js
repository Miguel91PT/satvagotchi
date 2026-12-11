const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_sadhaka_123";
const BOB_UID = "bob_sadhaka_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    companionName: "Jyoti",
    includeMalePoints: false,
    includePurnimaAmavasya: false,
    onboardingCompleted: true,
    physicalVitality: 72,
    psychicVitality: 72,
    spiritualVitality: 72,
    orbitalRadius: 85,
    dayStartPhysical: 72,
    dayStartPsychic: 72,
    dayStartSpiritual: 72,
    dayStartOrbitalRadius: 85,
    dayStartSadhanas: 0,
    incarnationNumber: 1,
    daysLivedInCurrentLife: 1,
    closestRadiusInCurrentLife: 85,
    sadhanasInCurrentLife: 0,
    currentStreak: 0,
    lotusCrowns: 0,
    rebirthPending: false,
    muktiPending: false,
    lastActiveDayKey: "2026-12-11",
    samkalpaDone: false,
    waterHygieneDone: false,
    vyapakaSlots: [],
    fullBathDone: false,
    sentientFoodDone: false,
    fastingModeActive: false,
    morningSadhanaDone: false,
    eveningSadhanaDone: false,
    csdkConductDone: false,
    csdkSeminarDone: false,
    csdkDutyDone: false,
    csdkKiirtanaDone: false,
    weeklyDharmacakraWeekKey: "",
    dharmacakraToday: false,
    chimesEnabled: true,
    remindersEnabled: false,
    morningReminderHour: 5,
    morningReminderMinute: 30,
    eveningReminderHour: 18,
    eveningReminderMinute: 30,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPastLifePayload(uid, overrides = {}) {
  return {
    userId: uid,
    incarnationNumber: 1,
    companionName: "Jyoti",
    daysLived: 14,
    closestRadiusReached: 42,
    totalSadhanas: 24,
    outcome: "rebirth",
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
  };
}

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

test("Unauthenticated user cannot read or write profiles or pastLives", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("pastLives").get()
  );
});

test("Owner can create profile, update settings, and update daily practices (Kotlin parity)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Create initial profile matching Kotlin CompanionProfile.toCreateMap
  await assertSucceeds(userRef.set(validProfilePayload(ALICE_UID)));

  // Action 1: Settings update matching CompanionProfile.toSettingsUpdateMap
  await assertSucceeds(
    userRef.update({
      companionName: "Ananda",
      includeMalePoints: true,
      includePurnimaAmavasya: true,
      onboardingCompleted: true,
      chimesEnabled: true,
      remindersEnabled: true,
      morningReminderHour: 5,
      morningReminderMinute: 0,
      eveningReminderHour: 18,
      eveningReminderMinute: 15,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 2: Practice update matching CompanionProfile.toPracticeUpdateMap
  await assertSucceeds(
    userRef.update({
      physicalVitality: 88,
      psychicVitality: 85,
      spiritualVitality: 90,
      orbitalRadius: 72,
      dayStartPhysical: 72,
      dayStartPsychic: 72,
      dayStartSpiritual: 72,
      dayStartOrbitalRadius: 85,
      dayStartSadhanas: 0,
      incarnationNumber: 1,
      daysLivedInCurrentLife: 1,
      closestRadiusInCurrentLife: 72,
      sadhanasInCurrentLife: 1,
      currentStreak: 1,
      lotusCrowns: 0,
      rebirthPending: false,
      muktiPending: false,
      lastActiveDayKey: "2026-12-11",
      samkalpaDone: true,
      waterHygieneDone: true,
      vyapakaSlots: ["morning_sadhana", "meals"],
      fullBathDone: true,
      sentientFoodDone: false,
      fastingModeActive: true,
      morningSadhanaDone: true,
      eveningSadhanaDone: false,
      csdkConductDone: true,
      csdkSeminarDone: false,
      csdkDutyDone: true,
      csdkKiirtanaDone: true,
      weeklyDharmacakraWeekKey: "2026-W50",
      dharmacakraToday: true,
      updatedAt: new Date(Date.now() - 250),
    })
  );
});

test("Rejects immutable tampering, shadow ghost fields, future timestamps, and invalid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);
  await assertSucceeds(userRef.set(validProfilePayload(ALICE_UID)));

  // Shadow ghost field attack
  await assertFails(
    userRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Immutable createdAt tampering
  await assertFails(
    userRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Tampered future timestamp
  await assertFails(
    userRef.update({
      companionName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Invalid vitality (> 100)
  await assertFails(
    userRef.update({
      physicalVitality: 150,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Invalid vyapaka slot value
  await assertFails(
    userRef.update({
      vyapakaSlots: ["invalid_slot"],
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Extra @DocumentId 'id' key on create must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc("fresh_user")
      .set(validProfilePayload("fresh_user", { id: "fresh_user" }))
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's profile or pastLives", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("pastLives")
      .doc("life_1")
      .set(validPastLifePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      companionName: "Hijacked",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("pastLives").get()
  );
});

test("PastLives subcollection: owner can create and list ordered by createdAt, cannot mutate archived records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const livesCol = aliceDb.collection("users").doc(ALICE_UID).collection("pastLives");

  // Listing empty subcollection must succeed (no existing() check in allow list)
  await assertSucceeds(livesCol.orderBy("createdAt", "desc").get());

  // Creating valid rebirth and cosmic_merger entries
  await assertSucceeds(livesCol.doc("life_1").set(validPastLifePayload(ALICE_UID)));
  await assertSucceeds(
    livesCol
      .doc("life_2")
      .set(
        validPastLifePayload(ALICE_UID, {
          incarnationNumber: 2,
          closestRadiusReached: 0,
          outcome: "cosmic_merger",
        })
      )
  );

  // Invalid outcome enum rejected
  await assertFails(
    livesCol
      .doc("life_3")
      .set(validPastLifePayload(ALICE_UID, { outcome: "invalid_state" }))
  );

  // Immutable past life cannot be updated
  await assertFails(livesCol.doc("life_1").update({ daysLived: 999 }));

  // Owner list query matching Kotlin SatvagotchiRepository.observePastLives
  await assertSucceeds(livesCol.orderBy("createdAt", "desc").get());
});

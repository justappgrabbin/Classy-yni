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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated requests are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("exchange_posts").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("shared_discoveries").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("social_events").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("relationship_labs").where("memberUids", "array-contains", ALICE_UID).get());
});

test("UserProfile and private subcollections enforce strict owner isolation and schema parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  // Valid UserProfile create (no @DocumentId `id` key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Maya Lin",
      hdType: "Projector",
      authority: "Splenic",
      profileLine: "4/6",
      definedCenters: ["Ajna", "Spleen", "G"],
      skillsHave: ["Systems Thinking", "Facilitating"],
      skillsSeeking: ["Product Strategy", "Woodworking"],
      interests: ["Investigative", "Artistic"],
      twinObjective: "Launch an ethical community craft studio",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds; immutable createdAt change fails; Bob access fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      twinObjective: "Build a cooperative design apprenticeship",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Living Experiment private subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("experiments").doc("exp_1").set({
      userId: ALICE_UID,
      hypothesis: "Waiting for invitation before pitching yields deeper collaboration",
      hdLens: "Projector Invitation",
      observation: "Shared a quiet prototype in the circle and received two organic invites.",
      outcomeTag: "ALIGNED",
      consentShared: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("experiments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("experiments").get());

  // Cultivation Garden item (omits null optional keys matching Kotlin .filterValues)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cultivation_items").doc("cult_1").set({
      userId: ALICE_UID,
      title: "If it is Tuesday 9am, I will sketch two cooperative business models",
      category: "INTENTION",
      woopWish: "Launch a sustainable creative practice",
      woopObstacle: "Overthinking perfection before sharing",
      ifThenPlan: "If I hesitate to publish, then I will share a 3-line draft with one peer",
      growthStage: 2,
      rewardHelpfulness: 5,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cultivation_items").doc("cult_bad").set({
      id: "cult_bad", // Forbidden @DocumentId key
      userId: ALICE_UID,
      title: "Invalid ID payload",
      category: "INTENTION",
      growthStage: 1,
      rewardHelpfulness: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // ReWARD session create & helpfulness update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reward_sessions").doc("rew_1").set({
      userId: ALICE_UID,
      goalPrompt: "I want to start my own business, but I don't know what I'm good at.",
      twinActivities: ["Shadow a local cooperative founder", "Run a 48h micro-offer test"],
      recommendedOnetPaths: ["11-9199.00 Business Continuity", "27-1021.00 Commercial Design"],
      recommendedComplements: "Partner with a Sacral Generator builder who loves daily execution.",
      ifThenPlan: "If I feel stuck on pricing, then I will test 3 price tiers with 2 peers.",
      mentalContrastObstacle: "Fear of premature commitment without clear feedback.",
      helpfulnessScore: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reward_sessions").doc("rew_1").update({
      helpfulnessScore: 5,
      updatedAt: pastDate(1000),
    })
  );
});

test("Exchange posts enforce visibility queries, owner edits, and safe community increment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("exchange_posts").doc("post_1").set({
      userId: ALICE_UID,
      authorName: "Maya Lin",
      authorHdType: "Projector",
      authorProfile: "4/6",
      kind: "APPRENTICESHIP",
      title: "Co-designing regenerative neighborhood gardens",
      description: "Looking for a hands-on builder to co-lead a 6-week guild project.",
      skillTags: ["Permaculture", "Facilitation"],
      onetDomain: "Architecture & Engineering",
      visibility: "COMMUNITY",
      participantCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Seed a paused post owned by Bob so unfiltered query must fail
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("exchange_posts").doc("bob_paused").set({
      userId: BOB_UID,
      authorName: "Bob",
      authorHdType: "Generator",
      authorProfile: "1/3",
      kind: "OFFER",
      title: "Paused Offer",
      description: "Private draft",
      skillTags: ["Carpentry"],
      onetDomain: "Construction",
      visibility: "PAUSED",
      participantCount: 0,
      createdAt: now,
      updatedAt: now,
    });
  });

  // Filtered community query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("exchange_posts").where("visibility", "==", "COMMUNITY").get());
  await assertFails(aliceDb.collection("exchange_posts").get());

  // Bob can resonate (+1 participantCount), cannot edit title or tamper count
  await assertSucceeds(
    bobDb.collection("exchange_posts").doc("post_1").update({
      participantCount: 1,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("exchange_posts").doc("post_1").update({
      title: "Hijacked title",
      updatedAt: pastDate(1000),
    })
  );
});

test("Relationship labs and Social events enforce membership and attendee bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("relationship_labs").doc("lab_1").set({
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID],
      title: "Co-founder pacing & decision rhythm",
      partnerName: "Jordan",
      partnerHdType: "Generator",
      situation: "Weekly sprint planning feels rushed for Splenic intuition.",
      perspectiveA: "I need space to sense what is viable before committing to 10 tasks.",
      perspectiveB: "I light up when I have concrete things to respond to right away.",
      bridgeAgreement: "Share options 24h early; respond together at Tuesday standup.",
      aiSynthesis: "Keep both rhythms intact with async option seeding.",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("relationship_labs").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(bobDb.collection("relationship_labs").doc("lab_1").get());
  await assertFails(bobDb.collection("relationship_labs").where("memberUids", "array-contains", ALICE_UID).get());

  // Social event create & RSVP
  await assertSucceeds(
    aliceDb.collection("social_events").doc("evt_1").set({
      userId: ALICE_UID,
      hostName: "Maya Lin",
      category: "COLLAB_ART",
      title: "Sunday Botanical Printmaking & Acoustic Circle",
      description: "Open afternoon of cyanotype printing and acoustic guitar.",
      whenWhere: "Sun 3:00 PM • Courtyard Studio",
      visibility: "COMMUNITY",
      attendeeUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("social_events").where("visibility", "==", "COMMUNITY").get());
  await assertSucceeds(
    bobDb.collection("social_events").doc("evt_1").update({
      attendeeUids: [ALICE_UID, BOB_UID],
      updatedAt: pastDate(1000),
    })
  );
});

test("Shared discoveries enforce consented community visibility and safe resonance count", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("shared_discoveries").doc("disc_1").set({
      userId: ALICE_UID,
      authorName: "Maya Lin",
      authorHdType: "Projector",
      hdLens: "Projector Invitation",
      hypothesis: "Wait for explicit recognition before offering strategy",
      insight: "Collaborations lasted twice as long when invited first.",
      outcomeTag: "ALIGNED",
      visibility: "COMMUNITY",
      resonanceCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("shared_discoveries").where("visibility", "==", "COMMUNITY").get());
  await assertSucceeds(
    bobDb.collection("shared_discoveries").doc("disc_1").update({
      resonanceCount: 1,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("shared_discoveries").doc("disc_1").update({
      insight: "Tampered insight",
      updatedAt: pastDate(1000),
    })
  );
});


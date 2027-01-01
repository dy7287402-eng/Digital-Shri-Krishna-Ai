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
const ADMIN_UID = "admin_789";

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

test("Unauthenticated user cannot read or write user data or app_content", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("app_content").where("active", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      email: "unauth@example.com",
      preferredLanguage: "hi",
      themeMode: "night",
      dailyGoalMinutes: 15,
      notificationsEnabled: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and partially update profile, bookmarks, conversations, and journal", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      preferredLanguage: "hi",
      themeMode: "night",
      dailyGoalMinutes: 15,
      notificationsEnabled: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      dailyGoalMinutes: 25,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("ch2_v47").set({
      userId: ALICE_UID,
      chapterNumber: 2,
      verseNumber: 47,
      sanskrit: "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
      hindiMeaning: "तेरा कर्म करने में ही अधिकार है, फल में कभी नहीं।",
      note: "Focus on duty",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_1").set({
      userId: ALICE_UID,
      topicKey: "stress_anxiety",
      mode: "text",
      userMessage: "How do I stay calm?",
      krishnaReply: "Practice Nishkama Karma and steady focus.",
      citedShloka: "BG 2.47",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal").doc("j_1").set({
      userId: ALICE_UID,
      title: "Morning Reflection",
      reflection: "Feeling peaceful today.",
      mood: "peaceful",
      promptType: "morning",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Cross-user access and shadow fields are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      preferredLanguage: "hi",
      themeMode: "night",
      dailyGoalMinutes: 15,
      notificationsEnabled: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("journal").get());
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      preferredLanguage: "hi",
      themeMode: "night",
      dailyGoalMinutes: 15,
      notificationsEnabled: false,
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Admin email spoofing without email_verified fails; verified admin manages app_content and reports", async () => {
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: "dy7287402@gmail.com",
    email_verified: false,
  }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "dy7287402@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertFails(
    spoofAdminDb.collection("app_content").doc("daily_1").set({
      contentType: "daily_message",
      titleHi: "प्रातः संदेश",
      titleEn: "Morning Message",
      bodyHi: "निष्काम कर्म करो।",
      bodyEn: "Act with calm dedication.",
      chapter: 2,
      verse: 47,
      active: true,
      updatedBy: "spoof_1",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    verifiedAdminDb.collection("app_content").doc("daily_1").set({
      contentType: "daily_message",
      titleHi: "प्रातः संदेश",
      titleEn: "Morning Message",
      bodyHi: "निष्काम कर्म करो।",
      bodyEn: "Act with calm dedication.",
      chapter: 2,
      verse: 47,
      active: true,
      updatedBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("app_content").where("active", "==", true).get());
  await assertFails(aliceDb.collection("app_content").get());

  await assertSucceeds(
    aliceDb.collection("user_reports").doc("rep_1").set({
      userId: ALICE_UID,
      category: "feedback",
      message: "Helpful Gita explanations!",
      status: "open",
      adminNote: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("user_reports").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("user_reports").get());
  await assertSucceeds(verifiedAdminDb.collection("user_reports").get());
});

test("gita_dataset is admin-write only and active-read for signed-in users; dataset_backups are immutable", async () => {
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "dy7287402@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 5000);

  const sampleVerse = {
    chapter_id: 2,
    chapter_name: "सांख्ययोग",
    shloka_number: 47,
    sanskrit_text: "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
    hindi_translation: "तेरा अधिकार केवल कर्म करने में है।",
    hindi_bhavarth: "",
    english_translation: "Your task is to act.",
    chapter_summary: "आत्मा की अमरता और निष्काम कर्म का उपदेश।",
    source_reference: "readgita.com Hindi & English Editions, BG 2.47",
    active: true,
    updatedBy: ADMIN_UID,
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(aliceDb.collection("gita_dataset").doc("ch02_v047").set({ ...sampleVerse, updatedBy: ALICE_UID }));
  await assertSucceeds(verifiedAdminDb.collection("gita_dataset").doc("ch02_v047").set(sampleVerse));
  await assertSucceeds(aliceDb.collection("gita_dataset").where("active", "==", true).get());
  await assertFails(aliceDb.collection("gita_dataset").get());
  await assertFails(aliceDb.collection("gita_dataset").doc("ch02_v047").delete());

  await assertFails(aliceDb.collection("dataset_backups").doc("bkp_1").set({
    label: "Fake",
    record_count: 700,
    chapters_complete: 18,
    bhavarth_count: 0,
    createdBy: ALICE_UID,
    checksum: "abc123",
    notes: "",
    createdAt: past,
    updatedAt: past,
  }));
  await assertSucceeds(verifiedAdminDb.collection("dataset_backups").doc("bkp_1").set({
    label: "Verified 700-verse backup",
    record_count: 700,
    chapters_complete: 18,
    bhavarth_count: 0,
    createdBy: ADMIN_UID,
    checksum: "sha256_demo",
    notes: "Initial verified release",
    createdAt: past,
    updatedAt: past,
  }));
  await assertFails(aliceDb.collection("dataset_backups").get());
  await assertFails(verifiedAdminDb.collection("dataset_backups").doc("bkp_1").delete());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reading_progress").doc("ch_02").set({
      userId: ALICE_UID,
      chapter_id: 2,
      last_shloka_number: 47,
      completed_shlokas: 47,
      percent_complete: 65,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    verifiedAdminDb.collection("users").doc(ALICE_UID).collection("reading_progress").doc("ch_02").get()
  );
});


const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_fazal_001";
const ADMIN_EMAIL = "fazaluddinshaheen@gmail.com";
const ALICE_UID = "player_alice_123";
const BOB_UID = "player_bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 2000) {
  return new Date(Date.now() - ms);
}

function buildUserDoc(uid, overrides = {}) {
  const ts = nowMinus(5000);
  return {
    userId: uid,
    displayName: "Player One",
    email: `${uid}@example.com`,
    avatarIndex: 0,
    balance: 1000,
    vipLevel: 1,
    totalWon: 0,
    totalWagered: 0,
    spinsCount: 0,
    dailyStreak: 0,
    lastBonusEpochDay: 0,
    referralCode: "RSPIN888",
    accountStatus: "ACTIVE",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function buildGameDoc(overrides = {}) {
  const ts = nowMinus(5000);
  return {
    title: "Fortune Garuda",
    subtitle: "Golden eagle 3x3 multiplier reels",
    category: "SLOTS",
    engineType: "SLOT_3X3",
    artworkKey: "garuda",
    rtpPercent: 88,
    winBoostDelta: 0,
    volatility: "HIGH",
    minBet: 10,
    maxBet: 5000,
    jackpotPool: 6262942,
    badge: "HOT",
    featured: true,
    enabled: true,
    sortOrder: 1,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function buildMethodDoc(overrides = {}) {
  const ts = nowMinus(5000);
  return {
    name: "EasyPaisa Desk",
    direction: "BOTH",
    accountTitle: "Fazaluddin Arcade Desk",
    accountNumber: "0300-0000000",
    instructions: "Virtual coin top-up reference note",
    minAmount: 100,
    maxAmount: 50000,
    enabled: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user is blocked from all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("games").where("enabled", "==", true).get());
  await assertFails(unauth.collection("leaderboard").where("listed", "==", true).get());
  await assertFails(unauth.collection("wallet_requests").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("payment_methods").where("enabled", "==", true).get());
  await assertFails(unauth.collection("app_settings").doc("global").get());
});

test("User profile registration, PII isolation, and balance anti-tamper", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Reject self-registration with inflated starting balance
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(buildUserDoc(ALICE_UID, { balance: 999999 }))
  );

  // Reject extra @DocumentId 'id' or ghost field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(buildUserDoc(ALICE_UID, { id: ALICE_UID }))
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(buildUserDoc(ALICE_UID, { role: "admin" }))
  );

  // Valid registration succeeds
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(buildUserDoc(ALICE_UID)));

  // Cross-user PII read & update denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: nowMinus(500) }));

  // Owner cannot directly inflate balance without spin/bonus
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({ balance: 50000, updatedAt: nowMinus(500) })
  );

  // Owner cannot mutate createdAt or future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      createdAt: nowMinus(100),
      updatedAt: nowMinus(100),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Valid single-round play update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      balance: 1150,
      totalWagered: 50,
      totalWon: 200,
      spinsCount: 1,
      vipLevel: 1,
      updatedAt: nowMinus(500),
    })
  );

  // Valid daily check-in bonus succeeds once per epoch day
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      balance: 1400,
      dailyStreak: 1,
      lastBonusEpochDay: 20792,
      updatedAt: nowMinus(400),
    })
  );
  // Same-day repeat claim denied
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      balance: 1650,
      dailyStreak: 2,
      lastBonusEpochDay: 20792,
      updatedAt: nowMinus(300),
    })
  );

  // Admin can read and list users and update balance/status
  await assertSucceeds(adminDb().collection("users").get());
  await assertSucceeds(
    adminDb().collection("users").doc(ALICE_UID).update({
      balance: 5000,
      vipLevel: 5,
      updatedAt: nowMinus(200),
    })
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofedAdmin = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  await assertFails(spoofedAdmin.collection("games").doc("garuda").set(buildGameDoc()));
  await assertFails(spoofedAdmin.collection("payment_methods").doc("ep").set(buildMethodDoc()));
  await assertFails(spoofedAdmin.collection("users").get());
});

test("Admin controls games RTP %, players only read enabled games", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Player cannot create or tweak games
  await assertFails(alice.collection("games").doc("garuda").set(buildGameDoc()));

  // Admin creates enabled and disabled games
  await assertSucceeds(adminDb().collection("games").doc("garuda").set(buildGameDoc({ enabled: true })));
  await assertSucceeds(adminDb().collection("games").doc("hidden").set(buildGameDoc({ title: "Hidden", enabled: false })));

  // Admin updates RTP % up/down
  await assertSucceeds(
    adminDb().collection("games").doc("garuda").update({
      rtpPercent: 65,
      winBoostDelta: -20,
      updatedAt: nowMinus(500),
    })
  );

  // Player rejects out-of-range RTP even if admin
  await assertFails(
    adminDb().collection("games").doc("garuda").update({
      rtpPercent: 150,
      updatedAt: nowMinus(400),
    })
  );

  // Player filtered query succeeds; unfiltered query fails
  await assertSucceeds(alice.collection("games").where("enabled", "==", true).get());
  await assertFails(alice.collection("games").get());
  await assertFails(alice.collection("games").doc("hidden").get());

  // Admin unfiltered query succeeds
  await assertSucceeds(adminDb().collection("games").get());
});

test("Deposit & withdrawal methods and request approval strictly admin-gated", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  // Player cannot create payment method
  await assertFails(alice.collection("payment_methods").doc("m1").set(buildMethodDoc()));

  // Admin creates method
  await assertSucceeds(adminDb().collection("payment_methods").doc("m1").set(buildMethodDoc()));

  // Player cannot create request for nonexistent method
  const ts = nowMinus(1000);
  await assertFails(
    alice.collection("wallet_requests").doc("req_bad").set({
      userId: ALICE_UID,
      userDisplayName: "Alice",
      requestType: "DEPOSIT",
      methodId: "missing_method",
      methodName: "Fake",
      amount: 500,
      accountRef: "TX-12345",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Player cannot create pre-APPROVED request
  await assertFails(
    alice.collection("wallet_requests").doc("req_cheat").set({
      userId: ALICE_UID,
      userDisplayName: "Alice",
      requestType: "DEPOSIT",
      methodId: "m1",
      methodName: "EasyPaisa Desk",
      amount: 500,
      accountRef: "TX-12345",
      status: "APPROVED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid PENDING deposit request succeeds
  await assertSucceeds(
    alice.collection("wallet_requests").doc("req_1").set({
      userId: ALICE_UID,
      userDisplayName: "Alice",
      requestType: "DEPOSIT",
      methodId: "m1",
      methodName: "EasyPaisa Desk",
      amount: 500,
      accountRef: "TX-98765",
      note: "Top-up request",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Scoped query works for Alice; unfiltered denied; Bob cannot read Alice's request
  await assertSucceeds(alice.collection("wallet_requests").where("userId", "==", ALICE_UID).get());
  await assertFails(alice.collection("wallet_requests").get());
  await assertFails(bob.collection("wallet_requests").doc("req_1").get());

  // Player cannot approve own request
  await assertFails(
    alice.collection("wallet_requests").doc("req_1").update({
      status: "APPROVED",
      updatedAt: nowMinus(500),
    })
  );

  // Admin can list all and approve once (terminal state locked afterward)
  await assertSucceeds(adminDb().collection("wallet_requests").get());
  await assertSucceeds(
    adminDb().collection("wallet_requests").doc("req_1").update({
      status: "APPROVED",
      adminNote: "Verified",
      reviewedBy: ADMIN_UID,
      updatedAt: nowMinus(400),
    })
  );
  await assertFails(
    adminDb().collection("wallet_requests").doc("req_1").update({
      status: "REJECTED",
      adminNote: "Flip after terminal",
      reviewedBy: ADMIN_UID,
      updatedAt: nowMinus(200),
    })
  );
});

test("Public leaderboard & immutable user game history", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowMinus(2000);

  await assertSucceeds(
    alice.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      avatarIndex: 1,
      vipLevel: 2,
      totalWon: 1200,
      biggestWin: 500,
      listed: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered public leaderboard list succeeds; unfiltered denied
  await assertSucceeds(bob.collection("leaderboard").where("listed", "==", true).get());
  await assertFails(bob.collection("leaderboard").get());

  // Game history nested under user is owner-isolated & immutable
  const histRef = alice.collection("users").doc(ALICE_UID).collection("game_history").doc("spin_1");
  await assertSucceeds(
    histRef.set({
      gameId: "garuda",
      gameTitle: "Fortune Garuda",
      betAmount: 20,
      payoutAmount: 100,
      multiplier: 5,
      rtpSnapshot: 88,
      outcomeSummary: "3x Golden Wing",
      createdAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("game_history").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("game_history").get());
  await assertFails(histRef.update({ payoutAmount: 99999 }));
  await assertFails(histRef.delete());
});

test("Global app_settings write strictly limited to admin", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const payload = {
    globalRtpOffset: 5,
    depositsEnabled: true,
    withdrawalsEnabled: true,
    bannerTitle: "SLOTGAMES DAILY LEADERBOARD",
    bannerPrizeText: "COINS 88,888",
    welcomeBonus: 1000,
    dailyBonusCoins: 250,
    adminDisplayName: "Fazaluddin",
    updatedAt: nowMinus(1000),
  };

  await assertFails(alice.collection("app_settings").doc("global").set(payload));
  await assertSucceeds(adminDb().collection("app_settings").doc("global").set({
    ...payload,
    maintenanceMode: true,
    maintenanceMessage: "Upgrade in progress",
    maintenanceEta: "20 mins",
  }));
  await assertSucceeds(alice.collection("app_settings").doc("global").get());
  await assertFails(alice.collection("app_settings").get());
});

test("Mobile number update allowed for owner, rejected for invalid format", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(buildUserDoc(ALICE_UID)));
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      phoneNumber: "+92 300 1234567",
      updatedAt: nowMinus(500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      phoneNumber: "DROP TABLE; abc!",
      updatedAt: nowMinus(400),
    })
  );
});

test("Admin Master Code hash in admin_security is strictly admin-only", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const hashDoc = {
    pinSalt: "abcdefghijklmnop123456==",
    pinHash: "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdef==",
    updatedAt: nowMinus(500),
  };
  await assertFails(alice.collection("admin_security").doc("master_code").set(hashDoc));
  await assertSucceeds(adminDb().collection("admin_security").doc("master_code").set(hashDoc));
  await assertSucceeds(adminDb().collection("admin_security").doc("master_code").get());
  await assertFails(alice.collection("admin_security").doc("master_code").get());
  await assertFails(adminDb().collection("admin_security").get());
});

test("Live support chat enforces owner/admin isolation and senderRole integrity", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = nowMinus(1000);

  const threadPayload = {
    userId: ALICE_UID,
    userDisplayName: "Alice",
    userPhone: "03001234567",
    lastMessage: "Need deposit help",
    lastSenderRole: "USER",
    unreadForAdmin: 1,
    unreadForUser: 0,
    createdAt: ts,
    updatedAt: ts,
  };

  // Alice creates her own support thread & USER message
  await assertSucceeds(alice.collection("support_chats").doc(ALICE_UID).set(threadPayload));
  await assertSucceeds(
    alice.collection("support_chats").doc(ALICE_UID).collection("messages").doc("m1").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      senderRole: "USER",
      text: "Need deposit help",
      createdAt: ts,
    })
  );

  // Alice cannot impersonate ADMIN senderRole
  await assertFails(
    alice.collection("support_chats").doc(ALICE_UID).collection("messages").doc("m_spoof").set({
      senderId: ALICE_UID,
      senderName: "Fake Admin",
      senderRole: "ADMIN",
      text: "Approved!",
      createdAt: ts,
    })
  );

  // Bob cannot read or write Alice's chat or list all chats
  await assertFails(bob.collection("support_chats").doc(ALICE_UID).get());
  await assertFails(bob.collection("support_chats").get());
  await assertFails(bob.collection("support_chats").doc(ALICE_UID).collection("messages").get());

  // Admin lists all chats and replies as ADMIN
  await assertSucceeds(adminDb().collection("support_chats").get());
  await assertSucceeds(
    adminDb().collection("support_chats").doc(ALICE_UID).collection("messages").doc("m2").set({
      senderId: ADMIN_UID,
      senderName: "Fazaluddin",
      senderRole: "ADMIN",
      text: "Checking your deposit now!",
      createdAt: nowMinus(500),
    })
  );

  // Messages are immutable
  await assertFails(
    alice.collection("support_chats").doc(ALICE_UID).collection("messages").doc("m1").update({ text: "Edited" })
  );
  await assertFails(
    alice.collection("support_chats").doc(ALICE_UID).collection("messages").doc("m1").delete()
  );
});

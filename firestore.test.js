const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_owner_01";
const ADMIN_EMAIL = "chink9646@gmail.com";
const ALICE_UID = "alice_user_01";
const BOB_UID = "bob_user_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_user_99", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function aliceContext() {
  return testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  });
}

function bobContext() {
  return testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  });
}

function validAppConfig(overrides = {}) {
  return {
    configVersion: 2,
    maintenanceMode: false,
    maintenanceTitle: "Scheduled Maintenance",
    maintenanceMessage: "Turbo X will be back shortly.",
    latestVersionCode: 6,
    latestVersionName: "1.4.1",
    minSupportedVersionCode: 5,
    updateUrl: "https://play.google.com/store/apps/details?id=com.turbo.x",
    updateMessage: "Overlay stability fixes.",
    forceUpdate: false,
    announcementEnabled: true,
    announcementTitle: "Welcome",
    announcementBody: "Turbo X cloud sync is live.",
    announcementType: "INFO",
    announcementVersion: 1,
    updatedAt: new Date(Date.now() - 1000),
    updatedBy: ADMIN_UID,
    ...overrides,
  };
}

function validUserDevice(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    uid,
    displayName: "Alice Gamer",
    email: "alice@example.com",
    appVersionCode: 6,
    appVersionName: "1.4.1",
    androidApi: 35,
    deviceModel: "Pixel 9 Pro",
    ramUsedPercent: 48,
    ramTotalMb: 12288,
    displayRefreshHz: 120,
    totalGamesAdded: 4,
    batteryTempC: 33.5,
    lastSeenAt: past,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validGrant(targetUid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    targetUid,
    minutes: 60,
    reason: "Event bonus Turbo Time",
    status: "PENDING",
    grantedBy: ADMIN_UID,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validRedeemCode(code, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    code,
    minutes: 60,
    maxUses: 10,
    usedCount: 0,
    active: true,
    description: "Weekend bonus code",
    expiresAt: new Date(Date.now() + 86400000),
    createdBy: ADMIN_UID,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validBugReport(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    uid,
    email: "alice@example.com",
    category: "OVERLAY",
    severity: "HIGH",
    title: "Overlay disappeared on game launch",
    description: "Floating icon closes after 1 second on PUBG launch.",
    errorLog: "GameOverlayService: Stopping overlay service: network_offline",
    deviceModel: "Pixel 9 Pro",
    androidApi: 35,
    appVersionCode: 6,
    appVersionName: "1.4.1",
    status: "OPEN",
    createdAt: past,
    updatedAt: past,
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

// --- APP CONFIG + REWARD TUNING TESTS ---

test("app_config: supports backward-compatible writes and optional reward tuning fields", async () => {
  const adminDb = adminContext().firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const aliceDb = aliceContext().firestore();

  // Backward-compatible config without new tuning fields
  await assertSucceeds(
    adminDb.collection("app_config").doc("current").set(validAppConfig())
  );
  // Config with Reward & Ad Tuning fields (including Turbo Coins tuning)
  await assertSucceeds(
    adminDb.collection("app_config").doc("current").set(
      validAppConfig({
        adRewardTurboMinutes: 180,
        proUnlockHours: 36,
        maxDailyAdRewards: 10,
        rewardEventLabel: "Weekend 1.5x Event!",
        adRewardCoins: 50,
        dailyFreeCoins: 30,
      })
    )
  );
  // Invalid out-of-range reward minutes or coins blocked
  await assertFails(
    adminDb.collection("app_config").doc("current").set(
      validAppConfig({ adRewardTurboMinutes: 999 })
    )
  );
  await assertFails(
    adminDb.collection("app_config").doc("current").set(
      validAppConfig({ adRewardCoins: 9999 })
    )
  );
  await assertFails(
    adminDb.collection("app_config").doc("current").set(
      validAppConfig({ dailyFreeCoins: 2 })
    )
  );
  await assertSucceeds(aliceDb.collection("app_config").doc("current").get());
  await assertFails(aliceDb.collection("app_config").get());
  await assertFails(
    spoofDb.collection("app_config").doc("current").set(validAppConfig())
  );
});

// --- USER DEVICE DIAGNOSTICS & ANALYTICS TESTS ---

test("users: owner creates/updates analytics fields, admin lists, cross-user blocked", async () => {
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();
  const adminDb = adminContext().firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserDevice(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ramUsedPercent: 52,
      ramTotalMb: 12288,
      displayRefreshHz: 120,
      totalGamesAdded: 5,
      lastErrorSummary: "overlay_permission_missing_on_start",
      batteryTempC: 35.2,
      lastSeenAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      adminNote: "VIP tester",
      vipActive: true,
      vipExpiresAt: new Date(Date.now() + 30 * 86400000),
      vipLabel: "Founding VIP",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Owner cannot self-grant VIP or spoof vipActive on create/update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vipActive: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      validUserDevice(BOB_UID, { vipActive: true })
    )
  );
});

// --- TURBO TIME GRANTS + BULK BATCH + EXPIRY TESTS ---

test("turbo_time_grants: supports bulk batchId, expiresAt enforcement, and single claim", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();

  await assertSucceeds(
    adminDb.collection("turbo_time_grants").doc("grant_batch_1").set(
      validGrant(ALICE_UID, {
        batchId: "batch_comp_v14",
        targetAppVersion: "1.4",
        expiresAt: new Date(Date.now() + 86400000),
      })
    )
  );
  // Expired grant cannot be claimed
  await assertSucceeds(
    adminDb.collection("turbo_time_grants").doc("grant_expired").set(
      validGrant(BOB_UID, {
        batchId: "batch_old",
        expiresAt: new Date(Date.now() - 60000),
      })
    )
  );
  await assertFails(
    bobDb.collection("turbo_time_grants").doc("grant_expired").update({
      status: "CLAIMED",
      claimedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Active batch grant claimed legitimately by Alice
  await assertSucceeds(
    aliceDb.collection("turbo_time_grants").doc("grant_batch_1").update({
      status: "CLAIMED",
      claimedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Cannot mutate batchId
  await assertFails(
    adminDb.collection("turbo_time_grants").doc("grant_expired").update({
      batchId: "tampered",
      status: "REVOKED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

// --- REDEEM CODES & CLAIMS TESTS ---

test("redeem_codes & redeem_claims: atomic single-claim per user, no listing for users", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();
  const code = "TURBO60";

  // Regular user cannot create or list codes
  await assertFails(
    aliceDb.collection("redeem_codes").doc(code).set(validRedeemCode(code))
  );
  await assertSucceeds(
    adminDb.collection("redeem_codes").doc(code).set(validRedeemCode(code))
  );
  await assertFails(aliceDb.collection("redeem_codes").get());
  await assertSucceeds(aliceDb.collection("redeem_codes").doc(code).get());
  await assertSucceeds(adminDb.collection("redeem_codes").get());

  // Cannot increment usedCount without creating claim doc in same transaction
  await assertFails(
    aliceDb.collection("redeem_codes").doc(code).update({
      usedCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Atomic batch claim by Alice succeeds
  const aliceBatch = aliceDb.batch();
  aliceBatch.set(aliceDb.collection("redeem_claims").doc(`${code}_${ALICE_UID}`), {
    code,
    uid: ALICE_UID,
    minutes: 60,
    claimedAt: new Date(Date.now() - 500),
  });
  aliceBatch.update(aliceDb.collection("redeem_codes").doc(code), {
    usedCount: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(aliceBatch.commit());

  // Alice cannot claim the same code a second time
  const aliceRetry = aliceDb.batch();
  aliceRetry.set(aliceDb.collection("redeem_claims").doc(`${code}_${ALICE_UID}`), {
    code,
    uid: ALICE_UID,
    minutes: 60,
    claimedAt: new Date(Date.now() - 200),
  });
  aliceRetry.update(aliceDb.collection("redeem_codes").doc(code), {
    usedCount: 2,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertFails(aliceRetry.commit());

  // Bob cannot read Alice's claim
  await assertFails(
    bobDb.collection("redeem_claims").doc(`${code}_${ALICE_UID}`).get()
  );
  // Bob cannot spoof minutes
  const bobBad = bobDb.batch();
  bobBad.set(bobDb.collection("redeem_claims").doc(`${code}_${BOB_UID}`), {
    code,
    uid: BOB_UID,
    minutes: 999,
    claimedAt: new Date(Date.now() - 200),
  });
  bobBad.update(bobDb.collection("redeem_codes").doc(code), {
    usedCount: 2,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertFails(bobBad.commit());

  // Expired code cannot be claimed
  await assertSucceeds(
    adminDb.collection("redeem_codes").doc("OLDCODE").set(
      validRedeemCode("OLDCODE", { expiresAt: new Date(Date.now() - 60000) })
    )
  );
  const bobExpired = bobDb.batch();
  bobExpired.set(bobDb.collection("redeem_claims").doc(`OLDCODE_${BOB_UID}`), {
    code: "OLDCODE",
    uid: BOB_UID,
    minutes: 60,
    claimedAt: new Date(Date.now() - 200),
  });
  bobExpired.update(bobDb.collection("redeem_codes").doc("OLDCODE"), {
    usedCount: 1,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertFails(bobExpired.commit());
});

// --- BUG REPORTS TESTS ---

test("bug_reports: user creates OPEN report, views own, only admin updates status/reply", async () => {
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();
  const adminDb = adminContext().firestore();

  await assertSucceeds(
    aliceDb.collection("bug_reports").doc("rep_1").set(validBugReport(ALICE_UID))
  );
  // User cannot forge adminReply or FIXED status on creation
  await assertFails(
    aliceDb.collection("bug_reports").doc("rep_2").set(
      validBugReport(ALICE_UID, { status: "FIXED", adminReply: "forged" })
    )
  );
  // Matches Kotlin query: whereEqualTo("uid", uid)
  await assertSucceeds(
    aliceDb.collection("bug_reports").where("uid", "==", ALICE_UID).get()
  );
  // Bob cannot read Alice's report or list all reports
  await assertFails(bobDb.collection("bug_reports").doc("rep_1").get());
  await assertFails(bobDb.collection("bug_reports").get());
  // User cannot reply to own report
  await assertFails(
    aliceDb.collection("bug_reports").doc("rep_1").update({
      status: "FIXED",
      adminReply: "self fixed",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  // Admin lists all reports, updates status & reply
  await assertSucceeds(adminDb.collection("bug_reports").get());
  await assertSucceeds(
    adminDb.collection("bug_reports").doc("rep_1").update({
      status: "FIXED",
      adminReply: "Fixed in v1.4.1!",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

// --- AUDIT LOGS TESTS ---

test("audit_logs: admin append-only, immutable, blocked for regular users", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = aliceContext().firestore();
  const logPayload = {
    actorUid: ADMIN_UID,
    actorEmail: ADMIN_EMAIL,
    action: "BULK_TIME_GRANT",
    summary: "Granted +60m to v1.4 users",
    createdAt: new Date(Date.now() - 1000),
  };

  await assertFails(aliceDb.collection("audit_logs").doc("log_1").set(logPayload));
  await assertSucceeds(adminDb.collection("audit_logs").doc("log_1").set(logPayload));
  await assertSucceeds(adminDb.collection("audit_logs").get());
  await assertFails(aliceDb.collection("audit_logs").get());
  await assertFails(
    adminDb.collection("audit_logs").doc("log_1").update({ summary: "tampered" })
  );
  await assertFails(adminDb.collection("audit_logs").doc("log_1").delete());
});

// --- TURBO COINS GRANTS & REDEEM CODES TESTS ---

test("turbo_coins: admin grants & redeem codes enforce exact coin amounts and block forgery", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();

  // Admin can create a TURBO_COINS grant
  await assertSucceeds(
    adminDb.collection("turbo_time_grants").doc("coin_grant_1").set(
      validGrant(ALICE_UID, {
        grantType: "TURBO_COINS",
        coins: 120,
        minutes: 0,
        reason: "Event Coin Reward",
      })
    )
  );
  // Regular user cannot create a TURBO_COINS grant
  await assertFails(
    aliceDb.collection("turbo_time_grants").doc("coin_grant_forged").set(
      validGrant(ALICE_UID, {
        grantType: "TURBO_COINS",
        coins: 99999,
        minutes: 0,
      })
    )
  );
  // Alice claims her coin grant
  await assertSucceeds(
    aliceDb.collection("turbo_time_grants").doc("coin_grant_1").update({
      status: "CLAIMED",
      claimedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin creates a TURBO_COINS redeem code
  const code = "COINS100";
  await assertSucceeds(
    adminDb.collection("redeem_codes").doc(code).set(
      validRedeemCode(code, {
        grantType: "TURBO_COINS",
        coins: 100,
        minutes: 0,
        description: "Free 100 Turbo Coins",
      })
    )
  );

  // Valid atomic claim succeeds
  const aliceBatch = aliceDb.batch();
  aliceBatch.set(aliceDb.collection("redeem_claims").doc(`${code}_${ALICE_UID}`), {
    code,
    uid: ALICE_UID,
    grantType: "TURBO_COINS",
    coins: 100,
    minutes: 0,
    claimedAt: new Date(Date.now() - 500),
  });
  aliceBatch.update(aliceDb.collection("redeem_codes").doc(code), {
    usedCount: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(aliceBatch.commit());

  // Bob cannot forge coin amount on claim
  const bobForge = bobDb.batch();
  bobForge.set(bobDb.collection("redeem_claims").doc(`${code}_${BOB_UID}`), {
    code,
    uid: BOB_UID,
    grantType: "TURBO_COINS",
    coins: 9999,
    minutes: 0,
    claimedAt: new Date(Date.now() - 300),
  });
  bobForge.update(bobDb.collection("redeem_codes").doc(code), {
    usedCount: 2,
    updatedAt: new Date(Date.now() - 300),
  });
  await assertFails(bobForge.commit());
});


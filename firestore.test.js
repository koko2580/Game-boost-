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
    configVersion: 1,
    maintenanceMode: false,
    maintenanceTitle: "Scheduled Maintenance",
    maintenanceMessage: "Turbo X will be back shortly.",
    latestVersionCode: 6,
    latestVersionName: "1.5",
    minSupportedVersionCode: 5,
    updateUrl: "https://play.google.com/store/apps/details?id=com.turbo.x",
    updateMessage: "Performance improvements and stability fixes.",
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
    appVersionCode: 5,
    appVersionName: "1.4",
    androidApi: 35,
    deviceModel: "Pixel 9 Pro",
    ramUsedPercent: 48,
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

// --- APP CONFIG TESTS ---

test("app_config: unauthenticated cannot read or write", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("app_config").doc("current").get());
  await assertFails(
    unauthDb.collection("app_config").doc("current").set(validAppConfig())
  );
});

test("app_config: verified admin writes, signed-in user reads, spoofed admin blocked", async () => {
  const adminDb = adminContext().firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const aliceDb = aliceContext().firestore();

  await assertSucceeds(
    adminDb.collection("app_config").doc("current").set(validAppConfig())
  );
  await assertSucceeds(aliceDb.collection("app_config").doc("current").get());
  await assertFails(aliceDb.collection("app_config").get());
  await assertFails(
    aliceDb
      .collection("app_config")
      .doc("current")
      .update({ maintenanceMode: true, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    spoofDb
      .collection("app_config")
      .doc("current")
      .update({ maintenanceMode: true, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    adminDb
      .collection("app_config")
      .doc("current")
      .set(validAppConfig({ updateUrl: "http://insecure.example.com/app.apk" }))
  );
  await assertFails(
    adminDb
      .collection("app_config")
      .doc("current")
      .set(validAppConfig({ updatedAt: new Date(Date.now() + 60000) }))
  );
  await assertFails(adminDb.collection("app_config").doc("current").delete());
});

// --- USER DEVICE DIAGNOSTICS & PII ISOLATION TESTS ---

test("users: owner creates/updates own device, cannot read/list others or inject adminNote", async () => {
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();
  const adminDb = adminContext().firestore();
  const spoofDb = spoofedAdminContext().firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserDevice(ALICE_UID))
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserDevice(ALICE_UID, { adminNote: "forged" }))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ramUsedPercent: 52,
      batteryTempC: 35.2,
      lastSeenAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject cross-user PII read and list
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(spoofDb.collection("users").doc(ALICE_UID).get());
  await assertFails(spoofDb.collection("users").get());
  // Verified admin can read, list, and update adminNote
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      adminNote: "VIP tester",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Shadow update with ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject @DocumentId `id` field
  await assertFails(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .set(validUserDevice(BOB_UID, { id: BOB_UID }))
  );
});

// --- TURBO TIME GRANTS TESTS ---

test("turbo_time_grants: only admin creates, target user claims own PENDING grant once", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = aliceContext().firestore();
  const bobDb = bobContext().firestore();

  // Regular user cannot self-grant
  await assertFails(
    aliceDb
      .collection("turbo_time_grants")
      .doc("grant_self")
      .set(validGrant(ALICE_UID, { grantedBy: ALICE_UID }))
  );
  // Admin creates valid grant
  await assertSucceeds(
    adminDb
      .collection("turbo_time_grants")
      .doc("grant_1")
      .set(validGrant(ALICE_UID))
  );
  // Matches Kotlin query: whereEqualTo("targetUid", uid).whereEqualTo("status", "PENDING")
  await assertSucceeds(
    aliceDb
      .collection("turbo_time_grants")
      .where("targetUid", "==", ALICE_UID)
      .where("status", "==", "PENDING")
      .get()
  );
  // Unfiltered list by regular user fails
  await assertFails(aliceDb.collection("turbo_time_grants").get());
  // Bob cannot read or claim Alice's grant
  await assertFails(
    bobDb.collection("turbo_time_grants").doc("grant_1").get()
  );
  await assertFails(
    bobDb.collection("turbo_time_grants").doc("grant_1").update({
      status: "CLAIMED",
      claimedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Alice cannot tamper minutes while claiming
  await assertFails(
    aliceDb.collection("turbo_time_grants").doc("grant_1").update({
      status: "CLAIMED",
      minutes: 1440,
      claimedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Alice legitimately claims her grant once
  await assertSucceeds(
    aliceDb.collection("turbo_time_grants").doc("grant_1").update({
      status: "CLAIMED",
      claimedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Terminal state lock: cannot revert CLAIMED back to PENDING
  await assertFails(
    aliceDb.collection("turbo_time_grants").doc("grant_1").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  // Admin can list all grants and revoke a PENDING grant
  await assertSucceeds(adminDb.collection("turbo_time_grants").get());
  await assertSucceeds(
    adminDb
      .collection("turbo_time_grants")
      .doc("grant_2")
      .set(validGrant(BOB_UID, { minutes: 30 }))
  );
  await assertSucceeds(
    adminDb.collection("turbo_time_grants").doc("grant_2").update({
      status: "REVOKED",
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
    action: "TOGGLE_MAINTENANCE",
    summary: "Disabled maintenance mode",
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

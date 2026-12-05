const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "chink9646@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Turbo Player",
    email: "player@example.com",
    deviceModel: "Pixel 9 Pro",
    androidVersion: "15",
    appVersionName: "1.1",
    appVersionCode: 2,
    cpuMode: "BALANCED",
    wallpaperTheme: "OBSIDIAN_CRIMSON",
    panelStyle: "ROG_STYLE",
    totalBoostCount: 3,
    adsWatchedCount: 1,
    accountStatus: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
}

function validAppConfig(now = new Date(Date.now() - 2000)) {
  return {
    bannerEnabled: true,
    bannerTitle: "Turbo X 1.2 Incoming",
    bannerMessage: "New FPS stabilizer & thermal tuning live.",
    maintenanceMode: false,
    maintenanceMessage: "",
    latestVersionCode: 2,
    latestVersionName: "1.1",
    forceUpdate: false,
    updateNotes: "Added 1-tap overlay tools.",
    updateUrl: "https://example.com/turbox",
    xSpacePromoEnabled: true,
    turboRewardMinutes: 60,
    recommendedCpuMode: "ACCELERATION",
    globalGiftId: "GLOBAL_LAUNCH_30",
    globalGiftMinutes: 30,
    globalGiftTitle: "Launch Bonus Time",
    updatedBy: ADMIN_EMAIL,
    createdAt: now,
    updatedAt: now,
  };
}

function validDeviceGift(deviceId, now = new Date(Date.now() - 2000)) {
  return {
    deviceId: deviceId,
    giftId: "GIFT_VIP_120",
    bonusMinutes: 120,
    giftTitle: "VIP Turbo Gift",
    giftMessage: "Enjoy 2 hours of ad-free boost!",
    status: "ACTIVE",
    deviceSuspended: false,
    adminNote: "Rewarded loyal player",
    createdAt: now,
    updatedAt: now,
  };
}

function validGiftCode(code, now = new Date(Date.now() - 2000)) {
  return {
    code: code,
    bonusMinutes: 90,
    giftTitle: "Tournament Bonus",
    giftMessage: "90 minutes unlocked!",
    active: true,
    targetDeviceId: "",
    createdAt: now,
    updatedAt: now,
  };
}

function validFeedback(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    userEmail: "alice@example.com",
    displayName: "Alice",
    category: "ADS",
    message: "Reward cooldown felt long earlier, much better now.",
    deviceModel: "Pixel 9 Pro",
    appVersion: "1.1",
    status: "OPEN",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users: denied on PII collections, writes, and collection list queries; allowed single-doc get on public config/device gift/code", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("app_config").doc("global").set(validAppConfig()));
  await assertSucceeds(adminDb.collection("device_gifts").doc("TX-9F2A-4B1C").set(validDeviceGift("TX-9F2A-4B1C")));
  await assertSucceeds(adminDb.collection("gift_codes").doc("TURBO90").set(validGiftCode("TURBO90")));

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  // Allowed exact single-document gets on non-PII remote control/gift docs
  await assertSucceeds(unauthDb.collection("app_config").doc("global").get());
  await assertSucceeds(unauthDb.collection("device_gifts").doc("TX-9F2A-4B1C").get());
  await assertSucceeds(unauthDb.collection("gift_codes").doc("TURBO90").get());

  // Denied list queries (no collection browsing/enumeration)
  await assertFails(unauthDb.collection("app_config").get());
  await assertFails(unauthDb.collection("device_gifts").get());
  await assertFails(unauthDb.collection("gift_codes").get());

  // Denied writes on config/gifts/codes
  await assertFails(unauthDb.collection("app_config").doc("global").set(validAppConfig()));
  await assertFails(unauthDb.collection("device_gifts").doc("TX-9F2A-4B1C").set(validDeviceGift("TX-9F2A-4B1C")));
  await assertFails(unauthDb.collection("gift_codes").doc("TURBO90").set(validGiftCode("TURBO90")));

  // Denied all access on user PII and feedback collections
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("feedback").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("feedback").doc("fb_1").set(validFeedback(ALICE_UID)));
});

test("Email spoofing defense: unverified admin email is rejected from admin writes", async () => {
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofAdminDb.collection("app_config").doc("global").set(validAppConfig())
  );
  await assertFails(
    spoofAdminDb.collection("device_gifts").doc("TX-1111-2222").set(validDeviceGift("TX-1111-2222"))
  );
  await assertFails(
    spoofAdminDb.collection("gift_codes").doc("HACK60").set(validGiftCode("HACK60"))
  );
  await assertFails(spoofAdminDb.collection("users").get());
  await assertFails(spoofAdminDb.collection("feedback").get());
});

test("AppConfig: verified admin writes and users can read single config doc only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Normal user cannot write app_config
  await assertFails(aliceDb.collection("app_config").doc("global").set(validAppConfig()));

  // Verified admin creates global config including global gift fields
  await assertSucceeds(adminDb.collection("app_config").doc("global").set(validAppConfig()));

  // Verified admin updates config preserving createdAt
  await assertSucceeds(
    adminDb.collection("app_config").doc("global").update({
      bannerTitle: "Hotfix Ready",
      maintenanceMode: true,
      maintenanceMessage: "Scheduled maintenance",
      globalGiftId: "GIFT_HOTFIX",
      globalGiftMinutes: 45,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Regular user can read global config document (get)
  await assertSucceeds(aliceDb.collection("app_config").doc("global").get());

  // Non-admin cannot list app_config collection
  await assertFails(aliceDb.collection("app_config").get());

  // Normal user cannot update or delete app_config
  await assertFails(
    aliceDb.collection("app_config").doc("global").update({
      maintenanceMode: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("DeviceGifts & GiftCodes: admin CRUD, schema bounds, and non-admin list/write denial", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Invalid bounds or mismatched deviceId rejected
  await assertFails(
    adminDb.collection("device_gifts").doc("TX-9F2A-4B1C").set({
      ...validDeviceGift("TX-OTHER-0000"),
    })
  );
  await assertFails(
    adminDb.collection("device_gifts").doc("TX-9F2A-4B1C").set({
      ...validDeviceGift("TX-9F2A-4B1C"),
      bonusMinutes: 99999,
    })
  );
  await assertFails(
    adminDb.collection("gift_codes").doc("bad-lower").set(validGiftCode("bad-lower"))
  );

  // Admin creates and updates valid device gift & gift code
  await assertSucceeds(
    adminDb.collection("device_gifts").doc("TX-9F2A-4B1C").set(validDeviceGift("TX-9F2A-4B1C"))
  );
  await assertSucceeds(
    adminDb.collection("device_gifts").doc("TX-9F2A-4B1C").update({
      deviceSuspended: true,
      adminNote: "Device suspended by admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("gift_codes").doc("VIP120").set(validGiftCode("VIP120"))
  );

  // Admin can list collections; normal users cannot list or write
  await assertSucceeds(adminDb.collection("device_gifts").get());
  await assertSucceeds(adminDb.collection("gift_codes").get());
  await assertFails(aliceDb.collection("device_gifts").get());
  await assertFails(aliceDb.collection("gift_codes").get());
  await assertFails(
    aliceDb.collection("device_gifts").doc("TX-9F2A-4B1C").update({
      deviceSuspended: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("gift_codes").doc("FREE60").set(validGiftCode("FREE60"))
  );
});

test("Users collection: owner isolation, anti-privilege-escalation, shadow update rejection, and admin moderation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Cannot self-assign SUSPENDED or shadow fields on create
  const badStatusProfile = { ...validUserProfile(ALICE_UID), accountStatus: "SUSPENDED" };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set(badStatusProfile));

  const ghostFieldProfile = { ...validUserProfile(ALICE_UID), isAdmin: true };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set(ghostFieldProfile));

  // Cannot include @DocumentId `id` field
  const withDocId = { ...validUserProfile(ALICE_UID), id: ALICE_UID };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set(withDocId));

  // Valid owner create succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));

  // Valid partial owner update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cpuMode: "ACCELERATION",
      totalBoostCount: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner cannot mutate createdAt or accountStatus or adminNote
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cpuMode: "BALANCED",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write/list blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").get());

  // Admin can list users and update accountStatus + adminNote
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      adminNote: "Reviewed by admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Feedback collection: scoped queries, terminal lock, and admin triage", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Owner cannot create with adminReply or RESOLVED status
  await assertFails(
    aliceDb.collection("feedback").doc("fb_bad").set({
      ...validFeedback(ALICE_UID),
      status: "RESOLVED",
    })
  );
  await assertFails(
    aliceDb.collection("feedback").doc("fb_bad2").set({
      ...validFeedback(ALICE_UID),
      adminReply: "Fake reply",
    })
  );

  // Valid create succeeds
  await assertSucceeds(aliceDb.collection("feedback").doc("fb_1").set(validFeedback(ALICE_UID)));

  // Scoped list query matches Kotlin repository (.whereEqualTo("userId", uid))
  await assertSucceeds(aliceDb.collection("feedback").where("userId", "==", ALICE_UID).get());

  // Unfiltered list fails for regular users
  await assertFails(aliceDb.collection("feedback").get());
  await assertFails(bobDb.collection("feedback").doc("fb_1").get());
  await assertFails(bobDb.collection("feedback").where("userId", "==", ALICE_UID).get());

  // Owner can edit message while OPEN
  await assertSucceeds(
    aliceDb.collection("feedback").doc("fb_1").update({
      message: "Updated feedback text for FPS drop.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can list all feedback and resolve with reply
  await assertSucceeds(adminDb.collection("feedback").get());
  await assertSucceeds(
    adminDb.collection("feedback").doc("fb_1").update({
      status: "RESOLVED",
      adminReply: "Fixed in Turbo X 1.1",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: owner cannot edit after RESOLVED
  await assertFails(
    aliceDb.collection("feedback").doc("fb_1").update({
      message: "Trying to reopen",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Admins collection: only bootstrapped verified admin can grant or revoke admin access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const aliceAdminPayload = {
    uid: ALICE_UID,
    email: "alice@example.com",
    addedBy: ALICE_UID,
    createdAt: new Date(Date.now() - 1000),
  };

  // Alice cannot self-promote
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set(aliceAdminPayload));

  // Bootstrapped admin can register delegated admin
  await assertSucceeds(
    adminDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      addedBy: ADMIN_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Now Alice is recognized as delegated admin and can update app_config
  await assertSucceeds(aliceDb.collection("app_config").doc("global").set(validAppConfig()));

  // Bootstrapped admin can remove delegated admin
  await assertSucceeds(adminDb.collection("admins").doc(ALICE_UID).delete());
});


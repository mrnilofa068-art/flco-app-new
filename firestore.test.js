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
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "mrnilofa068@gmail.com";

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("players").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("tournaments").get());
  await assertFails(unauthDb.collection("config").doc("admin").get());
  await assertFails(unauthDb.collection("counters").doc("users").get());
});

test("Sequential counter strictly enforces 1-step increments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("counters").doc("users").set({
      nextSeq: 2,
      updatedAt: past,
    })
  );

  // Skipping sequence numbers must fail
  await assertFails(
    bobDb.collection("counters").doc("users").update({
      nextSeq: 5,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    bobDb.collection("counters").doc("users").update({
      nextSeq: 3,
      updatedAt: past,
    })
  );
});

test("Players can only create and update their own profile and cannot inflate wallet balance", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      email: "alice@gmail.com",
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "AliceFF",
      ffUid: "123456789",
      walletBalance: 0,
      totalWon: 0,
      matchesPlayed: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Self-inflation of walletBalance without admin or valid TrxID token fails
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      walletBalance: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("players").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("players").doc(ALICE_UID).update({
      playerName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin config is readable and writable only by verified admin email, and email rotation works", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const admDb = adminContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(aliceDb.collection("config").doc("admin").get());
  await assertFails(spoofedAdminDb.collection("config").doc("admin").get());

  await assertSucceeds(
    admDb.collection("config").doc("admin").set({
      adminEmail: "newadmin@gmail.com",
      adminPassword: "NewSecretPass99",
      updatedAt: past,
    })
  );

  // Old admin email loses access immediately once config/admin is updated
  await assertFails(admDb.collection("config").doc("admin").get());

  const newAdmDb = testEnv.authenticatedContext("new_admin_uid", {
    email: "newadmin@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(newAdmDb.collection("config").doc("admin").get());
});

test("Tournaments and squad registrations align with client queries and ownership", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_1").set({
      title: "FLCO Squad Cup",
      mode: "BR Squad",
      mapName: "Bermuda",
      entryFee: 40,
      prizePool: 2000,
      perKillReward: 15,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today • 8:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Filtered player query & bounded tournament roster query succeed; unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("registrations").where("authUid", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("registrations").where("tournamentId", "==", "tour_1").limit(100).get()
  );
  await assertFails(aliceDb.collection("registrations").get());

  // Creating squad registration with all 4 names & UIDs succeeds
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_1_${ALICE_UID}`).set({
      tournamentId: "tour_1",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "SquadLeader",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "PlayerTwo, PlayerThree, PlayerFour",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Another signed-in player can read the Room Roster Dashboard for tour_1
  await assertSucceeds(
    bobDb.collection("registrations").where("tournamentId", "==", "tour_1").limit(100).get()
  );

  // Extended Arena mode (Pro League) with matchStartEpochMs is permitted by rules
  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_pro").set({
      title: "FLCO Pro League",
      mode: "Pro League",
      mapName: "Bermuda",
      entryFee: 10,
      prizePool: 390,
      perKillReward: 0,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "13 Dec 2026, 04:30 PM",
      matchStartEpochMs: Date.now() + 3600000,
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Negative matchStartEpochMs is rejected
  await assertFails(
    admDb.collection("tournaments").doc("tour_bad_time").set({
      title: "FLCO Bad Time",
      mode: "BR Solo",
      mapName: "Bermuda",
      entryFee: 10,
      prizePool: 100,
      perKillReward: 0,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "13 Dec 2026, 04:30 PM",
      matchStartEpochMs: -100,
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Strict mode-locked registration rules enforce exact Solo (1), Duo (2), Squad (4) player counts", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_solo").set({
      title: "FLCO Solo Cup",
      mode: "BR Solo",
      mapName: "Bermuda",
      entryFee: 20,
      prizePool: 500,
      perKillReward: 10,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today • 7:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Solo only.",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_duo").set({
      title: "FLCO Duo Cup",
      mode: "BR Duo",
      mapName: "Purgatory",
      entryFee: 40,
      prizePool: 1000,
      perKillReward: 15,
      maxSlots: 24,
      joinedCount: 0,
      matchTimeText: "Today • 8:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Duo only.",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_squad").set({
      title: "FLCO Squad Cup",
      mode: "BR Squad",
      mapName: "Kalahari",
      entryFee: 80,
      prizePool: 2000,
      perKillReward: 20,
      maxSlots: 12,
      joinedCount: 0,
      matchTimeText: "Today • 9:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Squad only.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Squad room rejects solo-size or incomplete-squad registrations
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_squad_${ALICE_UID}`).set({
      tournamentId: "tour_squad",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "SoloTry",
      ffUid: "111111111",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_squad_${ALICE_UID}`).set({
      tournamentId: "tour_squad",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "HalfSquad",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "OnlyOneMate",
      teammateUids: "222222222",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_squad_${ALICE_UID}`).set({
      tournamentId: "tour_squad",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "fhgd",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "ggud, fduuk, ddfuy",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Duo room rejects size 1 or 4, accepts exact size 2
  await assertFails(
    bobDb.collection("registrations").doc(`tour_duo_${BOB_UID}`).set({
      tournamentId: "tour_duo",
      authUid: BOB_UID,
      userId: "0000000002",
      inGameName: "shhjdd",
      ffUid: "555555555",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    bobDb.collection("registrations").doc(`tour_duo_${BOB_UID}`).set({
      tournamentId: "tour_duo",
      authUid: BOB_UID,
      userId: "0000000002",
      inGameName: "shhjdd",
      ffUid: "555555555",
      teamSize: 2,
      teammateNames: "fshuudh",
      teammateUids: "666666666",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Solo room rejects size 2, accepts exact size 1
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_solo_${ALICE_UID}`).set({
      tournamentId: "tour_solo",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "siam",
      ffUid: "111111111",
      teamSize: 2,
      teammateNames: "extra",
      teammateUids: "222222222",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_solo_${ALICE_UID}`).set({
      tournamentId: "tour_solo",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "siam",
      ffUid: "111111111",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Anti-hack ban system: only admin can ban/unban, and banned players are blocked from all actions", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@gmail.com",
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      email: "alice@gmail.com",
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "AliceFF",
      ffUid: "123456789",
      walletBalance: 0,
      totalWon: 0,
      matchesPlayed: 0,
      banned: false,
      banReason: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_ban_test").set({
      title: "FLCO Ban Test Cup",
      mode: "BR Solo",
      mapName: "Bermuda",
      entryFee: 0,
      prizePool: 500,
      perKillReward: 10,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today • 8:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "No hacks.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Player cannot create account pre-banned or self-modify ban status
  await assertFails(
    bobDb.collection("players").doc(BOB_UID).set({
      authUid: BOB_UID,
      email: "bob@gmail.com",
      userId: "0000000002",
      sequenceNumber: 2,
      playerName: "BobFF",
      ffUid: "987654321",
      walletBalance: 0,
      totalWon: 0,
      matchesPlayed: 0,
      banned: true,
      banReason: "Bypass",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      banned: true,
      banReason: "Self ban",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-admin cannot ban another player
  await assertFails(
    bobDb.collection("players").doc(ALICE_UID).update({
      banned: true,
      banReason: "Fake ban",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin bans Alice for using hack
  await assertSucceeds(
    admDb.collection("players").doc(ALICE_UID).update({
      banned: true,
      banReason: "Using Hack / Auto-Headshot",
      bannedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Banned player can still read their own profile (to display Banned screen)
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).get());

  // Banned player CANNOT unban themselves
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      banned: false,
      banReason: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Banned player CANNOT update profile, join tournament, or submit wallet transactions
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      playerName: "NewAlice",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("tournaments").doc("tour_ban_test").update({
      joinedCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_ban_test_${ALICE_UID}`).set({
      tournamentId: "tour_ban_test",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "AliceFF",
      ffUid: "123456789",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("wallet_transactions").doc("tx_banned_1").set({
      authUid: ALICE_UID,
      userId: "0000000001",
      type: "DEPOSIT",
      amount: 100,
      method: "bKash",
      accountOrSender: "01711111111",
      referenceCode: "TRX12345",
      status: "PENDING",
      note: "Deposit",
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin unbans Alice -> player actions work again
  await assertSucceeds(
    admDb.collection("players").doc(ALICE_UID).update({
      banned: false,
      banReason: "",
      bannedAt: null,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).update({
      playerName: "AliceClean",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Admin-only room serial counter, roomSerialNumber, and registration entryFeePaid work as expected", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 5000);

  // Non-admin cannot read or write /counters/tournaments
  await assertFails(aliceDb.collection("counters").doc("tournaments").get());
  await assertFails(
    aliceDb.collection("counters").doc("tournaments").set({
      nextSeq: 2,
      updatedAt: past,
    })
  );

  // Admin can initialize and increment /counters/tournaments and create room with roomSerialNumber
  await assertSucceeds(
    admDb.collection("counters").doc("tournaments").set({
      nextSeq: 2,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_serial_1").set({
      title: "Room #1 Pro Squad",
      roomSerialNumber: 1,
      mode: "BR Squad",
      mapName: "Bermuda",
      entryFee: 80,
      prizePool: 2000,
      perKillReward: 20,
      maxSlots: 12,
      joinedCount: 0,
      matchTimeText: "Today • 10:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Invalid negative roomSerialNumber or negative entryFeePaid is rejected
  await assertFails(
    admDb.collection("tournaments").doc("tour_serial_bad").set({
      title: "Bad Serial Room",
      roomSerialNumber: 0,
      mode: "BR Solo",
      mapName: "Bermuda",
      entryFee: 20,
      prizePool: 500,
      perKillReward: 10,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today • 10:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid squad registration with entryFeePaid succeeds, negative entryFeePaid fails
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_serial_1_${ALICE_UID}`).set({
      tournamentId: "tour_serial_1",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "LeaderOne",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "MateTwo, MateThree, MateFour",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      entryFeePaid: -10,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_serial_1_${ALICE_UID}`).set({
      tournamentId: "tour_serial_1",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "LeaderOne",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "MateTwo, MateThree, MateFour",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      entryFeePaid: 80,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("New modes (CS Headshot, Lose 2 Win, Free Match) and app_settings permissions work as expected", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Admin can create tournaments in CS Headshot, Lose 2 Win, and Free Match
  for (const [docId, modeName, fee] of [
    ["tour_cshs", "CS Headshot", 20],
    ["tour_l2w", "Lose 2 Win", 30],
    ["tour_free", "Free Match", 0],
  ]) {
    await assertSucceeds(
      admDb.collection("tournaments").doc(docId).set({
        title: `${modeName} Room`,
        roomSerialNumber: 10,
        mode: modeName,
        mapName: "Bermuda",
        entryFee: fee,
        prizePool: 100,
        perKillReward: 5,
        maxSlots: 48,
        joinedCount: 0,
        matchTimeText: "Today • 6:00 PM",
        status: "UPCOMING",
        roomId: "",
        roomPassword: "",
        rulesSummary: "Fair play.",
        createdAt: past,
        updatedAt: past,
      })
    );
  }

  // Solo (teamSize: 1) succeeds for CS Headshot, Squad (teamSize: 4) fails
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_cshs_${ALICE_UID}`).set({
      tournamentId: "tour_cshs",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "AliceFF",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "P2, P3, P4",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      entryFeePaid: 20,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  // Placeholder/short FF UID or 1-char Game ID Name must be rejected on room join
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_cshs_${ALICE_UID}`).set({
      tournamentId: "tour_cshs",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "AliceFF",
      ffUid: "FF-0001",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      entryFeePaid: 20,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_cshs_${ALICE_UID}`).set({
      tournamentId: "tour_cshs",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "A",
      ffUid: "111111111",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      entryFeePaid: 20,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_cshs_${ALICE_UID}`).set({
      tournamentId: "tour_cshs",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "AliceFF",
      ffUid: "111111111",
      teamSize: 1,
      teammateNames: "",
      teammateUids: "",
      slotNumber: 1,
      entryFeePaid: 20,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // /config/app_settings: only Admin can write; any signed-in player can read
  await assertFails(
    aliceDb.collection("config").doc("app_settings").set({
      supportTelegram: "https://t.me/spoof",
      supportWhatsapp: "",
      supportPhone: "",
      depositVideoUrl: "",
      giftVideoUrl: "",
      updatedAt: past,
    })
  );
  await assertSucceeds(
    admDb.collection("config").doc("app_settings").set({
      supportTelegram: "https://t.me/flco_support",
      supportWhatsapp: "01711111111",
      supportPhone: "01711111111",
      depositVideoUrl: "https://youtube.com/watch?v=deposit",
      giftVideoUrl: "https://youtube.com/watch?v=gift",
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("config").doc("app_settings").get());
});

test("Player directory, leaderboard entries, and atomic gift transfers enforce balance conservation", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      email: "alice@gmail.com",
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "AliceFF",
      ffUid: "111111111",
      walletBalance: 200,
      totalWon: 0,
      matchesPlayed: 0,
      referralCode: "FLCO000001",
      referredByAuthUid: "",
      referredByUserId: "",
      referralCount: 0,
      referralEarnings: 0,
      banned: false,
      banReason: "",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("players").doc(BOB_UID).set({
      authUid: BOB_UID,
      email: "bob@gmail.com",
      userId: "0000000002",
      sequenceNumber: 2,
      playerName: "BobFF",
      ffUid: "222222222",
      walletBalance: 30,
      totalWon: 0,
      matchesPlayed: 0,
      referralCode: "FLCO000002",
      referredByAuthUid: "",
      referredByUserId: "",
      referralCount: 0,
      referralEarnings: 0,
      banned: false,
      banReason: "",
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const nowPast = new Date(Date.now() - 1000);

  // Player directory create & bounded referralCode query
  await assertSucceeds(
    aliceDb.collection("player_directory").doc("0000000001").set({
      authUid: ALICE_UID,
      userId: "0000000001",
      playerName: "AliceFF",
      referralCode: "FLCO000001",
      updatedAt: nowPast,
    })
  );
  await assertSucceeds(
    bobDb.collection("player_directory").where("referralCode", "==", "FLCO000001").limit(1).get()
  );
  // Spoofing another user's directory doc fails
  await assertFails(
    bobDb.collection("player_directory").doc("0000000001").set({
      authUid: BOB_UID,
      userId: "0000000001",
      playerName: "Hijack",
      referralCode: "FLCO000001",
      updatedAt: nowPast,
    })
  );

  // Leaderboard entry create matching player stats succeeds; inflated totalWon fails
  await assertFails(
    aliceDb.collection("leaderboard_entries").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      userId: "0000000001",
      playerName: "AliceFF",
      matchesPlayed: 0,
      totalWon: 9999,
      monthlyWon: 0,
      updatedAt: nowPast,
    })
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard_entries").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      userId: "0000000001",
      playerName: "AliceFF",
      matchesPlayed: 0,
      totalWon: 0,
      monthlyWon: 0,
      updatedAt: nowPast,
    })
  );
  await assertSucceeds(
    bobDb.collection("leaderboard_entries").orderBy("totalWon", "desc").limit(50).get()
  );

  // Gift transfer under ৳10 fails
  await assertFails(
    aliceDb.collection("gift_transfers").doc("gift_small").set({
      senderAuthUid: ALICE_UID,
      senderUserId: "0000000001",
      recipientAuthUid: BOB_UID,
      recipientUserId: "0000000002",
      amount: 5,
      note: "Too small",
      createdAt: nowPast,
    })
  );

  // Atomic ৳50 gift batch from Alice -> Bob succeeds
  const validGiftBatch = aliceDb.batch();
  validGiftBatch.set(aliceDb.collection("gift_transfers").doc("gift_valid_1"), {
    senderAuthUid: ALICE_UID,
    senderUserId: "0000000001",
    recipientAuthUid: BOB_UID,
    recipientUserId: "0000000002",
    amount: 50,
    note: "Tournament support",
    createdAt: nowPast,
  });
  validGiftBatch.update(aliceDb.collection("players").doc(ALICE_UID), {
    walletBalance: 150,
    lastGiftTransferId: "gift_valid_1",
    updatedAt: nowPast,
  });
  validGiftBatch.update(aliceDb.collection("players").doc(BOB_UID), {
    walletBalance: 80,
    lastReceivedGiftId: "gift_valid_1",
    updatedAt: nowPast,
  });
  validGiftBatch.set(aliceDb.collection("wallet_transactions").doc("tx_gift_sent_1"), {
    authUid: ALICE_UID,
    userId: "0000000001",
    type: "GIFT_SENT",
    amount: 50,
    method: "Gift Balance",
    accountOrSender: "0000000002",
    referenceCode: "GIFT-GIFT_VALID",
    status: "COMPLETED",
    note: "Gift sent to BobFF",
    createdAt: nowPast,
    updatedAt: nowPast,
  });
  validGiftBatch.set(aliceDb.collection("wallet_transactions").doc("tx_gift_recv_1"), {
    authUid: BOB_UID,
    userId: "0000000002",
    type: "GIFT_RECEIVED",
    amount: 50,
    method: "Gift Balance",
    accountOrSender: "0000000001",
    referenceCode: "GIFT-GIFT_VALID",
    status: "COMPLETED",
    note: "Gift received from AliceFF",
    createdAt: nowPast,
    updatedAt: nowPast,
  });
  await assertSucceeds(validGiftBatch.commit());

  // Inflating recipient wallet during gift fails
  const inflatedGiftBatch = aliceDb.batch();
  inflatedGiftBatch.set(aliceDb.collection("gift_transfers").doc("gift_bad_1"), {
    senderAuthUid: ALICE_UID,
    senderUserId: "0000000001",
    recipientAuthUid: BOB_UID,
    recipientUserId: "0000000002",
    amount: 20,
    note: "Inflated",
    createdAt: nowPast,
  });
  inflatedGiftBatch.update(aliceDb.collection("players").doc(ALICE_UID), {
    walletBalance: 130,
    lastGiftTransferId: "gift_bad_1",
    updatedAt: nowPast,
  });
  inflatedGiftBatch.update(aliceDb.collection("players").doc(BOB_UID), {
    walletBalance: 500,
    lastReceivedGiftId: "gift_bad_1",
    updatedAt: nowPast,
  });
  await assertFails(inflatedGiftBatch.commit());
});

test("Referral linking and 1% match entry commission work securely and lock after one referral link", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      email: "alice@gmail.com",
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "AliceRef",
      ffUid: "111111111",
      walletBalance: 100.1,
      totalWon: 0,
      matchesPlayed: 0,
      referralCode: "FLCO000001",
      referredByAuthUid: "",
      referredByUserId: "",
      referralCount: 0,
      referralEarnings: 0,
      banned: false,
      banReason: "",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("players").doc(BOB_UID).set({
      authUid: BOB_UID,
      email: "bob@gmail.com",
      userId: "0000000002",
      sequenceNumber: 2,
      playerName: "BobJoiner",
      ffUid: "222222222",
      walletBalance: 100,
      totalWon: 0,
      matchesPlayed: 0,
      referralCode: "FLCO000002",
      referredByAuthUid: "",
      referredByUserId: "",
      referralCount: 0,
      referralEarnings: 0,
      banned: false,
      banReason: "",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("tournaments").doc("tour_ref_1").set({
      title: "Referral Cup",
      roomSerialNumber: 1,
      mode: "BR Solo",
      mapName: "Bermuda",
      entryFee: 30,
      prizePool: 500,
      perKillReward: 10,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today • 9:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const nowPast = new Date(Date.now() - 1000);

  // Self-referral fails
  await assertFails(
    bobDb.collection("players").doc(BOB_UID).update({
      referredByAuthUid: BOB_UID,
      referredByUserId: "0000000002",
      updatedAt: nowPast,
    })
  );

  // Atomic referral link: Bob -> Alice
  const refBatch = bobDb.batch();
  refBatch.update(bobDb.collection("players").doc(BOB_UID), {
    referredByAuthUid: ALICE_UID,
    referredByUserId: "0000000001",
    updatedAt: nowPast,
  });
  refBatch.update(bobDb.collection("players").doc(ALICE_UID), {
    referralCount: 1,
    updatedAt: nowPast,
  });
  await assertSucceeds(refBatch.commit());

  // Re-linking referral code once already set fails
  await assertFails(
    bobDb.collection("players").doc(BOB_UID).update({
      referredByAuthUid: "someone_else",
      referredByUserId: "0000000009",
      updatedAt: nowPast,
    })
  );

  // Bob joins ৳30 match -> Alice automatically receives ৳0.30 (1%) commission
  const regId = `tour_ref_1_${BOB_UID}`;
  const joinBatch = bobDb.batch();
  joinBatch.update(bobDb.collection("players").doc(BOB_UID), {
    walletBalance: 70,
    matchesPlayed: 1,
    updatedAt: nowPast,
  });
  joinBatch.update(bobDb.collection("tournaments").doc("tour_ref_1"), {
    joinedCount: 1,
    updatedAt: nowPast,
  });
  joinBatch.set(bobDb.collection("registrations").doc(regId), {
    tournamentId: "tour_ref_1",
    authUid: BOB_UID,
    userId: "0000000002",
    inGameName: "BobJoiner",
    ffUid: "222222222",
    teamSize: 1,
    teammateNames: "",
    teammateUids: "",
    slotNumber: 1,
    entryFeePaid: 30,
    killsAwarded: 0,
    prizeWon: 0,
    createdAt: nowPast,
    updatedAt: nowPast,
  });
  joinBatch.set(bobDb.collection("leaderboard_entries").doc(BOB_UID), {
    authUid: BOB_UID,
    userId: "0000000002",
    playerName: "BobJoiner",
    matchesPlayed: 1,
    totalWon: 0,
    monthlyWon: 0,
    updatedAt: nowPast,
  });
  joinBatch.set(bobDb.collection("wallet_transactions").doc("tx_entry_bob_1"), {
    authUid: BOB_UID,
    userId: "0000000002",
    type: "ENTRY_FEE",
    amount: 30,
    method: "Arena Wallet",
    accountOrSender: "Referral Cup",
    referenceCode: "MATCH-tour_ref_1",
    status: "COMPLETED",
    note: "Entry fee",
    createdAt: nowPast,
    updatedAt: nowPast,
  });
  joinBatch.update(bobDb.collection("players").doc(ALICE_UID), {
    walletBalance: 100.4,
    referralEarnings: 0.3,
    lastCommissionRegId: regId,
    updatedAt: nowPast,
  });
  joinBatch.set(bobDb.collection("wallet_transactions").doc("tx_ref_bonus_1"), {
    authUid: ALICE_UID,
    userId: "0000000001",
    type: "REFERRAL_BONUS",
    amount: 0.3,
    method: "Referral 1%",
    accountOrSender: "0000000002",
    referenceCode: "REF-tour_ref_1",
    status: "COMPLETED",
    note: "1% commission from BobJoiner",
    createdAt: nowPast,
    updatedAt: nowPast,
  });
  await assertSucceeds(joinBatch.commit());
});

test("Players can update their own registration Free Fire Name & UID until 10 minutes before match start", async () => {
  const now = Date.now();
  const past = new Date(now - 5000);
  const startFarMs = now + 20 * 60 * 1000; // 20 mins ahead -> editable
  const startSoonMs = now + 5 * 60 * 1000; // 5 mins ahead -> locked (<10m)

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      email: "alice@gmail.com",
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "AliceFF",
      ffUid: "111111111",
      walletBalance: 100,
      totalWon: 0,
      matchesPlayed: 1,
      banned: false,
      banReason: "",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("tournaments").doc("tour_edit_open").set({
      title: "Open Edit Squad",
      roomSerialNumber: 20,
      mode: "BR Squad",
      mapName: "Bermuda",
      entryFee: 40,
      prizePool: 500,
      perKillReward: 10,
      maxSlots: 48,
      joinedCount: 1,
      matchTimeText: "Later",
      matchStartEpochMs: startFarMs,
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("tournaments").doc("tour_edit_locked").set({
      title: "Locked Edit Squad",
      roomSerialNumber: 21,
      mode: "BR Squad",
      mapName: "Bermuda",
      entryFee: 40,
      prizePool: 500,
      perKillReward: 10,
      maxSlots: 48,
      joinedCount: 1,
      matchTimeText: "Soon",
      matchStartEpochMs: startSoonMs,
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("registrations").doc(`tour_edit_open_${ALICE_UID}`).set({
      tournamentId: "tour_edit_open",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "OldLeader",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "Old2, Old3, Old4",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      entryFeePaid: 40,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("registrations").doc(`tour_edit_locked_${ALICE_UID}`).set({
      tournamentId: "tour_edit_locked",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "LockedLeader",
      ffUid: "111111111",
      teamSize: 4,
      teammateNames: "Lock2, Lock3, Lock4",
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      entryFeePaid: 40,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const nowPast = new Date(Date.now() - 500);

  // Owner updating Free Fire names & UIDs >10m before start succeeds
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_edit_open_${ALICE_UID}`).update({
      inGameName: "NewLeader",
      ffUid: "999999991",
      teammateNames: "NewMate2, NewMate3, NewMate4",
      teammateUids: "999999992, 999999993, 999999994",
      updatedAt: nowPast,
    })
  );

  // Tampering with slotNumber or prizeWon fails
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_edit_open_${ALICE_UID}`).update({
      slotNumber: 2,
      updatedAt: nowPast,
    })
  );

  // Another user cannot edit Alice's registration
  await assertFails(
    bobDb.collection("registrations").doc(`tour_edit_open_${ALICE_UID}`).update({
      inGameName: "Hijacked",
      updatedAt: nowPast,
    })
  );

  // Within 10 minutes of match start -> rejected
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_edit_locked_${ALICE_UID}`).update({
      inGameName: "LateLeader",
      ffUid: "888888881",
      teammateNames: "Late2, Late3, Late4",
      teammateUids: "888888882, 888888883, 888888884",
      updatedAt: nowPast,
    })
  );
});

test("Only admin can launch, toggle, and delete promo_banners; signed-in players can read with limit <= 30", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const nowPast = new Date(Date.now() - 500);

  // Admin can create a custom ad banner with gallery Base64 image
  await assertSucceeds(
    adminDb.collection("promo_banners").doc("ad_banner_1").set({
      placement: "WELCOME",
      title: "Weekend Mega Cup",
      subtitle: "Win ৳5,000 Prize Pool",
      ctaLabel: "Join Now",
      targetAction: "matches",
      actionUrl: "",
      imageUrl: "",
      imageBase64: "/9j/4AAQSkZJRgABAQAAAQABAAD",
      active: true,
      sortOrder: 1,
      createdAt: nowPast,
      updatedAt: nowPast,
    })
  );

  // Empty image (neither imageBase64 nor imageUrl) fails even for admin
  await assertFails(
    adminDb.collection("promo_banners").doc("ad_banner_empty").set({
      placement: "HOME",
      title: "Empty Ad",
      subtitle: "",
      ctaLabel: "",
      targetAction: "none",
      actionUrl: "",
      imageUrl: "",
      imageBase64: "",
      active: true,
      sortOrder: 2,
      createdAt: nowPast,
      updatedAt: nowPast,
    })
  );

  // Signed-in players can list promo_banners with limit(30) and get single banner
  await assertSucceeds(aliceDb.collection("promo_banners").limit(30).get());
  await assertSucceeds(aliceDb.collection("promo_banners").doc("ad_banner_1").get());

  // Unauthenticated reads fail
  await assertFails(unauthDb.collection("promo_banners").limit(30).get());

  // Non-admin player cannot create, update, or delete promo_banners
  await assertFails(
    aliceDb.collection("promo_banners").doc("ad_hijack").set({
      placement: "BOTH",
      title: "Player Ad",
      subtitle: "",
      ctaLabel: "",
      targetAction: "matches",
      actionUrl: "",
      imageUrl: "https://example.com/ad.png",
      imageBase64: "",
      active: true,
      sortOrder: 1,
      createdAt: nowPast,
      updatedAt: nowPast,
    })
  );
  await assertFails(
    aliceDb.collection("promo_banners").doc("ad_banner_1").update({
      active: false,
      updatedAt: nowPast,
    })
  );
  await assertFails(aliceDb.collection("promo_banners").doc("ad_banner_1").delete());

  // Admin can toggle active status and delete
  await assertSucceeds(
    adminDb.collection("promo_banners").doc("ad_banner_1").update({
      active: false,
      updatedAt: nowPast,
    })
  );
  await assertSucceeds(adminDb.collection("promo_banners").doc("ad_banner_1").delete());
});


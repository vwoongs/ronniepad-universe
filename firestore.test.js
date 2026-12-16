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

function validUserState(uid, now) {
  return {
    userId: uid,
    displayName: "Ronnie",
    username: "ronniepad",
    bioStatus: "Soñando en rosa... ♡",
    pronouns: "ella/she",
    aboutMe: "A little space for all the things you love.",
    hobbies: "Leer, escuchar música, jugar ♡",
    favorites: "K-pop, pastel, café, gatos ♡",
    favoriteCharacterId: "jasper",
    profileThemeId: "coquette_pink",
    activeCompanionId: "jasper",
    equippedOutfitId: "outfit_bunny",
    equippedHairId: "hair_wavy_brown",
    equippedTopId: "top_bunny_hoodie",
    equippedBottomId: "bottom_pleated_skirt",
    equippedShoesId: "shoes_mary_janes",
    equippedAccessoryId: "acc_pink_clip",
    bedFurnitureId: "bed_lavender",
    wallFurnitureId: "wall_fairy_lights",
    plantFurnitureId: "plant_tulips",
    rugFurnitureId: "rug_cloud",
    lampFurnitureId: "lamp_star",
    coins: 2450,
    gems: 350,
    energy: 45,
    maxEnergy: 100,
    lastEnergyEpochMs: Date.now() - 5000,
    playerLevel: 1,
    playerXp: 0,
    lastDailyGiftDate: "",
    pomodoroSessions: 0,
    pomodoroEndEpochMs: 0,
    pomodoroMode: "study",
    unlockedOutfits: ["outfit_bunny"],
    unlockedFurniture: ["bed_lavender"],
    unlockedCGs: [],
    unlockedTitles: [],
    equippedTitle: "",
    redeemedCodes: [],
    soundEnabled: true,
    animationsEnabled: true,
    showRonnie: true,
    showCompanion: true,
    companionOutfits: ["jasper:comp_hoodie"],
    unlockedStickers: ["stk_star_pillow", "stk_cat"],
    placedStickers: ["p1:stk_star_pillow:0.20:0.78"],
    preferredCurrencyId: "coins",
    volumeLevel: 80,
    largeTextEnabled: false,
    highContrastEnabled: false,
    themeShadeMode: "light",
    themeAccentId: "pink",
    ronnieSkinId: "skin_ronnie_classic",
    profileIconType: "skin",
    profileIconValue: "skin_ronnie_classic",
    profileBannerType: "preset",
    profileBannerValue: "banner_jasper",
    relationshipMode: "Enamorada de",
    relationshipCompanionId: "jasper",
    relationshipCustomText: "",
    blogSubtitle: "Mi pequeño rincón digital",
    aboutTitle: "Sobre mí",
    hobbiesTitle: "Mis pasatiempos",
    favoritesTitle: "Mis favoritos",
    customSectionTitle: "Diario del blog",
    customSectionBody: "Decorando mi espacio y coleccionando recuerdos.",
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write any Ronniepad data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserState(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("boardCells").get());
});

test("Owner can create and update UserState, but cross-user and tampered writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserState(ALICE_UID, created)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 2600,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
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

  // Reject cross-user read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coins: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("BoardCells, Companions, Orders, Notes, and immutable Transactions enforce rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Empty subcollection list works for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("boardCells").get());

  // BoardCell create & update
  const cellRef = aliceDb.collection("users").doc(ALICE_UID).collection("boardCells").doc("r0_c0");
  await assertSucceeds(
    cellRef.set({
      row: 0,
      col: 0,
      chainId: "music",
      tier: 1,
      storageSlot: false,
      updatedAt: now,
    })
  );
  await assertFails(
    cellRef.set({
      row: 12,
      col: 0,
      chainId: "music",
      tier: 1,
      storageSlot: false,
      updatedAt: now,
    })
  );

  // Expanded storage slot cell works beyond col 6
  const storageCellRef = aliceDb.collection("users").doc(ALICE_UID).collection("boardCells").doc("s_12");
  await assertSucceeds(
    storageCellRef.set({
      row: 1,
      col: 5,
      chainId: "baking",
      tier: 2,
      storageSlot: true,
      updatedAt: now,
    })
  );

  // Companion progress
  const compRef = aliceDb.collection("users").doc(ALICE_UID).collection("companions").doc("jasper");
  await assertSucceeds(
    compRef.set({
      companionId: "jasper",
      affinityPoints: 120,
      affinityLevel: 3,
      completedEpisodes: ["ep_00", "ep_01"],
      unlockedBranches: ["ep_02_a"],
      savedChoices: ["ep_02:B"],
      trueRouteCompleted: false,
      specialCoins: 60,
      updatedAt: now,
    })
  );

  // LoveOrder terminal completion lock & rejection replacement
  const orderRef = aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1");
  await assertSucceeds(
    orderRef.set({
      requesterId: "jasper",
      specialOrder: true,
      requiredItemKeys: ["music:2", "gaming:2"],
      rewardType: "boy_coin",
      rewardAmount: 60,
      affinityReward: 10,
      completed: false,
      templateId: "chat_jasper_night",
      cooldownUntilEpochMs: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(orderRef.update({ completed: true, updatedAt: new Date(Date.now() - 500) }));
  // Cannot re-open or re-complete terminal order
  await assertFails(orderRef.update({ completed: false, updatedAt: new Date(Date.now() - 200) }));

  // Note create & update
  const noteRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1");
  await assertSucceeds(
    noteRef.set({
      title: "Ideas para mi cuarto",
      content: "Usar luces lavanda",
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    noteRef.update({
      title: "Ideas de decoración",
      content: "Usar luces lavanda y tulipanes",
      pinned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Transaction append-only
  const txRef = aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_ad_1");
  await assertSucceeds(
    txRef.set({
      txType: "rewarded_ad",
      productId: "admob_energy_30",
      gemsGranted: 0,
      coinsGranted: 0,
      energyGranted: 30,
      createdAt: now,
    })
  );
  await assertFails(txRef.update({ gemsGranted: 9999 }));
  await assertFails(txRef.delete());

  // Cross-user isolation on subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
});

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
const ADMIN_EMAIL = "semprunveronica77@gmail.com";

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
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("modules").doc("appearance").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("modules").doc("cycleTracker").get());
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

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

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

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("boardCells").get());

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
  await assertFails(orderRef.update({ completed: false, updatedAt: new Date(Date.now() - 200) }));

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

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
});

test("New cloud modules (appearance, cycle, calendar, affinityLimits, myworldMeta) validate and isolate", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("modules").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("appearance").set({
      settingsAdvancedMode: false,
      backgroundStyleType: "solid",
      backgroundGradientType: "vertical",
      backgroundGradientStartArgb: 4294964473,
      backgroundGradientEndArgb: 4293581311,
      backgroundImageFileName: "",
      buttonStyleType: "gradient",
      buttonGradientType: "horizontal",
      useCustomButtonColors: false,
      customButtonPrimaryArgb: 4290800795,
      customButtonSecondaryArgb: 4288377551,
      patternId: "hearts",
      patternScale: 1.6,
      useCustomAccent: false,
      customAccentArgb: 4290800795,
      useCustomBackground: false,
      customBackgroundArgb: 4294964473,
      textColorMode: "auto",
      customTextArgb: 4283052359,
      fontFamilyId: "sans_serif",
      boldTextEnabled: false,
      relaxedReadingEnabled: false,
      hapticFeedbackEnabled: true,
      vnReaderThemeMode: "theme",
      vnTextAlign: "justify",
      vnTextSizeSp: 16,
      roomName: "A cozy place",
      ordersChatThemeId: "android",
      ordersChatBgType: "doodle",
      ordersChatBgColorArgb: 0,
      ordersChatBgDoodle: true,
      ordersChatBgImageFileName: "",
      boyCustomColorsJson: "{}",
      updatedAt: now,
    })
  );

  // Reject invalid chat theme
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("appearance").update({
      ordersChatThemeId: "invalid_os",
      updatedAt: now,
    })
  );

  // Cycle Tracker & Medical Appointments (separate toggles)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("cycleTracker").set({
      isModuleEnabled: true,
      isMedicalModuleEnabled: false,
      notificationsEnabled: true,
      homeDialoguesEnabled: true,
      cycleLengthDays: 28,
      periodDurationDays: 5,
      cycleStartsJson: "[]",
      checkInsJson: "[]",
      remindersJson: "[]",
      medicalAppointmentsJson: "[]",
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("cycleTracker").update({
      cycleLengthDays: 99,
      updatedAt: now,
    })
  );

  // Calendar module
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("calendar").set({
      googleCalendarLinked: false,
      googleAccountLabel: "",
      customEventsJson: "[]",
      remindersJson: "[]",
      updatedAt: now,
    })
  );

  // Affinity limits
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("affinityLimits").set({
      limitsJson: "{}",
      updatedAt: now,
    })
  );

  // MyWorld meta
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("myworldMeta").set({
      customAvatarsJson: "{}",
      hiddenGalleryJson: "[]",
      boyStatusesJson: "{}",
      updatedAt: now,
    })
  );

  // Unknown module rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("unknownModule").set({
      foo: "bar",
      updatedAt: now,
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("modules").doc("cycleTracker").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("modules").doc("appearance").get());
});

test("JournalExtras, ProfilePosts, MyworldPosts, and Admin-only CreatorStories enforce rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ALICE_UID, { email: ADMIN_EMAIL }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalExtras").doc("note_1").set({
      subtitle: "Día lluvioso",
      stickerIds: ["j_heart", "j_coffee"],
      imageFileName: "",
      themeId: "old_notebook",
      customBgType: "theme",
      customBgColorArgb: 0,
      customBgImageFileName: "",
      customTextColorArgb: 0,
      customTitleColorArgb: 0,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profilePosts").doc("post_1").set({
      body: "Decorando mi cuarto pastel ♡",
      tag: "Mood",
      imageFileName: "",
      imageFileNames: [],
      createdAtEpochMs: Date.now() - 5000,
      liked: true,
      likesCount: 1,
      reposted: false,
      repostsCount: 0,
      bookmarked: false,
      isPinned: true,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("myworldPosts").doc("tweet_jasper_1").set({
      authorId: "jasper",
      authorType: "boy",
      body: "Optimizando el motor del tablero.",
      imageFileNames: [],
      tag: "Gaming",
      createdAtEpochMs: Date.now() - 5000,
      likedByRonnie: true,
      likesCount: 89,
      bookmarkedByRonnie: false,
      isPinned: false,
      replyToTweetId: "",
      replyOptions: ["Genial"],
      replyAffinities: [20],
      hasReplied: false,
      likedByBoyIds: [],
      isPrivate: false,
      visibleBoyIds: [],
      updatedAt: now,
    })
  );

  // Non-admin cannot write creatorStories or creatorMeta
  const storyPayload = {
    companionId: "jasper",
    branchSlot: "main",
    title: "Capítulo Especial",
    subtitle: "Escrito en el estudio",
    isBranchB: false,
    unlockSpecialCoins: 0,
    requiredAffinityLevel: 1,
    isTrueRouteFinale: false,
    nodesJson: "[]",
    updatedAt: now,
  };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("creatorStories").doc("custom_1").set(storyPayload)
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("creatorMeta").set({
      hiddenEpisodeIds: ["ep_01"],
      updatedAt: now,
    })
  );

  // Admin owner can write creatorStories & creatorMeta
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("creatorStories").doc("custom_1").set(storyPayload)
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("modules").doc("creatorMeta").set({
      hiddenEpisodeIds: ["ep_01"],
      updatedAt: now,
    })
  );

  // Cross-user cannot read
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profilePosts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("creatorStories").get());
});

test("Global content catalog is readable by all players and writable ONLY by Admin", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ALICE_UID, { email: ADMIN_EMAIL }).firestore();
  const now = new Date(Date.now() - 1000);

  const story = {
    companionId: "jasper",
    branchSlot: "main",
    title: "Capítulo Global",
    subtitle: "Publicado desde la app",
    isBranchB: false,
    unlockSpecialCoins: 0,
    requiredAffinityLevel: 1,
    isTrueRouteFinale: false,
    nodesJson: "[]",
    updatedAt: now,
  };
  const globalPost = {
    authorId: "ronniepad_news",
    authorType: "news",
    body: "¡Nuevo capítulo disponible para todos! ♡",
    imageFileNames: [],
    tag: "CozyNews",
    createdAtEpochMs: Date.now() - 5000,
    likesCount: 25,
    isPinned: false,
    replyOptions: [],
    replyAffinities: [],
    updatedAt: now,
  };
  const communityCfg = {
    title: "Ronniepad ♡",
    subtitle: "Síguenos en redes",
    linksJson: "[]",
    updatedAt: now,
  };

  // Non-admin writes denied
  await assertFails(aliceDb.collection("globalStories").doc("g_1").set(story));
  await assertFails(aliceDb.collection("globalContent").doc("storiesMeta").set({ hiddenEpisodeIds: [], updatedAt: now }));
  await assertFails(aliceDb.collection("globalMyworldPosts").doc("gp_1").set(globalPost));
  await assertFails(aliceDb.collection("globalConfig").doc("community").set(communityCfg));

  // Admin writes allowed
  await assertSucceeds(adminDb.collection("globalStories").doc("g_1").set(story));
  await assertSucceeds(adminDb.collection("globalContent").doc("storiesMeta").set({ hiddenEpisodeIds: [], updatedAt: now }));
  await assertSucceeds(adminDb.collection("globalMyworldPosts").doc("gp_1").set(globalPost));
  await assertSucceeds(adminDb.collection("globalConfig").doc("community").set(communityCfg));

  // Anyone (signed-in or guest web) can read published catalog
  await assertSucceeds(guestDb.collection("globalStories").doc("g_1").get());
  await assertSucceeds(aliceDb.collection("globalStories").get());
  await assertSucceeds(guestDb.collection("globalContent").doc("storiesMeta").get());
  await assertSucceeds(guestDb.collection("globalMyworldPosts").get());
  await assertSucceeds(guestDb.collection("globalConfig").doc("community").get());
});


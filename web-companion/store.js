import {
  COMPANIONS,
  createSeedTweets,
  createStarterOrders
} from "./catalog.js";
import {
  ADMIN_EMAILS,
  FIRESTORE_DATABASE_ID,
  RONNIEPAD_FIREBASE_CONFIG,
  isFirebaseWebConfigured
} from "./firebase-config.js";

const GUEST_STORAGE_KEY = "ronniepad_guest_v1";

export function createDefaultState(displayName = "Ronnie", pronouns = "ella/she", accentId = "pink") {
  const now = Date.now();
  const safeName = String(displayName || "Ronnie").trim().slice(0, 40) || "Ronnie";
  const safePronouns = String(pronouns || "ella/she").trim().slice(0, 30);
  const companions = {};
  for (const c of COMPANIONS) {
    companions[c.id] = {
      companionId: c.id,
      affinityPoints: c.id === "jasper" ? 40 : 10,
      affinityLevel: 1,
      completedEpisodes: [],
      unlockedBranches: [],
      savedChoices: [],
      trueRouteCompleted: false,
      specialCoins: c.id === "jasper" ? 40 : 20
    };
  }
  return {
    user: {
      userId: "guest_local",
      displayName: safeName,
      username: "ronniepad",
      bioStatus: "Soñando en rosa... ♡",
      pronouns: safePronouns,
      aboutMe: "Un pequeño espacio para todas las cosas que amo.",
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
      energy: 60,
      maxEnergy: 100,
      lastEnergyEpochMs: now,
      playerLevel: 1,
      playerXp: 0,
      lastDailyGiftDate: "",
      pomodoroSessions: 0,
      pomodoroEndEpochMs: 0,
      pomodoroMode: "study",
      unlockedOutfits: ["outfit_bunny", "outfit_coquette"],
      unlockedFurniture: ["bed_lavender", "wall_fairy_lights", "plant_tulips", "rug_cloud", "lamp_star"],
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
      themeShadeMode: "medium",
      themeAccentId: accentId || "pink",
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
      customSectionBody: "Decorando mi espacio y coleccionando recuerdos."
    },
    appearance: {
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
      fontFamilyId: "rounded",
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
      boyCustomColorsJson: "{}"
    },
    boardCells: [],
    companions,
    orders: createStarterOrders(),
    notes: [],
    journalExtras: {},
    cycleTracker: {
      isModuleEnabled: false,
      isMedicalModuleEnabled: false,
      notificationsEnabled: false,
      homeDialoguesEnabled: false,
      cycleLengthDays: 28,
      periodDurationDays: 5,
      cycleStarts: [],
      checkIns: [],
      reminders: [],
      medicalAppointments: []
    },
    calendar: {
      googleCalendarLinked: false,
      googleAccountLabel: "",
      customEvents: [],
      reminders: []
    },
    profilePosts: [],
    myworldPosts: createSeedTweets(),
    creatorStories: [],
    community: {
      title: "Ronniepad ♡ — \"A little space for all the things you love.\"",
      subtitle: "Un refugio visual pastel donde coleccionas momentos con Jasper, Johannes, June, Jiwan, Dante y J.T. ♡",
      links: [
        { id: "social_instagram", label: "Instagram", handle: "@ronniepad.app", url: "", platform: "instagram" },
        { id: "social_tiktok", label: "TikTok", handle: "@ronniepad", url: "", platform: "tiktok" },
        { id: "social_x", label: "X / Twitter", handle: "@ronniepad", url: "", platform: "x" },
        { id: "social_youtube", label: "YouTube", handle: "Ronniepad", url: "", platform: "youtube" }
      ]
    }
  };
}

export function loadGuestState() {
  try {
    const raw = localStorage.getItem(GUEST_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed || typeof parsed !== "object" || !parsed.user) return null;
    const base = createDefaultState(parsed.user.displayName, parsed.user.pronouns, parsed.user.themeAccentId);
    return {
      ...base,
      ...parsed,
      user: { ...base.user, ...parsed.user },
      appearance: { ...base.appearance, ...(parsed.appearance || {}) },
      companions: { ...base.companions, ...(parsed.companions || {}) },
      cycleTracker: { ...base.cycleTracker, ...(parsed.cycleTracker || {}) },
      calendar: { ...base.calendar, ...(parsed.calendar || {}) },
      journalExtras: parsed.journalExtras || {},
      boardCells: Array.isArray(parsed.boardCells) ? parsed.boardCells : [],
      orders: Array.isArray(parsed.orders) ? parsed.orders : base.orders,
      notes: Array.isArray(parsed.notes) ? parsed.notes : [],
      profilePosts: Array.isArray(parsed.profilePosts) ? parsed.profilePosts : [],
      myworldPosts: Array.isArray(parsed.myworldPosts) ? parsed.myworldPosts : base.myworldPosts,
      creatorStories: Array.isArray(parsed.creatorStories) ? parsed.creatorStories : [],
      community: parsed.community ? { ...base.community, ...parsed.community } : base.community
    };
  } catch {
    return null;
  }
}

export function saveGuestState(state) {
  try {
    localStorage.setItem(GUEST_STORAGE_KEY, JSON.stringify(state));
    return true;
  } catch {
    return false;
  }
}

export function clearGuestState() {
  try {
    localStorage.removeItem(GUEST_STORAGE_KEY);
  } catch {
    // ignore storage errors
  }
}

export function downloadBackupJson(state, filename = "ronniepad-respaldo.json") {
  const blob = new Blob([JSON.stringify(state, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export function isAdminEmail(email) {
  return ADMIN_EMAILS.includes(String(email || "").trim().toLowerCase());
}

function safeJsonParse(raw, fallback) {
  try {
    const val = JSON.parse(raw || "");
    return val ?? fallback;
  } catch {
    return fallback;
  }
}

function safeDocId(raw) {
  return String(raw || "item").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 120) || "item";
}

/**
 * Dynamically loads Firebase JS SDK v10.14.1 from official Google CDN only when
 * the web config has been populated, keeping Guest Mode zero-dependency and instant.
 */
export class CloudSyncClient {
  constructor() {
    this.ready = false;
    this.auth = null;
    this.db = null;
    this.sdk = null;
    this.unsubs = [];
    this.currentUid = null;
    this.currentEmail = null;
  }

  async init() {
    if (this.ready) return true;
    if (!isFirebaseWebConfigured()) return false;
    const [appMod, authMod, fsMod] = await Promise.all([
      import("https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js"),
      import("https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js"),
      import("https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js")
    ]);
    const app = appMod.getApps().length
      ? appMod.getApp()
      : appMod.initializeApp(RONNIEPAD_FIREBASE_CONFIG);
    this.auth = authMod.getAuth(app);
    this.db = fsMod.getFirestore(app, FIRESTORE_DATABASE_ID);
    this.sdk = { appMod, authMod, fsMod };
    this.ready = true;
    return true;
  }

  observeAuth(cb) {
    if (!this.ready) return () => {};
    return this.sdk.authMod.onAuthStateChanged(this.auth, cb);
  }

  async signInWithGoogle() {
    await this.init();
    if (!this.ready) {
      throw new Error("Falta completar apiKey y appId en web-companion/firebase-config.js.");
    }
    const provider = new this.sdk.authMod.GoogleAuthProvider();
    const res = await this.sdk.authMod.signInWithPopup(this.auth, provider);
    return res.user;
  }

  async signOut() {
    this.detachListeners();
    if (this.ready) {
      await this.sdk.authMod.signOut(this.auth);
    }
    this.currentUid = null;
    this.currentEmail = null;
  }

  detachListeners() {
    for (const unsub of this.unsubs) {
      try { unsub(); } catch { /* noop */ }
    }
    this.unsubs = [];
  }

  async userCloudDocExists(uid) {
    const { doc, getDoc } = this.sdk.fsMod;
    const snap = await getDoc(doc(this.db, "users", uid));
    return snap.exists();
  }

  buildUserPayload(uid, userState, isCreate = false) {
    const { serverTimestamp } = this.sdk.fsMod;
    const payload = {
      userId: uid,
      displayName: String(userState.displayName || "Ronnie").slice(0, 40) || "Ronnie",
      username: String(userState.username || "ronniepad").slice(0, 30) || "ronniepad",
      bioStatus: String(userState.bioStatus || "").slice(0, 120),
      pronouns: String(userState.pronouns || "").slice(0, 30),
      aboutMe: String(userState.aboutMe || "").slice(0, 200),
      hobbies: String(userState.hobbies || "").slice(0, 200),
      favorites: String(userState.favorites || "").slice(0, 200),
      favoriteCharacterId: String(userState.favoriteCharacterId || "jasper"),
      profileThemeId: String(userState.profileThemeId || "coquette_pink"),
      activeCompanionId: String(userState.activeCompanionId || "jasper"),
      equippedOutfitId: String(userState.equippedOutfitId || ""),
      equippedHairId: String(userState.equippedHairId || "hair_wavy_brown"),
      equippedTopId: String(userState.equippedTopId || "top_bunny_hoodie"),
      equippedBottomId: String(userState.equippedBottomId || "bottom_pleated_skirt"),
      equippedShoesId: String(userState.equippedShoesId || "shoes_mary_janes"),
      equippedAccessoryId: String(userState.equippedAccessoryId || ""),
      bedFurnitureId: String(userState.bedFurnitureId || "bed_lavender"),
      wallFurnitureId: String(userState.wallFurnitureId || "wall_fairy_lights"),
      plantFurnitureId: String(userState.plantFurnitureId || "plant_tulips"),
      rugFurnitureId: String(userState.rugFurnitureId || "rug_cloud"),
      lampFurnitureId: String(userState.lampFurnitureId || "lamp_star"),
      coins: Math.max(0, Math.min(100000000, Math.round(Number(userState.coins) || 0))),
      gems: Math.max(0, Math.min(10000000, Math.round(Number(userState.gems) || 0))),
      energy: Math.max(0, Math.min(1000, Math.round(Number(userState.energy) || 0))),
      maxEnergy: Math.max(10, Math.min(1000, Math.round(Number(userState.maxEnergy) || 100))),
      lastEnergyEpochMs: Math.max(0, Math.round(Number(userState.lastEnergyEpochMs) || Date.now())),
      playerLevel: Math.max(1, Math.min(999, Math.round(Number(userState.playerLevel) || 1))),
      playerXp: Math.max(0, Math.min(1000000, Math.round(Number(userState.playerXp) || 0))),
      lastDailyGiftDate: String(userState.lastDailyGiftDate || "").slice(0, 20),
      pomodoroSessions: Math.max(0, Math.round(Number(userState.pomodoroSessions) || 0)),
      pomodoroEndEpochMs: Math.max(0, Math.round(Number(userState.pomodoroEndEpochMs) || 0)),
      pomodoroMode: ["study", "short_break", "long_break"].includes(userState.pomodoroMode) ? userState.pomodoroMode : "study",
      unlockedOutfits: (userState.unlockedOutfits || []).slice(0, 100),
      unlockedFurniture: (userState.unlockedFurniture || []).slice(0, 100),
      unlockedCGs: (userState.unlockedCGs || []).slice(0, 100),
      unlockedTitles: (userState.unlockedTitles || []).slice(0, 50),
      equippedTitle: String(userState.equippedTitle || ""),
      redeemedCodes: (userState.redeemedCodes || []).slice(0, 100),
      soundEnabled: Boolean(userState.soundEnabled),
      animationsEnabled: Boolean(userState.animationsEnabled),
      showRonnie: Boolean(userState.showRonnie),
      showCompanion: Boolean(userState.showCompanion),
      companionOutfits: (userState.companionOutfits || []).slice(0, 30),
      unlockedStickers: (userState.unlockedStickers || []).slice(0, 100),
      placedStickers: (userState.placedStickers || []).slice(0, 40),
      preferredCurrencyId: String(userState.preferredCurrencyId || "coins"),
      volumeLevel: Math.max(0, Math.min(100, Math.round(Number(userState.volumeLevel) || 80))),
      largeTextEnabled: Boolean(userState.largeTextEnabled),
      highContrastEnabled: Boolean(userState.highContrastEnabled),
      themeShadeMode: ["light", "medium", "dark"].includes(userState.themeShadeMode) ? userState.themeShadeMode : "medium",
      themeAccentId: String(userState.themeAccentId || "pink"),
      ronnieSkinId: String(userState.ronnieSkinId || "skin_ronnie_classic").slice(0, 40),
      profileIconType: ["skin", "character", "local"].includes(userState.profileIconType) ? userState.profileIconType : "skin",
      profileIconValue: String(userState.profileIconValue || "skin_ronnie_classic").slice(0, 100),
      profileBannerType: ["preset", "cg", "local"].includes(userState.profileBannerType) ? userState.profileBannerType : "preset",
      profileBannerValue: String(userState.profileBannerValue || "banner_jasper").slice(0, 100),
      relationshipMode: String(userState.relationshipMode || "Enamorada de").slice(0, 40),
      relationshipCompanionId: String(userState.relationshipCompanionId || "jasper").slice(0, 40),
      relationshipCustomText: String(userState.relationshipCustomText || "").slice(0, 120),
      blogSubtitle: String(userState.blogSubtitle || "").slice(0, 80),
      aboutTitle: String(userState.aboutTitle || "Sobre mí").slice(0, 40),
      hobbiesTitle: String(userState.hobbiesTitle || "Mis pasatiempos").slice(0, 40),
      favoritesTitle: String(userState.favoritesTitle || "Mis favoritos").slice(0, 40),
      customSectionTitle: String(userState.customSectionTitle || "Diario del blog").slice(0, 40),
      customSectionBody: String(userState.customSectionBody || "").slice(0, 300),
      updatedAt: serverTimestamp()
    };
    if (isCreate) payload.createdAt = serverTimestamp();
    return payload;
  }

  async initializeOrMigrate(uid, displayName, guestStateToMigrate = null) {
    const { doc, writeBatch, serverTimestamp } = this.sdk.fsMod;
    const exists = await this.userCloudDocExists(uid);
    if (exists) return false;
    const seed = guestStateToMigrate || createDefaultState(displayName || "Ronnie");
    const batch = writeBatch(this.db);
    batch.set(doc(this.db, "users", uid), this.buildUserPayload(uid, seed.user, true));

    for (const cp of Object.values(seed.companions || {})) {
      batch.set(doc(this.db, "users", uid, "companions", safeDocId(cp.companionId)), {
        companionId: String(cp.companionId),
        affinityPoints: Math.max(0, Math.round(Number(cp.affinityPoints) || 0)),
        affinityLevel: Math.max(1, Math.round(Number(cp.affinityLevel) || 1)),
        completedEpisodes: (cp.completedEpisodes || []).slice(0, 100),
        unlockedBranches: (cp.unlockedBranches || []).slice(0, 100),
        savedChoices: (cp.savedChoices || []).slice(0, 200),
        trueRouteCompleted: Boolean(cp.trueRouteCompleted),
        specialCoins: Math.max(0, Math.round(Number(cp.specialCoins) || 0)),
        updatedAt: serverTimestamp()
      });
    }

    for (const cell of (seed.boardCells || []).slice(0, 63)) {
      batch.set(doc(this.db, "users", uid, "boardCells", safeDocId(cell.id)), {
        row: Math.round(Number(cell.row) || 0),
        col: Math.round(Number(cell.col) || 0),
        chainId: String(cell.chainId || "music").slice(0, 50),
        tier: Math.max(1, Math.min(10, Math.round(Number(cell.tier) || 1))),
        storageSlot: Boolean(cell.storageSlot),
        updatedAt: serverTimestamp()
      });
    }

    for (const ord of (seed.orders || []).slice(0, 10)) {
      batch.set(doc(this.db, "users", uid, "orders", safeDocId(ord.id)), {
        requesterId: String(ord.requesterId || "jasper").slice(0, 40),
        specialOrder: Boolean(ord.specialOrder),
        requiredItemKeys: (ord.requiredItemKeys || []).slice(0, 6),
        rewardType: ["coins", "gems", "boy_coin"].includes(ord.rewardType) ? ord.rewardType : "coins",
        rewardAmount: Math.max(1, Math.min(10000, Math.round(Number(ord.rewardAmount) || 20))),
        affinityReward: Math.max(0, Math.min(500, Math.round(Number(ord.affinityReward) || 0))),
        completed: Boolean(ord.completed),
        templateId: String(ord.templateId || "").slice(0, 60),
        cooldownUntilEpochMs: Math.max(0, Math.round(Number(ord.cooldownUntilEpochMs) || 0)),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    }

    for (const note of (seed.notes || []).slice(0, 40)) {
      batch.set(doc(this.db, "users", uid, "notes", safeDocId(note.id)), {
        title: String(note.title || "Nota").slice(0, 80) || "Nota",
        content: String(note.content || "").slice(0, 2000),
        pinned: Boolean(note.pinned),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    }

    await batch.commit();

    // Push auxiliary modules
    await this.pushAppearance(uid, seed.appearance);
    await this.pushCycleTracker(uid, seed.cycleTracker);
    await this.pushCalendar(uid, seed.calendar);
    for (const [noteId, ext] of Object.entries(seed.journalExtras || {})) {
      await this.pushJournalExtra(uid, noteId, ext);
    }
    for (const post of (seed.profilePosts || []).slice(0, 40)) {
      await this.pushProfilePost(uid, post);
    }
    for (const tweet of (seed.myworldPosts || []).slice(0, 40)) {
      await this.pushMyworldPost(uid, tweet);
    }
    return true;
  }

  subscribeAll(uid, email, onSlice) {
    this.detachListeners();
    this.currentUid = uid;
    this.currentEmail = email;
    const { doc, collection, onSnapshot } = this.sdk.fsMod;

    this.unsubs.push(
      onSnapshot(doc(this.db, "users", uid), (snap) => {
        if (snap.exists()) onSlice("user", snap.data(), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(doc(this.db, "users", uid, "modules", "appearance"), (snap) => {
        if (snap.exists()) onSlice("appearance", snap.data(), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(doc(this.db, "users", uid, "modules", "cycleTracker"), (snap) => {
        if (snap.exists()) {
          const d = snap.data();
          onSlice("cycleTracker", {
            isModuleEnabled: Boolean(d.isModuleEnabled),
            isMedicalModuleEnabled: Boolean(d.isMedicalModuleEnabled),
            notificationsEnabled: Boolean(d.notificationsEnabled),
            homeDialoguesEnabled: Boolean(d.homeDialoguesEnabled),
            cycleLengthDays: Number(d.cycleLengthDays) || 28,
            periodDurationDays: Number(d.periodDurationDays) || 5,
            cycleStarts: safeJsonParse(d.cycleStartsJson, []),
            checkIns: safeJsonParse(d.checkInsJson, []),
            reminders: safeJsonParse(d.remindersJson, []),
            medicalAppointments: safeJsonParse(d.medicalAppointmentsJson, [])
          }, snap.metadata.hasPendingWrites);
        }
      })
    );
    this.unsubs.push(
      onSnapshot(doc(this.db, "users", uid, "modules", "calendar"), (snap) => {
        if (snap.exists()) {
          const d = snap.data();
          onSlice("calendar", {
            googleCalendarLinked: Boolean(d.googleCalendarLinked),
            googleAccountLabel: String(d.googleAccountLabel || ""),
            customEvents: safeJsonParse(d.customEventsJson, []),
            reminders: safeJsonParse(d.remindersJson, [])
          }, snap.metadata.hasPendingWrites);
        }
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "boardCells"), (snap) => {
        onSlice("boardCells", snap.docs.map((d) => ({ id: d.id, ...d.data() })), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "companions"), (snap) => {
        const map = {};
        snap.docs.forEach((d) => { map[d.id] = { companionId: d.id, ...d.data() }; });
        onSlice("companions", map, snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "orders"), (snap) => {
        onSlice("orders", snap.docs.map((d) => ({ id: d.id, ...d.data() })), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "notes"), (snap) => {
        onSlice("notes", snap.docs.map((d) => ({ id: d.id, ...d.data() })), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "journalExtras"), (snap) => {
        const map = {};
        snap.docs.forEach((d) => { map[d.id] = d.data(); });
        onSlice("journalExtras", map, snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "profilePosts"), (snap) => {
        onSlice("profilePosts", snap.docs.map((d) => ({ id: d.id, ...d.data() })), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "users", uid, "myworldPosts"), (snap) => {
        const list = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        if (list.length > 0) onSlice("myworldPosts", list, snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "globalStories"), (snap) => {
        onSlice("creatorStories", snap.docs.map((d) => ({
          id: d.id,
          ...d.data(),
          nodes: safeJsonParse(d.data().nodesJson, [])
        })), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(collection(this.db, "globalMyworldPosts"), (snap) => {
        onSlice("globalMyworldPosts", snap.docs.map((d) => ({ id: d.id, ...d.data() })), snap.metadata.hasPendingWrites);
      })
    );
    this.unsubs.push(
      onSnapshot(doc(this.db, "globalConfig", "community"), (snap) => {
        if (snap.exists()) {
          const d = snap.data();
          onSlice("community", {
            title: String(d.title || "Ronniepad ♡"),
            subtitle: String(d.subtitle || ""),
            links: safeJsonParse(d.linksJson, [])
          }, snap.metadata.hasPendingWrites);
        }
      })
    );
  }

  async pushUserPatch(uid, patch) {
    const { doc, updateDoc, serverTimestamp } = this.sdk.fsMod;
    await updateDoc(doc(this.db, "users", uid), { ...patch, updatedAt: serverTimestamp() });
  }

  async pushAppearance(uid, a) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "modules", "appearance"), {
      settingsAdvancedMode: Boolean(a.settingsAdvancedMode),
      backgroundStyleType: ["solid", "gradient", "image"].includes(a.backgroundStyleType) ? a.backgroundStyleType : "solid",
      backgroundGradientType: ["vertical", "horizontal", "diagonal", "radial"].includes(a.backgroundGradientType) ? a.backgroundGradientType : "vertical",
      backgroundGradientStartArgb: Math.round(Number(a.backgroundGradientStartArgb) || 4294964473),
      backgroundGradientEndArgb: Math.round(Number(a.backgroundGradientEndArgb) || 4293581311),
      backgroundImageFileName: String(a.backgroundImageFileName || "").slice(0, 120),
      buttonStyleType: ["solid", "gradient"].includes(a.buttonStyleType) ? a.buttonStyleType : "gradient",
      buttonGradientType: ["vertical", "horizontal", "diagonal"].includes(a.buttonGradientType) ? a.buttonGradientType : "horizontal",
      useCustomButtonColors: Boolean(a.useCustomButtonColors),
      customButtonPrimaryArgb: Math.round(Number(a.customButtonPrimaryArgb) || 4290800795),
      customButtonSecondaryArgb: Math.round(Number(a.customButtonSecondaryArgb) || 4288377551),
      patternId: String(a.patternId || "hearts").slice(0, 30),
      patternScale: Math.max(0.5, Math.min(4.0, Number(a.patternScale) || 1.6)),
      useCustomAccent: Boolean(a.useCustomAccent),
      customAccentArgb: Math.round(Number(a.customAccentArgb) || 4290800795),
      useCustomBackground: Boolean(a.useCustomBackground),
      customBackgroundArgb: Math.round(Number(a.customBackgroundArgb) || 4294964473),
      textColorMode: String(a.textColorMode || "auto").slice(0, 30),
      customTextArgb: Math.round(Number(a.customTextArgb) || 4283052359),
      fontFamilyId: ["sans_serif", "serif", "rounded", "monospace"].includes(a.fontFamilyId) ? a.fontFamilyId : "rounded",
      boldTextEnabled: Boolean(a.boldTextEnabled),
      relaxedReadingEnabled: Boolean(a.relaxedReadingEnabled),
      hapticFeedbackEnabled: Boolean(a.hapticFeedbackEnabled),
      vnReaderThemeMode: ["light", "beige", "theme", "dark"].includes(a.vnReaderThemeMode) ? a.vnReaderThemeMode : "theme",
      vnTextAlign: ["justify", "right", "left", "center"].includes(a.vnTextAlign) ? a.vnTextAlign : "justify",
      vnTextSizeSp: Math.max(12, Math.min(28, Math.round(Number(a.vnTextSizeSp) || 16))),
      roomName: String(a.roomName || "A cozy place").trim().slice(0, 40) || "A cozy place",
      ordersChatThemeId: ["android", "ios", "retro", "whatsapp", "cozy"].includes(a.ordersChatThemeId) ? a.ordersChatThemeId : "android",
      ordersChatBgType: ["default", "doodle", "color", "image"].includes(a.ordersChatBgType) ? a.ordersChatBgType : "doodle",
      ordersChatBgColorArgb: Math.round(Number(a.ordersChatBgColorArgb) || 0),
      ordersChatBgDoodle: Boolean(a.ordersChatBgDoodle),
      ordersChatBgImageFileName: String(a.ordersChatBgImageFileName || "").slice(0, 120),
      boyCustomColorsJson: String(a.boyCustomColorsJson || "{}").slice(0, 4000),
      updatedAt: serverTimestamp()
    });
  }

  async pushCycleTracker(uid, c) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "modules", "cycleTracker"), {
      isModuleEnabled: Boolean(c.isModuleEnabled),
      isMedicalModuleEnabled: Boolean(c.isMedicalModuleEnabled),
      notificationsEnabled: Boolean(c.notificationsEnabled),
      homeDialoguesEnabled: Boolean(c.homeDialoguesEnabled),
      cycleLengthDays: Math.max(18, Math.min(45, Math.round(Number(c.cycleLengthDays) || 28))),
      periodDurationDays: Math.max(1, Math.min(12, Math.round(Number(c.periodDurationDays) || 5))),
      cycleStartsJson: JSON.stringify(c.cycleStarts || []).slice(0, 50000),
      checkInsJson: JSON.stringify(c.checkIns || []).slice(0, 100000),
      remindersJson: JSON.stringify(c.reminders || []).slice(0, 50000),
      medicalAppointmentsJson: JSON.stringify(c.medicalAppointments || []).slice(0, 60000),
      updatedAt: serverTimestamp()
    });
  }

  async pushCalendar(uid, cal) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "modules", "calendar"), {
      googleCalendarLinked: Boolean(cal.googleCalendarLinked),
      googleAccountLabel: String(cal.googleAccountLabel || "").slice(0, 120),
      customEventsJson: JSON.stringify(cal.customEvents || []).slice(0, 80000),
      remindersJson: JSON.stringify(cal.reminders || []).slice(0, 80000),
      updatedAt: serverTimestamp()
    });
  }

  async pushBoardCell(uid, cell) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "boardCells", safeDocId(cell.id)), {
      row: Math.round(Number(cell.row) || 0),
      col: Math.round(Number(cell.col) || 0),
      chainId: String(cell.chainId || "music").slice(0, 50),
      tier: Math.max(1, Math.min(10, Math.round(Number(cell.tier) || 1))),
      storageSlot: Boolean(cell.storageSlot),
      updatedAt: serverTimestamp()
    });
  }

  async deleteBoardCell(uid, cellId) {
    const { doc, deleteDoc } = this.sdk.fsMod;
    await deleteDoc(doc(this.db, "users", uid, "boardCells", safeDocId(cellId)));
  }

  async pushCompanion(uid, cp) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "companions", safeDocId(cp.companionId)), {
      companionId: String(cp.companionId),
      affinityPoints: Math.max(0, Math.round(Number(cp.affinityPoints) || 0)),
      affinityLevel: Math.max(1, Math.round(Number(cp.affinityLevel) || 1)),
      completedEpisodes: (cp.completedEpisodes || []).slice(0, 100),
      unlockedBranches: (cp.unlockedBranches || []).slice(0, 100),
      savedChoices: (cp.savedChoices || []).slice(0, 200),
      trueRouteCompleted: Boolean(cp.trueRouteCompleted),
      specialCoins: Math.max(0, Math.round(Number(cp.specialCoins) || 0)),
      updatedAt: serverTimestamp()
    });
  }

  async completeOrder(uid, orderId) {
    const { doc, updateDoc, serverTimestamp } = this.sdk.fsMod;
    await updateDoc(doc(this.db, "users", uid, "orders", safeDocId(orderId)), {
      completed: true,
      updatedAt: serverTimestamp()
    });
  }

  async addNote(uid, note) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "notes", safeDocId(note.id)), {
      title: String(note.title || "Nota").slice(0, 80) || "Nota",
      content: String(note.content || "").slice(0, 2000),
      pinned: Boolean(note.pinned),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  }

  async updateNote(uid, note) {
    const { doc, updateDoc, serverTimestamp } = this.sdk.fsMod;
    await updateDoc(doc(this.db, "users", uid, "notes", safeDocId(note.id)), {
      title: String(note.title || "Nota").slice(0, 80) || "Nota",
      content: String(note.content || "").slice(0, 2000),
      pinned: Boolean(note.pinned),
      updatedAt: serverTimestamp()
    });
  }

  async deleteNote(uid, noteId) {
    const { doc, deleteDoc } = this.sdk.fsMod;
    await deleteDoc(doc(this.db, "users", uid, "notes", safeDocId(noteId)));
  }

  async pushJournalExtra(uid, noteId, ext) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "journalExtras", safeDocId(noteId)), {
      subtitle: String(ext.subtitle || "").slice(0, 120),
      stickerIds: (ext.stickerIds || []).slice(0, 10),
      imageFileName: String(ext.imageFileName || "").slice(0, 160),
      themeId: String(ext.themeId || "default").slice(0, 40),
      customBgType: ["theme", "color", "image"].includes(ext.customBgType) ? ext.customBgType : "theme",
      customBgColorArgb: Math.round(Number(ext.customBgColorArgb) || 0),
      customBgImageFileName: String(ext.customBgImageFileName || "").slice(0, 160),
      customTextColorArgb: Math.round(Number(ext.customTextColorArgb) || 0),
      customTitleColorArgb: Math.round(Number(ext.customTitleColorArgb) || 0),
      updatedAt: serverTimestamp()
    });
  }

  async pushProfilePost(uid, post) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "profilePosts", safeDocId(post.id)), {
      body: String(post.body || "").slice(0, 320),
      tag: String(post.tag || "").slice(0, 32),
      imageFileName: String(post.imageFileName || "").slice(0, 160),
      imageFileNames: (post.imageFileNames || []).slice(0, 4),
      createdAtEpochMs: Math.max(0, Math.round(Number(post.createdAtEpochMs) || Date.now())),
      liked: Boolean(post.liked),
      likesCount: Math.max(0, Math.round(Number(post.likesCount) || 0)),
      reposted: Boolean(post.reposted),
      repostsCount: Math.max(0, Math.round(Number(post.repostsCount) || 0)),
      bookmarked: Boolean(post.bookmarked),
      isPinned: Boolean(post.isPinned),
      updatedAt: serverTimestamp()
    });
  }

  async deleteProfilePost(uid, postId) {
    const { doc, deleteDoc } = this.sdk.fsMod;
    await deleteDoc(doc(this.db, "users", uid, "profilePosts", safeDocId(postId)));
  }

  async pushMyworldPost(uid, tweet) {
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "users", uid, "myworldPosts", safeDocId(tweet.id)), {
      authorId: String(tweet.authorId || "ronnie").slice(0, 60),
      authorType: ["boy", "npc", "ronnie", "news"].includes(tweet.authorType) ? tweet.authorType : "ronnie",
      body: String(tweet.body || "").slice(0, 600),
      imageFileNames: (tweet.imageFileNames || []).slice(0, 4),
      tag: String(tweet.tag || "").slice(0, 40),
      createdAtEpochMs: Math.max(0, Math.round(Number(tweet.createdAtEpochMs) || Date.now())),
      likedByRonnie: Boolean(tweet.likedByRonnie),
      likesCount: Math.max(0, Math.round(Number(tweet.likesCount) || 0)),
      bookmarkedByRonnie: Boolean(tweet.bookmarkedByRonnie),
      isPinned: Boolean(tweet.isPinned),
      replyToTweetId: String(tweet.replyToTweetId || "").slice(0, 128),
      replyOptions: (tweet.replyOptions || []).slice(0, 6),
      replyAffinities: (tweet.replyAffinities || []).slice(0, 6),
      hasReplied: Boolean(tweet.hasReplied),
      likedByBoyIds: (tweet.likedByBoyIds || []).slice(0, 30),
      isPrivate: Boolean(tweet.isPrivate),
      visibleBoyIds: (tweet.visibleBoyIds || []).slice(0, 30),
      scriptedRepliesJson: String(tweet.scriptedRepliesJson || JSON.stringify(tweet.scriptedReplies || [])).slice(0, 24000),
      repliedAtEpochMs: Math.max(0, Math.round(Number(tweet.repliedAtEpochMs) || 0)),
      updatedAt: serverTimestamp()
    });
  }

  async pushCreatorStory(uid, story) {
    if (!isAdminEmail(this.currentEmail)) return;
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "globalStories", safeDocId(story.id)), {
      companionId: String(story.companionId || "jasper").slice(0, 40),
      branchSlot: ["main", "branch_a", "branch_b", "finale"].includes(story.branchSlot) ? story.branchSlot : "main",
      title: String(story.title || "Capítulo Extra").slice(0, 120),
      subtitle: String(story.subtitle || "").slice(0, 200),
      isBranchB: Boolean(story.isBranchB),
      unlockSpecialCoins: Math.max(0, Math.round(Number(story.unlockSpecialCoins) || 0)),
      requiredAffinityLevel: Math.max(1, Math.min(100, Math.round(Number(story.requiredAffinityLevel) || 1))),
      isTrueRouteFinale: Boolean(story.isTrueRouteFinale),
      nodesJson: JSON.stringify(story.nodes || []).slice(0, 180000),
      updatedAt: serverTimestamp()
    });
  }

  async deleteCreatorStory(storyId) {
    if (!isAdminEmail(this.currentEmail)) return;
    const { doc, deleteDoc } = this.sdk.fsMod;
    await deleteDoc(doc(this.db, "globalStories", safeDocId(storyId)));
  }

  async pushGlobalMyworldPost(post) {
    if (!isAdminEmail(this.currentEmail)) return;
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "globalMyworldPosts", safeDocId(post.id)), {
      authorId: String(post.authorId || "ronniepad_news").slice(0, 60),
      authorType: ["boy", "npc", "ronnie", "news"].includes(post.authorType) ? post.authorType : "news",
      body: String(post.body || "").slice(0, 1000),
      imageFileNames: (post.imageFileNames || []).slice(0, 4),
      tag: String(post.tag || "").slice(0, 40),
      createdAtEpochMs: Math.max(0, Math.round(Number(post.createdAtEpochMs) || Date.now())),
      likesCount: Math.max(0, Math.min(1000000, Math.round(Number(post.likesCount) || 25))),
      isPinned: Boolean(post.isPinned),
      replyToTweetId: String(post.replyToTweetId || "").slice(0, 128),
      replyOptions: (post.replyOptions || []).slice(0, 6),
      replyAffinities: (post.replyAffinities || []).slice(0, 6),
      scriptedRepliesJson: String(post.scriptedRepliesJson || JSON.stringify(post.scriptedReplies || [])).slice(0, 24000),
      updatedAt: serverTimestamp()
    });
  }

  async deleteGlobalMyworldPost(postId) {
    if (!isAdminEmail(this.currentEmail)) return;
    const { doc, deleteDoc } = this.sdk.fsMod;
    await deleteDoc(doc(this.db, "globalMyworldPosts", safeDocId(postId)));
  }

  async pushCommunityConfig(cfg) {
    if (!isAdminEmail(this.currentEmail)) return;
    const { doc, setDoc, serverTimestamp } = this.sdk.fsMod;
    await setDoc(doc(this.db, "globalConfig", "community"), {
      title: String(cfg.title || "Ronniepad ♡").trim().slice(0, 80) || "Ronniepad ♡",
      subtitle: String(cfg.subtitle || "").trim().slice(0, 260),
      linksJson: JSON.stringify((cfg.links || []).slice(0, 20)).slice(0, 16000),
      updatedAt: serverTimestamp()
    });
  }
}

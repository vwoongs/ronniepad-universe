import {
  BASE_STORY_EPISODES,
  COMPANIONS,
  CYCLE_FLOWS,
  CYCLE_MOODS,
  CYCLE_SYMPTOMS,
  JOURNAL_STICKERS,
  JOURNAL_THEMES,
  MEDICAL_CATEGORIES,
  MERGE_CHAINS,
  NPCS,
  ORDERS_CHAT_THEMES,
  THEME_ACCENTS,
  actorById,
  createStarterOrders
} from "./catalog.js";
import { isFirebaseWebConfigured } from "./firebase-config.js";
import {
  CloudSyncClient,
  clearGuestState,
  createDefaultState,
  downloadBackupJson,
  isAdminEmail,
  loadGuestState,
  saveGuestState
} from "./store.js";

/* -------------------------------------------------------------------------- */
/* Safe DOM helpers (zero innerHTML / outerHTML / document.write)              */
/* -------------------------------------------------------------------------- */

function el(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (v === null || v === undefined || v === false) continue;
    if (k === "className") {
      node.className = String(v);
    } else if (k === "text") {
      node.textContent = String(v);
    } else if (k === "style" && typeof v === "object") {
      Object.assign(node.style, v);
    } else if (k.startsWith("on") && typeof v === "function") {
      node.addEventListener(k.slice(2).toLowerCase(), v);
    } else if (k === "checked" || k === "disabled" || k === "selected" || k === "required") {
      node[k] = Boolean(v);
    } else if (k === "value") {
      node.value = String(v);
    } else {
      node.setAttribute(k, String(v));
    }
  }
  for (const child of children.flat(Infinity)) {
    if (child === null || child === undefined || child === false) continue;
    if (child instanceof Node) {
      node.appendChild(child);
    } else {
      node.appendChild(document.createTextNode(String(child)));
    }
  }
  return node;
}

function uidGen(prefix = "id") {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return `${prefix}_${crypto.randomUUID().slice(0, 12)}`;
  }
  return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
}

function formatDateEs(epochMs) {
  try {
    return new Date(Number(epochMs) || Date.now()).toLocaleDateString("es-ES", {
      day: "2-digit",
      month: "short"
    });
  } catch {
    return "";
  }
}

function todayIso() {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
}

function affinityLevelFromPoints(pts) {
  return Math.max(1, Math.floor((Number(pts) || 0) / 100) + 1);
}

function parseItemKey(key) {
  const [chainId, rawTier] = String(key || "").split(":");
  return { chainId: chainId || "music", tier: Math.max(1, Number(rawTier) || 1) };
}

function itemEmoji(chainId, tier) {
  const chain = MERGE_CHAINS[chainId] || MERGE_CHAINS.music;
  return chain.tiers[Math.min(chain.tiers.length - 1, Math.max(0, tier - 1))];
}

function itemLabel(chainId, tier) {
  const chain = MERGE_CHAINS[chainId] || MERGE_CHAINS.music;
  return `${itemEmoji(chainId, tier)} ${chain.name} Nv.${tier}`;
}

function makeSwitch(checked, onChange, labelText, ariaLabel) {
  const input = el("input", {
    type: "checkbox",
    checked,
    "aria-label": ariaLabel || labelText || "Alternar",
    onChange: (e) => onChange(e.target.checked)
  });
  return el(
    "label",
    { className: "switch" },
    input,
    el("span", { className: "switch-track" })
  );
}

/* -------------------------------------------------------------------------- */
/* Application State                                                          */
/* -------------------------------------------------------------------------- */

const NAV_ITEMS = [
  { id: "room", icon: "🏠", label: "Inicio" },
  { id: "merge", icon: "🧩", label: "Merge" },
  { id: "stories", icon: "📖", label: "Historias" },
  { id: "wellness", icon: "🌿", label: "Diario" },
  { id: "myworld", icon: "💬", label: "Myworld" },
  { id: "profile", icon: "🎀", label: "Perfil" }
];

const cloud = new CloudSyncClient();

const MERGE_FULL_ROWS = 9;
const MERGE_FULL_COLS = 7;
const MERGE_SIMPLIFIED_ROWS = 6;
const MERGE_SIMPLIFIED_COLS = 5;
const MERGE_BASE_STORAGE_SLOTS = 10;
const MERGE_SIMPLIFIED_PREF_KEY = "ronniepad_merge_simplified_v1";

function loadSimplifiedBoardPref() {
  try {
    return typeof localStorage !== "undefined" && localStorage.getItem(MERGE_SIMPLIFIED_PREF_KEY) === "1";
  } catch {
    return false;
  }
}

function saveSimplifiedBoardPref(enabled) {
  try {
    if (typeof localStorage !== "undefined") {
      localStorage.setItem(MERGE_SIMPLIFIED_PREF_KEY, enabled ? "1" : "0");
    }
  } catch {
    // Ignore storage quota / privacy mode errors
  }
}

const app = {
  mode: "loading", // "loading" | "auth" | "guest" | "cloud"
  state: null,
  cloudUser: null, // { uid, email, displayName }
  syncStatus: "Local",
  bannerDismissed: false,
  tab: "room",
  wellnessTab: "notes",
  myworldTab: "all",
  selectedCellId: null,
  simplifiedBoard: loadSimplifiedBoardPref(),
  selectedStoryCompanionId: "jasper",
  cycleExpanded: true,
  medicalExpanded: true,
  guestSetupOpen: false,
  guestDraftName: "",
  guestDraftPronouns: "ella/she",
  guestDraftAccent: "pink",
  editingNoteId: null,
  deviceStatus: {
    time24: "",
    time12: "",
    online: typeof navigator !== "undefined" ? navigator.onLine : true,
    batteryPct: null,
    charging: false
  }
};

let statusClockTimer = null;
let pomodoroTimer = null;
let energyRegenTimer = null;
let batteryObj = null;

const appRoot = document.getElementById("app");
const toastRoot = document.getElementById("toast-root");
const modalRoot = document.getElementById("modal-root");

/* -------------------------------------------------------------------------- */
/* Toast & Modal helpers                                                      */
/* -------------------------------------------------------------------------- */

function showToast(message) {
  const node = el("div", { className: "toast", text: message });
  toastRoot.appendChild(node);
  setTimeout(() => {
    node.remove();
  }, 2900);
}

function closeModal() {
  modalRoot.replaceChildren();
}

function openModal(contentCard, extraClass = "") {
  const card = el("div", {
    className: `modal-card ${extraClass}`.trim(),
    onClick: (e) => e.stopPropagation()
  }, contentCard);
  const backdrop = el("div", {
    className: "modal-backdrop",
    onClick: closeModal
  }, card);
  modalRoot.replaceChildren(backdrop);
}

/* -------------------------------------------------------------------------- */
/* Device status telemetry (Pedidos con Amor real-time OS status bar)         */
/* -------------------------------------------------------------------------- */

function updateClockState() {
  const now = new Date();
  app.deviceStatus.time24 = now.toLocaleTimeString("es-ES", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false
  });
  app.deviceStatus.time12 = now.toLocaleTimeString("es-ES", {
    hour: "numeric",
    minute: "2-digit",
    hour12: true
  });
  app.deviceStatus.online = typeof navigator !== "undefined" ? navigator.onLine : true;
  document.querySelectorAll("[data-os-clock='24']").forEach((n) => {
    n.textContent = app.deviceStatus.time24;
  });
  document.querySelectorAll("[data-os-clock='12']").forEach((n) => {
    n.textContent = app.deviceStatus.time12;
  });
  document.querySelectorAll("[data-os-retro-bar]").forEach((n) => {
    n.textContent = buildRetroStatusText();
  });
}

function buildRetroStatusText() {
  const net = app.deviceStatus.online ? "WIFI ▐▐▐" : "NO NET";
  const pct = app.deviceStatus.batteryPct;
  const bar = pct === null ? "███░" : "█".repeat(Math.max(1, Math.round(pct / 25))) + "░".repeat(Math.max(0, 4 - Math.max(1, Math.round(pct / 25))));
  const chg = app.deviceStatus.charging ? "⚡" : "";
  const batText = pct === null ? `BAT --% ${bar}` : `BAT ${pct}% ${bar}${chg}`;
  return `${net}  |  ${app.deviceStatus.time24}  |  ${batText}`;
}

function initDeviceTelemetry() {
  updateClockState();
  if (!statusClockTimer) {
    statusClockTimer = setInterval(updateClockState, 15000);
  }
  window.addEventListener("online", () => {
    app.deviceStatus.online = true;
    if (app.tab === "merge") render();
  });
  window.addEventListener("offline", () => {
    app.deviceStatus.online = false;
    if (app.tab === "merge") render();
  });
  if (typeof navigator !== "undefined" && typeof navigator.getBattery === "function") {
    navigator.getBattery().then((b) => {
      batteryObj = b;
      const syncBat = () => {
        app.deviceStatus.batteryPct = Math.round((b.level || 0) * 100);
        app.deviceStatus.charging = Boolean(b.charging);
        if (app.tab === "merge") render();
      };
      syncBat();
      b.addEventListener("levelchange", syncBat);
      b.addEventListener("chargingchange", syncBat);
    }).catch(() => {
      // gracefully ignore when battery API is blocked
    });
  }
}

/* -------------------------------------------------------------------------- */
/* Theme application                                                          */
/* -------------------------------------------------------------------------- */

function applyTheme() {
  const root = document.documentElement;
  const u = app.state?.user;
  const a = app.state?.appearance;
  const accentId = u?.themeAccentId || "pink";
  const accent = THEME_ACCENTS.find((t) => t.id === accentId) || THEME_ACCENTS[0];
  const shade = u?.themeShadeMode || "medium";

  if (shade === "dark") {
    root.style.setProperty("--bg", "#1C1726");
    root.style.setProperty("--surface", "#262034");
    root.style.setProperty("--surface-variant", "#312942");
    root.style.setProperty("--border", "#423757");
    root.style.setProperty("--text", "#F5EFFB");
    root.style.setProperty("--text-muted", "#C4B4D6");
    root.style.setProperty("--primary", accent.darkPrimary);
    root.style.setProperty("--secondary", accent.primary);
  } else if (shade === "light") {
    root.style.setProperty("--bg", accent.lightBg);
    root.style.setProperty("--surface", "#FFFFFF");
    root.style.setProperty("--surface-variant", accent.mediumBg);
    root.style.setProperty("--border", accent.mediumBg);
    root.style.setProperty("--text", "#563C52");
    root.style.setProperty("--text-muted", "#8C6784");
    root.style.setProperty("--primary", accent.primary);
    root.style.setProperty("--secondary", accent.secondary);
  } else {
    root.style.setProperty("--bg", accent.mediumBg);
    root.style.setProperty("--surface", "#FFFFFF");
    root.style.setProperty("--surface-variant", accent.lightBg);
    root.style.setProperty("--border", accent.mediumBg);
    root.style.setProperty("--text", "#4F354B");
    root.style.setProperty("--text-muted", "#7F5D78");
    root.style.setProperty("--primary", accent.primary);
    root.style.setProperty("--secondary", accent.secondary);
  }

  const fontId = a?.fontFamilyId || "rounded";
  if (fontId === "serif") {
    root.style.setProperty("--font-heading", "Georgia, Cambria, serif");
    root.style.setProperty("--font-body", "Georgia, Cambria, serif");
  } else if (fontId === "monospace") {
    root.style.setProperty("--font-heading", "ui-monospace, SFMono-Regular, Menlo, monospace");
    root.style.setProperty("--font-body", "ui-monospace, SFMono-Regular, Menlo, monospace");
  } else if (fontId === "sans_serif") {
    root.style.setProperty("--font-heading", "system-ui, -apple-system, sans-serif");
    root.style.setProperty("--font-body", "system-ui, -apple-system, sans-serif");
  } else {
    root.style.setProperty("--font-heading", '"Quicksand", system-ui, sans-serif');
    root.style.setProperty("--font-body", '"Nunito", system-ui, sans-serif');
  }

  root.style.setProperty("--font-scale", u?.largeTextEnabled ? "1.12" : "1");
  root.style.setProperty("--body-weight", a?.boldTextEnabled ? "600" : "400");
  root.style.setProperty("--line-height", a?.relaxedReadingEnabled ? "1.75" : "1.5");

  const pattern = a?.patternId || "hearts";
  document.body.className = ["hearts", "dots", "grid", "notebooks"].includes(pattern)
    ? `pattern-${pattern}`
    : "";
}

/* -------------------------------------------------------------------------- */
/* Persistence helpers (Guest localStorage OR Cloud Firestore)                */
/* -------------------------------------------------------------------------- */

function persistGuestIfNeeded() {
  if (app.mode === "guest" && app.state) {
    saveGuestState(app.state);
  }
}

async function runCloudWrite(fn) {
  if (app.mode !== "cloud" || !app.cloudUser) return;
  try {
    app.syncStatus = "Guardando…";
    updateSyncChipDom();
    await fn(app.cloudUser.uid);
    app.syncStatus = "Sincronizado";
    updateSyncChipDom();
  } catch (err) {
    app.syncStatus = "Error de sync";
    updateSyncChipDom();
    showToast(`No se pudo sincronizar: ${err?.message || "reintenta"}`);
  }
}

function updateSyncChipDom() {
  const chip = document.getElementById("sync-chip-el");
  if (!chip) return;
  if (app.mode === "cloud") {
    chip.className = "sync-chip cloud";
    chip.textContent = `☁️ ${app.syncStatus}`;
  } else {
    chip.className = "sync-chip guest";
    chip.textContent = "📱 Guardado local";
  }
}

function patchUser(patch) {
  if (!app.state) return;
  app.state.user = { ...app.state.user, ...patch };
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushUserPatch(uid, patch));
  applyTheme();
}

function patchAppearance(patch) {
  if (!app.state) return;
  app.state.appearance = { ...app.state.appearance, ...patch };
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushAppearance(uid, app.state.appearance));
  applyTheme();
}

function saveCycleTracker() {
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushCycleTracker(uid, app.state.cycleTracker));
}

function saveCalendar() {
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushCalendar(uid, app.state.calendar));
}

function ensureCompanion(id) {
  if (!app.state.companions[id]) {
    app.state.companions[id] = {
      companionId: id,
      affinityPoints: 0,
      affinityLevel: 1,
      completedEpisodes: [],
      unlockedBranches: [],
      savedChoices: [],
      trueRouteCompleted: false,
      specialCoins: 0
    };
  }
  return app.state.companions[id];
}

function grantAffinity(companionId, points, boyCoins = 0) {
  if (!COMPANIONS.some((c) => c.id === companionId)) return;
  const cp = ensureCompanion(companionId);
  cp.affinityPoints = Math.max(0, (Number(cp.affinityPoints) || 0) + points);
  cp.affinityLevel = affinityLevelFromPoints(cp.affinityPoints);
  if (boyCoins > 0) {
    cp.specialCoins = Math.max(0, (Number(cp.specialCoins) || 0) + boyCoins);
  }
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushCompanion(uid, cp));
}

/* -------------------------------------------------------------------------- */
/* Energy Regen & Pomodoro Live Tickers                                       */
/* -------------------------------------------------------------------------- */

function regenEnergyIfNeeded() {
  if (!app.state?.user) return;
  const now = Date.now();
  const last = Number(app.state.user.lastEnergyEpochMs) || now;
  const elapsedMin = Math.floor((now - last) / 60000);
  if (elapsedMin >= 1 && app.state.user.energy < app.state.user.maxEnergy) {
    const nextEnergy = Math.min(app.state.user.maxEnergy, app.state.user.energy + elapsedMin);
    app.state.user.energy = nextEnergy;
    app.state.user.lastEnergyEpochMs = last + elapsedMin * 60000;
    persistGuestIfNeeded();
    if (app.mode === "cloud") {
      runCloudWrite((uid) => cloud.pushUserPatch(uid, {
        energy: nextEnergy,
        lastEnergyEpochMs: app.state.user.lastEnergyEpochMs
      }));
    }
    const eNode = document.getElementById("topbar-energy");
    if (eNode) eNode.textContent = `⚡ ${nextEnergy}/${app.state.user.maxEnergy}`;
  }
}

function pomodoroDurationMs(mode) {
  if (mode === "short_break") return 5 * 60 * 1000;
  if (mode === "long_break") return 15 * 60 * 1000;
  return 25 * 60 * 1000;
}

function formatCountdown(ms) {
  const sec = Math.max(0, Math.ceil(ms / 1000));
  const m = String(Math.floor(sec / 60)).padStart(2, "0");
  const s = String(sec % 60).padStart(2, "0");
  return `${m}:${s}`;
}

function tickPomodoroDom() {
  if (!app.state?.user) return;
  const end = Number(app.state.user.pomodoroEndEpochMs) || 0;
  if (end > 0 && end <= Date.now()) {
    const wasStudy = app.state.user.pomodoroMode === "study";
    const nextSessions = (Number(app.state.user.pomodoroSessions) || 0) + (wasStudy ? 1 : 0);
    patchUser({ pomodoroEndEpochMs: 0, pomodoroSessions: nextSessions });
    showToast(wasStudy ? "¡Sesión Pomodoro completada! +1 ✨" : "¡Descanso terminado! Lista para volver ♡");
    if (app.tab === "wellness" && app.wellnessTab === "pomodoro") render();
    return;
  }
  const clockEl = document.getElementById("pomodoro-clock-el");
  if (clockEl) {
    const remaining = end > 0 ? end - Date.now() : pomodoroDurationMs(app.state.user.pomodoroMode);
    clockEl.textContent = formatCountdown(remaining);
  }
}

function startBackgroundTimers() {
  if (!energyRegenTimer) energyRegenTimer = setInterval(regenEnergyIfNeeded, 30000);
  if (!pomodoroTimer) pomodoroTimer = setInterval(tickPomodoroDom, 1000);
}

/* -------------------------------------------------------------------------- */
/* Auth & Safe Guest-to-Cloud Migration                                       */
/* -------------------------------------------------------------------------- */

function showFirebaseConfigGuideModal() {
  openModal(el("div", { className: "col" },
    el("h3", { style: { margin: 0, color: "var(--primary)" }, text: "Activa el inicio con Google" }),
    el("p", { style: { margin: 0, fontSize: "0.92rem" }, text: "Para sincronizar esta web con tu app Android necesitas completar apiKey y appId de tu Firebase Web App en web-companion/firebase-config.js." }),
    el("div", { className: "card-soft col", style: { fontSize: "0.84rem" } },
      el("strong", { text: "Pasos rápidos:" }),
      el("span", { text: "1. Abre Firebase Console → proyecto gen-lang-client-0394816600." }),
      el("span", { text: "2. Agrega una Web App y copia apiKey, authDomain y appId." }),
      el("span", { text: "3. Pégalos en web-companion/firebase-config.js y publica con firebase deploy --only hosting." })
    ),
    el("p", { className: "guest-note", text: "Mientras tanto, puedes usar el modo invitado completo y todo quedará guardado en este navegador." }),
    el("div", { className: "row", style: { justifyContent: "flex-end" } },
      el("button", { className: "btn-primary", onClick: closeModal, text: "Entendido" })
    )
  ));
}

async function handleGoogleSignInClick() {
  if (!isFirebaseWebConfigured()) {
    showFirebaseConfigGuideModal();
    return;
  }
  const previousGuest = app.mode === "guest" ? app.state : loadGuestState();
  try {
    const user = await cloud.signInWithGoogle();
    await enterCloudMode(user, previousGuest);
  } catch (err) {
    showToast(err?.message || "No se pudo iniciar sesión con Google.");
  }
}

async function enterCloudMode(user, guestToConsider = null) {
  app.cloudUser = {
    uid: user.uid,
    email: user.email || "",
    displayName: user.displayName || "Ronnie"
  };
  const exists = await cloud.userCloudDocExists(user.uid);
  if (!exists) {
    await cloud.initializeOrMigrate(user.uid, user.displayName, guestToConsider);
    if (guestToConsider) {
      clearGuestState();
      showToast("¡Tus datos de invitado se guardaron en la nube! ☁️♡");
    } else {
      showToast("¡Bienvenida a Ronniepad en la nube! ♡");
    }
    attachCloudSubscriptions(user);
    return;
  }

  // Cloud doc already exists! Never overwrite silently.
  if (guestToConsider) {
    openModal(el("div", { className: "col" },
      el("h3", { style: { margin: 0, color: "var(--primary)" }, text: "Ya tienes una cuenta en la nube" }),
      el("p", { style: { margin: 0, fontSize: "0.92rem" }, text: "Encontramos progreso guardado con tu cuenta de Google. Para no sobrescribir tus datos de Android, elige cómo continuar:" }),
      el("div", { className: "col", style: { marginTop: "6px" } },
        el("button", {
          className: "btn-primary",
          onClick: () => {
            closeModal();
            downloadBackupJson(guestToConsider, `ronniepad-invitado-${todayIso()}.json`);
            clearGuestState();
            showToast("Respaldo descargado. Cargando tu cuenta en la nube…");
            attachCloudSubscriptions(user);
          },
          text: "Descargar copia JSON del invitado y cargar nube"
        }),
        el("button", {
          className: "btn-secondary",
          onClick: () => {
            closeModal();
            clearGuestState();
            showToast("Cargando tus datos sincronizados…");
            attachCloudSubscriptions(user);
          },
          text: "Cargar datos de la nube directamente"
        })
      )
    ));
  } else {
    attachCloudSubscriptions(user);
  }
}

function attachCloudSubscriptions(user) {
  app.mode = "cloud";
  app.state = createDefaultState(user.displayName || "Ronnie");
  app.syncStatus = "Sincronizado";
  applyTheme();
  render();

  cloud.subscribeAll(user.uid, user.email || "", (slice, data) => {
    if (!app.state) return;
    if (slice === "user") {
      app.state.user = { ...app.state.user, ...data };
      applyTheme();
    } else if (slice === "appearance") {
      app.state.appearance = { ...app.state.appearance, ...data };
      applyTheme();
    } else if (slice === "cycleTracker") {
      app.state.cycleTracker = { ...app.state.cycleTracker, ...data };
    } else if (slice === "calendar") {
      app.state.calendar = { ...app.state.calendar, ...data };
    } else if (slice === "boardCells") {
      app.state.boardCells = data;
    } else if (slice === "companions") {
      app.state.companions = { ...app.state.companions, ...data };
    } else if (slice === "orders") {
      app.state.orders = data;
    } else if (slice === "notes") {
      app.state.notes = data;
    } else if (slice === "journalExtras") {
      app.state.journalExtras = data;
    } else if (slice === "profilePosts") {
      app.state.profilePosts = data;
    } else if (slice === "myworldPosts") {
      app.state.myworldPosts = data;
    } else if (slice === "creatorStories") {
      app.state.creatorStories = data;
    } else if (slice === "globalMyworldPosts") {
      const existing = new Map((app.state.myworldPosts || []).map((t) => [t.id, t]));
      for (const gp of data) {
        const prev = existing.get(gp.id);
        if (prev) {
          existing.set(gp.id, {
            ...prev,
            authorId: gp.authorId,
            authorType: gp.authorType,
            body: gp.body,
            tag: gp.tag,
            imageFileNames: gp.imageFileNames || [],
            replyOptions: gp.replyOptions || [],
            replyAffinities: gp.replyAffinities || []
          });
        } else {
          existing.set(gp.id, {
            ...gp,
            likedByRonnie: false,
            bookmarkedByRonnie: false,
            hasReplied: false,
            replyToTweetId: "",
            likedByBoyIds: [],
            isPrivate: false,
            visibleBoyIds: []
          });
        }
      }
      app.state.myworldPosts = Array.from(existing.values());
    } else if (slice === "community") {
      app.state.community = data;
    }
    app.syncStatus = "Sincronizado";
    // Avoid clobbering active typing in inputs
    const active = document.activeElement;
    const isTyping = active && ["INPUT", "TEXTAREA", "SELECT"].includes(active.tagName);
    if (!isTyping) {
      render();
    } else {
      updateSyncChipDom();
    }
  });
}

function createAndEnterGuest() {
  const name = (app.guestDraftName || "").trim() || "Ronnie";
  const pronouns = (app.guestDraftPronouns || "").trim() || "ella/she";
  const accent = app.guestDraftAccent || "pink";
  const st = createDefaultState(name, pronouns, accent);
  saveGuestState(st);
  app.state = st;
  app.mode = "guest";
  app.bannerDismissed = false;
  app.syncStatus = "Local";
  applyTheme();
  render();
  showToast(`¡Bienvenida, ${name}! Tu perfil quedó guardado en este navegador ♡`);
}

/* -------------------------------------------------------------------------- */
/* View: Auth / Welcome                                                       */
/* -------------------------------------------------------------------------- */

function renderAuthScreen() {
  const accentRow = el("div", { className: "row-wrap", style: { justifyContent: "center" } },
    THEME_ACCENTS.slice(0, 6).map((ac) =>
      el("button", {
        className: `swatch ${app.guestDraftAccent === ac.id ? "selected" : ""}`,
        style: { background: ac.primary },
        title: ac.label,
        "aria-label": `Color ${ac.label}`,
        onClick: () => {
          app.guestDraftAccent = ac.id;
          render();
        }
      })
    )
  );

  const guestForm = app.guestSetupOpen
    ? el("div", { className: "guest-setup-box" },
        el("strong", { text: "Crea tu perfil de invitado" }),
        el("div", { className: "field" },
          el("label", { text: "Tu nombre" }),
          el("input", {
            className: "input",
            placeholder: "Ej. Ronnie",
            maxLength: 40,
            value: app.guestDraftName,
            onInput: (e) => { app.guestDraftName = e.target.value; }
          })
        ),
        el("div", { className: "field" },
          el("label", { text: "Pronombres" }),
          el("input", {
            className: "input",
            placeholder: "Ej. ella/she",
            maxLength: 30,
            value: app.guestDraftPronouns,
            onInput: (e) => { app.guestDraftPronouns = e.target.value; }
          })
        ),
        el("div", { className: "field" },
          el("label", { text: "Color favorito" }),
          accentRow
        ),
        el("p", { className: "guest-note", text: "Se guarda solo en el localStorage de este navegador. Podrás iniciar sesión con Google después para respaldar y sincronizar con tu app." }),
        el("div", { className: "row", style: { justifyContent: "flex-end" } },
          el("button", { className: "btn-ghost", onClick: () => { app.guestSetupOpen = false; render(); }, text: "Cancelar" }),
          el("button", { className: "btn-primary", onClick: createAndEnterGuest, text: "Entrar como invitada ♡" })
        )
      )
    : null;

  return el("div", { className: "auth-wrapper" },
    el("div", { className: "auth-card" },
      el("img", { className: "auth-logo", src: "./assets/app_icon.jpg", alt: "Icono de Ronniepad" }),
      el("p", { className: "auth-eyebrow", text: "Versión web complementaria (PWA)" }),
      el("h1", { className: "auth-title", text: "Ronniepad ♡" }),
      el("p", { className: "auth-subtitle", text: "Tu rincón pastel, tablero merge, diario e historias sincronizados en tiempo real con tu app Android — o úsalo como invitada local." }),
      el("div", { className: "auth-actions" },
        el("button", {
          className: "btn-primary",
          onClick: handleGoogleSignInClick,
          text: "☁️ Iniciar sesión con Google"
        }),
        !app.guestSetupOpen
          ? el("button", {
              className: "btn-secondary",
              onClick: () => { app.guestSetupOpen = true; render(); },
              text: "🌸 Crear perfil de invitado"
            })
          : null
      ),
      guestForm,
      !isFirebaseWebConfigured()
        ? el("p", { className: "guest-note", text: "Nota: Para activar Google Sign-In en la web, completa apiKey y appId en web-companion/firebase-config.js." })
        : null
    )
  );
}

/* -------------------------------------------------------------------------- */
/* View: Home Room                                                            */
/* -------------------------------------------------------------------------- */

function openRoomSettingsModal() {
  const u = app.state.user;
  const a = app.state.appearance;
  let draftRoomName = a.roomName || "A cozy place";

  openModal(el("div", { className: "col" },
    el("h3", { style: { margin: 0, color: "var(--primary)" }, text: "Ajustes de la habitación" }),
    el("div", { className: "field" },
      el("label", { text: "Título de la habitación" }),
      el("input", {
        className: "input",
        maxLength: 40,
        value: draftRoomName,
        onInput: (e) => { draftRoomName = e.target.value; }
      })
    ),
    el("div", { className: "switch-row" },
      el("span", { text: "Mostrar a Ronnie en la habitación" }),
      makeSwitch(u.showRonnie, (val) => {
        patchUser({ showRonnie: val });
        render();
        openRoomSettingsModal();
      }, "Mostrar a Ronnie")
    ),
    el("div", { className: "switch-row" },
      el("span", { text: "Mostrar acompañante (y su afinidad)" }),
      makeSwitch(u.showCompanion, (val) => {
        patchUser({ showCompanion: val });
        render();
        openRoomSettingsModal();
      }, "Mostrar acompañante")
    ),
    el("div", { className: "switch-row" },
      el("span", { text: "Diálogos de acompañamiento en inicio" }),
      makeSwitch(Boolean(app.state.cycleTracker.homeDialoguesEnabled), (val) => {
        app.state.cycleTracker.homeDialoguesEnabled = val;
        saveCycleTracker();
        render();
        openRoomSettingsModal();
      }, "Diálogos en inicio")
    ),
    el("div", { className: "row", style: { justifyContent: "flex-end", marginTop: "8px" } },
      el("button", { className: "btn-ghost", onClick: closeModal, text: "Cerrar" }),
      el("button", {
        className: "btn-primary",
        onClick: () => {
          const clean = draftRoomName.trim().slice(0, 40) || "A cozy place";
          patchAppearance({ roomName: clean });
          closeModal();
          render();
          showToast("Título de habitación actualizado ♡");
        },
        text: "Guardar"
      })
    )
  ));
}

function renderRoomView() {
  const u = app.state.user;
  const a = app.state.appearance;
  const activeComp = COMPANIONS.find((c) => c.id === u.activeCompanionId) || COMPANIONS[0];
  const compProgress = ensureCompanion(activeComp.id);

  // Room title badge has NO pencil icon inside; edited via corner gear menu!
  const stage = el("div", { className: "room-stage" },
    el("img", { className: "room-bg", src: "./assets/img_my_room_scene.png", alt: "Habitación acogedora de Ronniepad" }),
    el("div", { className: "room-title-badge", text: a.roomName || "A cozy place" }),
    el("button", {
      className: "room-gear-btn",
      title: "Ajustes de la habitación",
      "aria-label": "Ajustes de la habitación",
      onClick: openRoomSettingsModal,
      text: "⚙️"
    }),
    // Rule: hiding the companion also hides their affinity badge
    u.showCompanion
      ? el("div", {
          className: "room-affinity-badge",
          text: `${activeComp.emoji} ${activeComp.name} · Nv.${compProgress.affinityLevel} (${compProgress.affinityPoints} pts)`
        })
      : null,
    el("div", { className: "room-characters" },
      u.showRonnie
        ? el("img", { className: "room-char", src: "./assets/img_ronnie_portrait.png", alt: u.displayName || "Ronnie" })
        : null,
      u.showCompanion
        ? el("img", { className: "room-char", src: activeComp.avatar, alt: activeComp.name })
        : null
    )
  );

  const companionButtons = COMPANIONS.map((c) =>
    el("button", {
      className: `btn-secondary ${u.activeCompanionId === c.id ? "active" : ""}`,
      onClick: () => {
        patchUser({ activeCompanionId: c.id });
        render();
        showToast(`${c.name} ahora te acompaña en la habitación ${c.emoji}`);
      }
    },
      el("img", { className: "avatar-sm", style: { width: "26px", height: "26px" }, src: c.avatar, alt: c.name }),
      c.name
    )
  );

  return el("div", { className: "col", style: { gap: "16px" } },
    el("div", { className: "page-header" },
      el("div", {},
        el("h2", { className: "page-title", text: `Hola, ${u.displayName || "Ronnie"} ♡` }),
        el("p", { className: "page-sub", text: u.bioStatus || "Soñando en rosa..." })
      ),
      el("div", { className: "row-wrap" },
        u.showCompanion
          ? el("button", {
              className: "btn-primary",
              onClick: () => showToast(`${activeComp.name}: "${activeComp.greeting}"`),
              text: `💬 Saludar a ${activeComp.name}`
            })
          : null,
        el("button", {
          className: "btn-secondary",
          onClick: () => { app.tab = "merge"; render(); },
          text: "🧩 Ir al Merge"
        })
      )
    ),
    stage,
    el("div", { className: "card" },
      el("div", { className: "row between" },
        el("strong", { text: "Acompañante en la habitación" }),
        el("span", { className: "badge", text: u.showCompanion ? `Activo: ${activeComp.name}` : "Oculto" })
      ),
      el("div", { className: "row-wrap" }, companionButtons)
    ),
    el("div", { className: "grid-3" },
      el("button", { className: "card", style: { textAlign: "left" }, onClick: () => { app.tab = "stories"; render(); } },
        el("strong", { text: "📖 Historias y afinidad" }),
        el("span", { className: "page-sub", text: "Lee capítulos y elige tus respuestas favoritas." })
      ),
      el("button", { className: "card", style: { textAlign: "left" }, onClick: () => { app.tab = "wellness"; render(); } },
        el("strong", { text: "🌿 Diario y bienestar" }),
        el("span", { className: "page-sub", text: "Notas, calendario, ciclo, citas y Pomodoro." })
      ),
      el("button", { className: "card", style: { textAlign: "left" }, onClick: () => { app.tab = "myworld"; render(); } },
        el("strong", { text: "💬 Myworld" }),
        el("span", { className: "page-sub", text: "Publica estados y responde a los chicos." })
      )
    )
  );
}

/* -------------------------------------------------------------------------- */
/* View: Merge & Pedidos con Amor (real-time OS status bar)                   */
/* -------------------------------------------------------------------------- */

function storageCapacityForLevel(level) {
  const safeLevel = Math.max(1, Number(level) || 1);
  return MERGE_BASE_STORAGE_SLOTS + (safeLevel - 1) * 3;
}

function storageSlotIndex(cell) {
  if (!cell) return -1;
  const id = String(cell.id || "");
  if (id.startsWith("s_")) {
    const parsed = Number(id.slice(2));
    if (Number.isInteger(parsed) && parsed >= 0) return parsed;
  }
  return (Number(cell.row) || 0) * MERGE_FULL_COLS + (Number(cell.col) || 0);
}

function openSimplifiedBoardAlert(message) {
  openModal(
    el("div", { className: "col", style: { gap: "14px" } },
      el("h3", { className: "page-title", style: { fontSize: "1.12rem", margin: 0 }, text: "No se puede simplificar todavía" }),
      el("p", { style: { margin: 0, whiteSpace: "pre-line", color: "var(--text-muted)", lineHeight: "1.45" }, text: message }),
      el("div", { className: "row", style: { justifyContent: "flex-end" } },
        el("button", {
          className: "btn-primary",
          onClick: () => closeModal(),
          text: "Entendido"
        })
      )
    )
  );
}

function toggleSimplifiedBoard() {
  if (app.simplifiedBoard) {
    app.simplifiedBoard = false;
    saveSimplifiedBoardPref(false);
    showToast("Volviste al tablero completo (7×9) ♡");
    render();
    return;
  }
  const allCells = app.state.boardCells || [];
  const overflowItems = allCells
    .filter((c) => !c.storageSlot && (Number(c.row) >= MERGE_SIMPLIFIED_ROWS || Number(c.col) >= MERGE_SIMPLIFIED_COLS))
    .sort((a, b) => (Number(a.row) - Number(b.row)) || (Number(a.col) - Number(b.col)));

  if (overflowItems.length === 0) {
    app.simplifiedBoard = true;
    saveSimplifiedBoardPref(true);
    showToast("Tablero simplificado (5×6) activado ✨");
    render();
    return;
  }

  const capacity = storageCapacityForLevel(app.state.user.playerLevel);
  const usedIndices = new Set(
    allCells.filter((c) => c.storageSlot).map((c) => storageSlotIndex(c))
  );
  const freeSlots = [];
  for (let i = 0; i < capacity; i++) {
    if (!usedIndices.has(i)) freeSlots.push(i);
  }

  if (freeSlots.length < overflowItems.length) {
    const missing = overflowItems.length - freeSlots.length;
    openSimplifiedBoardAlert(
      `No es posible pasar al modo de tablero simplificado porque tienes ${overflowItems.length} objeto(s) en los espacios que se quitarían y solo ${freeSlots.length} espacio(s) libre(s) en el Almacén.\n\nPor favor limpia, fusiona o vende al menos ${missing} espacio(s) del tablero primero ♡`
    );
    return;
  }

  const deletedIds = new Set();
  const movedCells = [];
  overflowItems.forEach((cell, idx) => {
    const slot = freeSlots[idx];
    deletedIds.add(cell.id);
    movedCells.push({
      id: `s_${slot}`,
      row: Math.floor(slot / MERGE_FULL_COLS),
      col: slot % MERGE_FULL_COLS,
      chainId: cell.chainId,
      tier: cell.tier,
      storageSlot: true
    });
  });

  app.state.boardCells = allCells.filter((c) => !deletedIds.has(c.id)).concat(movedCells);
  app.selectedCellId = null;
  app.simplifiedBoard = true;
  saveSimplifiedBoardPref(true);
  persistGuestIfNeeded();
  deletedIds.forEach((oldId) => runCloudWrite((uid) => cloud.deleteBoardCell(uid, oldId)));
  movedCells.forEach((c) => runCloudWrite((uid) => cloud.pushBoardCell(uid, c)));
  showToast(`Modo simplificado activado · ${overflowItems.length} objeto(s) movidos al Almacén 🎒`);
  render();
}

function moveStorageItemToBoard(cell) {
  if (!cell || !cell.storageSlot) return;
  const activeRows = app.simplifiedBoard ? MERGE_SIMPLIFIED_ROWS : MERGE_FULL_ROWS;
  const activeCols = app.simplifiedBoard ? MERGE_SIMPLIFIED_COLS : MERGE_FULL_COLS;
  const used = new Set(
    app.state.boardCells.filter((c) => !c.storageSlot).map((c) => `${c.row}:${c.col}`)
  );
  let target = null;
  for (let r = 0; r < activeRows && !target; r++) {
    for (let c = 0; c < activeCols; c++) {
      if (!used.has(`${r}:${c}`)) {
        target = { row: r, col: c };
        break;
      }
    }
  }
  if (!target) {
    showToast("No hay espacio libre en el tablero para sacar este objeto.");
    return;
  }
  const oldId = cell.id;
  const placed = {
    id: `r${target.row}_c${target.col}`,
    row: target.row,
    col: target.col,
    chainId: cell.chainId,
    tier: cell.tier,
    storageSlot: false
  };
  app.state.boardCells = app.state.boardCells.filter((c) => c.id !== oldId).concat([placed]);
  app.selectedCellId = placed.id;
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.deleteBoardCell(uid, oldId));
  runCloudWrite((uid) => cloud.pushBoardCell(uid, placed));
  showToast(`${itemLabel(placed.chainId, placed.tier)} devuelto al tablero ♡`);
  render();
}

function spawnMergeItem(chainId) {
  if (app.state.user.energy < 1) {
    showToast("Sin energía por ahora ⚡ Espera 1 minuto para recargar.");
    return;
  }
  const activeRows = app.simplifiedBoard ? MERGE_SIMPLIFIED_ROWS : MERGE_FULL_ROWS;
  const activeCols = app.simplifiedBoard ? MERGE_SIMPLIFIED_COLS : MERGE_FULL_COLS;
  const used = new Set(
    app.state.boardCells.filter((c) => !c.storageSlot).map((c) => `${c.row}:${c.col}`)
  );
  let target = null;
  for (let r = 0; r < activeRows && !target; r++) {
    for (let c = 0; c < activeCols; c++) {
      if (!used.has(`${r}:${c}`)) {
        target = { row: r, col: c };
        break;
      }
    }
  }
  if (!target) {
    showToast("¡Tablero lleno! Fusiona dos objetos iguales o completa un pedido.");
    return;
  }
  const cell = {
    id: `r${target.row}_c${target.col}`,
    row: target.row,
    col: target.col,
    chainId,
    tier: 1,
    storageSlot: false
  };
  app.state.boardCells.push(cell);
  app.state.user.energy = Math.max(0, app.state.user.energy - 1);
  app.state.user.lastEnergyEpochMs = Date.now();
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushBoardCell(uid, cell));
  runCloudWrite((uid) => cloud.pushUserPatch(uid, {
    energy: app.state.user.energy,
    lastEnergyEpochMs: app.state.user.lastEnergyEpochMs
  }));
  render();
}

function handleMergeCellClick(cell) {
  if (!cell) return;
  if (!app.selectedCellId) {
    app.selectedCellId = cell.id;
    render();
    return;
  }
  if (app.selectedCellId === cell.id) {
    app.selectedCellId = null;
    render();
    return;
  }
  const first = app.state.boardCells.find((c) => c.id === app.selectedCellId);
  if (!first) {
    app.selectedCellId = cell.id;
    render();
    return;
  }
  if (first.chainId === cell.chainId && first.tier === cell.tier && cell.tier < 7) {
    cell.tier += 1;
    app.state.boardCells = app.state.boardCells.filter((c) => c.id !== first.id);
    app.state.user.playerXp = (Number(app.state.user.playerXp) || 0) + 10;
    app.selectedCellId = cell.id;
    persistGuestIfNeeded();
    runCloudWrite((uid) => cloud.deleteBoardCell(uid, first.id));
    runCloudWrite((uid) => cloud.pushBoardCell(uid, cell));
    runCloudWrite((uid) => cloud.pushUserPatch(uid, { playerXp: app.state.user.playerXp }));
    showToast(`¡Fusionado a ${itemLabel(cell.chainId, cell.tier)}! +10 XP ✨`);
    render();
  } else {
    app.selectedCellId = cell.id;
    render();
  }
}

function canDeliverOrder(ord) {
  if (ord.completed) return false;
  const pool = [...app.state.boardCells];
  for (const reqKey of ord.requiredItemKeys || []) {
    const req = parseItemKey(reqKey);
    const idx = pool.findIndex((c) => c.chainId === req.chainId && c.tier >= req.tier);
    if (idx === -1) return false;
    pool.splice(idx, 1);
  }
  return true;
}

function deliverOrder(ord) {
  if (!canDeliverOrder(ord)) {
    showToast("Aún te faltan objetos en el tablero para este pedido.");
    return;
  }
  const removed = [];
  for (const reqKey of ord.requiredItemKeys || []) {
    const req = parseItemKey(reqKey);
    const idx = app.state.boardCells.findIndex((c) => c.chainId === req.chainId && c.tier >= req.tier);
    if (idx !== -1) {
      removed.push(app.state.boardCells[idx].id);
      app.state.boardCells.splice(idx, 1);
    }
  }
  ord.completed = true;
  if (ord.rewardType === "gems") {
    app.state.user.gems = (Number(app.state.user.gems) || 0) + Number(ord.rewardAmount || 0);
  } else if (ord.rewardType === "boy_coin") {
    grantAffinity(ord.requesterId, Number(ord.affinityReward || 15), Number(ord.rewardAmount || 0));
  } else {
    app.state.user.coins = (Number(app.state.user.coins) || 0) + Number(ord.rewardAmount || 0);
  }
  if (ord.rewardType !== "boy_coin" && ord.affinityReward > 0) {
    grantAffinity(ord.requesterId, Number(ord.affinityReward));
  }
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.completeOrder(uid, ord.id));
  removed.forEach((cid) => runCloudWrite((uid) => cloud.deleteBoardCell(uid, cid)));
  runCloudWrite((uid) => cloud.pushUserPatch(uid, {
    coins: app.state.user.coins,
    gems: app.state.user.gems
  }));
  showToast(`¡Pedido entregado! Recompensa recibida ♡`);
  render();
}

function buildOsStatusBar(themeId) {
  const netLabel = app.deviceStatus.online ? "📶 5G" : "Sin red";
  const batPct = app.deviceStatus.batteryPct !== null ? `${app.deviceStatus.batteryPct}%` : "100%";
  const batIcon = app.deviceStatus.charging ? "⚡" : "🔋";

  if (themeId === "retro") {
    return el("div", { className: "os-status-bar retro" },
      el("span", { "data-os-retro-bar": "1", text: buildRetroStatusText() })
    );
  }
  if (themeId === "ios") {
    return el("div", { className: "os-status-bar" },
      el("span", { "data-os-clock": "12", text: app.deviceStatus.time12 }),
      el("div", { className: "os-dynamic-island", "aria-hidden": "true" },
        el("span", { className: "os-island-lens" }),
        el("span", { className: "os-island-dot" })
      ),
      el("span", { text: `${netLabel} ${batIcon} ${batPct}` })
    );
  }
  if (themeId === "android") {
    return el("div", { className: "os-status-bar" },
      el("span", { "data-os-clock": "24", text: app.deviceStatus.time24 }),
      el("span", { className: "os-punch-hole", "aria-hidden": "true" }),
      el("span", { text: `${netLabel} ${batIcon} ${batPct}` })
    );
  }
  if (themeId === "whatsapp") {
    return el("div", { className: "os-status-bar", style: { background: "#075E54", color: "#FFFFFF", borderBottom: "none" } },
      el("span", { text: "💬 Pedidos con Amor" }),
      el("span", { "data-os-clock": "24", text: app.deviceStatus.time24 })
    );
  }
  // cozy modern
  return el("div", { className: "os-status-bar" },
    el("span", { text: "✨ Mensajes" }),
    el("div", { className: "os-speaker-slit", "aria-hidden": "true" }),
    el("span", { "data-os-clock": "12", text: app.deviceStatus.time12 })
  );
}

function renderMergeView() {
  const simplified = Boolean(app.simplifiedBoard);
  const activeRows = simplified ? MERGE_SIMPLIFIED_ROWS : MERGE_FULL_ROWS;
  const activeCols = simplified ? MERGE_SIMPLIFIED_COLS : MERGE_FULL_COLS;
  const cellMap = new Map();
  const storageCells = [];
  for (const c of app.state.boardCells) {
    if (c.storageSlot) {
      storageCells.push(c);
    } else {
      cellMap.set(`${c.row}:${c.col}`, c);
    }
  }
  storageCells.sort((a, b) => storageSlotIndex(a) - storageSlotIndex(b));
  const storageCapacity = storageCapacityForLevel(app.state.user.playerLevel);

  const gridCells = [];
  for (let r = 0; r < activeRows; r++) {
    for (let col = 0; col < activeCols; col++) {
      const cell = cellMap.get(`${r}:${col}`);
      if (cell) {
        gridCells.push(el("button", {
          className: `merge-cell ${app.selectedCellId === cell.id ? "selected" : ""}`,
          title: `${itemLabel(cell.chainId, cell.tier)} — toca dos iguales para fusionar`,
          onClick: () => handleMergeCellClick(cell)
        },
          itemEmoji(cell.chainId, cell.tier),
          el("span", { className: "merge-tier", text: String(cell.tier) })
        ));
      } else {
        gridCells.push(el("div", { className: "merge-cell", style: { opacity: 0.45 } }));
      }
    }
  }

  const chatTheme = app.state.appearance.ordersChatThemeId || "android";
  const openOrders = (app.state.orders || []).filter((o) => !o.completed);
  const orderNodes = openOrders.length > 0
    ? openOrders.map((ord) => {
        const actor = actorById(ord.requesterId, app.state.user.displayName);
        const ready = canDeliverOrder(ord);
        const rewardText = ord.rewardType === "gems"
          ? `💎 ${ord.rewardAmount}`
          : ord.rewardType === "boy_coin"
            ? `${actor.emoji} ${ord.rewardAmount}`
            : `🪙 ${ord.rewardAmount}`;
        return el("div", { className: "order-bubble" },
          el("div", { className: "row between" },
            el("div", { className: "row" },
              el("img", { className: "avatar-sm", src: actor.avatar, alt: actor.name }),
              el("div", { className: "col", style: { gap: "1px" } },
                el("strong", { text: actor.name }),
                el("span", { style: { fontSize: "0.75rem", color: "var(--text-muted)" }, text: ord.specialOrder ? "Pedido especial ♡" : "Pedido diario" })
              )
            ),
            el("span", { className: "badge", text: rewardText })
          ),
          el("div", { className: "row-wrap" },
            (ord.requiredItemKeys || []).map((k) => {
              const p = parseItemKey(k);
              return el("span", { className: "badge", text: itemLabel(p.chainId, p.tier) });
            })
          ),
          el("button", {
            className: ready ? "btn-primary" : "btn-secondary",
            disabled: !ready,
            onClick: () => deliverOrder(ord),
            text: ready ? "Entregar pedido ♡" : "Crea los objetos en el tablero"
          })
        );
      })
    : [el("div", { className: "order-bubble", style: { textAlign: "center" } },
        el("strong", { text: "¡Todos los pedidos completados! ✨" }),
        el("button", {
          className: "btn-secondary",
          onClick: () => {
            const fresh = createStarterOrders().map((o) => ({ ...o, id: uidGen("ord") }));
            app.state.orders = fresh;
            persistGuestIfNeeded();
            render();
            showToast("Nuevos pedidos recibidos en el chat ♡");
          },
          text: "Recibir nuevos pedidos"
        })
      )];

  return el("div", { className: "col", style: { gap: "16px" } },
    el("div", { className: "page-header" },
      el("div", {},
        el("h2", { className: "page-title", text: "Tablero Merge & Pedidos con Amor" }),
        el("p", { className: "page-sub", text: "Genera objetos, fusiona dos iguales y responde a los chicos." })
      ),
      app.selectedCellId
        ? el("button", {
            className: "btn-danger",
            onClick: () => {
              const id = app.selectedCellId;
              app.state.boardCells = app.state.boardCells.filter((c) => c.id !== id);
              app.selectedCellId = null;
              persistGuestIfNeeded();
              runCloudWrite((uid) => cloud.deleteBoardCell(uid, id));
              render();
            },
            text: "Quitar seleccionado"
          })
        : null
    ),
    el("div", { className: "orders-bar-row" },
      el("div", { className: "orders-bar-pill" },
        el("strong", { text: "Pedidos con Amor ♡" }),
        el("span", { className: "badge", text: `${openOrders.length} pendientes` })
      ),
      el("button", {
        className: `btn-circle-toggle ${simplified ? "active" : ""}`,
        type: "button",
        "aria-label": simplified ? "Volver al tablero completo 7×9" : "Simplificar tablero a 5×6",
        title: simplified ? "Volver al tablero completo (7×9)" : "Simplificar tablero (5×6 con objetos grandes)",
        onClick: () => toggleSimplifiedBoard(),
        text: simplified ? "▦" : "⊞"
      })
    ),
    el("div", { className: "grid-2", style: { alignItems: "start" } },
      el("div", { className: "card" },
        el("div", { className: "row between" },
          el("strong", { text: simplified ? "Generadores · Tablero 5×6" : "Generadores · Tablero 7×9" }),
          el("span", { className: "badge", text: `⚡ ${app.state.user.energy}/${app.state.user.maxEnergy}` })
        ),
        el("div", { className: "row-wrap" },
          Object.values(MERGE_CHAINS).map((ch) =>
            el("button", {
              className: "btn-secondary",
              onClick: () => spawnMergeItem(ch.id),
              text: `${ch.emoji} ${ch.name} (-1⚡)`
            })
          )
        ),
        el("div", { className: `merge-grid ${simplified ? "simplified" : ""}` }, gridCells),
        storageCells.length > 0
          ? el("div", { className: "col", style: { gap: "6px", marginTop: "8px" } },
              el("div", { className: "row between" },
                el("strong", { style: { fontSize: "0.86rem" }, text: `🎒 Almacén (${storageCells.length}/${storageCapacity})` }),
                el("span", { style: { fontSize: "0.74rem", color: "var(--text-muted)" }, text: "Toca un objeto para sacarlo al tablero" })
              ),
              el("div", { className: "storage-strip" },
                storageCells.map((sc) =>
                  el("button", {
                    className: "storage-cell",
                    title: `Sacar ${itemLabel(sc.chainId, sc.tier)} al tablero`,
                    onClick: () => moveStorageItemToBoard(sc)
                  },
                    itemEmoji(sc.chainId, sc.tier),
                    el("span", { className: "merge-tier", text: String(sc.tier) })
                  )
                )
              )
            )
          : null
      ),
      el("div", { className: "col", style: { gap: "12px" } },
        el("div", { className: "card" },
          el("strong", { text: "Estilo del celular de pedidos" }),
          el("div", { className: "row-wrap" },
            ORDERS_CHAT_THEMES.map((t) =>
              el("button", {
                className: `chip-btn ${chatTheme === t.id ? "selected" : ""}`,
                title: t.desc,
                onClick: () => {
                  patchAppearance({ ordersChatThemeId: t.id });
                  render();
                },
                text: `${t.emoji} ${t.name}`
              })
            )
          )
        ),
        el("div", { className: `orders-phone theme-${chatTheme}` },
          buildOsStatusBar(chatTheme),
          el("div", { className: "orders-list" }, orderNodes)
        )
      )
    )
  );
}

/* -------------------------------------------------------------------------- */
/* View: Stories & Affinity + Admin Creator Stories                           */
/* -------------------------------------------------------------------------- */

function openStoryReader(companion, episode) {
  const nodes = Array.isArray(episode.nodes) ? episode.nodes : [];
  if (nodes.length === 0) {
    showToast("Este capítulo aún no tiene escenas.");
    return;
  }
  const curPrefs = readWebStoriesPrefs();
  curPrefs.lastOpenedMs = { ...(curPrefs.lastOpenedMs || {}), [companion.id]: Date.now() };
  saveWebStoriesPrefs(curPrefs);
  let currentId = nodes[0].id;
  const a = app.state.appearance;
  const readerThemeClass = a.vnReaderThemeMode === "light"
    ? "vn-light"
    : a.vnReaderThemeMode === "beige"
      ? "vn-beige"
      : a.vnReaderThemeMode === "dark"
        ? "vn-dark"
        : "";

  const drawNode = () => {
    const node = nodes.find((n) => n.id === currentId) || nodes[0];
    const textStyle = {
      fontSize: `${Number(a.vnTextSizeSp) || 16}px`,
      textAlign: ["justify", "left", "center", "right"].includes(a.vnTextAlign) ? a.vnTextAlign : "left",
      margin: "8px 0",
      lineHeight: 1.65
    };
    const controls = Array.isArray(node.choices) && node.choices.length > 0
      ? el("div", { className: "col" },
          node.choices.map((ch) =>
            el("button", {
              className: "btn-secondary",
              style: { justifyContent: "space-between" },
              onClick: () => {
                if (ch.affinityDelta) {
                  grantAffinity(companion.id, Number(ch.affinityDelta));
                  showToast(`+${ch.affinityDelta} afinidad con ${companion.name} ${companion.emoji}`);
                }
                if (ch.nextNodeId) {
                  currentId = ch.nextNodeId;
                  drawNode();
                } else {
                  finishEpisode();
                }
              },
              text: `${ch.label} ${ch.affinityDelta ? `(+${ch.affinityDelta}♡)` : ""}`
            })
          )
        )
      : el("div", { className: "row", style: { justifyContent: "flex-end" } },
          el("button", {
            className: "btn-primary",
            onClick: () => {
              if (node.nextNodeId) {
                currentId = node.nextNodeId;
                drawNode();
              } else {
                finishEpisode();
              }
            },
            text: node.nextNodeId ? "Continuar →" : "Finalizar capítulo ♡"
          })
        );

    const finishEpisode = () => {
      const cp = ensureCompanion(companion.id);
      if (!cp.completedEpisodes.includes(episode.id)) {
        cp.completedEpisodes.push(episode.id);
        grantAffinity(companion.id, 15, 10);
      }
      closeModal();
      render();
      showToast(`Capítulo completado con ${companion.name} ♡`);
    };

    openModal(el("div", { className: "col" },
      el("div", { className: "row between" },
        el("span", { className: "badge", text: `${companion.emoji} ${episode.title}` }),
        el("button", { className: "btn-ghost", onClick: closeModal, text: "✕" })
      ),
      el("div", { className: "row", style: { marginTop: "4px" } },
        el("img", { className: "avatar-sm", src: companion.avatar, alt: companion.name }),
        el("strong", { text: node.speaker || companion.name })
      ),
      el("p", { style: textStyle, text: node.text || "" }),
      controls
    ), readerThemeClass);
  };

  drawNode();
}

const WEB_STORIES_PREFS_KEY = "ronniepad_stories_prefs_v1";

function readWebStoriesPrefs() {
  try {
    const raw = localStorage.getItem(WEB_STORIES_PREFS_KEY);
    if (!raw) return { viewMode: "grid", sortMode: "affinity", pinnedCompanionId: "", lastOpenedMs: {} };
    const parsed = JSON.parse(raw);
    return {
      viewMode: parsed.viewMode === "list" ? "list" : "grid",
      sortMode: ["affinity", "progress", "recent"].includes(parsed.sortMode) ? parsed.sortMode : "affinity",
      pinnedCompanionId: typeof parsed.pinnedCompanionId === "string" ? parsed.pinnedCompanionId : "",
      lastOpenedMs: parsed.lastOpenedMs && typeof parsed.lastOpenedMs === "object" ? parsed.lastOpenedMs : {}
    };
  } catch {
    return { viewMode: "grid", sortMode: "affinity", pinnedCompanionId: "", lastOpenedMs: {} };
  }
}

function saveWebStoriesPrefs(next) {
  try {
    localStorage.setItem(WEB_STORIES_PREFS_KEY, JSON.stringify(next));
  } catch {
    // Ignore storage quota errors
  }
}

function webPinnedMeta(compId) {
  switch (compId) {
    case "jasper": return { vibe: "Acceso VIP · Código & Romance", deep: "#3E2368" };
    case "johannes": return { vibe: "Acceso Dulce · Devoción Pastel", deep: "#6B4D30" };
    case "june": return { vibe: "Refugio Tranquilo · Té & Calma", deep: "#1E563B" };
    case "jiwan": return { vibe: "Rincón Lunar · Misterio Suave", deep: "#364152" };
    case "dante": return { vibe: "Audiencia Real · Estrategia & Honor", deep: "#1F3D66" };
    case "jt": return { vibe: "Escena Estelar · Tinta & Pasión", deep: "#6E2525" };
    default: return { vibe: "Acceso rápido fijado", deep: "#4B2D52" };
  }
}

function renderStoriesView() {
  const prefs = readWebStoriesPrefs();
  const entries = COMPANIONS.map((c, idx) => {
    const cp = ensureCompanion(c.id);
    const cCreatorEps = (app.state.creatorStories || []).filter((s) => s.companionId === c.id);
    const cEpisodes = [...(BASE_STORY_EPISODES[c.id] || []), ...cCreatorEps];
    const totalCount = Math.max(1, cEpisodes.length);
    const doneCount = (cp.completedEpisodes || []).length;
    const pct = Math.max(0, Math.min(100, Math.round((doneCount / totalCount) * 100)));
    const localMs = Number(prefs.lastOpenedMs?.[c.id]) || 0;
    const lastMs = localMs > 0 ? localMs : (doneCount > 0 ? 1 : 0);
    return { comp: c, cp, episodes: cEpisodes, totalCount, doneCount, pct, lastMs, catalogIndex: idx };
  });

  const sortedEntries = (
    prefs.sortMode === "recent"
      ? entries.filter((e) => e.lastMs > 0)
      : [...entries]
  ).sort((a, b) => {
    if (prefs.sortMode === "progress") {
      return b.pct - a.pct || b.doneCount - a.doneCount || a.catalogIndex - b.catalogIndex;
    }
    if (prefs.sortMode === "recent") {
      return b.lastMs - a.lastMs || b.doneCount - a.doneCount || a.catalogIndex - b.catalogIndex;
    }
    return (Number(b.cp.affinityLevel) || 1) - (Number(a.cp.affinityLevel) || 1)
      || (Number(b.cp.affinityPoints) || 0) - (Number(a.cp.affinityPoints) || 0)
      || a.catalogIndex - b.catalogIndex;
  });

  const selectStoryCompanion = (compId) => {
    const cur = readWebStoriesPrefs();
    cur.lastOpenedMs = { ...(cur.lastOpenedMs || {}), [compId]: Date.now() };
    saveWebStoriesPrefs(cur);
    app.selectedStoryCompanionId = compId;
    render();
  };

  const togglePinStoryCompanion = (compId) => {
    const cur = readWebStoriesPrefs();
    cur.pinnedCompanionId = cur.pinnedCompanionId === compId ? "" : compId;
    saveWebStoriesPrefs(cur);
    showToast(cur.pinnedCompanionId ? "Fijado como acceso rápido 📌" : "Acceso rápido desfijado");
    render();
  };

  const pinnedEntry = prefs.pinnedCompanionId
    ? entries.find((e) => e.comp.id === prefs.pinnedCompanionId) || null
    : null;

  const pinnedBanner = pinnedEntry
    ? (() => {
        const { comp: pc, cp: pcp } = pinnedEntry;
        const meta = webPinnedMeta(pc.id);
        return el("div", {
          className: "story-pinned-banner",
          style: {
            "--boy-accent": pc.color || "var(--primary)",
            "--boy-deep": meta.deep
          },
          onClick: () => selectStoryCompanion(pc.id)
        },
          el("span", { className: "story-pinned-watermark", "aria-hidden": "true", text: pc.emoji }),
          el("div", { className: "story-pinned-content" },
            el("div", { className: "row", style: { gap: "12px", alignItems: "center" } },
              el("img", { className: "story-pinned-avatar", src: pc.avatar, alt: pc.name }),
              el("div", { className: "col", style: { gap: "2px", flex: "1", minWidth: 0 } },
                el("span", { className: "story-pinned-vibe", text: `📌 ${meta.vibe}` }),
                el("strong", { className: "story-pinned-name", text: `${pc.name} ${pc.emoji}` }),
                pc.greeting
                  ? el("span", { className: "story-pinned-quote", text: `“${pc.greeting}”` })
                  : null
              ),
              el("button", {
                className: "story-pinned-unpin",
                title: "Desfijar acceso rápido",
                "aria-label": "Desfijar acceso rápido",
                onClick: (e) => { e.stopPropagation(); togglePinStoryCompanion(pc.id); },
                text: "📌"
              })
            ),
            el("div", { className: "row between", style: { gap: "12px", alignItems: "center", flexWrap: "wrap" } },
              el("div", { className: "col", style: { gap: "4px", flex: "1", minWidth: "150px" } },
                el("span", { className: "story-pinned-stats", text: `Nv.${pcp.affinityLevel} ♡ · ${pinnedEntry.doneCount}/${pinnedEntry.totalCount} (${pinnedEntry.pct}%)` }),
                el("div", { className: "story-pinned-bar" },
                  el("div", { className: "story-pinned-bar-fill", style: { width: `${pinnedEntry.pct}%` } })
                )
              ),
              el("button", {
                className: "story-pinned-cta",
                onClick: (e) => { e.stopPropagation(); selectStoryCompanion(pc.id); },
                text: pinnedEntry.doneCount > 0 ? "▶ Continuar" : "▶ Leer"
              })
            )
          )
        );
      })()
    : null;

  const sortOptions = [
    { id: "affinity", label: "Afinidad" },
    { id: "progress", label: "Progreso" },
    { id: "recent", label: "Recientes" }
  ];

  const controlsBar = el("div", { className: "stories-controls-bar" },
    el("div", { className: "stories-sort-pills" },
      sortOptions.map((opt) =>
        el("button", {
          className: `stories-sort-chip ${prefs.sortMode === opt.id ? "active" : ""}`,
          onClick: () => {
            const cur = readWebStoriesPrefs();
            cur.sortMode = opt.id;
            saveWebStoriesPrefs(cur);
            render();
          },
          text: opt.label
        })
      )
    ),
    el("div", { className: "stories-view-toggle" },
      el("button", {
        className: `stories-view-btn ${prefs.viewMode !== "list" ? "active" : ""}`,
        title: "Vista de cuadrícula",
        "aria-label": "Vista de cuadrícula",
        onClick: () => {
          const cur = readWebStoriesPrefs();
          cur.viewMode = "grid";
          saveWebStoriesPrefs(cur);
          render();
        },
        text: "⊞"
      }),
      el("button", {
        className: `stories-view-btn ${prefs.viewMode === "list" ? "active" : ""}`,
        title: "Vista de lista",
        "aria-label": "Vista de lista",
        onClick: () => {
          const cur = readWebStoriesPrefs();
          cur.viewMode = "list";
          saveWebStoriesPrefs(cur);
          render();
        },
        text: "☰"
      })
    )
  );

  const activeEntry = entries.find((e) => e.comp.id === app.selectedStoryCompanionId) || entries[0];
  const activeComp = activeEntry.comp;
  const compProgress = activeEntry.cp;
  const creatorEps = (app.state.creatorStories || []).filter((s) => s.companionId === activeComp.id);
  const episodes = activeEntry.episodes;
  const isAdmin = app.mode === "cloud" && isAdminEmail(app.cloudUser?.email);

  const companionCardsContainer = sortedEntries.length === 0
    ? el("div", { className: "card", style: { textAlign: "center", padding: "24px 18px", alignItems: "center" } },
        el("strong", { text: "Aún no tienes rutas recientes" }),
        el("p", {
          style: { margin: 0, fontSize: "0.86rem", color: "var(--text-muted)" },
          text: "Cuando abras o juegues la historia de algún chico aparecerá aquí, ordenada de la más reciente a la más antigua ♡"
        }),
        el("button", {
          className: "btn-primary",
          onClick: () => {
            const cur = readWebStoriesPrefs();
            cur.sortMode = "affinity";
            saveWebStoriesPrefs(cur);
            render();
          },
          text: "Explorar por afinidad"
        })
      )
    : el("div", {
        className: prefs.viewMode === "list" ? "stories-list-col" : "grid-3"
      },
        sortedEntries.map((entry) => {
      const { comp: c, cp } = entry;
      const isPinned = prefs.pinnedCompanionId === c.id;
      const isSelected = app.selectedStoryCompanionId === c.id;
      const pinBtn = el("button", {
        className: `story-pin-btn ${isPinned ? "pinned" : ""}`,
        title: isPinned ? `Desfijar a ${c.name}` : `Fijar a ${c.name} como acceso rápido`,
        "aria-label": isPinned ? `Desfijar a ${c.name}` : `Fijar a ${c.name}`,
        onClick: (e) => { e.stopPropagation(); togglePinStoryCompanion(c.id); },
        text: isPinned ? "📌" : "📍"
      });

      if (prefs.viewMode === "list") {
        return el("div", {
          className: "card story-list-card",
          style: {
            borderColor: isSelected || isPinned ? (c.color || "var(--primary)") : "var(--border)",
            cursor: "pointer"
          },
          onClick: () => selectStoryCompanion(c.id)
        },
          el("img", { className: "avatar-md", src: c.avatar, alt: c.name }),
          el("div", { className: "col", style: { gap: "4px", flex: "1", minWidth: 0 } },
            el("div", { className: "row-wrap", style: { gap: "6px", alignItems: "center" } },
              el("strong", { text: `${c.emoji} ${c.name}` }),
              el("span", { style: { fontSize: "0.76rem", color: "var(--text-muted)" }, text: c.role || "" })
            ),
            el("span", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: `Nv.${cp.affinityLevel} · ${cp.affinityPoints} pts · ${entry.doneCount}/${entry.totalCount} (${entry.pct}%)` }),
            el("div", { className: "progress-bar" },
              el("div", { className: "progress-fill", style: { width: `${entry.pct}%`, background: c.color || "var(--primary)" } })
            )
          ),
          pinBtn
        );
      }

      return el("div", {
        className: "card",
        style: {
          textAlign: "left",
          cursor: "pointer",
          borderColor: isSelected || isPinned ? (c.color || "var(--primary)") : "var(--border)"
        },
        onClick: () => selectStoryCompanion(c.id)
      },
        el("div", { className: "row between", style: { alignItems: "flex-start" } },
          el("div", { className: "row" },
            el("img", { className: "avatar-sm", src: c.avatar, alt: c.name }),
            el("div", { className: "col", style: { gap: "1px" } },
              el("strong", { text: `${c.emoji} ${c.name}` }),
              el("span", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: `Nv.${cp.affinityLevel} · ${entry.doneCount}/${entry.totalCount} (${entry.pct}%)` })
            )
          ),
          pinBtn
        ),
        el("div", { className: "progress-bar" },
          el("div", { className: "progress-fill", style: { width: `${entry.pct}%`, background: c.color || "var(--primary)" } })
        )
      );
    })
  );

  const creatorCard = isAdmin
    ? el("div", { className: "card" },
        el("strong", { text: "Panel de Creadora (solo admin)" }),
        (() => {
          let title = "";
          let text = "";
          return el("div", { className: "col" },
            el("input", { className: "input", placeholder: "Título del capítulo extra", onInput: (e) => { title = e.target.value; } }),
            el("textarea", { className: "textarea", placeholder: "Texto inicial de la escena…", onInput: (e) => { text = e.target.value; } }),
            el("button", {
              className: "btn-primary",
              onClick: () => {
                if (!title.trim() || !text.trim()) {
                  showToast("Escribe un título y texto de escena.");
                  return;
                }
                const story = {
                  id: uidGen("cs"),
                  companionId: activeComp.id,
                  branchSlot: "main",
                  title: title.trim(),
                  subtitle: "Capítulo de creadora",
                  isBranchB: false,
                  unlockSpecialCoins: 0,
                  requiredAffinityLevel: 1,
                  isTrueRouteFinale: false,
                  nodes: [{ id: "n1", speaker: activeComp.name, text: text.trim(), nextNodeId: null }]
                };
                app.state.creatorStories.push(story);
                runCloudWrite((uid) => cloud.pushCreatorStory(uid, story));
                render();
                showToast("Capítulo de creadora publicado y sincronizado ♡");
              },
              text: `Publicar para ${activeComp.name}`
            })
          );
        })()
      )
    : null;

  return el("div", { className: "col", style: { gap: "16px" } },
    el("div", { className: "page-header" },
      el("div", {},
        el("h2", { className: "page-title", text: "Historias & Afinidad" }),
        el("p", { className: "page-sub", text: "Elige a un chico para leer sus capítulos, ordena la lista o fija uno como acceso rápido." })
      )
    ),
    pinnedBanner,
    controlsBar,
    companionCardsContainer,
    el("div", { className: "card" },
      el("div", { className: "row between" },
        el("strong", { text: `Capítulos de ${activeComp.name}` }),
        el("span", { className: "badge", text: `${activeComp.emoji} ${compProgress.specialCoins || 0} monedas` })
      ),
      episodes.map((ep) => {
        const done = (compProgress.completedEpisodes || []).includes(ep.id);
        const isGlobalCustom = creatorEps.some((c) => c.id === ep.id);
        return el("div", { className: "card-soft row between", style: { flexWrap: "wrap", gap: "10px" } },
          el("div", { className: "col", style: { gap: "2px" } },
            el("strong", { text: ep.title }),
            el("span", { style: { fontSize: "0.82rem", color: "var(--text-muted)" }, text: ep.subtitle || "" })
          ),
          el("div", { className: "row" },
            el("button", {
              className: done ? "btn-secondary" : "btn-primary",
              onClick: () => openStoryReader(activeComp, ep),
              text: done ? "Releer" : "Leer capítulo"
            }),
            isAdmin && isGlobalCustom
              ? el("button", {
                  className: "btn-danger",
                  title: "Eliminar capítulo global",
                  onClick: () => {
                    app.state.creatorStories = (app.state.creatorStories || []).filter((s) => s.id !== ep.id);
                    runCloudWrite(() => cloud.deleteCreatorStory(ep.id));
                    render();
                    showToast("Capítulo global eliminado.");
                  },
                  text: "🗑️"
                })
              : null
          )
        );
      })
    ),
    creatorCard
  );
}

/* -------------------------------------------------------------------------- */
/* View: Wellness (Notes, Calendar, Separate Cycle & Medical, Pomodoro)       */
/* -------------------------------------------------------------------------- */

function renderNotesTab() {
  let draftTitle = "";
  let draftSubtitle = "";
  let draftContent = "";
  let draftTheme = "default";
  let draftStickers = [];

  const createCard = el("div", { className: "card" },
    el("strong", { text: "Nueva nota en tu diario" }),
    el("div", { className: "grid-2" },
      el("input", { className: "input", placeholder: "Título", maxLength: 80, onInput: (e) => { draftTitle = e.target.value; } }),
      el("input", { className: "input", placeholder: "Subtítulo opcional", maxLength: 120, onInput: (e) => { draftSubtitle = e.target.value; } })
    ),
    el("textarea", { className: "textarea", placeholder: "Escribe cómo estuvo tu día…", maxLength: 2000, onInput: (e) => { draftContent = e.target.value; } }),
    el("div", { className: "row-wrap" },
      el("select", {
        className: "select",
        style: { width: "auto" },
        onChange: (e) => { draftTheme = e.target.value; }
      }, JOURNAL_THEMES.map((t) => el("option", { value: t.id, text: t.label }))),
      JOURNAL_STICKERS.map((st) =>
        el("button", {
          className: "chip-btn",
          title: st.label,
          onClick: (e) => {
            if (draftStickers.includes(st.id)) {
              draftStickers = draftStickers.filter((x) => x !== st.id);
              e.currentTarget.classList.remove("selected");
            } else if (draftStickers.length < 4) {
              draftStickers.push(st.id);
              e.currentTarget.classList.add("selected");
            }
          },
          text: st.emoji
        })
      )
    ),
    el("div", { className: "row", style: { justifyContent: "flex-end" } },
      el("button", {
        className: "btn-primary",
        onClick: () => {
          if (!draftTitle.trim() && !draftContent.trim()) {
            showToast("Escribe un título o contenido primero.");
            return;
          }
          const note = {
            id: uidGen("note"),
            title: draftTitle.trim() || "Nota sin título",
            content: draftContent.trim(),
            pinned: false
          };
          const ext = {
            subtitle: draftSubtitle.trim(),
            stickerIds: draftStickers,
            imageFileName: "",
            themeId: draftTheme,
            customBgType: "theme",
            customBgColorArgb: 0,
            customBgImageFileName: "",
            customTextColorArgb: 0,
            customTitleColorArgb: 0
          };
          app.state.notes.unshift(note);
          app.state.journalExtras[note.id] = ext;
          persistGuestIfNeeded();
          runCloudWrite((uid) => cloud.addNote(uid, note));
          runCloudWrite((uid) => cloud.pushJournalExtra(uid, note.id, ext));
          render();
          showToast("Nota guardada en tu diario ♡");
        },
        text: "Guardar nota"
      })
    )
  );

  const sorted = [...(app.state.notes || [])].sort((a, b) => Number(Boolean(b.pinned)) - Number(Boolean(a.pinned)));
  const list = sorted.length > 0
    ? sorted.map((n) => {
        const ext = app.state.journalExtras?.[n.id] || {};
        const stickerEmojis = (ext.stickerIds || [])
          .map((id) => JOURNAL_STICKERS.find((s) => s.id === id)?.emoji || "")
          .filter(Boolean)
          .join(" ");
        return el("div", { className: `card journal-card paper-${ext.themeId || "default"}` },
          el("div", { className: "row between" },
            el("div", { className: "col", style: { gap: "1px" } },
              el("strong", { text: `${n.pinned ? "📌 " : ""}${n.title} ${stickerEmojis}`.trim() }),
              ext.subtitle ? el("span", { style: { fontSize: "0.82rem", opacity: 0.78 }, text: ext.subtitle }) : null
            ),
            el("div", { className: "row" },
              el("button", {
                className: "btn-ghost",
                title: n.pinned ? "Desfijar" : "Fijar",
                onClick: () => {
                  n.pinned = !n.pinned;
                  persistGuestIfNeeded();
                  runCloudWrite((uid) => cloud.updateNote(uid, n));
                  render();
                },
                text: n.pinned ? "📍" : "📌"
              }),
              el("button", {
                className: "btn-danger",
                onClick: () => {
                  app.state.notes = app.state.notes.filter((x) => x.id !== n.id);
                  delete app.state.journalExtras[n.id];
                  persistGuestIfNeeded();
                  runCloudWrite((uid) => cloud.deleteNote(uid, n.id));
                  render();
                  showToast("Nota eliminada.");
                },
                text: "🗑️"
              })
            )
          ),
          el("p", { style: { margin: 0, whiteSpace: "pre-wrap" }, text: n.content || "" })
        );
      })
    : [el("div", { className: "card", style: { textAlign: "center", color: "var(--text-muted)" }, text: "Aún no tienes notas. Escribe tu primera entrada arriba ♡" })];

  return el("div", { className: "col", style: { gap: "14px" } }, createCard, ...list);
}

function renderCalendarTab() {
  const cal = app.state.calendar;
  let evTitle = "";
  let evDate = todayIso();
  let evTime = "18:00";

  const addCard = el("div", { className: "card" },
    el("strong", { text: "Nuevo evento o recordatorio" }),
    el("div", { className: "grid-3" },
      el("input", { className: "input", placeholder: "Ej. Estudiar con June", onInput: (e) => { evTitle = e.target.value; } }),
      el("input", { className: "input", type: "date", value: evDate, onInput: (e) => { evDate = e.target.value; } }),
      el("input", { className: "input", type: "time", value: evTime, onInput: (e) => { evTime = e.target.value; } })
    ),
    el("div", { className: "row", style: { justifyContent: "flex-end" } },
      el("button", {
        className: "btn-primary",
        onClick: () => {
          if (!evTitle.trim()) { showToast("Escribe el título del evento."); return; }
          cal.customEvents = cal.customEvents || [];
          cal.customEvents.push({
            id: uidGen("ev"),
            title: evTitle.trim(),
            dateIso: evDate,
            time: evTime
          });
          saveCalendar();
          render();
          showToast("Evento añadido al calendario ♡");
        },
        text: "Añadir evento"
      })
    )
  );

  const events = cal.customEvents || [];
  const evList = events.length > 0
    ? events.map((ev) =>
        el("div", { className: "card-soft row between" },
          el("div", { className: "col", style: { gap: "2px" } },
            el("strong", { text: ev.title }),
            el("span", { style: { fontSize: "0.82rem", color: "var(--text-muted)" }, text: `${ev.dateIso || ""} · ${ev.time || ""}` })
          ),
          el("button", {
            className: "btn-danger",
            onClick: () => {
              cal.customEvents = cal.customEvents.filter((x) => x.id !== ev.id);
              saveCalendar();
              render();
            },
            text: "Eliminar"
          })
        )
      )
    : [el("span", { className: "page-sub", text: "No hay eventos programados aún." })];

  return el("div", { className: "col", style: { gap: "14px" } },
    addCard,
    el("div", { className: "card" },
      el("strong", { text: "Próximos eventos" }),
      el("div", { className: "col" }, evList)
    )
  );
}

function renderCycleAndMedicalTab() {
  const ct = app.state.cycleTracker;
  let newStart = todayIso();
  let ciMood = CYCLE_MOODS[0];
  let ciFlow = CYCLE_FLOWS[0];
  let ciNotes = "";
  let ciSymptoms = [];

  let medTitle = "";
  let medCategory = MEDICAL_CATEGORIES[0];
  let medDate = todayIso();
  let medDoctor = "";
  let medNotes = "";

  // Card 1: SEPARATE Menstrual Cycle Tracker
  const cycleCard = el("div", { className: "card" },
    el("div", { className: "row between", style: { flexWrap: "wrap", gap: "8px" } },
      el("div", { className: "col", style: { gap: "2px" } },
        el("strong", { text: "🌸 Tracker de Ciclo Menstrual" }),
        el("span", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: ct.isModuleEnabled ? "Activado" : "Desactivado" })
      ),
      el("div", { className: "row" },
        ct.isModuleEnabled
          ? el("button", {
              className: "btn-ghost",
              onClick: () => { app.cycleExpanded = !app.cycleExpanded; render(); },
              text: app.cycleExpanded ? "Ocultar ▲" : "Mostrar ▼"
            })
          : null,
        makeSwitch(Boolean(ct.isModuleEnabled), (val) => {
          ct.isModuleEnabled = val;
          if (val) app.cycleExpanded = true;
          saveCycleTracker();
          render();
        }, "Activar tracker de ciclo menstrual")
      )
    ),
    ct.isModuleEnabled && app.cycleExpanded
      ? el("div", { className: "col", style: { gap: "12px", borderTop: "1px solid var(--border)", paddingTop: "12px" } },
          el("div", { className: "grid-2" },
            el("div", { className: "field" },
              el("label", { text: "Duración del ciclo (días)" }),
              el("input", {
                className: "input",
                type: "number",
                min: 18,
                max: 45,
                value: ct.cycleLengthDays || 28,
                onChange: (e) => { ct.cycleLengthDays = Number(e.target.value) || 28; saveCycleTracker(); }
              })
            ),
            el("div", { className: "field" },
              el("label", { text: "Duración del periodo (días)" }),
              el("input", {
                className: "input",
                type: "number",
                min: 1,
                max: 12,
                value: ct.periodDurationDays || 5,
                onChange: (e) => { ct.periodDurationDays = Number(e.target.value) || 5; saveCycleTracker(); }
              })
            )
          ),
          el("div", { className: "card-soft col" },
            el("strong", { text: "Registrar inicio de periodo" }),
            el("div", { className: "row", style: { flexWrap: "wrap" } },
              el("input", { className: "input", type: "date", style: { maxWidth: "200px" }, value: newStart, onInput: (e) => { newStart = e.target.value; } }),
              el("button", {
                className: "btn-primary",
                onClick: () => {
                  ct.cycleStarts = Array.isArray(ct.cycleStarts) ? ct.cycleStarts : [];
                  if (!ct.cycleStarts.includes(newStart)) {
                    ct.cycleStarts.unshift(newStart);
                    saveCycleTracker();
                    render();
                    showToast("Fecha de inicio registrada ♡");
                  }
                },
                text: "Guardar fecha"
              })
            ),
            (ct.cycleStarts || []).length > 0
              ? el("div", { className: "row-wrap" },
                  ct.cycleStarts.slice(0, 6).map((d) => el("span", { className: "badge", text: d }))
                )
              : null
          ),
          el("div", { className: "card-soft col" },
            el("strong", { text: "Check-in de hoy" }),
            el("div", { className: "grid-2" },
              el("select", { className: "select", onChange: (e) => { ciMood = e.target.value; } },
                CYCLE_MOODS.map((m) => el("option", { value: m, text: m }))
              ),
              el("select", { className: "select", onChange: (e) => { ciFlow = e.target.value; } },
                CYCLE_FLOWS.map((f) => el("option", { value: f, text: f }))
              )
            ),
            el("div", { className: "row-wrap" },
              CYCLE_SYMPTOMS.map((sym) =>
                el("button", {
                  className: "chip-btn",
                  onClick: (e) => {
                    if (ciSymptoms.includes(sym)) {
                      ciSymptoms = ciSymptoms.filter((x) => x !== sym);
                      e.currentTarget.classList.remove("selected");
                    } else {
                      ciSymptoms.push(sym);
                      e.currentTarget.classList.add("selected");
                    }
                  },
                  text: sym
                })
              )
            ),
            el("input", { className: "input", placeholder: "Nota breve de cómo te sientes", onInput: (e) => { ciNotes = e.target.value; } }),
            el("button", {
              className: "btn-secondary",
              onClick: () => {
                ct.checkIns = Array.isArray(ct.checkIns) ? ct.checkIns : [];
                ct.checkIns.unshift({
                  id: uidGen("ci"),
                  dateIso: todayIso(),
                  mood: ciMood,
                  flow: ciFlow,
                  symptoms: ciSymptoms,
                  note: ciNotes.trim()
                });
                saveCycleTracker();
                render();
                showToast("Check-in guardado ♡");
              },
              text: "Guardar check-in"
            })
          )
        )
      : null
  );

  // Card 2: SEPARATE Medical Appointments Tracker
  const medicalCard = el("div", { className: "card" },
    el("div", { className: "row between", style: { flexWrap: "wrap", gap: "8px" } },
      el("div", { className: "col", style: { gap: "2px" } },
        el("strong", { text: "🩺 Tracker de Citas Médicas" }),
        el("span", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: ct.isMedicalModuleEnabled ? "Activado" : "Desactivado" })
      ),
      el("div", { className: "row" },
        ct.isMedicalModuleEnabled
          ? el("button", {
              className: "btn-ghost",
              onClick: () => { app.medicalExpanded = !app.medicalExpanded; render(); },
              text: app.medicalExpanded ? "Ocultar ▲" : "Mostrar ▼"
            })
          : null,
        makeSwitch(Boolean(ct.isMedicalModuleEnabled), (val) => {
          ct.isMedicalModuleEnabled = val;
          if (val) app.medicalExpanded = true;
          saveCycleTracker();
          render();
        }, "Activar tracker de citas médicas")
      )
    ),
    ct.isMedicalModuleEnabled && app.medicalExpanded
      ? el("div", { className: "col", style: { gap: "12px", borderTop: "1px solid var(--border)", paddingTop: "12px" } },
          el("div", { className: "card-soft col" },
            el("strong", { text: "Agregar cita médica" }),
            el("div", { className: "grid-2" },
              el("input", { className: "input", placeholder: "Ej. Control odontológico", onInput: (e) => { medTitle = e.target.value; } }),
              el("select", { className: "select", onChange: (e) => { medCategory = e.target.value; } },
                MEDICAL_CATEGORIES.map((cat) => el("option", { value: cat, text: cat }))
              )
            ),
            el("div", { className: "grid-2" },
              el("input", { className: "input", type: "date", value: medDate, onInput: (e) => { medDate = e.target.value; } }),
              el("input", { className: "input", placeholder: "Doctor / clínica (opcional)", onInput: (e) => { medDoctor = e.target.value; } })
            ),
            el("input", { className: "input", placeholder: "Notas o estudios que llevar", onInput: (e) => { medNotes = e.target.value; } }),
            el("button", {
              className: "btn-primary",
              onClick: () => {
                if (!medTitle.trim()) { showToast("Escribe el motivo de la cita."); return; }
                ct.medicalAppointments = Array.isArray(ct.medicalAppointments) ? ct.medicalAppointments : [];
                ct.medicalAppointments.unshift({
                  id: uidGen("med"),
                  title: medTitle.trim(),
                  category: medCategory,
                  dateIso: medDate,
                  doctor: medDoctor.trim(),
                  notes: medNotes.trim(),
                  completed: false
                });
                saveCycleTracker();
                render();
                showToast("Cita médica registrada 🩺");
              },
              text: "Guardar cita médica"
            })
          ),
          (ct.medicalAppointments || []).length > 0
            ? el("div", { className: "col" },
                ct.medicalAppointments.map((apt) =>
                  el("div", { className: "card-soft row between", style: { flexWrap: "wrap", gap: "8px" } },
                    el("div", { className: "col", style: { gap: "2px" } },
                      el("strong", { text: `${apt.completed ? "✅ " : ""}${apt.title}` }),
                      el("span", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: `${apt.category || ""} · ${apt.dateIso || ""}${apt.doctor ? ` · ${apt.doctor}` : ""}` }),
                      apt.notes ? el("span", { style: { fontSize: "0.8rem" }, text: apt.notes }) : null
                    ),
                    el("div", { className: "row" },
                      el("button", {
                        className: "btn-secondary",
                        onClick: () => { apt.completed = !apt.completed; saveCycleTracker(); render(); },
                        text: apt.completed ? "Pendiente" : "Hecha"
                      }),
                      el("button", {
                        className: "btn-danger",
                        onClick: () => {
                          ct.medicalAppointments = ct.medicalAppointments.filter((x) => x.id !== apt.id);
                          saveCycleTracker();
                          render();
                        },
                        text: "✕"
                      })
                    )
                  )
                )
              )
            : el("span", { className: "page-sub", text: "Aún no tienes citas médicas registradas." })
        )
      : null
  );

  return el("div", { className: "col", style: { gap: "14px" } }, cycleCard, medicalCard);
}

function renderPomodoroTab() {
  const u = app.state.user;
  const end = Number(u.pomodoroEndEpochMs) || 0;
  const running = end > Date.now();
  const remaining = running ? end - Date.now() : pomodoroDurationMs(u.pomodoroMode);

  const modes = [
    { id: "study", label: "Enfoque (25 min)" },
    { id: "short_break", label: "Pausa corta (5 min)" },
    { id: "long_break", label: "Pausa larga (15 min)" }
  ];

  return el("div", { className: "card", style: { alignItems: "center", textAlign: "center" } },
    el("strong", { text: "Reloj Pomodoro sincronizado" }),
    el("div", { className: "row-wrap", style: { justifyContent: "center" } },
      modes.map((m) =>
        el("button", {
          className: `chip-btn ${u.pomodoroMode === m.id ? "selected" : ""}`,
          onClick: () => { patchUser({ pomodoroMode: m.id, pomodoroEndEpochMs: 0 }); render(); },
          text: m.label
        })
      )
    ),
    el("div", { id: "pomodoro-clock-el", className: "pomodoro-clock", text: formatCountdown(remaining) }),
    el("div", { className: "row-wrap", style: { justifyContent: "center" } },
      el("button", {
        className: "btn-primary",
        onClick: () => {
          if (running) {
            patchUser({ pomodoroEndEpochMs: 0 });
          } else {
            patchUser({ pomodoroEndEpochMs: Date.now() + pomodoroDurationMs(u.pomodoroMode) });
          }
          render();
        },
        text: running ? "Detener" : "Iniciar"
      }),
      el("button", {
        className: "btn-secondary",
        onClick: () => { patchUser({ pomodoroEndEpochMs: 0 }); render(); },
        text: "Reiniciar"
      })
    ),
    el("span", { className: "badge", text: `✨ Sesiones completadas: ${u.pomodoroSessions || 0}` })
  );
}

function renderWellnessView() {
  const tabs = [
    { id: "notes", label: "📓 Diario" },
    { id: "calendar", label: "📅 Calendario" },
    { id: "cycle", label: "🌸 Ciclo y Citas" },
    { id: "pomodoro", label: "⏱️ Pomodoro" }
  ];
  const body = app.wellnessTab === "calendar"
    ? renderCalendarTab()
    : app.wellnessTab === "cycle"
      ? renderCycleAndMedicalTab()
      : app.wellnessTab === "pomodoro"
        ? renderPomodoroTab()
        : renderNotesTab();

  return el("div", { className: "col", style: { gap: "14px" } },
    el("div", { className: "page-header" },
      el("div", {},
        el("h2", { className: "page-title", text: "Diario y Bienestar" }),
        el("p", { className: "page-sub", text: "Cada módulo se guarda y sincroniza individualmente." })
      )
    ),
    el("div", { className: "row-wrap" },
      tabs.map((t) =>
        el("button", {
          className: `chip-btn ${app.wellnessTab === t.id ? "selected" : ""}`,
          onClick: () => { app.wellnessTab = t.id; render(); },
          text: t.label
        })
      )
    ),
    body
  );
}

/* -------------------------------------------------------------------------- */
/* View: Myworld Social Feed                                                  */
/* -------------------------------------------------------------------------- */

function parseScriptedReplies(tw) {
  if (!tw) return [];
  if (Array.isArray(tw.scriptedReplies)) return tw.scriptedReplies;
  if (typeof tw.scriptedRepliesJson === "string" && tw.scriptedRepliesJson.trim()) {
    try {
      const parsed = JSON.parse(tw.scriptedRepliesJson);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }
  return [];
}

function computeWebMyworldThread(posts, anchorId) {
  const byId = new Map((posts || []).map((p) => [p.id, p]));
  let root = byId.get(anchorId);
  if (!root) return null;
  const visitedUp = new Set([root.id]);
  while (root.replyToTweetId) {
    const parent = byId.get(root.replyToTweetId);
    if (!parent || visitedUp.has(parent.id)) break;
    visitedUp.add(parent.id);
    root = parent;
  }
  const childrenMap = new Map();
  for (const p of posts || []) {
    if (!p.replyToTweetId) continue;
    if (!childrenMap.has(p.replyToTweetId)) childrenMap.set(p.replyToTweetId, []);
    childrenMap.get(p.replyToTweetId).push(p);
  }
  const replies = [];
  const queue = [root.id];
  const visitedDown = new Set([root.id]);
  while (queue.length > 0) {
    const cur = queue.shift();
    for (const ch of childrenMap.get(cur) || []) {
      if (!visitedDown.has(ch.id)) {
        visitedDown.add(ch.id);
        replies.push(ch);
        queue.push(ch.id);
      }
    }
  }
  replies.sort((a, b) => (Number(a.createdAtEpochMs) || 0) - (Number(b.createdAtEpochMs) || 0));
  return { root, replies };
}

function countWebThreadReplies(posts, rootId) {
  const childrenMap = new Map();
  for (const p of posts || []) {
    if (!p.replyToTweetId) continue;
    if (!childrenMap.has(p.replyToTweetId)) childrenMap.set(p.replyToTweetId, []);
    childrenMap.get(p.replyToTweetId).push(p);
  }
  let count = 0;
  const queue = [rootId];
  const visited = new Set([rootId]);
  while (queue.length > 0) {
    const cur = queue.shift();
    for (const ch of childrenMap.get(cur) || []) {
      if (!visited.has(ch.id)) {
        visited.add(ch.id);
        count++;
        queue.push(ch.id);
      }
    }
  }
  return count;
}

function evaluateWebTimeTriggeredReplies() {
  const list = app.state?.myworldPosts || [];
  const now = Date.now();
  const existingIds = new Set(list.map((p) => p.id));
  const spawned = [];
  let changed = false;

  for (const tw of list) {
    const rules = parseScriptedReplies(tw);
    if (!rules.some((r) => !r.triggered && r.triggerType === "after_delay")) continue;
    let twChanged = false;
    const updatedRules = rules.map((r, idx) => {
      if (r.triggered || r.triggerType !== "after_delay") return r;
      const baseTime = r.delayFrom === "reply"
        ? (tw.hasReplied && Number(tw.repliedAtEpochMs) > 0 ? Number(tw.repliedAtEpochMs) : null)
        : (Number(tw.createdAtEpochMs) || 0);
      if (baseTime === null) return r;
      const dueAt = baseTime + Math.max(0, Number(r.delayMinutes) || 0) * 60_000;
      if (now >= dueAt) {
        const replyId = `reply_scr_${String(tw.id).slice(0, 12)}_${String(r.id || idx).slice(0, 12)}`;
        if (!existingIds.has(replyId)) {
          const replyTweet = {
            id: replyId,
            authorId: r.authorId || "ronniepad_news",
            authorType: r.authorType || "boy",
            body: r.body || "",
            imageFileNames: [],
            tag: "",
            createdAtEpochMs: Math.min(now, dueAt + idx * 50),
            likedByRonnie: false,
            likesCount: 14,
            bookmarkedByRonnie: false,
            isPinned: false,
            replyToTweetId: tw.id,
            replyOptions: [],
            replyAffinities: [],
            hasReplied: false,
            likedByBoyIds: [],
            isPrivate: false,
            visibleBoyIds: [],
            scriptedReplies: [],
            scriptedRepliesJson: "[]",
            repliedAtEpochMs: 0
          };
          spawned.push(replyTweet);
          existingIds.add(replyId);
          runCloudWrite((uid) => cloud.pushMyworldPost(uid, replyTweet));
        }
        twChanged = true;
        changed = true;
        return { ...r, triggered: true };
      }
      return r;
    });
    if (twChanged) {
      tw.scriptedReplies = updatedRules;
      tw.scriptedRepliesJson = JSON.stringify(updatedRules);
      runCloudWrite((uid) => cloud.pushMyworldPost(uid, tw));
    }
  }
  if (changed) {
    app.state.myworldPosts = [...spawned, ...list];
    persistGuestIfNeeded();
  }
  return spawned.length;
}

function handleWebReplyToPost(tw, optText, optIdx) {
  if (!tw || tw.hasReplied) return;
  const now = Date.now();
  const actor = actorById(tw.authorId, app.state.user.displayName);
  const pts = Number(tw.replyAffinities?.[optIdx]) || 10;
  const ronnieReply = {
    id: `reply_ronnie_${uidGen("r").slice(0, 10)}`,
    authorId: "ronnie",
    authorType: "ronnie",
    body: `@${tw.authorId} ${optText}`,
    imageFileNames: [],
    tag: "",
    createdAtEpochMs: now - 1000,
    likedByRonnie: false,
    likesCount: 1,
    bookmarkedByRonnie: false,
    isPinned: false,
    replyToTweetId: tw.id,
    replyOptions: [],
    replyAffinities: [],
    hasReplied: false,
    likedByBoyIds: [],
    isPrivate: false,
    visibleBoyIds: [],
    scriptedReplies: [],
    scriptedRepliesJson: "[]",
    repliedAtEpochMs: 0
  };
  const spawned = [ronnieReply];
  const rules = parseScriptedReplies(tw);
  const triggeredNames = [];
  const nextRules = rules.map((r, idx) => {
    const shouldFire = !r.triggered && (
      r.triggerType === "on_any_reply" ||
      (r.triggerType === "on_option" && Number(r.triggerOptionIndex) === optIdx)
    );
    if (shouldFire) {
      const sTweet = {
        id: `reply_scr_${String(tw.id).slice(0, 12)}_${String(r.id || idx).slice(0, 12)}`,
        authorId: r.authorId || "ronniepad_news",
        authorType: r.authorType || "boy",
        body: r.body || "",
        imageFileNames: [],
        tag: "",
        createdAtEpochMs: now + idx * 50,
        likedByRonnie: false,
        likesCount: 16,
        bookmarkedByRonnie: false,
        isPinned: false,
        replyToTweetId: tw.id,
        replyOptions: [],
        replyAffinities: [],
        hasReplied: false,
        likedByBoyIds: [],
        isPrivate: false,
        visibleBoyIds: [],
        scriptedReplies: [],
        scriptedRepliesJson: "[]",
        repliedAtEpochMs: 0
      };
      spawned.push(sTweet);
      triggeredNames.push(`@${r.authorId}`);
      return { ...r, triggered: true };
    }
    return r;
  });

  tw.hasReplied = true;
  tw.repliedAtEpochMs = now;
  tw.scriptedReplies = nextRules;
  tw.scriptedRepliesJson = JSON.stringify(nextRules);
  if (tw.authorType === "boy") grantAffinity(tw.authorId, pts);
  app.state.myworldPosts = [...spawned, ...(app.state.myworldPosts || [])];
  persistGuestIfNeeded();
  runCloudWrite((uid) => cloud.pushMyworldPost(uid, tw));
  spawned.forEach((s) => runCloudWrite((uid) => cloud.pushMyworldPost(uid, s)));
  const extra = triggeredNames.length > 0 ? ` · También respondió ${triggeredNames.join(", ")} 💬` : "";
  showToast(`Respondido a ${actor.name} (+${pts} afinidad ♡)${extra}`);
  render();
}

const WEB_ACK_NOTIF_STORAGE_KEY = "ronniepad_ack_notif_v1";

function readWebAckNotifs() {
  try {
    const raw = localStorage.getItem(WEB_ACK_NOTIF_STORAGE_KEY);
    if (!raw) return new Set();
    const arr = JSON.parse(raw);
    return new Set(Array.isArray(arr) ? arr.map((x) => String(x)) : []);
  } catch {
    return new Set();
  }
}

function toggleWebAckNotif(key) {
  const set = readWebAckNotifs();
  let nowChecked = false;
  if (set.has(key)) {
    set.delete(key);
    nowChecked = false;
  } else {
    set.add(key);
    nowChecked = true;
  }
  const list = Array.from(set).slice(-250);
  try {
    localStorage.setItem(WEB_ACK_NOTIF_STORAGE_KEY, JSON.stringify(list));
  } catch {
    // Ignore storage quota errors
  }
  return nowChecked;
}

function formatNotifTime(hour, minute, fallbackStr) {
  if (fallbackStr && String(fallbackStr).trim()) return String(fallbackStr).trim();
  const h = Number.isFinite(Number(hour)) ? Math.max(0, Math.min(23, Number(hour))) : 9;
  const m = Number.isFinite(Number(minute)) ? Math.max(0, Math.min(59, Number(minute))) : 0;
  return `${String(h).padStart(2, "0")}:${String(m).padStart(2, "0")}`;
}

function buildWebBoyPendingNotifications(boyId) {
  const today = todayIso();
  const isActiveCompanion = app.state.user?.activeCompanionId === boyId;
  const result = [];

  // 1. Pending Love Orders from this boy
  (app.state.orders || [])
    .filter((o) => !o.completed && o.requesterId === boyId)
    .forEach((ord) => {
      result.push({
        key: `order:${ord.id}`,
        icon: "🛍️",
        title: "Tienes un mensaje sin leer",
        subtitle: ord.specialOrder ? "Pedido especial pendiente en Pedidos con Amor" : "Pedido pendiente en Pedidos con Amor",
        isOrderOrMessage: true
      });
    });

  // 2. Unreplied interactive Myworld message/tweet from this boy
  (app.state.myworldPosts || [])
    .filter((tw) => tw.authorId === boyId && tw.authorType === "boy" && !tw.hasReplied && Array.isArray(tw.replyOptions) && tw.replyOptions.length > 0)
    .forEach((tw) => {
      const clean = String(tw.body || "").trim();
      const snippet = clean.length > 52 ? `${clean.slice(0, 52)}…` : clean;
      result.push({
        key: `tweet:${tw.id}`,
        icon: "💬",
        title: "Te envió un mensaje",
        subtitle: snippet || "Publicación en Myworld esperando respuesta",
        isOrderOrMessage: true
      });
    });

  // 3. Today's Character Reminders assigned to this boy
  ((app.state.calendar && app.state.calendar.reminders) || [])
    .filter((r) => r.enabled !== false && r.dateIso === today && r.characterId === boyId)
    .forEach((rem) => {
      const t = formatNotifTime(rem.hour, rem.minute, rem.time);
      result.push({
        key: `rem:${rem.id}:${today}`,
        icon: "🔔",
        title: `Recordatorio hoy · ${t}`,
        subtitle: String(rem.title || "").trim() || "Pendiente del día",
        isOrderOrMessage: false
      });
    });

  // 4. Today's Custom Calendar Events together with this boy
  ((app.state.calendar && app.state.calendar.customEvents) || [])
    .filter((ev) => ev.dateIso === today && (ev.characterId === boyId || (!ev.characterId && isActiveCompanion)))
    .forEach((ev) => {
      const t = formatNotifTime(ev.hour, ev.minute, ev.time);
      result.push({
        key: `ev:${ev.id}:${today}`,
        icon: "📅",
        title: `Evento juntos hoy · ${t}`,
        subtitle: String(ev.title || "").trim() || "Cita o plan del día",
        isOrderOrMessage: false
      });
    });

  // 5. Today's Medical Appointments (surfaced on active companion)
  if (isActiveCompanion) {
    ((app.state.cycleTracker && app.state.cycleTracker.medicalAppointments) || [])
      .filter((ap) => ap.enabled !== false && !ap.completed && ap.dateIso === today)
      .forEach((ap) => {
        const t = formatNotifTime(ap.hour, ap.minute, ap.time);
        const loc = String(ap.doctorOrLocation || ap.doctor || "").trim();
        const label = String(ap.title || ap.category || "Cita médica").trim();
        result.push({
          key: `med:${ap.id}:${today}`,
          icon: "🩺",
          title: `Cita médica hoy · ${t}`,
          subtitle: loc ? `${label} · ${loc}` : label,
          isOrderOrMessage: false
        });
      });
  }

  return result;
}

const WEB_BOY_BANNERS_KEY = "ronniepad_boy_banners_v1";

function readWebBoyBanners() {
  try {
    const raw = localStorage.getItem(WEB_BOY_BANNERS_KEY);
    if (!raw) return {};
    const obj = JSON.parse(raw);
    return obj && typeof obj === "object" ? obj : {};
  } catch {
    return {};
  }
}

function saveWebBoyBanner(boyId, spec) {
  const map = readWebBoyBanners();
  if (!spec) {
    delete map[boyId];
  } else {
    map[boyId] = spec;
  }
  try {
    localStorage.setItem(WEB_BOY_BANNERS_KEY, JSON.stringify(map));
  } catch {
    showToast("La imagen es muy pesada para guardar localmente.");
  }
}

function compressWebImageFile(file, callback) {
  const reader = new FileReader();
  reader.onload = () => {
    const img = new Image();
    img.onload = () => {
      const maxW = 680;
      const scale = img.width > maxW ? maxW / img.width : 1;
      const w = Math.max(1, Math.round(img.width * scale));
      const h = Math.max(1, Math.round(img.height * scale));
      const canvas = document.createElement("canvas");
      canvas.width = w;
      canvas.height = h;
      const ctx = canvas.getContext("2d");
      if (ctx) {
        ctx.drawImage(img, 0, 0, w, h);
        callback(canvas.toDataURL("image/jpeg", 0.8));
      } else {
        callback(String(reader.result || ""));
      }
    };
    img.src = String(reader.result || "");
  };
  reader.readAsDataURL(file);
}

function renderWebProfileBannerBox(actor, customSpec, isBoy) {
  const gradientBg = actor.bannerGradient || `linear-gradient(135deg, ${actor.color || "var(--primary)"} 0%, #3b2645 100%)`;
  const hasCustomImage = Boolean(customSpec && customSpec.imageUrl);
  const customGradient = customSpec && customSpec.gradient ? customSpec.gradient : gradientBg;
  const motifText = (customSpec && customSpec.motif) || actor.bannerMotif || actor.emoji || "♡";

  return el("div", { className: "boy-profile-banner-wrap" },
    el("div", {
      className: "boy-profile-banner-cover",
      style: { background: customGradient }
    },
      hasCustomImage
        ? el("img", { className: "boy-profile-banner-img", src: customSpec.imageUrl, alt: `Banner de ${actor.name}` })
        : el("div", { className: "boy-profile-banner-motif", text: motifText })
    ),
    el("div", {
      className: "boy-profile-banner-avatar-ring",
      style: { borderColor: actor.color || "var(--primary)" }
    },
      el("img", { className: "boy-profile-banner-avatar", src: actor.avatar, alt: actor.name })
    ),
    isBoy
      ? el("span", { className: "boy-profile-banner-badge", text: customSpec ? "Banner recomendado ♡" : "Banner oficial" })
      : el("span", { className: "boy-profile-banner-badge", text: "NPC" })
  );
}

function openWebBoyProfileModal(authorId) {
  const boy = COMPANIONS.find((c) => c.id === authorId);
  const npc = !boy ? NPCS[authorId] : null;
  if (!boy && !npc) return;

  if (npc) {
    openModal(
      el("div", { className: "col", style: { gap: "12px" } },
        el("div", { className: "row between" },
          el("strong", { text: `Perfil de @${npc.id}` }),
          el("button", { className: "btn-ghost", onClick: () => closeModal(), text: "Cerrar" })
        ),
        renderWebProfileBannerBox(npc, null, false),
        el("div", { className: "col", style: { alignItems: "center", textAlign: "center", gap: "4px" } },
          el("h3", { className: "page-title", style: { fontSize: "1.18rem", margin: 0, color: npc.color || "var(--primary)" }, text: `${npc.name} ${npc.emoji || ""}` }),
          el("span", { style: { fontSize: "0.82rem", color: "var(--text-muted)" }, text: npc.role || "NPC" }),
          npc.bio ? el("p", { style: { margin: "4px 0 0", fontSize: "0.9rem" }, text: npc.bio }) : null
        )
      )
    );
    return;
  }

  const cp = ensureCompanion(boy.id);
  const ackSet = readWebAckNotifs();
  const allItems = buildWebBoyPendingNotifications(boy.id);
  const pendingItems = allItems.filter((it) => !ackSet.has(it.key));
  const checkedItems = allItems.filter((it) => ackSet.has(it.key));
  const unreadMsgCount = pendingItems.filter((it) => it.isOrderOrMessage).length;

  let notifCard = null;
  if (allItems.length > 0) {
    let headerText = `Todo al día con ${boy.name} ♡`;
    if (pendingItems.length > 0) {
      if (unreadMsgCount > 0 && pendingItems.length === unreadMsgCount) {
        headerText = `Tienes (${unreadMsgCount}) ${unreadMsgCount === 1 ? "mensaje sin leer" : "mensajes sin leer"}`;
      } else if (unreadMsgCount > 0) {
        headerText = `Tienes (${unreadMsgCount}) sin leer · ${pendingItems.length} pendientes`;
      } else {
        headerText = `Tienes (${pendingItems.length}) ${pendingItems.length === 1 ? "pendiente" : "pendientes"} hoy`;
      }
    }

    const rowNodes = [...pendingItems, ...checkedItems].map((it) => {
      const isChecked = ackSet.has(it.key);
      const handleToggle = (e) => {
        if (e) e.stopPropagation();
        const checkedNow = toggleWebAckNotif(it.key);
        if (checkedNow) showToast("Marcado como listo ♡");
        render();
        openWebBoyProfileModal(boy.id);
      };
      return el("div", {
        className: `boy-notif-row ${isChecked ? "checked" : ""}`,
        onClick: handleToggle
      },
        el("div", { className: "boy-notif-icon", text: it.icon }),
        el("div", { className: "col", style: { gap: "1px", flex: "1", minWidth: 0 } },
          el("span", { className: "boy-notif-title", text: it.title }),
          el("span", { className: "boy-notif-sub", text: it.subtitle })
        ),
        el("button", {
          className: `boy-notif-heart ${isChecked ? "checked" : ""}`,
          "aria-label": isChecked ? "Marcado como listo" : "Marcar como listo con corazón",
          title: isChecked ? "Listo (toca para desmarcar)" : "Marcar como revisado / listo",
          onClick: handleToggle,
          text: isChecked ? "💖" : "🤍"
        })
      );
    });

    notifCard = el("div", {
      className: `boy-notif-card ${pendingItems.length === 0 ? "all-done" : ""}`,
      style: { "--boy-accent": boy.color || "var(--primary)" }
    },
      el("div", { className: "boy-notif-header" },
        el("span", { text: pendingItems.length > 0 ? "💌" : "✅" }),
        el("strong", { text: headerText })
      ),
      pendingItems.length > 0
        ? el("span", { className: "boy-notif-hint", text: "Toca el corazoncito para marcarlo como listo / revisado:" })
        : null,
      el("div", { className: "boy-notif-list" }, ...rowNodes)
    );
  }

  const level = affinityLevelFromPoints(cp.affinityPoints || 0);
  const nextPts = level * 100;
  const userState = app.state.user || {};
  const playerHandle = userState.username ? `@${userState.username}` : (userState.displayName || "ti");
  const isOfficialMatch = userState.relationshipCompanionId === boy.id;
  const customRelText = String(userState.relationshipCustomText || "").trim();
  const relStatusText = isOfficialMatch
    ? (customRelText || `${userState.relationshipMode || "En relación con"} ${playerHandle}`)
    : cp.trueRouteCompleted
      ? `Ruta completada con ${playerHandle} ♡`
      : level >= 8
        ? "Devoto y muy unido a ti"
        : level >= 5
          ? "Leal y cercano a ti"
          : level >= 2
            ? "Interesado en ti"
            : "Disponible";
  const hasProgress = Array.isArray(cp.completedEpisodes) && cp.completedEpisodes.length > 0;

  const customBanners = readWebBoyBanners();
  const currentBannerSpec = customBanners[boy.id] || null;

  const canSuggestBanner = level > 7;
  const unlockedCGList = Array.isArray(userState.unlockedCGs) ? userState.unlockedCGs : [];
  const cgOptions = [
    { id: "default", label: "Original", gradient: boy.bannerGradient, motif: boy.bannerMotif, imageUrl: "" },
    ...unlockedCGList.map((cgId) => {
      const cBoy = COMPANIONS.find((x) => x.id === String(cgId).replace("_true_cg", "")) || boy;
      return {
        id: `cg:${cgId}`,
        label: `CG ${cBoy.name}`,
        imageUrl: cBoy.avatar,
        gradient: cBoy.bannerGradient,
        motif: "💖 CG"
      };
    }),
    { id: "cg:story", label: "CG Historia", imageUrl: boy.avatar, gradient: boy.bannerGradient, motif: `${boy.emoji} CG` },
    { id: "cg:room", label: "Habitación", imageUrl: "./assets/img_my_room_scene.png", gradient: boy.bannerGradient, motif: "🏠" }
  ];

  const fileInput = el("input", {
    type: "file",
    accept: "image/*",
    style: { display: "none" },
    onChange: (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      compressWebImageFile(file, (dataUrl) => {
        saveWebBoyBanner(boy.id, { id: "gallery", label: "Galería", imageUrl: dataUrl });
        showToast("Banner de galería recomendado ♡");
        openWebBoyProfileModal(boy.id);
      });
    }
  });

  const bannerPickerSection = canSuggestBanner
    ? el("div", { className: "card-soft col", style: { gap: "8px" } },
        el("strong", { style: { fontSize: "0.84rem", color: boy.color || "var(--primary)" }, text: `Recomendar Banner (Af. Nv.${level} > 7):` }),
        el("div", { className: "boy-banner-opts-row" },
          cgOptions.map((opt) => {
            const isSel = (opt.id === "default" && !currentBannerSpec) || (currentBannerSpec && currentBannerSpec.id === opt.id);
            return el("button", {
              className: `boy-banner-opt-chip ${isSel ? "active" : ""}`,
              style: { "--boy-accent": boy.color || "var(--primary)" },
              onClick: () => {
                if (opt.id === "default") {
                  saveWebBoyBanner(boy.id, null);
                  showToast("Banner restaurado al original");
                } else {
                  saveWebBoyBanner(boy.id, { id: opt.id, label: opt.label, imageUrl: opt.imageUrl, gradient: opt.gradient, motif: opt.motif });
                  showToast("Banner recomendado guardado ♡");
                }
                openWebBoyProfileModal(boy.id);
              }
            },
              el("div", {
                className: "boy-banner-opt-thumb",
                style: { background: opt.gradient || "var(--surface)" }
              },
                opt.imageUrl ? el("img", { src: opt.imageUrl, alt: opt.label }) : el("span", { text: opt.motif || boy.emoji })
              ),
              el("span", { style: { fontSize: "0.72rem", fontWeight: isSel ? "700" : "500" }, text: opt.label })
            );
          })
        ),
        el("div", { className: "row-wrap", style: { gap: "8px" } },
          fileInput,
          el("button", {
            className: "btn-secondary",
            style: { flex: "1" },
            onClick: () => fileInput.click(),
            text: "🖼️ Subir banner de galería"
          }),
          currentBannerSpec
            ? el("button", {
                className: "btn-ghost",
                onClick: () => {
                  saveWebBoyBanner(boy.id, null);
                  showToast("Banner restaurado al original");
                  openWebBoyProfileModal(boy.id);
                },
                text: "Original"
              })
            : null
        )
      )
    : el("span", {
        style: { fontSize: "0.78rem", color: "var(--text-muted)", textAlign: "center" },
        text: `Alcanza más de Afinidad Nv. 7 (Nv. 8+) con ${boy.name} para recomendarle un banner de CGs o galería ♡`
      });

  const openBoyStoryRoute = () => {
    const cur = readWebStoriesPrefs();
    cur.lastOpenedMs = { ...(cur.lastOpenedMs || {}), [boy.id]: Date.now() };
    saveWebStoriesPrefs(cur);
    app.selectedStoryCompanionId = boy.id;
    app.tab = "stories";
    closeModal();
    render();
  };

  openModal(
    el("div", { className: "col", style: { gap: "12px" } },
      el("div", { className: "row between" },
        el("strong", { text: `Perfil de @${boy.id}` }),
        el("button", { className: "btn-ghost", onClick: () => closeModal(), text: "Cerrar" })
      ),
      renderWebProfileBannerBox(boy, currentBannerSpec, true),
      el("div", { className: "col", style: { alignItems: "center", textAlign: "center", gap: "3px" } },
        el("h3", { className: "page-title", style: { fontSize: "1.18rem", margin: 0, color: boy.color || "var(--primary)" }, text: `${boy.name} ${boy.emoji}` }),
        el("span", { style: { fontSize: "0.82rem", color: "var(--text-muted)" }, text: `${boy.role} · @${boy.id}` }),
        boy.greeting
          ? el("p", { style: { margin: "4px 0 0", fontSize: "0.88rem", fontStyle: "italic", color: "var(--text)" }, text: `“${boy.greeting}”` })
          : null
      ),
      // 1. Situación sentimental arriba
      el("div", {
        className: "card-soft row",
        style: {
          gap: "8px",
          alignItems: "center",
          borderColor: `color-mix(in srgb, ${boy.color || "var(--primary)"} 42%, transparent)`
        }
      },
        el("span", { style: { fontSize: "1rem" }, text: isOfficialMatch || cp.trueRouteCompleted ? "💖" : "🤍" }),
        el("div", { className: "col", style: { gap: "1px", flex: "1", minWidth: 0 } },
          el("span", { style: { fontSize: "0.72rem", fontWeight: "700", color: "var(--text-muted)", textTransform: "uppercase", letterSpacing: "0.03em" }, text: "Situación sentimental" }),
          el("strong", { style: { fontSize: "0.88rem", color: boy.color || "var(--primary)" }, text: relStatusText })
        )
      ),
      // 2. Detalles del perfil: Afinidad, ruta y botón de acceso rápido
      el("div", { className: "card-soft row between", style: { flexWrap: "wrap", gap: "10px", alignItems: "center" } },
        el("div", { className: "col", style: { gap: "2px", flex: "1", minWidth: "140px" } },
          el("span", { style: { fontWeight: "700", fontSize: "0.88rem" }, text: `Afinidad: Nv.${level} ♡ (${cp.affinityPoints || 0} / ${nextPts} pts)` }),
          el("span", { style: { fontSize: "0.78rem", fontWeight: "700", color: boy.color || "var(--primary)" }, text: cp.trueRouteCompleted ? "Ruta completada ♡" : "Ruta en curso" })
        ),
        el("button", {
          className: "btn-primary",
          style: { background: boy.color || "var(--primary)", borderColor: boy.color || "var(--primary)" },
          onClick: openBoyStoryRoute,
          text: hasProgress ? "▶ Continuar" : "▶ Ver ruta"
        })
      ),
      // 3. Notificaciones y pendientes debajo
      notifCard,
      // 4. Personalización de banner (>7 afinidad)
      bannerPickerSection
    )
  );
}

function openMyworldThreadModal(anchorId) {
  const thread = computeWebMyworldThread(app.state.myworldPosts || [], anchorId);
  if (!thread) return;
  const items = [thread.root, ...thread.replies];

  const nodes = items.map((item, idx) => {
    const isRoot = idx === 0;
    const hasNext = idx < items.length - 1;
    const actor = actorById(item.authorId, app.state.user.displayName);
    const isBoyActor = (item.authorType === "boy" && COMPANIONS.some((c) => c.id === item.authorId)) || Boolean(NPCS[item.authorId]);
    const handle = item.authorType === "ronnie" ? (app.state.user.username || "ronnie") : item.authorId;
    const opts = isRoot && !item.hasReplied && Array.isArray(item.replyOptions) ? item.replyOptions : [];
    const pendingDelay = isRoot ? parseScriptedReplies(item).filter((r) => !r.triggered && r.triggerType === "after_delay").length : 0;

    return el("div", { className: "myworld-thread-node" },
      el("div", { className: "myworld-thread-rail" },
        el("img", {
          className: `avatar-sm ${isBoyActor ? "myworld-author-trigger" : ""}`,
          src: actor.avatar,
          alt: actor.name,
          title: isBoyActor ? `Ver perfil de ${actor.name}` : undefined,
          onClick: isBoyActor ? (e) => { e.stopPropagation(); openWebBoyProfileModal(item.authorId); } : undefined
        }),
        hasNext ? el("div", { className: "myworld-thread-line" }) : null
      ),
      el("div", { className: "myworld-thread-body" },
        el("div", { className: "row-wrap", style: { gap: "5px", alignItems: "baseline" } },
          el("strong", {
            className: isBoyActor ? "myworld-author-trigger" : undefined,
            title: isBoyActor ? `Ver perfil de ${actor.name}` : undefined,
            onClick: isBoyActor ? (e) => { e.stopPropagation(); openWebBoyProfileModal(item.authorId); } : undefined,
            text: actor.name
          }),
          el("span", { style: { fontSize: "0.76rem", color: "var(--text-muted)" }, text: `@${handle} · ${formatDateEs(item.createdAtEpochMs)}` })
        ),
        item.tag ? el("span", { className: "myworld-tag-pill", text: `#${item.tag}` }) : null,
        el("p", { style: { margin: 0, whiteSpace: "pre-wrap", lineHeight: "1.45" }, text: item.body || "" }),
        opts.length > 0
          ? el("div", { className: "col", style: { gap: "5px", marginTop: "4px" } },
              opts.map((opt, optIdx) =>
                el("button", {
                  className: "btn-secondary",
                  style: { justifyContent: "space-between", textAlign: "left" },
                  onClick: () => {
                    handleWebReplyToPost(item, opt, optIdx);
                    openMyworldThreadModal(thread.root.id);
                  },
                  text: opt
                })
              )
            )
          : null,
        pendingDelay > 0
          ? el("span", { style: { fontSize: "0.74rem", color: "var(--secondary)" }, text: "⏳ Podría haber más respuestas en camino..." })
          : null
      )
    );
  });

  openModal(
    el("div", { className: "col", style: { gap: "12px" } },
      el("div", { className: "row between" },
        el("div", { className: "col", style: { gap: "1px" } },
          el("h3", { className: "page-title", style: { fontSize: "1.08rem", margin: 0 }, text: "💬 Hilo en Myworld" }),
          el("span", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: thread.replies.length === 0 ? "Sin respuestas aún" : `${thread.replies.length} respuesta(s)` })
        ),
        el("button", { className: "btn-ghost", onClick: () => closeModal(), text: "Cerrar" })
      ),
      el("div", { className: "col", style: { gap: "0" } }, ...nodes)
    )
  );
}

function renderMyworldView() {
  evaluateWebTimeTriggeredReplies();
  let bodyText = "";
  let tagText = "Mood ♡";
  let isPrivate = false;
  let visibleBoys = COMPANIONS.map((c) => c.id);
  const isAdmin = app.mode === "cloud" && isAdminEmail(app.cloudUser?.email);
  let publishAsGlobalAdmin = false;
  let adminAuthorId = "ronniepad_news";
  const adminScriptedDraft = [];
  let srAuthorId = "dante";
  let srTriggerType = "on_any_reply";
  let srDelayMins = "5";
  let srBody = "";

  const composer = el("div", { className: "card" },
    el("strong", { text: "Publicar en Myworld" }),
    el("textarea", {
      className: "textarea",
      placeholder: "¿Qué estás pensando hoy?",
      maxLength: 500,
      onInput: (e) => { bodyText = e.target.value; }
    }),
    isAdmin
      ? el("div", { className: "col card-soft", style: { gap: "8px" } },
          el("div", { className: "row-wrap" },
            el("label", { className: "row", style: { gap: "6px", fontSize: "0.84rem", fontWeight: "700" } },
              el("input", { type: "checkbox", onChange: (e) => { publishAsGlobalAdmin = e.target.checked; } }),
              "Publicar como post oficial global (todos lo verán)"
            ),
            el("select", { className: "select", style: { width: "auto" }, onChange: (e) => { adminAuthorId = e.target.value; } },
              el("option", { value: "ronniepad_news", text: "💌 Ronniepad News" }),
              ...COMPANIONS.map((c) => el("option", { value: c.id, text: `${c.emoji} ${c.name}` }))
            )
          ),
          el("details", {},
            el("summary", { style: { fontSize: "0.82rem", fontWeight: "700", cursor: "pointer", color: "var(--primary)" }, text: "Añadir respuesta programada (Hilo automático)" }),
            el("div", { className: "col", style: { gap: "6px", marginTop: "6px" } },
              el("div", { className: "row-wrap" },
                el("select", { className: "select", style: { width: "auto" }, onChange: (e) => { srAuthorId = e.target.value; } },
                  ...COMPANIONS.map((c) => el("option", { value: c.id, selected: c.id === srAuthorId, text: `${c.emoji} ${c.name}` })),
                  el("option", { value: "mika", text: "🍰 Mika (NPC)" })
                ),
                el("select", { className: "select", style: { width: "auto" }, onChange: (e) => { srTriggerType = e.target.value; } },
                  el("option", { value: "on_any_reply", text: "Al responder" }),
                  el("option", { value: "after_delay", text: "Tras tiempo (min)" })
                ),
                el("input", {
                  className: "input",
                  type: "number",
                  min: "1",
                  max: "10080",
                  value: srDelayMins,
                  placeholder: "Min",
                  style: { width: "86px" },
                  onInput: (e) => { srDelayMins = e.target.value; }
                })
              ),
              el("input", {
                className: "input",
                placeholder: "Texto de la respuesta programada...",
                onInput: (e) => { srBody = e.target.value; }
              }),
              el("span", { style: { fontSize: "0.74rem", color: "var(--text-muted)" }, text: "Si escribes una respuesta aquí, se adjuntará automáticamente al publicar el post oficial." })
            )
          )
        )
      : null,
    el("div", { className: "row-wrap between" },
      el("div", { className: "row-wrap" },
        el("select", { className: "select", style: { width: "auto" }, onChange: (e) => { tagText = e.target.value; } },
          ["Mood ♡", "Gaming", "Música", "CozyNews", "Diario"].map((tg) => el("option", { value: tg, text: tg }))
        ),
        el("label", { className: "row", style: { gap: "6px", fontSize: "0.85rem" } },
          el("input", { type: "checkbox", onChange: (e) => { isPrivate = e.target.checked; } }),
          "Solo chicos seleccionados"
        )
      ),
      el("button", {
        className: "btn-primary",
        onClick: () => {
          if (!bodyText.trim()) { showToast("Escribe algo antes de publicar."); return; }
          if (isAdmin && publishAsGlobalAdmin) {
            const isBoy = COMPANIONS.some((c) => c.id === adminAuthorId);
            if (srBody.trim()) {
              adminScriptedDraft.push({
                id: uidGen("sr"),
                authorId: srAuthorId,
                authorType: COMPANIONS.some((c) => c.id === srAuthorId) ? "boy" : "npc",
                body: srBody.trim().slice(0, 400),
                triggerType: srTriggerType,
                triggerOptionIndex: -1,
                delayMinutes: srTriggerType === "after_delay" ? Math.max(1, Number(srDelayMins) || 5) : 0,
                delayFrom: "post",
                triggered: false
              });
            }
            const post = {
              id: uidGen("tweet_admin"),
              authorId: adminAuthorId,
              authorType: isBoy ? "boy" : "news",
              body: bodyText.trim(),
              imageFileNames: [],
              tag: tagText,
              createdAtEpochMs: Date.now(),
              likedByRonnie: false,
              likesCount: 25,
              bookmarkedByRonnie: false,
              isPinned: false,
              replyToTweetId: "",
              replyOptions: [],
              replyAffinities: [],
              hasReplied: false,
              likedByBoyIds: [],
              isPrivate: false,
              visibleBoyIds: [],
              scriptedReplies: adminScriptedDraft,
              scriptedRepliesJson: JSON.stringify(adminScriptedDraft),
              repliedAtEpochMs: 0
            };
            app.state.myworldPosts.unshift(post);
            runCloudWrite(() => cloud.pushGlobalMyworldPost(post));
            render();
            showToast("Post oficial global publicado para todos ✨");
            return;
          }
          const tweet = {
            id: uidGen("tw"),
            authorId: "ronnie",
            authorType: "ronnie",
            body: bodyText.trim(),
            imageFileNames: [],
            tag: tagText,
            createdAtEpochMs: Date.now(),
            likedByRonnie: false,
            likesCount: 0,
            bookmarkedByRonnie: false,
            isPinned: false,
            replyToTweetId: "",
            replyOptions: [],
            replyAffinities: [],
            hasReplied: false,
            likedByBoyIds: isPrivate ? visibleBoys.slice(0, 1) : [],
            isPrivate,
            visibleBoyIds: isPrivate ? visibleBoys : [],
            scriptedReplies: [],
            scriptedRepliesJson: "[]",
            repliedAtEpochMs: 0
          };
          app.state.myworldPosts.unshift(tweet);
          persistGuestIfNeeded();
          runCloudWrite((uid) => cloud.pushMyworldPost(uid, tweet));
          render();
          showToast("Publicado en Myworld ♡");
        },
        text: "Publicar"
      })
    )
  );

  const activeTab = app.myworldTab || "all";
  const allPosts = [...(app.state.myworldPosts || [])].sort((a, b) => {
    const pinDiff = Number(Boolean(b.isPinned)) - Number(Boolean(a.isPinned));
    return pinDiff !== 0 ? pinDiff : (Number(b.createdAtEpochMs) || 0) - (Number(a.createdAtEpochMs) || 0);
  });
  const posts = allPosts.filter((tw) => {
    if (activeTab === "boys") return tw.authorType === "boy" || tw.authorType === "npc";
    if (activeTab === "saved") return Boolean(tw.bookmarkedByRonnie);
    return !(tw.isPrivate && tw.authorId !== "ronnie");
  });

  const makeHeartSvg = () => {
    const svgNS = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(svgNS, "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("width", "18");
    svg.setAttribute("height", "18");
    svg.setAttribute("aria-hidden", "true");
    svg.classList.add("myworld-heart-icon");
    const path = document.createElementNS(svgNS, "path");
    path.setAttribute("fill", "currentColor");
    path.setAttribute("d", "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z");
    svg.appendChild(path);
    return svg;
  };

  const makeSparklesSvg = () => {
    const svgNS = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(svgNS, "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("width", "20");
    svg.setAttribute("height", "20");
    svg.setAttribute("aria-hidden", "true");
    const path = document.createElementNS(svgNS, "path");
    path.setAttribute("fill", "currentColor");
    path.setAttribute("d", "M19 9l1.25-2.75L23 5l-2.75-1.25L19 1l-1.25 2.75L15 5l2.75 1.25L19 9zm-7.5.5L9 4 6.5 9.5 1 12l5.5 2.5L9 20l2.5-5.5L17 12l-5.5-2.5zM19 15l-1.25 2.75L15 19l2.75 1.25L19 23l1.25-2.75L23 19l-2.75-1.25L19 15z");
    svg.appendChild(path);
    return svg;
  };

  const feedCards = posts.length > 0
    ? posts.map((tw) => {
        const actor = actorById(tw.authorId, app.state.user.displayName);
        const replyCount = countWebThreadReplies(allPosts, tw.id);
        const replyButtons = !tw.hasReplied && Array.isArray(tw.replyOptions) && tw.replyOptions.length > 0
          ? el("div", { className: "col", style: { marginTop: "6px" } },
              el("span", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: "Responde:" }),
              tw.replyOptions.map((opt, idx) =>
                el("button", {
                  className: "btn-secondary",
                  style: { justifyContent: "space-between", textAlign: "left" },
                  onClick: (e) => {
                    e.stopPropagation();
                    handleWebReplyToPost(tw, opt, idx);
                  },
                  text: opt
                })
              )
            )
          : null;

        const isBoyPost = tw.authorType === "boy" && COMPANIONS.some((c) => c.id === tw.authorId);
        const isAuthorClickable = isBoyPost || Boolean(NPCS[tw.authorId]);
        const boyNotifs = isBoyPost ? buildWebBoyPendingNotifications(tw.authorId) : [];
        const ackSetForFeed = isBoyPost ? readWebAckNotifs() : null;
        const boyPendingCount = isBoyPost ? boyNotifs.filter((n) => !ackSetForFeed.has(n.key)).length : 0;

        return el("article", {
          className: `myworld-post ${tw.isPinned ? "pinned" : ""}`,
          style: { cursor: "pointer" },
          onClick: () => openMyworldThreadModal(tw.id)
        },
          tw.isPinned
            ? el("div", { className: "myworld-pin-label", text: "📌 Anunciado / Fijado" })
            : null,
          el("div", { className: "myworld-post-row" },
            el("img", {
              className: `avatar-sm ${isAuthorClickable ? "myworld-author-trigger" : ""}`,
              src: actor.avatar,
              alt: actor.name,
              title: isAuthorClickable ? `Ver perfil de ${actor.name}` : undefined,
              onClick: isAuthorClickable ? (e) => { e.stopPropagation(); openWebBoyProfileModal(tw.authorId); } : undefined
            }),
            el("div", { className: "col", style: { gap: "5px", flex: "1", minWidth: 0 } },
              el("div", { className: "row between", style: { gap: "8px" } },
                el("div", { className: "row-wrap", style: { gap: "5px", alignItems: "baseline" } },
                  el("strong", {
                    className: isAuthorClickable ? "myworld-author-trigger" : undefined,
                    title: isAuthorClickable ? `Ver perfil de ${actor.name}` : undefined,
                    onClick: isAuthorClickable ? (e) => { e.stopPropagation(); openWebBoyProfileModal(tw.authorId); } : undefined,
                    text: actor.name
                  }),
                  boyPendingCount > 0
                    ? el("button", {
                        className: "boy-notif-dot-pill",
                        title: `Tienes ${boyPendingCount} pendiente(s) con ${actor.name}`,
                        onClick: (e) => { e.stopPropagation(); openWebBoyProfileModal(tw.authorId); },
                        text: `💌 ${boyPendingCount}`
                      })
                    : null,
                  el("span", {
                    style: { fontSize: "0.78rem", color: "var(--text-muted)" },
                    text: `@${tw.authorType === "ronnie" ? (app.state.user.username || "ronnie") : tw.authorId} · ${formatDateEs(tw.createdAtEpochMs)}`
                  })
                ),
                tw.hasReplied ? el("span", { className: "badge", text: "Respondido ✓" }) : null
              ),
              tw.replyToTweetId
                ? el("span", { className: "myworld-thread-badge", text: "↩ Respuesta en hilo · Ver conversación" })
                : null,
              tw.tag
                ? el("span", { className: "myworld-tag-pill", text: `#${tw.tag}${tw.isPrivate ? " · 🔒 Privado" : ""}` })
                : null,
              el("p", { style: { margin: 0, whiteSpace: "pre-wrap", lineHeight: "1.45" }, text: tw.body || "" }),
              replyButtons,
              el("div", { className: "myworld-actions-bar" },
                el("button", {
                  className: "btn-ghost",
                  onClick: (e) => { e.stopPropagation(); openMyworldThreadModal(tw.id); },
                  text: replyCount > 0 ? `💬 ${replyCount}` : "💬 Hilo"
                }),
                el("button", {
                  className: "btn-ghost",
                  onClick: (e) => {
                    e.stopPropagation();
                    tw.likedByRonnie = !tw.likedByRonnie;
                    tw.likesCount = Math.max(0, (Number(tw.likesCount) || 0) + (tw.likedByRonnie ? 1 : -1));
                    persistGuestIfNeeded();
                    runCloudWrite((uid) => cloud.pushMyworldPost(uid, tw));
                    render();
                  },
                  text: `${tw.likedByRonnie ? "💖" : "🤍"} ${tw.likesCount || 0}`
                }),
                el("button", {
                  className: "btn-ghost",
                  onClick: (e) => {
                    e.stopPropagation();
                    tw.bookmarkedByRonnie = !tw.bookmarkedByRonnie;
                    persistGuestIfNeeded();
                    runCloudWrite((uid) => cloud.pushMyworldPost(uid, tw));
                    render();
                  },
                  text: tw.bookmarkedByRonnie ? "🔖 Guardado" : "📑 Guardar"
                })
              )
            )
          )
        );
      })
    : [el("div", { className: "myworld-empty", text: "No hay publicaciones en esta sección." })];

  const tabs = [
    { id: "all", label: "Para ti" },
    { id: "boys", label: "Chicos" },
    { id: "saved", label: "Guardados" }
  ];

  return el("div", { className: "myworld-shell" },
    el("header", { className: "myworld-header" },
      el("div", { className: "myworld-brand-bar" },
        el("div", { className: "myworld-brand-lockup" },
          el("span", { className: "myworld-logo-circle" }, makeSparklesSvg()),
          el("span", { className: "myworld-wordmark", text: "MYWORLD" }),
          makeHeartSvg()
        ),
        el("button", {
          className: "btn-primary",
          style: { borderRadius: "999px", padding: "8px 14px" },
          onClick: () => { app.tab = "profile"; render(); },
          text: "Perfil"
        })
      ),
      el("nav", { className: "myworld-tabs", "aria-label": "Secciones de Myworld" },
        tabs.map((t) =>
          el("button", {
            type: "button",
            className: `myworld-tab ${activeTab === t.id ? "active" : ""}`,
            onClick: () => { app.myworldTab = t.id; render(); },
            text: t.label
          })
        )
      )
    ),
    el("div", { className: "myworld-composer-wrap" }, composer),
    el("div", { className: "myworld-feed" }, ...feedCards)
  );
}

/* -------------------------------------------------------------------------- */
/* View: Profile, Microblog Posts & Complete Appearance Settings              */
/* -------------------------------------------------------------------------- */

function renderProfileView() {
  const u = app.state.user;
  const a = app.state.appearance;

  let pBody = "";
  let pTag = "";
  let draftName = u.displayName || "";
  let draftUser = u.username || "";
  let draftPronouns = u.pronouns || "";
  let draftBio = u.bioStatus || "";
  let draftAbout = u.aboutMe || "";
  let draftHobbies = u.hobbies || "";
  let draftFavs = u.favorites || "";

  const accountCard = el("div", { className: "card" },
    el("div", { className: "row between", style: { flexWrap: "wrap", gap: "12px" } },
      el("div", { className: "row" },
        el("img", { className: "avatar-lg", src: "./assets/img_ronnie_avatar.png", alt: u.displayName || "Ronnie" }),
        el("div", { className: "col", style: { gap: "2px" } },
          el("strong", { style: { fontSize: "1.18rem" }, text: u.displayName || "Ronnie" }),
          el("span", { style: { fontSize: "0.85rem", color: "var(--text-muted)" }, text: `@${u.username || "ronniepad"} · ${u.pronouns || ""}` }),
          el("span", { className: "badge", text: app.mode === "cloud" ? `☁️ ${app.cloudUser?.email || "Sincronizado"}` : "📱 Perfil de invitado (localStorage)" })
        )
      ),
      el("div", { className: "row-wrap" },
        el("button", {
          className: "btn-secondary",
          onClick: () => {
            downloadBackupJson(app.state, `ronniepad-respaldo-${todayIso()}.json`);
            showToast("Copia JSON descargada ♡");
          },
          text: "⬇️ Respaldo JSON"
        }),
        app.mode === "guest"
          ? el("button", { className: "btn-primary", onClick: handleGoogleSignInClick, text: "☁️ Guardar con Google" })
          : el("button", {
              className: "btn-danger",
              onClick: async () => {
                await cloud.signOut();
                app.cloudUser = null;
                app.mode = "auth";
                app.state = createDefaultState();
                applyTheme();
                render();
                showToast("Sesión cerrada.");
              },
              text: "Cerrar sesión"
            }),
        app.mode === "guest"
          ? el("button", {
              className: "btn-danger",
              onClick: () => {
                clearGuestState();
                app.mode = "auth";
                app.state = createDefaultState();
                applyTheme();
                render();
                showToast("Perfil de invitado eliminado de este navegador.");
              },
              text: "Reiniciar invitado"
            })
          : null
      )
    )
  );

  const editProfileCard = el("div", { className: "card" },
    el("strong", { text: "Editar perfil y blog" }),
    el("div", { className: "grid-3" },
      el("div", { className: "field" }, el("label", { text: "Nombre" }), el("input", { className: "input", value: draftName, onInput: (e) => { draftName = e.target.value; } })),
      el("div", { className: "field" }, el("label", { text: "Usuario" }), el("input", { className: "input", value: draftUser, onInput: (e) => { draftUser = e.target.value; } })),
      el("div", { className: "field" }, el("label", { text: "Pronombres" }), el("input", { className: "input", value: draftPronouns, onInput: (e) => { draftPronouns = e.target.value; } }))
    ),
    el("div", { className: "field" }, el("label", { text: "Estado / Bio" }), el("input", { className: "input", value: draftBio, onInput: (e) => { draftBio = e.target.value; } })),
    el("div", { className: "grid-3" },
      el("div", { className: "field" }, el("label", { text: u.aboutTitle || "Sobre mí" }), el("textarea", { className: "textarea", value: draftAbout, onInput: (e) => { draftAbout = e.target.value; } })),
      el("div", { className: "field" }, el("label", { text: u.hobbiesTitle || "Pasatiempos" }), el("textarea", { className: "textarea", value: draftHobbies, onInput: (e) => { draftHobbies = e.target.value; } })),
      el("div", { className: "field" }, el("label", { text: u.favoritesTitle || "Favoritos" }), el("textarea", { className: "textarea", value: draftFavs, onInput: (e) => { draftFavs = e.target.value; } }))
    ),
    el("div", { className: "row", style: { justifyContent: "flex-end" } },
      el("button", {
        className: "btn-primary",
        onClick: () => {
          patchUser({
            displayName: draftName.trim() || "Ronnie",
            username: draftUser.trim() || "ronniepad",
            pronouns: draftPronouns.trim(),
            bioStatus: draftBio.trim(),
            aboutMe: draftAbout.trim(),
            hobbies: draftHobbies.trim(),
            favorites: draftFavs.trim()
          });
          render();
          showToast("Perfil actualizado ♡");
        },
        text: "Guardar perfil"
      })
    )
  );

  const appearanceCard = el("div", { className: "card" },
    el("strong", { text: "Apariencia y lectura" }),
    el("div", { className: "field" },
      el("label", { text: "Modo de tono" }),
      el("div", { className: "row-wrap" },
        [
          { id: "light", label: "☀️ Claro" },
          { id: "medium", label: "🌸 Pastel" },
          { id: "dark", label: "🌙 Noche" }
        ].map((sh) =>
          el("button", {
            className: `chip-btn ${u.themeShadeMode === sh.id ? "selected" : ""}`,
            onClick: () => { patchUser({ themeShadeMode: sh.id }); render(); },
            text: sh.label
          })
        )
      )
    ),
    el("div", { className: "field" },
      el("label", { text: "Color de acento" }),
      el("div", { className: "row-wrap" },
        THEME_ACCENTS.map((ac) =>
          el("button", {
            className: `swatch ${u.themeAccentId === ac.id ? "selected" : ""}`,
            style: { background: ac.primary },
            title: ac.label,
            "aria-label": `Acento ${ac.label}`,
            onClick: () => { patchUser({ themeAccentId: ac.id }); render(); }
          })
        )
      )
    ),
    el("div", { className: "grid-2" },
      el("div", { className: "field" },
        el("label", { text: "Tipografía" }),
        el("select", {
          className: "select",
          onChange: (e) => { patchAppearance({ fontFamilyId: e.target.value }); render(); }
        }, [
          { id: "rounded", label: "Redondeada (Quicksand)" },
          { id: "sans_serif", label: "Sans-Serif" },
          { id: "serif", label: "Serif clásica" },
          { id: "monospace", label: "Monoespaciada" }
        ].map((f) => el("option", { value: f.id, selected: a.fontFamilyId === f.id, text: f.label })))
      ),
      el("div", { className: "field" },
        el("label", { text: "Patrón de fondo" }),
        el("select", {
          className: "select",
          onChange: (e) => { patchAppearance({ patternId: e.target.value }); render(); }
        }, [
          { id: "hearts", label: "Corazoncitos" },
          { id: "dots", label: "Lunares" },
          { id: "grid", label: "Cuadrícula" },
          { id: "notebooks", label: "Renglones" },
          { id: "none", label: "Liso" }
        ].map((p) => el("option", { value: p.id, selected: a.patternId === p.id, text: p.label })))
      )
    ),
    el("div", { className: "grid-2" },
      el("div", { className: "field" },
        el("label", { text: "Tema del lector de historias" }),
        el("select", {
          className: "select",
          onChange: (e) => { patchAppearance({ vnReaderThemeMode: e.target.value }); }
        }, [
          { id: "theme", label: "Igual al tema" },
          { id: "light", label: "Claro" },
          { id: "beige", label: "Beige libro" },
          { id: "dark", label: "Oscuro" }
        ].map((m) => el("option", { value: m.id, selected: a.vnReaderThemeMode === m.id, text: m.label })))
      ),
      el("div", { className: "field" },
        el("label", { text: "Tema de Pedidos con Amor" }),
        el("select", {
          className: "select",
          onChange: (e) => { patchAppearance({ ordersChatThemeId: e.target.value }); }
        }, ORDERS_CHAT_THEMES.map((t) => el("option", { value: t.id, selected: a.ordersChatThemeId === t.id, text: `${t.emoji} ${t.name}` })))
      )
    ),
    el("div", { className: "switch-row" },
      el("span", { text: "Texto en negrita suave" }),
      makeSwitch(Boolean(a.boldTextEnabled), (v) => { patchAppearance({ boldTextEnabled: v }); render(); }, "Texto en negrita")
    ),
    el("div", { className: "switch-row" },
      el("span", { text: "Lectura relajada (más interlineado)" }),
      makeSwitch(Boolean(a.relaxedReadingEnabled), (v) => { patchAppearance({ relaxedReadingEnabled: v }); render(); }, "Lectura relajada")
    ),
    el("div", { className: "switch-row" },
      el("span", { text: "Texto grande" }),
      makeSwitch(Boolean(u.largeTextEnabled), (v) => { patchUser({ largeTextEnabled: v }); render(); }, "Texto grande")
    )
  );

  const postsCard = el("div", { className: "card" },
    el("strong", { text: "Microblog del perfil" }),
    el("textarea", { className: "textarea", placeholder: "Escribe una entrada corta para tu perfil…", maxLength: 320, onInput: (e) => { pBody = e.target.value; } }),
    el("div", { className: "row between", style: { flexWrap: "wrap", gap: "8px" } },
      el("input", { className: "input", style: { maxWidth: "200px" }, placeholder: "Etiqueta (ej. Diario)", maxLength: 32, onInput: (e) => { pTag = e.target.value; } }),
      el("button", {
        className: "btn-primary",
        onClick: () => {
          if (!pBody.trim()) { showToast("Escribe tu entrada primero."); return; }
          const post = {
            id: uidGen("pp"),
            body: pBody.trim(),
            tag: pTag.trim(),
            imageFileName: "",
            imageFileNames: [],
            createdAtEpochMs: Date.now(),
            liked: false,
            likesCount: 0,
            reposted: false,
            repostsCount: 0,
            bookmarked: false,
            isPinned: false
          };
          app.state.profilePosts.unshift(post);
          persistGuestIfNeeded();
          runCloudWrite((uid) => cloud.pushProfilePost(uid, post));
          render();
          showToast("Entrada publicada en tu perfil ♡");
        },
        text: "Publicar entrada"
      })
    ),
    (app.state.profilePosts || []).length > 0
      ? el("div", { className: "col", style: { marginTop: "8px" } },
          app.state.profilePosts.map((post) =>
            el("div", { className: "card-soft col" },
              el("div", { className: "row between" },
                el("span", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: `${post.isPinned ? "📌 " : ""}${formatDateEs(post.createdAtEpochMs)}${post.tag ? ` · #${post.tag}` : ""}` }),
                el("button", {
                  className: "btn-danger",
                  onClick: () => {
                    app.state.profilePosts = app.state.profilePosts.filter((x) => x.id !== post.id);
                    persistGuestIfNeeded();
                    runCloudWrite((uid) => cloud.deleteProfilePost(uid, post.id));
                    render();
                  },
                  text: "🗑️"
                })
              ),
              el("p", { style: { margin: 0, whiteSpace: "pre-wrap" }, text: post.body }),
              el("div", { className: "row-wrap" },
                el("button", {
                  className: "btn-ghost",
                  onClick: () => {
                    post.liked = !post.liked;
                    post.likesCount = Math.max(0, (Number(post.likesCount) || 0) + (post.liked ? 1 : -1));
                    persistGuestIfNeeded();
                    runCloudWrite((uid) => cloud.pushProfilePost(uid, post));
                    render();
                  },
                  text: `${post.liked ? "💖" : "🤍"} ${post.likesCount || 0}`
                }),
                el("button", {
                  className: "btn-ghost",
                  onClick: () => {
                    post.isPinned = !post.isPinned;
                    persistGuestIfNeeded();
                    runCloudWrite((uid) => cloud.pushProfilePost(uid, post));
                    render();
                  },
                  text: post.isPinned ? "Desfijar" : "Fijar"
                })
              )
            )
          )
        )
      : el("span", { className: "page-sub", text: "Aún no tienes entradas en tu microblog." })
  );

  const safeHttpsUrl = (raw) => {
    const t = String(raw || "").trim().slice(0, 300);
    if (!t) return "";
    const withScheme = /^https?:\/\//i.test(t) ? t.replace(/^http:\/\//i, "https://") : `https://${t}`;
    return /^https:\/\/[^\s]+$/.test(withScheme) ? withScheme : "";
  };

  const isAdmin = app.mode === "cloud" && isAdminEmail(app.cloudUser?.email);
  const comm = app.state.community || { title: "Ronniepad ♡", subtitle: "", links: [] };
  let draftCommTitle = comm.title || "";
  let draftCommSub = comm.subtitle || "";
  let newLinkLabel = "";
  let newLinkHandle = "";
  let newLinkUrl = "";
  let newLinkPlatform = "instagram";

  const communityCard = el("div", { className: "card" },
    el("div", { className: "row between", style: { flexWrap: "wrap", gap: "8px" } },
      el("strong", { text: "Comunidad Ronniepad ♡" }),
      isAdmin
        ? el("button", {
            className: "btn-secondary",
            onClick: () => {
              downloadBackupJson({
                exportedAt: new Date().toISOString(),
                community: app.state.community,
                creatorStories: app.state.creatorStories,
                officialMyworldPosts: (app.state.myworldPosts || []).filter((p) => String(p.id || "").startsWith("tweet_admin_"))
              }, `ronniepad-catalogo-global-${todayIso()}.json`);
              showToast("Catálogo global exportado en JSON ♡");
            },
            text: "⬇️ Exportar catálogo JSON"
          })
        : null
    ),
    el("p", { style: { margin: 0, fontWeight: "700", color: "var(--primary)" }, text: comm.title || "" }),
    comm.subtitle ? el("p", { style: { margin: 0, fontSize: "0.88rem", color: "var(--text-muted)" }, text: comm.subtitle }) : null,
    el("div", { className: "col", style: { gap: "8px" } },
      (comm.links || []).map((lnk) => {
        const safeUrl = safeHttpsUrl(lnk.url);
        const emoji = lnk.platform === "instagram" ? "📸"
          : lnk.platform === "tiktok" ? "🎵"
            : lnk.platform === "x" ? "✦"
              : lnk.platform === "youtube" ? "▶️"
                : lnk.platform === "discord" ? "💜"
                  : lnk.platform === "web" ? "🌐" : "🔗";
        return el("div", { className: "card-soft row between", style: { flexWrap: "wrap", gap: "8px" } },
          el("div", { className: "row" },
            el("span", { text: emoji }),
            el("div", { className: "col", style: { gap: "1px" } },
              el("strong", { text: lnk.label }),
              el("span", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: lnk.handle || safeUrl || "Sin enlace aún" })
            )
          ),
          el("div", { className: "row" },
            safeUrl
              ? el("a", {
                  className: "btn-secondary",
                  href: safeUrl,
                  target: "_blank",
                  rel: "noopener noreferrer",
                  style: { textDecoration: "none" },
                  text: "Abrir ↗"
                })
              : null,
            isAdmin
              ? el("button", {
                  className: "btn-danger",
                  onClick: () => {
                    comm.links = (comm.links || []).filter((x) => x.id !== lnk.id);
                    app.state.community = comm;
                    runCloudWrite(() => cloud.pushCommunityConfig(comm));
                    render();
                    showToast("Botón eliminado para todos.");
                  },
                  text: "🗑️"
                })
              : null
          )
        );
      })
    ),
    isAdmin
      ? el("div", { className: "card-soft col", style: { marginTop: "6px" } },
          el("strong", { text: "Editar Comunidad y redes (Admin)" }),
          el("input", { className: "input", placeholder: "Título", value: draftCommTitle, onInput: (e) => { draftCommTitle = e.target.value; } }),
          el("input", { className: "input", placeholder: "Descripción", value: draftCommSub, onInput: (e) => { draftCommSub = e.target.value; } }),
          el("button", {
            className: "btn-secondary",
            onClick: () => {
              app.state.community = { ...comm, title: draftCommTitle.trim() || "Ronniepad ♡", subtitle: draftCommSub.trim() };
              runCloudWrite(() => cloud.pushCommunityConfig(app.state.community));
              render();
              showToast("Presentación actualizada para todos ♡");
            },
            text: "Guardar presentación"
          }),
          el("div", { className: "grid-2" },
            el("select", { className: "select", onChange: (e) => { newLinkPlatform = e.target.value; } },
              ["instagram", "tiktok", "x", "youtube", "discord", "web"].map((p) => el("option", { value: p, text: p.toUpperCase() }))
            ),
            el("input", { className: "input", placeholder: "Nombre del botón", onInput: (e) => { newLinkLabel = e.target.value; } })
          ),
          el("div", { className: "grid-2" },
            el("input", { className: "input", placeholder: "@usuario", onInput: (e) => { newLinkHandle = e.target.value; } }),
            el("input", { className: "input", placeholder: "https://...", onInput: (e) => { newLinkUrl = e.target.value; } })
          ),
          el("button", {
            className: "btn-primary",
            onClick: () => {
              if (!newLinkLabel.trim()) { showToast("Escribe el nombre del botón."); return; }
              const nextLinks = [...(comm.links || []), {
                id: uidGen("social"),
                label: newLinkLabel.trim().slice(0, 40),
                handle: newLinkHandle.trim().slice(0, 60),
                url: safeHttpsUrl(newLinkUrl),
                platform: newLinkPlatform
              }].slice(0, 20);
              app.state.community = { ...comm, links: nextLinks };
              runCloudWrite(() => cloud.pushCommunityConfig(app.state.community));
              render();
              showToast("Botón social agregado y sincronizado ♡");
            },
            text: "Agregar botón social"
          })
        )
      : null
  );

  return el("div", { className: "col", style: { gap: "16px" } },
    accountCard,
    communityCard,
    editProfileCard,
    appearanceCard,
    postsCard
  );
}

/* -------------------------------------------------------------------------- */
/* Shell & Master Render                                                      */
/* -------------------------------------------------------------------------- */

function render() {
  if (app.mode === "loading") {
    appRoot.replaceChildren(el("div", { className: "loading-screen" },
      el("div", { className: "loading-heart", text: "♡" }),
      el("p", { text: "Abriendo tu rincón Ronniepad…" })
    ));
    return;
  }

  if (app.mode === "auth") {
    appRoot.replaceChildren(renderAuthScreen());
    return;
  }

  const u = app.state.user;
  const sidebar = el("aside", { className: "sidebar" },
    el("div", { className: "brand-row" },
      el("img", { src: "./assets/app_icon.jpg", alt: "Ronniepad" }),
      el("div", {},
        el("div", { className: "brand-title", text: "Ronniepad ♡" }),
        el("div", { className: "brand-status", text: app.mode === "cloud" ? "Sincronizado en nube" : "Modo invitado local" })
      )
    ),
    NAV_ITEMS.map((item) =>
      el("button", {
        className: `nav-btn ${app.tab === item.id ? "active" : ""}`,
        onClick: () => { app.tab = item.id; render(); }
      },
        el("span", { text: item.icon }),
        el("span", { className: "nav-label", text: item.label })
      )
    ),
    el("div", { className: "sidebar-footer" },
      app.mode === "guest"
        ? el("button", { className: "btn-primary", onClick: handleGoogleSignInClick, text: "☁️ Guardar con Google" })
        : el("span", { className: "guest-note", text: app.cloudUser?.email || "" })
    )
  );

  const guestBanner = app.mode === "guest" && !app.bannerDismissed
    ? el("div", { className: "guest-banner" },
        el("div", { className: "guest-banner-text" },
          el("span", { text: "🌸" }),
          el("span", { text: "Modo invitado · Tus cambios se guardan solo en este navegador. Inicia sesión con Google para respaldar y sincronizar con tu app." })
        ),
        el("div", { className: "guest-banner-actions" },
          el("button", { className: "btn-primary", style: { minHeight: "36px", padding: "6px 14px" }, onClick: handleGoogleSignInClick, text: "Guardar con Google" }),
          el("button", { className: "btn-ghost", onClick: () => { app.bannerDismissed = true; render(); }, "aria-label": "Cerrar aviso", text: "✕" })
        )
      )
    : null;

  const topbar = el("header", { className: "topbar" },
    el("div", { className: "topbar-pills" },
      el("span", { className: "stat-pill", text: `🪙 ${u.coins || 0}` }),
      el("span", { className: "stat-pill", text: `💎 ${u.gems || 0}` }),
      el("span", { id: "topbar-energy", className: "stat-pill", text: `⚡ ${u.energy || 0}/${u.maxEnergy || 100}` }),
      el("span", { className: "stat-pill", text: `⭐ Nv.${u.playerLevel || 1}` })
    ),
    el("span", {
      id: "sync-chip-el",
      className: `sync-chip ${app.mode === "cloud" ? "cloud" : "guest"}`,
      text: app.mode === "cloud" ? `☁️ ${app.syncStatus}` : "📱 Guardado local"
    })
  );

  const viewNode = app.tab === "merge"
    ? renderMergeView()
    : app.tab === "stories"
      ? renderStoriesView()
      : app.tab === "wellness"
        ? renderWellnessView()
        : app.tab === "myworld"
          ? renderMyworldView()
          : app.tab === "profile"
            ? renderProfileView()
            : renderRoomView();

  const bottomNav = el("nav", { className: "bottom-nav", "aria-label": "Navegación principal" },
    NAV_ITEMS.map((item) =>
      el("button", {
        className: `bottom-nav-btn ${app.tab === item.id ? "active" : ""}`,
        onClick: () => { app.tab = item.id; render(); }
      },
        el("span", { style: { fontSize: "1.15rem" }, text: item.icon }),
        el("span", { text: item.label })
      )
    )
  );

  appRoot.replaceChildren(
    el("div", { className: "shell" },
      sidebar,
      el("div", { className: "main-area" },
        guestBanner,
        topbar,
        el("main", { className: "content" }, viewNode)
      )
    ),
    bottomNav
  );
}

/* -------------------------------------------------------------------------- */
/* Bootstrap                                                                  */
/* -------------------------------------------------------------------------- */

async function bootstrap() {
  initDeviceTelemetry();
  startBackgroundTimers();

  // Register Service Worker on http/https origins only
  if ("serviceWorker" in navigator && (location.protocol === "https:" || location.protocol === "http:")) {
    navigator.serviceWorker.register("./sw.js").catch(() => { /* ignore */ });
  }

  // Try restoring Firebase Auth session when configured
  if (isFirebaseWebConfigured()) {
    try {
      await cloud.init();
      let handledInitial = false;
      cloud.observeAuth(async (user) => {
        if (handledInitial && !user && app.mode === "guest") return;
        handledInitial = true;
        if (user) {
          await enterCloudMode(user, loadGuestState());
        } else {
          const guest = loadGuestState();
          if (guest) {
            app.state = guest;
            app.mode = "guest";
            applyTheme();
            render();
          } else {
            app.mode = "auth";
            app.state = createDefaultState();
            applyTheme();
            render();
          }
        }
      });
      return;
    } catch {
      // Fallback gracefully to guest/auth mode
    }
  }

  const savedGuest = loadGuestState();
  if (savedGuest) {
    app.state = savedGuest;
    app.mode = "guest";
  } else {
    app.state = createDefaultState();
    app.mode = "auth";
  }
  applyTheme();
  render();
}

bootstrap();

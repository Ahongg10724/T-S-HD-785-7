import {
  ACTION_GUIDE_ITEMS,
  HD785_CODES,
  PREFIX_DECODER_ITEMS,
  SERVICE_MODE_STEPS,
  SYSTEM_CATEGORIES
} from "./seed-data.js";
import {
  clearRecentHistoryOnly,
  exportUserBackupPayload,
  importUserBackupJson,
  loadAllUserStates,
  markViewed,
  saveTechNotes,
  setBookmark,
  wipeAllUserData
} from "./db.js";

const QUICK_PREFIXES = ["CA", "DW", "DH", "DK", "D19", "E0"];
const SEVERITY_ORDER = { CRITICAL: 0, WARNING: 1, CAUTION: 2, INFO: 3 };
const KNOWN_CODES_SET = new Set(HD785_CODES.map((c) => c.code));

const state = {
  view: "search",
  savedTab: "bookmarks",
  query: "",
  category: null,
  severity: null,
  selectedCode: null,
  renderedDetailCode: null,
  swReady: false,
  userMap: new Map()
};

const els = {
  mainLayout: document.querySelector(".main-layout"),
  viewSearch: document.getElementById("view-search"),
  viewDetail: document.getElementById("view-detail"),
  viewSaved: document.getElementById("view-saved"),
  viewGuide: document.getElementById("view-guide"),
  searchInput: document.getElementById("search-input"),
  clearSearchBtn: document.getElementById("clear-search-btn"),
  prefixChips: document.getElementById("prefix-chips"),
  categoryChips: document.getElementById("category-chips"),
  severityChips: document.getElementById("severity-chips"),
  resultsCount: document.getElementById("results-count"),
  resetFiltersBtn: document.getElementById("reset-filters-btn"),
  codeList: document.getElementById("code-list"),
  detailContent: document.getElementById("detail-content"),
  detailBackBtn: document.getElementById("detail-back-btn"),
  detailCopyBtn: document.getElementById("detail-copy-btn"),
  detailBookmarkBtn: document.getElementById("detail-bookmark-btn"),
  savedList: document.getElementById("saved-list"),
  tabBookmarksBtn: document.getElementById("tab-bookmarks-btn"),
  tabRecentBtn: document.getElementById("tab-recent-btn"),
  exportBackupBtn: document.getElementById("export-backup-btn"),
  importBackupBtn: document.getElementById("import-backup-btn"),
  importFileInput: document.getElementById("import-file-input"),
  clearHistoryBtn: document.getElementById("clear-history-btn"),
  wipeLocalDataBtn: document.getElementById("wipe-local-data-btn"),
  wipeConfirmBar: document.getElementById("wipe-confirm-bar"),
  wipeCancelBtn: document.getElementById("wipe-cancel-btn"),
  wipeConfirmBtn: document.getElementById("wipe-confirm-btn"),
  guideActionList: document.getElementById("guide-action-list"),
  guideServiceSteps: document.getElementById("guide-service-steps"),
  guidePrefixList: document.getElementById("guide-prefix-list"),
  themeToggleBtn: document.getElementById("theme-toggle-btn"),
  offlineStatusBadge: document.getElementById("offline-status-badge"),
  toastBanner: document.getElementById("toast-banner")
};

let toastTimer = null;
function showToast(message) {
  els.toastBanner.textContent = message;
  els.toastBanner.classList.remove("hidden");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    els.toastBanner.classList.add("hidden");
  }, 2600);
}

function updateConnectionBadge() {
  if (!navigator.onLine) {
    els.offlineStatusBadge.textContent = "SAA12V140E-3 • OFFLINE MODE ACTIVE";
  } else if (state.swReady) {
    els.offlineStatusBadge.textContent = "SAA12V140E-3 • PWA OFFLINE READY";
  } else {
    els.offlineStatusBadge.textContent = "SAA12V140E-3 • LOCAL SESSION";
  }
}

function getUserState(code) {
  return state.userMap.get(code) || {
    code,
    isBookmarked: false,
    techNotes: "",
    lastViewedAt: 0,
    updatedAt: 0
  };
}

function createEl(tag, className, textContent) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (typeof textContent === "string") node.textContent = textContent;
  return node;
}

function filterCodes() {
  const q = state.query.trim().toLowerCase().slice(0, 80);
  const qUpper = q.toUpperCase();

  return HD785_CODES.filter((item) => {
    if (state.category && item.systemCategory !== state.category) return false;
    if (state.severity && item.severity !== state.severity) return false;
    if (!q) return true;
    return (
      item.code.toUpperCase().includes(qUpper) ||
      item.actionCode.toUpperCase().includes(qUpper) ||
      item.title.toLowerCase().includes(q) ||
      item.titleId.toLowerCase().includes(q) ||
      item.controllerName.toLowerCase().includes(q) ||
      item.description.toLowerCase().includes(q) ||
      item.symptoms.some((s) => s.toLowerCase().includes(q)) ||
      item.probableCauses.some((c) => c.toLowerCase().includes(q)) ||
      item.steps.some((st) => st.toLowerCase().includes(q))
    );
  }).sort((a, b) => {
    if (qUpper) {
      const aExact = a.code === qUpper ? 0 : a.code.startsWith(qUpper) ? 1 : 2;
      const bExact = b.code === qUpper ? 0 : b.code.startsWith(qUpper) ? 1 : 2;
      if (aExact !== bExact) return aExact - bExact;
    }
    const sevDiff = (SEVERITY_ORDER[a.severity] ?? 9) - (SEVERITY_ORDER[b.severity] ?? 9);
    return sevDiff !== 0 ? sevDiff : a.code.localeCompare(b.code);
  });
}

async function safeSetBookmark(code, nextVal) {
  const current = getUserState(code);
  try {
    const updated = await setBookmark(code, nextVal);
    state.userMap.set(code, updated);
  } catch {
    state.userMap.set(code, { ...current, isBookmarked: nextVal, updatedAt: Date.now() });
    showToast("Storage restricted; bookmark kept for current session");
  }
}

async function safeMarkViewed(code) {
  const current = getUserState(code);
  try {
    const updated = await markViewed(code);
    state.userMap.set(code, updated);
  } catch {
    state.userMap.set(code, { ...current, lastViewedAt: Date.now() });
  }
}

function buildCodeCard(item) {
  const userState = getUserState(item.code);
  const card = createEl("article", `code-card severity-${item.severity}`);
  card.setAttribute("role", "listitem");
  card.tabIndex = 0;

  const bar = createEl("div", "severity-bar");
  const body = createEl("div", "code-card-body");

  const top = createEl("div", "code-card-top");
  const badges = createEl("div", "code-badge-group");
  badges.appendChild(createEl("span", "code-pill", item.code));
  badges.appendChild(createEl("span", "severity-pill", `${item.severity} • ${item.actionCode}`));

  const bookmarkBtn = createEl(
    "button",
    "icon-btn",
    userState.isBookmarked ? "Saved" : "Save"
  );
  bookmarkBtn.type = "button";
  bookmarkBtn.setAttribute("aria-label", `Toggle bookmark for ${item.code}`);
  bookmarkBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await safeSetBookmark(item.code, !userState.isBookmarked);
    renderAll();
  });

  top.append(badges, bookmarkBtn);

  const title = createEl("h3", "code-title", item.title);
  const titleId = createEl("p", "code-title-id", item.titleId);
  const meta = createEl(
    "span",
    "code-controller",
    `${item.controllerName}${userState.techNotes ? " • [NOTE SAVED]" : ""}`
  );

  body.append(top, title, titleId, meta);
  card.append(bar, body);

  const openHandler = async () => {
    state.selectedCode = item.code;
    await safeMarkViewed(item.code);
    if (window.innerWidth < 900) {
      switchView("detail");
    } else {
      renderDetail(true);
      renderSaved();
    }
  };

  card.addEventListener("click", openHandler);
  card.addEventListener("keydown", (e) => {
    if (e.key === "Enter" || e.key === " ") {
      e.preventDefault();
      openHandler();
    }
  });

  return card;
}

function renderChips() {
  els.prefixChips.replaceChildren();
  els.prefixChips.appendChild(createEl("span", "mono-label", "PREFIX:"));
  for (const prefix of QUICK_PREFIXES) {
    const active = state.query.trim().toUpperCase() === prefix;
    const btn = createEl("button", `chip-btn${active ? " active" : ""}`, prefix);
    btn.type = "button";
    btn.addEventListener("click", () => {
      state.query = active ? "" : prefix;
      els.searchInput.value = state.query;
      renderSearch();
    });
    els.prefixChips.appendChild(btn);
  }

  els.categoryChips.replaceChildren();
  const allBtn = createEl("button", `chip-btn${state.category === null ? " active" : ""}`, "All Systems");
  allBtn.type = "button";
  allBtn.addEventListener("click", () => {
    state.category = null;
    renderSearch();
  });
  els.categoryChips.appendChild(allBtn);

  for (const cat of SYSTEM_CATEGORIES) {
    const active = state.category === cat.key;
    const btn = createEl("button", `chip-btn${active ? " active" : ""}`, cat.label);
    btn.type = "button";
    btn.addEventListener("click", () => {
      state.category = active ? null : cat.key;
      renderSearch();
    });
    els.categoryChips.appendChild(btn);
  }

  els.severityChips.replaceChildren();
  for (const sev of ["CRITICAL", "WARNING", "CAUTION"]) {
    const active = state.severity === sev;
    const btn = createEl("button", `chip-btn${active ? " active" : ""}`, sev);
    btn.type = "button";
    btn.addEventListener("click", () => {
      state.severity = active ? null : sev;
      renderSearch();
    });
    els.severityChips.appendChild(btn);
  }
}

function renderSearch() {
  renderChips();
  const hasFilters = Boolean(state.query.trim() || state.category || state.severity);
  els.clearSearchBtn.classList.toggle("hidden", !state.query);
  els.resetFiltersBtn.classList.toggle("hidden", !hasFilters);

  const results = filterCodes();
  els.resultsCount.textContent = `${results.length} FAULT CODES MATCHED`;
  els.codeList.replaceChildren();

  if (results.length === 0) {
    els.codeList.appendChild(
      createEl("p", "empty-hint", "No matching HD785-7 codes. Try another prefix or clear filters.")
    );
    return;
  }

  for (const item of results) {
    els.codeList.appendChild(buildCodeCard(item));
  }
}

function renderDetail(forceRebuild = false) {
  const item = HD785_CODES.find((c) => c.code === state.selectedCode);
  if (!item) {
    state.renderedDetailCode = null;
    els.detailBookmarkBtn.disabled = true;
    els.detailCopyBtn.disabled = true;
    els.detailContent.replaceChildren(
      createEl("p", "empty-hint", "Select a troubleshooting code to inspect symptoms, causes, and field steps.")
    );
    return;
  }

  const userState = getUserState(item.code);
  els.detailBookmarkBtn.disabled = false;
  els.detailCopyBtn.disabled = false;
  els.detailBookmarkBtn.textContent = userState.isBookmarked ? "Bookmarked" : "Bookmark";

  // Avoid wiping an active technician note draft when toggling bookmarks/filters on two-pane desktop
  if (!forceRebuild && state.renderedDetailCode === item.code) {
    return;
  }
  state.renderedDetailCode = item.code;
  els.detailContent.replaceChildren();

  const hero = createEl("div", `detail-section severity-${item.severity}`);
  const badges = createEl("div", "code-badge-group");
  badges.appendChild(createEl("span", "code-pill", item.code));
  badges.appendChild(createEl("span", "severity-pill", `${item.severity} • ${item.actionCode}`));
  hero.appendChild(badges);
  hero.appendChild(createEl("h2", "code-title", item.title));
  hero.appendChild(createEl("p", "code-title-id", item.titleId));
  hero.appendChild(createEl("p", "code-controller", `Controller: ${item.controllerName}`));

  const descSec = createEl("div", "detail-section");
  descSec.appendChild(createEl("h3", "", "System Behavior & Description"));
  descSec.appendChild(createEl("p", "", item.description));

  const symSec = createEl("div", "detail-section");
  symSec.appendChild(createEl("h3", "", "Observable Symptoms"));
  const symList = createEl("ul", "");
  for (const s of item.symptoms) symList.appendChild(createEl("li", "", s));
  symSec.appendChild(symList);

  const causeSec = createEl("div", "detail-section");
  causeSec.appendChild(createEl("h3", "", "Probable Causes"));
  const causeList = createEl("ul", "");
  for (const c of item.probableCauses) causeList.appendChild(createEl("li", "", c));
  causeSec.appendChild(causeList);

  const stepSec = createEl("div", "detail-section");
  stepSec.appendChild(createEl("h3", "", "Field Troubleshooting Procedure"));
  const stepList = createEl("ol", "");
  for (const st of item.steps) stepList.appendChild(createEl("li", "", st));
  stepSec.appendChild(stepList);

  const noteSec = createEl("div", "detail-section");
  noteSec.appendChild(createEl("h3", "", "Technician Field Notes (Offline IndexedDB)"));
  const textarea = createEl("textarea", "notes-textarea");
  textarea.maxLength = 1000;
  textarea.placeholder = "Record unit ID, measured ohms/voltage, or repair status...";
  textarea.value = userState.techNotes;
  const saveNoteBtn = createEl("button", "primary-btn", "Save Note");
  saveNoteBtn.type = "button";
  saveNoteBtn.addEventListener("click", async () => {
    try {
      const updated = await saveTechNotes(item.code, textarea.value);
      state.userMap.set(item.code, updated);
      showToast(`Saved offline note for ${item.code}`);
    } catch {
      const cur = getUserState(item.code);
      state.userMap.set(item.code, { ...cur, techNotes: textarea.value.trim().slice(0, 1000), updatedAt: Date.now() });
      showToast("Storage restricted; note kept for current session");
    }
    renderSearch();
    renderSaved();
  });
  noteSec.append(textarea, saveNoteBtn);

  els.detailContent.append(hero, descSec, symSec, causeSec, stepSec, noteSec);
}

function renderSaved() {
  const bookmarked = HD785_CODES.filter((item) => getUserState(item.code).isBookmarked);
  const recent = HD785_CODES
    .filter((item) => getUserState(item.code).lastViewedAt > 0)
    .sort((a, b) => getUserState(b.code).lastViewedAt - getUserState(a.code).lastViewedAt);

  els.tabBookmarksBtn.textContent = `Bookmarked (${bookmarked.length})`;
  els.tabRecentBtn.textContent = `Recently Viewed (${recent.length})`;
  els.tabBookmarksBtn.classList.toggle("active", state.savedTab === "bookmarks");
  els.tabRecentBtn.classList.toggle("active", state.savedTab === "recent");

  const activeItems = state.savedTab === "bookmarks" ? bookmarked : recent;
  els.savedList.replaceChildren();
  if (activeItems.length === 0) {
    els.savedList.appendChild(
      createEl(
        "p",
        "empty-hint",
        state.savedTab === "bookmarks"
          ? "No bookmarked codes yet. Tap Save on any fault code."
          : "No recently viewed codes yet."
      )
    );
    return;
  }
  for (const item of activeItems) {
    els.savedList.appendChild(buildCodeCard(item));
  }
}

function renderGuide() {
  els.guideActionList.replaceChildren();
  for (const item of ACTION_GUIDE_ITEMS) {
    const card = createEl("div", `code-card severity-${item.severity}`);
    card.appendChild(createEl("div", "severity-bar"));
    const body = createEl("div", "code-card-body");
    body.appendChild(createEl("span", "code-pill", item.code));
    body.appendChild(createEl("h3", "code-title", item.meaning));
    body.appendChild(createEl("p", "muted-text", item.action));
    card.appendChild(body);
    card.addEventListener("click", () => {
      state.category = null;
      state.severity = null;
      state.query = item.code;
      els.searchInput.value = item.code;
      switchView("search");
    });
    els.guideActionList.appendChild(card);
  }

  els.guideServiceSteps.replaceChildren();
  for (const step of SERVICE_MODE_STEPS) {
    els.guideServiceSteps.appendChild(createEl("li", "", step));
  }

  els.guidePrefixList.replaceChildren();
  for (const dec of PREFIX_DECODER_ITEMS) {
    const card = createEl("div", "detail-section");
    card.appendChild(createEl("strong", "code-pill", dec.prefix));
    card.appendChild(createEl("p", "", dec.controller));
    card.style.cursor = "pointer";
    card.addEventListener("click", () => {
      state.query = "";
      els.searchInput.value = "";
      state.category = dec.category;
      switchView("search");
    });
    els.guidePrefixList.appendChild(card);
  }
}

function switchView(viewName) {
  state.view = viewName;
  els.viewSearch.classList.toggle("active", viewName === "search");
  els.viewDetail.classList.toggle("active", viewName === "detail");
  els.viewSaved.classList.toggle("active", viewName === "saved");
  els.viewGuide.classList.toggle("active", viewName === "guide");
  els.mainLayout.classList.toggle("two-pane", viewName === "search");

  for (const btn of document.querySelectorAll(".nav-item")) {
    btn.classList.toggle("active", btn.dataset.nav === viewName);
  }
  renderAll(viewName === "detail");
}

function renderAll(forceDetailRebuild = false) {
  renderSearch();
  renderDetail(forceDetailRebuild);
  renderSaved();
}

function bindEvents() {
  window.addEventListener("online", updateConnectionBadge);
  window.addEventListener("offline", updateConnectionBadge);

  els.searchInput.addEventListener("input", (e) => {
    state.query = e.target.value.slice(0, 80);
    renderSearch();
  });

  els.clearSearchBtn.addEventListener("click", () => {
    state.query = "";
    els.searchInput.value = "";
    renderSearch();
  });

  els.resetFiltersBtn.addEventListener("click", () => {
    state.query = "";
    state.category = null;
    state.severity = null;
    els.searchInput.value = "";
    renderSearch();
  });

  els.detailBackBtn.addEventListener("click", () => switchView("search"));

  els.detailBookmarkBtn.addEventListener("click", async () => {
    if (!state.selectedCode) return;
    const cur = getUserState(state.selectedCode);
    await safeSetBookmark(state.selectedCode, !cur.isBookmarked);
    renderAll();
  });

  els.detailCopyBtn.addEventListener("click", async () => {
    const item = HD785_CODES.find((c) => c.code === state.selectedCode);
    if (!item || !navigator.clipboard) {
      showToast("Clipboard unavailable in this browser context");
      return;
    }
    const text = [
      `HD785-7 Code: ${item.code} (${item.actionCode} / ${item.severity})`,
      `Controller: ${item.controllerName}`,
      `Issue: ${item.title} / ${item.titleId}`,
      `Steps:\n${item.steps.map((s, i) => `${i + 1}. ${s}`).join("\n")}`
    ].join("\n");
    try {
      await navigator.clipboard.writeText(text);
      showToast(`Copied ${item.code} summary`);
    } catch {
      showToast("Clipboard permission denied");
    }
  });

  els.tabBookmarksBtn.addEventListener("click", () => {
    state.savedTab = "bookmarks";
    renderSaved();
  });

  els.tabRecentBtn.addEventListener("click", () => {
    state.savedTab = "recent";
    renderSaved();
  });

  els.exportBackupBtn.addEventListener("click", async () => {
    try {
      const payload = await exportUserBackupPayload();
      const jsonString = JSON.stringify(payload, null, 2);
      const blob = new Blob([jsonString], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement("a");
      const dateStamp = new Date().toISOString().slice(0, 10);
      anchor.href = url;
      anchor.download = `hd785-7-backup-${dateStamp}.json`;
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      URL.revokeObjectURL(url);
      showToast(`Exported ${payload.records.length} user records`);
    } catch {
      showToast("Failed to export offline backup");
    }
  });

  els.importBackupBtn.addEventListener("click", () => {
    els.importFileInput.value = "";
    els.importFileInput.click();
  });

  els.importFileInput.addEventListener("change", async (e) => {
    const file = e.target.files && e.target.files[0];
    if (!file) return;
    if (file.size > 512 * 1024) {
      showToast("Backup file exceeds 512 KB limit");
      return;
    }
    try {
      const text = await file.text();
      const result = await importUserBackupJson(text, KNOWN_CODES_SET, "merge");
      state.userMap = await loadAllUserStates();
      renderAll(true);
      showToast(`Imported ${result.appliedCount} records (${result.skippedCount} skipped)`);
    } catch (err) {
      showToast(err && err.message ? err.message : "Failed to import backup JSON");
    }
  });

  els.clearHistoryBtn.addEventListener("click", async () => {
    try {
      await clearRecentHistoryOnly();
      state.userMap = await loadAllUserStates();
      renderAll();
      showToast("Cleared recent history (bookmarks & notes preserved)");
    } catch {
      showToast("Unable to clear history");
    }
  });

  els.wipeLocalDataBtn.addEventListener("click", () => {
    els.wipeConfirmBar.classList.remove("hidden");
  });

  els.wipeCancelBtn.addEventListener("click", () => {
    els.wipeConfirmBar.classList.add("hidden");
  });

  els.wipeConfirmBtn.addEventListener("click", async () => {
    els.wipeConfirmBar.classList.add("hidden");
    try {
      await wipeAllUserData();
    } catch {
      // Fallback clear in-memory map even if storage is locked
    }
    state.userMap.clear();
    renderAll(true);
    showToast("Cleared all local bookmarks, notes, and history");
  });

  els.themeToggleBtn.addEventListener("click", () => {
    const root = document.documentElement;
    const next = root.getAttribute("data-theme") === "dark" ? "light" : "dark";
    root.setAttribute("data-theme", next);
  });

  for (const btn of document.querySelectorAll(".nav-item")) {
    btn.addEventListener("click", () => switchView(btn.dataset.nav));
  }
}

async function init() {
  bindEvents();
  renderGuide();
  try {
    state.userMap = await loadAllUserStates();
  } catch {
    state.userMap = new Map();
    showToast("Offline storage restricted; running in memory-only mode");
  }
  switchView("search");
  updateConnectionBadge();

  if ("serviceWorker" in navigator) {
    navigator.serviceWorker.register("./sw.js").then(
      () => {
        state.swReady = true;
        updateConnectionBadge();
      },
      () => {
        state.swReady = false;
        updateConnectionBadge();
      }
    );
  }
}

init();

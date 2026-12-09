// Offline IndexedDB storage layer for HD785-7 Diag Web/PWA
// Logically separated from immutable seed-data.js so seed updates never overwrite user bookmarks or technician notes.
// Includes schema-validated Export/Import JSON backup because browser storage is volatile.

const DB_NAME = "hd785_diag_offline_v1";
const DB_VERSION = 1;
const STORE_USER_DATA = "user_code_state";
const BACKUP_FORMAT_APP = "hd785-7-diag-pwa";
const BACKUP_SCHEMA_VERSION = 1;

const MAX_NOTE_LENGTH = 1000;
const MAX_IMPORT_BYTES = 512 * 1024; // 512 KB cap
const MAX_IMPORT_RECORDS = 500;
const ALLOWED_CODES_PATTERN = /^[A-Z0-9]{2,10}$/;

let dbPromise = null;

function openDatabase() {
  if (dbPromise) return dbPromise;
  dbPromise = new Promise((resolve, reject) => {
    if (typeof indexedDB === "undefined") {
      reject(new Error("IndexedDB unavailable"));
      return;
    }
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = () => {
      const db = request.result;
      // Non-destructive store creation: preserves existing user records across app/seed updates
      if (!db.objectStoreNames.contains(STORE_USER_DATA)) {
        db.createObjectStore(STORE_USER_DATA, { keyPath: "code" });
      }
    };
    request.onsuccess = () => {
      const db = request.result;
      db.onversionchange = () => {
        db.close();
        dbPromise = null;
      };
      db.onclose = () => {
        dbPromise = null;
      };
      resolve(db);
    };
    request.onerror = () => {
      dbPromise = null;
      reject(request.error);
    };
  });
  return dbPromise;
}

function sanitizeCodeKey(code) {
  if (typeof code !== "string") return null;
  const normalized = code.trim().toUpperCase();
  return ALLOWED_CODES_PATTERN.test(normalized) ? normalized : null;
}

function sanitizeNoteText(note) {
  if (typeof note !== "string") return "";
  return note.trim().slice(0, MAX_NOTE_LENGTH);
}

function normalizeRecord(code, raw) {
  const safeCode = sanitizeCodeKey(code);
  if (!safeCode || !raw || typeof raw !== "object") return null;
  const lastViewed =
    typeof raw.lastViewedAt === "number" && Number.isFinite(raw.lastViewedAt) && raw.lastViewedAt >= 0
      ? Math.floor(raw.lastViewedAt)
      : 0;
  const updatedAt =
    typeof raw.updatedAt === "number" && Number.isFinite(raw.updatedAt) && raw.updatedAt >= 0
      ? Math.floor(raw.updatedAt)
      : 0;

  return {
    code: safeCode,
    isBookmarked: Boolean(raw.isBookmarked),
    techNotes: sanitizeNoteText(raw.techNotes),
    lastViewedAt: lastViewed,
    updatedAt
  };
}

export async function loadAllUserStates() {
  const db = await openDatabase();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_USER_DATA, "readonly");
    const store = tx.objectStore(STORE_USER_DATA);
    const req = store.getAll();
    req.onsuccess = () => {
      const map = new Map();
      for (const item of req.result || []) {
        const clean = normalizeRecord(item && item.code, item);
        if (clean) {
          map.set(clean.code, clean);
        }
      }
      resolve(map);
    };
    req.onerror = () => reject(req.error);
  });
}

async function upsertUserState(code, mutator) {
  const safeCode = sanitizeCodeKey(code);
  if (!safeCode) {
    throw new Error("Invalid diagnostic code identifier");
  }
  const db = await openDatabase();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_USER_DATA, "readwrite");
    const store = tx.objectStore(STORE_USER_DATA);
    const getReq = store.get(safeCode);
    getReq.onsuccess = () => {
      const current = normalizeRecord(safeCode, getReq.result) || {
        code: safeCode,
        isBookmarked: false,
        techNotes: "",
        lastViewedAt: 0,
        updatedAt: 0
      };
      const updated = normalizeRecord(safeCode, mutator(current));
      store.put(updated);
      tx.oncomplete = () => resolve(updated);
    };
    tx.onerror = () => reject(tx.error);
  });
}

export function setBookmark(code, isBookmarked) {
  return upsertUserState(code, (cur) => ({
    ...cur,
    isBookmarked: Boolean(isBookmarked),
    updatedAt: Date.now()
  }));
}

export function saveTechNotes(code, notes) {
  return upsertUserState(code, (cur) => ({
    ...cur,
    techNotes: sanitizeNoteText(notes),
    updatedAt: Date.now()
  }));
}

export function markViewed(code) {
  return upsertUserState(code, (cur) => ({
    ...cur,
    lastViewedAt: Date.now()
  }));
}

export async function clearRecentHistoryOnly() {
  const db = await openDatabase();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_USER_DATA, "readwrite");
    const store = tx.objectStore(STORE_USER_DATA);
    const req = store.getAll();
    req.onsuccess = () => {
      for (const raw of req.result || []) {
        const clean = normalizeRecord(raw && raw.code, raw);
        if (!clean) continue;
        if (clean.isBookmarked || clean.techNotes.length > 0) {
          store.put({ ...clean, lastViewedAt: 0 });
        } else {
          store.delete(clean.code);
        }
      }
      tx.oncomplete = () => resolve(true);
    };
    tx.onerror = () => reject(tx.error);
  });
}

export async function wipeAllUserData() {
  const db = await openDatabase();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_USER_DATA, "readwrite");
    const store = tx.objectStore(STORE_USER_DATA);
    store.clear();
    tx.oncomplete = () => resolve(true);
    tx.onerror = () => reject(tx.error);
  });
}

export async function exportUserBackupPayload() {
  const map = await loadAllUserStates();
  const records = [];
  for (const record of map.values()) {
    if (record.isBookmarked || record.techNotes.length > 0 || record.lastViewedAt > 0) {
      records.push({
        code: record.code,
        isBookmarked: record.isBookmarked,
        techNotes: record.techNotes,
        lastViewedAt: record.lastViewedAt,
        updatedAt: record.updatedAt
      });
    }
  }
  return {
    app: BACKUP_FORMAT_APP,
    schemaVersion: BACKUP_SCHEMA_VERSION,
    exportedAt: new Date().toISOString(),
    records
  };
}

export async function importUserBackupJson(rawText, knownCodesSet, mode = "merge") {
  if (typeof rawText !== "string" || rawText.length === 0) {
    throw new Error("Backup file is empty");
  }
  if (new Blob([rawText]).size > MAX_IMPORT_BYTES) {
    throw new Error("Backup file exceeds 512 KB safety limit");
  }

  let parsed;
  try {
    parsed = JSON.parse(rawText);
  } catch {
    throw new Error("Invalid JSON backup file");
  }

  if (
    !parsed ||
    typeof parsed !== "object" ||
    Array.isArray(parsed) ||
    parsed.app !== BACKUP_FORMAT_APP ||
    parsed.schemaVersion !== BACKUP_SCHEMA_VERSION ||
    !Array.isArray(parsed.records)
  ) {
    throw new Error("Unrecognized HD785-7 backup format or schema version");
  }

  if (parsed.records.length > MAX_IMPORT_RECORDS) {
    throw new Error(`Backup contains too many records (max ${MAX_IMPORT_RECORDS})`);
  }

  const sanitizedIncoming = [];
  let skippedCount = 0;

  for (const rawItem of parsed.records) {
    if (!rawItem || typeof rawItem !== "object" || Array.isArray(rawItem)) {
      skippedCount++;
      continue;
    }
    const normalized = normalizeRecord(rawItem.code, rawItem);
    if (!normalized) {
      skippedCount++;
      continue;
    }
    // Verify the code key belongs to known HD785-7 seed codes if set is provided
    if (knownCodesSet && !knownCodesSet.has(normalized.code)) {
      skippedCount++;
      continue;
    }
    sanitizedIncoming.push(normalized);
  }

  const db = await openDatabase();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_USER_DATA, "readwrite");
    const store = tx.objectStore(STORE_USER_DATA);

    const applyRecords = (existingMap) => {
      if (mode === "replace") {
        store.clear();
      }
      let appliedCount = 0;
      for (const incoming of sanitizedIncoming) {
        const existing = existingMap.get(incoming.code);
        if (!existing || mode === "replace") {
          store.put(incoming);
        } else {
          // Safe non-destructive merge: preserve bookmarks and newer/non-empty notes
          const mergedNotes =
            incoming.techNotes && (!existing.techNotes || incoming.updatedAt >= existing.updatedAt)
              ? incoming.techNotes
              : existing.techNotes;
          store.put({
            code: incoming.code,
            isBookmarked: existing.isBookmarked || incoming.isBookmarked,
            techNotes: mergedNotes,
            lastViewedAt: Math.max(existing.lastViewedAt, incoming.lastViewedAt),
            updatedAt: Math.max(existing.updatedAt, incoming.updatedAt)
          });
        }
        appliedCount++;
      }
      tx.oncomplete = () => resolve({ appliedCount, skippedCount });
    };

    if (mode === "replace") {
      applyRecords(new Map());
    } else {
      const getAllReq = store.getAll();
      getAllReq.onsuccess = () => {
        const existingMap = new Map();
        for (const raw of getAllReq.result || []) {
          const clean = normalizeRecord(raw && raw.code, raw);
          if (clean) existingMap.set(clean.code, clean);
        }
        applyRecords(existingMap);
      };
    }

    tx.onerror = () => reject(tx.error);
  });
}

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const seedPath = path.join(__dirname, "..", "data", "seed.json");
const dbPath = path.join(__dirname, "..", "data", "db.json");

function readSeed() {
  const raw = fs.readFileSync(seedPath, "utf-8");
  return JSON.parse(raw);
}

export function loadDatabase() {
  if (!fs.existsSync(dbPath)) {
    const initialData = readSeed();
    saveDatabase(initialData);
    return initialData;
  }
  const raw = fs.readFileSync(dbPath, "utf-8");
  return JSON.parse(raw);
}

export function saveDatabase(data) {
  fs.writeFileSync(dbPath, JSON.stringify(data, null, 2), "utf-8");
}

export function resetDatabaseToSeed() {
  const initialData = readSeed();
  saveDatabase(initialData);
  return initialData;
}

const VALID_STATUSES = new Set([
  "PENDING",
  "IN_PROGRESS",
  "COMPLETED",
  "SKIPPED",
]);

function parseTimestampMs(isoString) {
  if (typeof isoString !== "string" || isoString.trim() === "") {
    return null;
  }
  const ms = Date.parse(isoString);
  return Number.isNaN(ms) ? null : ms;
}

export function updateEventStatus(eventId, { status, updatedAt }, roadtripId) {
  if (!VALID_STATUSES.has(status)) {
    return {
      error: "INVALID_STATUS",
      message: "Status deve ser PENDING, IN_PROGRESS, COMPLETED ou SKIPPED.",
    };
  }

  const incomingMs = updatedAt !== undefined ? parseTimestampMs(updatedAt) : Date.now();
  if (incomingMs === null) {
    return {
      error: "INVALID_TIMESTAMP",
      message: "updatedAt deve ser uma data ISO-8601 válida.",
    };
  }

  const db = loadDatabase();
  const roadtrips = db.roadtrips ?? [];
  const roadtrip = roadtrips.find((item) => item.id === roadtripId);

  if (!roadtrip) {
    return { error: "NOT_FOUND", message: "Roadtrip não encontrada." };
  }

  const cities = roadtrip.cities ?? [];

  for (const city of cities) {
    const event = (city.events ?? []).find((item) => item.id === eventId);
    if (event) {
      const currentMs = parseTimestampMs(event.updatedAt);

      // LWW: aplica apenas se o evento recebido for mais recente ou igual (retry idempotente)
      if (currentMs === null || incomingMs >= currentMs) {
        event.status = status;
        event.updatedAt = new Date(incomingMs).toISOString();
        saveDatabase(db);
      }

      return {
        data: {
          roadtripId: roadtrip.id,
          cityId: city.id,
          event,
        },
      };
    }
  }

  return { error: "NOT_FOUND", message: "Evento não encontrado nessa roadtrip." };
}
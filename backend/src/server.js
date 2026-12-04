import express from "express";
import { loadDatabase, resetDatabaseToSeed, updateEventStatus } from "./store.js";

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

app.get("/health", (_req, res) => {
  res.json({ status: "ok", service: "roadlog-backend" });
});

app.get("/api/roadtrips", (_req, res) => {
  const db = loadDatabase();
  res.status(200).json(db.roadtrips);
});

app.patch("/api/roadtrips/:roadtripId/events/:eventId", (req, res) => {
  console.log("PATCH:", req.params, req.body);
  const { roadtripId, eventId } = req.params;
  const { status, updatedAt } = req.body ?? {};

  const result = updateEventStatus(eventId, { status, updatedAt }, roadtripId);

  if (result.error === "INVALID_STATUS" || result.error === "INVALID_TIMESTAMP") {
    return res.status(400).json({ error: result.message });
  }
  if (result.error === "NOT_FOUND") {
    return res.status(404).json({ error: result.message });
  }

  return res.status(200).json(result.data);
});

app.post("/api/roadtrips/reset", (_req, res) => {
  const db = resetDatabaseToSeed();
  res.status(200).json(db.roadtrips);
});

app.listen(PORT, () => {
  console.log(`RoadLog API running on http://localhost:${PORT}`);
});
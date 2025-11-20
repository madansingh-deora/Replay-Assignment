The Replay that Changed History

A demonstration of a **deterministic event replay engine** that rebuilds
system state from historical events using **strict ordering**, **idempotency**,
and **canonical hashing**.

This project solves an incident where replaying the same event log twice
produced **different results**.  
The solution ensures consistent, reproducible, audit-friendly replays.

---

# 🚀 Features

- Deterministic event ordering:
  - Sorted by `sequence`, `timestamp`, `eventId`
- DB-backed idempotency via `processed_event` table
- Summary state persisted in DB (`summary_item`, `summary_counter`)
- Canonical JSON summary generation
- SHA-256 checksum returned to confirm deterministic output
- Spring Boot REST API
- Dockerized (app + Postgres)
- Works without Maven installed locally (multi-stage build)

# ⚙️ How to Run (Using Docker)

> You do **NOT** need Maven installed locally.

 1️⃣ Build and start containers
docker compose up --build

2️⃣ Wait until:
postgres health is OK
Started ReplayDemoApplication appears in logs
To check logs:
docker compose logs -f app

3️⃣ Test replay
Open Postman in your system , create a new request and in the url box enter url :- http://localhost:8080/api/replay with method as POST , 
in the body paste the json from the events.json 
OR enter run the below command in cmd/terminal
curl -s -X POST http://localhost:8080/api/replay \
  -H "Content-Type: application/json" \
  --data-binary @events.json | jq
We should run the same command again and expected result is that the checksum should match.

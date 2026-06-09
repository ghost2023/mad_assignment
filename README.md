# Event Gates

An Android event organization app with three user roles — **Organizer**, **Bouncer**, and **Participant** — featuring a Node.js/Express backend, local persistence via Room (SQLite), and remote API calls via Retrofit.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Android | Java, Android SDK |
| Local DB | Room (SQLite) — `eventgates.db` |
| HTTP Client | Retrofit 2 + Gson + OkHttp |
| Backend | Node.js, Express |
| Background Sync | WorkManager |
| Auth | Bearer token (UUID-based) |

## Actors & Capabilities

### Organizer
- Create, edit, delete events
- View attendee rosters & check-in stats
- Assign / remove bouncers to events
- See estimated revenue

### Bouncer
- View assigned event schedule
- Search guests by name
- Check participants in at the door
- View checked-in / pending lists

### Participant
- Browse & search all events
- Register / cancel registration for events
- View "My Passes" (registered events)

## API Endpoints

All endpoints are prefixed with `/api` (base URL defaults to `http://10.0.2.2:5000/api`).

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | Sign in |
| POST | `/auth/signup` | Create account |
| GET | `/auth/me` | Get current user |
| POST | `/auth/logout` | Invalidate session |

### Events
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/events` | List events (role-filtered) |
| GET | `/events/:id` | Get event detail |
| GET | `/events/organizer/:id` | Events by organizer |
| POST | `/events` | Create event (organizer only) |
| PUT | `/events/:id` | Update event (owner only) |
| DELETE | `/events/:id` | Delete event (owner only) |

### Registrations
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/registrations/event/:id` | Registrations for event |
| GET | `/registrations/user/:id` | Registrations by user |
| POST | `/registrations` | Register for event (participant only) |
| PUT | `/registrations/:id/checkin` | Check in (bouncer/organizer) |
| DELETE | `/registrations/event/:eid/user/:uid` | Cancel registration |

### Sync
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/sync/pull` | Pull all data for user |
| POST | `/sync/push` | Push dirty entities |

## Room Schema

Four tables: `users`, `events`, `registrations`, `bouncer_assignments`.  
Dirty tracking via `isDirty` / `isDeleted` flags for offline-first sync.

## Getting Started

### Backend
```bash
cd backend
npm install
npm start          # runs on port 5000
```

### Android
Open `EventGates/` in Android Studio, sync Gradle, and run on an emulator.  
The app connects to `http://10.0.2.2:5000/api` (emulator → host localhost).

### Demo Credentials (seeded)
| Username | Password | Role |
|----------|----------|------|
| organizer | pass | Organizer |
| participant | pass | Participant |
| bouncer | pass | Bouncer |

---

## Group Members

| # | Name | ID |
|---|------|----|
| 1 | Natnnael Wondisha Worku | RCD/2439/2014 |
| 2 | Rediet Worede | RCD/0179/2015 |
| 3 | Hamelmalmariam Kassaye | ECD/1697/2014 |
| 4 | Hawi Fikiru | RCD/1360/2014 |
| 5 | Amanuel Fikadu | RCD/0705/2014 |

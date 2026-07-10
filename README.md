# EventTix 🎟️

A full-stack event ticketing platform with real-time seat locking, secure payments, and OAuth2 authentication — built to solve the classic "double booking" race condition using Redis.

**Live Demo:** https://eventtix-frontend.vercel.app
**Live API:** https://eventtix-gmcf.onrender.com
**Frontend Repo:** https://github.com/Priyanshu605/eventtix-frontend

---

## The Problem This Solves

Ticketing platforms face a core concurrency challenge: **what happens when two users try to book the same seat at the same instant?** This project solves it using Redis's atomic `SETNX` (SET if Not eXists) operation with automatic TTL expiry — no database-level locking, no cron jobs for cleanup, no race conditions.

```
User A clicks seat 12  ──┐
                          ├──► Redis: SET lock:seat:12 (atomic) ──► Only ONE wins
User B clicks seat 12  ──┘
```

If a user locks a seat but abandons checkout, the lock **automatically expires after 5 minutes** — Redis handles this natively via TTL, and the app self-heals any seat that MongoDB still shows as `LOCKED` after the Redis key has expired.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3 |
| Database | MongoDB (events, seats, users, bookings) |
| Caching / Locking | Redis (atomic seat locks with TTL) |
| Auth | JWT + Google OAuth2 (Spring Security, stateless) |
| Payments | Razorpay (order creation + signature verification) |
| Frontend | React (Vite), Tailwind CSS |

---

## Architecture

```
┌─────────────┐      ┌──────────────────┐      ┌─────────────┐
│   React     │──────│   Spring Boot    │──────│  MongoDB    │
│  Frontend   │ REST │     Backend      │      │ (persistent │
└─────────────┘      └──────────────────┘      │   data)     │
                             │                  └─────────────┘
                             │
                      ┌──────────────┐
                      │    Redis     │
                      │ (seat locks, │
                      │  short-lived)│
                      └──────────────┘
                             │
                      ┌──────────────┐
                      │  Razorpay    │
                      │  (payments)  │
                      └──────────────┘
```

**Why MongoDB for events/seats instead of the SQL approach used in my other projects?** Seat inventory has high write-frequency, independent-per-document updates — a natural fit for a flexible-schema, horizontally-scalable document store rather than a single normalized relational schema.

**Why is seat data a separate collection from events, not embedded?** Embedding thousands of seats inside a single Event document would create write contention on one large document every time any seat's status changes. Separate documents with an indexed `eventId` foreign key allow isolated, fast writes per seat — a deliberate design tradeoff, not a default.

---

## Key Features

- **Atomic seat locking** — Redis `SETNX` + TTL prevents double-booking under concurrent load (tested with simultaneous requests from multiple users)
- **JWT + Google OAuth2 authentication** — stateless, role-based access control (USER/ADMIN)
- **Razorpay payment integration** — server-side signature verification ensures bookings can never be forged client-side
- **Self-healing lock reconciliation** — if a Redis lock expires without a corresponding MongoDB update, the app corrects stale seat status on next read
- **Multi-seat bookings** — a single booking can cover multiple seats, priced dynamically per event

---

## API Endpoints

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register with email/password |
| POST | `/auth/login` | Login, returns JWT |
| POST | `/auth/google` | Login via Google ID token |

### Events
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/events` | Public | List all events |
| GET | `/events/{id}` | Public | Get event details |
| GET | `/events/{id}/seats` | Public | Get seat map |
| POST | `/admin/events` | Admin | Create event (auto-generates seats) |

### Seat Locking
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/events/{eventId}/seats/{seatId}/lock` | Authenticated | Atomically lock a seat for 5 minutes |

### Payments & Bookings
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/payments/create-order` | Authenticated | Create a Razorpay order |
| POST | `/bookings` | Authenticated | Verify payment signature, confirm booking |
| GET | `/bookings/my` | Authenticated | List current user's bookings |
| DELETE | `/bookings/{id}` | Authenticated | Cancel a booking, release seat |

---

## Running Locally

### Prerequisites
- Java 17+
- Maven
- Docker (for MongoDB + Redis)
- A Razorpay test account
- A Google Cloud OAuth Client ID

### Setup

1. Clone the repo:
```bash
git clone https://github.com/Priyanshu605/eventtix.git
cd eventtix
```

2. Start MongoDB and Redis:
```bash
docker compose up -d
```

3. Create a `.env` file in the project root:
```
JWT_SECRET=<generate with: openssl rand -base64 64>
RAZORPAY_KEY_ID=<your Razorpay test key id>
RAZORPAY_KEY_SECRET=<your Razorpay test key secret>
GOOGLE_CLIENT_ID=<your Google OAuth client id>
```

4. Run the application:
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

### Frontend

See the [eventtix-frontend](#) repo for setup instructions.

---

## What I'd Add Next

- Waitlist system for sold-out events (Redis sorted sets, auto-promotion on cancellation)
- Elasticsearch-backed event search/filtering
- Admin analytics dashboard (revenue, booking trends)
- Rate limiting on booking endpoints

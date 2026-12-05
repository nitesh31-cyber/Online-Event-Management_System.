# Gatherly — Online Event Management System

An event management platform: organizers create and sell tickets, attendees
register and pay, and admins approve, reject, or ask organizers to reschedule
events. Staff accounts follow a six-level title hierarchy (Administrator up to
Senior Administrator).

```
public/       the animated, self-contained front-end demo
backend/      EventAppMySQL.java — a real Java + MySQL backend
database/     event_management.sql — schema, seed data, stored procedures
oop-edition/  a layered Java version demonstrating OOP, Generics, Multithreading, DAO, JDBC
tests/        a checked-in regression suite for public/index.html
```

## 1. Front-end demo (`public/index.html`)

Self-contained, no build step. The **first person to sign up becomes the
owner (Main Developer)** — or sign in with a demo account below:

| Name | Email | Password | Role |
|---|---|---|---|
| Nitesh | nitesh@gatherly.io | admin123 | Senior Administrator |
| Atul | atul@gatherly.io | organizer123 | Organizer |
| Aman | aman@gatherly.io | attendee123 | Attendee |

Open `public/index.html` directly, or deploy via GitHub Pages (see below).

## 2. Backend (`backend/EventAppMySQL.java`)

Real JDBC + MySQL, PBKDF2-hashed passwords, email/password login, sign-up,
and Google OAuth. Setup:
```bash
mysql -u root -p < database/event_management.sql
# download mysql-connector-j-8.x.jar from dev.mysql.com into backend/
cd backend
export DB_PASS=yourpassword
java -cp mysql-connector-j-8.4.0.jar EventAppMySQL.java
```
Open http://localhost:8080. Same demo accounts as above.

## 3. OOP / JDBC edition (`oop-edition/`)

A layered rewrite demonstrating specific concepts with real, compiled-and-run code:

| Rubric item | Where |
|---|---|
| OOP — Inheritance, Polymorphism, Exceptions, Interfaces | `model/User.java` + subclasses, `exception/*.java`, `service/Notifiable.java`+`Payable.java`+`dao/Repository.java` |
| Collections & Generics | `dao/Repository.java` + `dao/AbstractDAO.java` |
| Multithreading & Synchronization | `service/TicketService.java` (per-event lock), `service/NotificationService.java` (thread pool) |
| Classes for database operations | `dao/UserDAO.java`, `dao/EventDAO.java` |
| JDBC connectivity | `dao/DatabaseConnection.java` |

```bash
cd oop-edition
mysql -u root -p < event_management.sql
javac -d out $(find src -name "*.java")
export DB_URL="jdbc:mysql://localhost:3306/event_mgmt?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER=gatherly_app   # create this user first — root's socket auth rejects JDBC
export DB_PASS="yourpassword"
java -cp "out:path/to/mysql-connector-j.jar" com.gatherly.app.Main
```

## Frontend tests (`tests/`)

```bash
cd tests && npm install && npm test
```
13 tests covering login, approvals, each demo account, sign-up guards,
persistence, the theme toggle, and a regression test for a listener-leak bug
found and fixed earlier in development.

## Database indexes

Beyond MySQL's automatic foreign-key indexes, three composite indexes match
real query patterns (verified with `EXPLAIN`, eliminating `Using filesort` /
`Using temporary` on two queries):
- `events(organizer_id, status)`
- `registrations(user_id, registered_at)`
- `ticket_purchases(user_id, purchased_at)`

## Enable GitHub Pages

Settings → Pages → Source: **GitHub Actions** → push to `main`. Live at
`https://<you>.github.io/<repo>/`.

## CI (`.github/workflows/`)

- **deploy-pages.yml** — deploys `public/` on every push to `main`
- **build-backend.yml** — compiles `EventAppMySQL.java` on push to `backend/`
- **oop-build-and-test.yml** — real MySQL 8 service container, loads schema, runs `Main.java` end to end
- **frontend-tests.yml** — runs the 13-test suite on push to `public/` or `tests/`

## Known limits

- The front-end demo and the backends are separate — the demo's accounts live
  in browser local storage, not a real database.
- Only Google sign-in is functionally real among the social buttons.
- No real payment gateway — card numbers are format-checked only.
- `oop-edition/` is a console demo exercising the same concepts as the real
  backend, not a drop-in replacement for it.

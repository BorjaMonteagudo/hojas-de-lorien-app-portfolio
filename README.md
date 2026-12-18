# Hojas de Lórien

A mobile and desktop app for an independent second-hand bookshop in Vilagarcía de Arousa (Galicia, Spain) that runs book clubs and craft workshops.
It replaces paper lists and WhatsApp groups: readers sign up from their phone, and the bookseller manages events, attendance and statistics from her computer.

> Final project for my Higher Technician degree in Multiplatform Application Development (DAM). The app's interface is in Galician.

## Features

**Android app for readers**
- Browse upcoming book clubs and workshops, with filters by type and category.
- Sign up for an event. If it is full, you join the waiting list automatically.
- See your bookings (upcoming and past) and cancel them.
- Rate the events you attended.
- Keep a reading diary and a wishlist, searching books through Google Books.
- Guest mode, account management and password recovery by email.

**Desktop app for the bookseller**
- Create, edit, cancel and delete events (in person or online), with capacity and price.
- Mark attendance and payments for each event.
- Manage categories and publish news.
- See statistics: most popular and best rated books, attendance, most loyal readers and average occupancy.

## Screenshots

**Android app (reader)**

<p>
  <img src="docs/images/eventos.png" width="220" alt="Events list">
  <img src="docs/images/detalle.png" width="220" alt="Event detail">
  <img src="docs/images/reservas_proximas.png" width="220" alt="My bookings">
</p>

**Desktop app (bookseller)**

![Events management](docs/images/escritorio_eventos.png)

![Statistics](docs/images/escritorio_estatisticas.png)

The people shown in the screenshots are fictional demo data.

## Tech stack

| Part | Technologies |
|---|---|
| Client | Kotlin Multiplatform, Compose Multiplatform, Material 3, Navigation Compose, Ktor client, Coil |
| Server | Java 25, Spring Boot 4, Spring Security with JWT, Spring Data JPA / Hibernate, Maven |
| Data | PostgreSQL (hosted on Supabase) |
| External services | Google Books API (book search), Brevo HTTP API (password recovery emails) |
| Deployment | Docker image deployed on Render |

![Architecture](docs/images/arquitectura.png)

The two apps talk only to the REST API. The client never calls Google Books or the database directly, so no keys are shipped inside the apps.
The API has two roles: `LECTOR` (reader) and `LIBRERA` (bookseller). Each app only lets in its own role.

## Technical decisions

**One codebase for Android and desktop.**
The screens, view models, models and API calls live in the shared Kotlin Multiplatform module. The Android and desktop modules only start the app. Where a platform needs something different (for example, adding an event to the phone calendar), I use `expect`/`actual`.

**Waiting list with automatic promotion.**
When a confirmed person cancels, the first person on the waiting list gets the place automatically. Two people could try to take the last place at the same time, so the server locks the event row (`PESSIMISTIC_WRITE`) inside the transaction before counting free places. The same logic runs when the bookseller changes the capacity: if it goes down, the last confirmed people move to the top of the waiting list. If it goes up, people on the waiting list are promoted.

**Deleting an account without breaking the statistics.**
When a reader deletes their account, their personal data, diary and wishlist are removed and their future bookings are cancelled (promoting the waiting list). Their past bookings are kept but anonymised, so attendance and occupancy figures stay correct.

**Emails over HTTP instead of SMTP.**
Render's free plan blocks outgoing SMTP ports, so the recovery codes are sent through Brevo's HTTP API. The code has 6 digits, is stored hashed, expires after 15 minutes and allows 3 attempts.

## Running it locally

### Requirements
- JDK 25 for the server and JDK 21 for the client
- A PostgreSQL database
- Android SDK and an emulator or phone with Android 7.0+ (only for the Android app)
- Optional: a Google Books API key and a Brevo account

### 1. Server

The server reads all its configuration from environment variables. These are **example values only**:

```bash
DB_URL=jdbc:postgresql://localhost:5432/lorien
DB_USER=lorien
DB_PASSWORD=change-me
JWT_SECRET=base64-encoded-secret-of-at-least-256-bits   # e.g. openssl rand -base64 32
LIBRERA_EMAIL=bookseller@example.com
LIBRERA_PASSWORD=change-me-too
GOOGLE_BOOKS_KEY=your-google-books-key
BREVO_API_KEY=your-brevo-key
BREVO_REMITENTE=sender@example.com
```

If one of them is missing, the server does not start. The tables are created by Hibernate on startup, and the bookseller account is created the first time the server runs, using `LIBRERA_EMAIL` and `LIBRERA_PASSWORD`.

Run it from IntelliJ IDEA (main class, with the variables in the run configuration) or with Docker:

```bash
cd servidor
cp .env.example .env          # then edit .env with your own values
docker build -t lorien-server .
docker run --rm -p 8080:8080 --env-file .env lorien-server
```

Check that it works by opening `http://localhost:8080/api/eventos`.
A Postman collection with the API requests is in the `servidor/` folder.

### 2. Client

The server address is set in `UrlServidor` (one file per platform, in `shared/src/androidMain` and `shared/src/jvmMain`, package `…cliente.red`):
- Android emulator: `http://10.0.2.2:8080`
- Desktop: `http://localhost:8080`

Desktop app: open the `cliente` folder in IntelliJ IDEA and run the `desktopApp` configuration.

Android app: open the `cliente` folder in IntelliJ IDEA or Android Studio and run the `androidApp` configuration, or build the APK with:

```bash
./gradlew :androidApp:assembleDebug
```

The desktop app only accepts the bookseller account. The Android app only accepts reader accounts, which you can create from the app itself.

## Downloads

The Android APK and the desktop app (zip) are available in the [Releases](../../releases) section.

## About the process

I built the project in incremental stages (two prototypes, a release candidate and a final release), testing every endpoint with Postman and the apps on the emulator and on desktop.

I used AI as a support tool during the project: to learn new concepts (Kotlin Multiplatform, Compose, Spring Security), to help me write part of the code, to find bugs and to draft documentation. I reviewed, adapted and tested everything before committing it, and I took the design and architecture decisions.

## About me

I'm Borja Monteagudo, a DAM student focused on backend development with Java and Spring Boot.

[LinkedIn](https://www.linkedin.com/in/borja-monteagudo-fern%C3%A1ndez) 

## License

© 2026 Borja Monteagudo. All rights reserved.
The source code is published for portfolio and review purposes only.
The Hojas de Lórien name, logo and photos belong to the bookshop and are used with its permission.

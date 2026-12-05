# ProductShop

**ProductShop** is a full-stack product catalogue application consisting of a native **Android (Jetpack Compose)** mobile client and a **Node.js + TypeScript + Express** backend API.

Users can browse featured products and categories, search the catalogue, inspect product details, and submit product enquiries that are delivered via email.

---

## Key Features

- **Home Screen**: Displays business-curated featured products and browsable product categories.
- **Category Screen**: Splits products in a category into **Top Rated** and remaining items.
- **Search**: Search products across the catalogue with validation and empty/error state handling.
- **Product Detail**: Shows product imagery, pricing, rating, category, description, and an enquiry call-to-action.
- **Product Enquiry**: Validated enquiry form (name, email, optional phone & message) that sends formatted enquiry emails via the backend.
- **Clean & Replaceable Architecture**:
  - The Android app communicates **only** with this repository's backend API (never directly with Fake Store API).
  - Backend product data sources (`ProductProvider`) and email transports (`EmailSender`) are decoupled behind interfaces and wired in `backend/src/server.ts`.
  - See [DECISIONS.md](DECISIONS.md) for architectural decisions and trade-offs.

---

## Tech Stack

### Android App (`:app`)
- **Language & UI**: Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Architecture**: Clean Architecture (`domain` / `data` / `di` / `ui`) + MVVM/MVI (`StateFlow<UiState>`, sealed `Intent`, one-off `Channel<Effect>`)
- **Dependency Injection**: Hilt + KSP
- **Networking & Serialization**: Retrofit 3, OkHttp, `kotlinx.serialization`
- **Async & Images**: Kotlin Coroutines & Flow, Coil Compose
- **Testing**: JUnit 4, MockK, `kotlinx-coroutines-test`
- **SDK**: Min SDK 24 (Android 7.0) · Target SDK 36 · Compile SDK 37 · Java 11

### Backend API (`/backend`)
- **Runtime & Framework**: Node.js (≥ 20), TypeScript, Express 5
- **Validation**: Zod (request payloads, query/path params, and environment config)
- **Data Source**: `FakeStoreProductProvider` (Fake Store API with in-memory TTL caching)
- **Email Delivery**: Nodemailer (`SmtpEmailSender` for Mailpit/SMTP, or `ConsoleEmailSender` for log-only local dev)
- **Testing**: Vitest + Supertest (with in-memory fakes; no live network required)

### Local Infrastructure
- **Mailpit** via Docker Compose (`docker-compose.yml`) — local SMTP server & web inbox for testing enquiry emails without any paid accounts.

---

## Project Structure

```text
ProductShop/
├── app/                     # Android app module (Kotlin + Jetpack Compose)
│   └── src/
│       ├── main/java/com/code/productshop/
│       │   ├── data/        # Retrofit API, DTOs, mappers, repository impl
│       │   ├── di/          # Hilt modules
│       │   ├── domain/      # Domain models, repository interface, use cases
│       │   └── ui/          # Compose screens (home, category, search, detail, enquiry), navigation, theme
│       └── test/            # Unit tests (ViewModels, use cases, repository, mappers)
├── backend/                 # Node.js + TypeScript + Express API
│   ├── src/
│   │   ├── domain/          # Product model & catalogue helpers
│   │   ├── email/           # EmailSender interface, SMTP & console adapters
│   │   ├── http/            # Error handling
│   │   ├── providers/       # ProductProvider interface & FakeStore adapter
│   │   ├── routes/          # Express routers (products, categories, enquiries)
│   │   ├── app.ts           # Express app factory
│   │   └── server.ts        # Dependency wiring & server entry point
│   ├── test/                # Vitest + Supertest API & unit tests
│   └── .env.example         # Safe default environment configuration
├── docker-compose.yml       # Local Mailpit SMTP + Web UI container
└── DECISIONS.md             # Architectural decisions and assumptions
```

---

## Backend API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Health check (`{ "status": "ok" }`) |
| `GET` | `/api/products/featured` | Returns the configured featured products for Home |
| `GET` | `/api/products/search?q=<term>` | Searches products by query term |
| `GET` | `/api/products/:id` | Returns a single product by ID |
| `GET` | `/api/categories` | Lists available product categories |
| `GET` | `/api/categories/:category/products` | Returns category products split into `topRated` and `others` |
| `POST` | `/api/enquiries` | Validates and emails a product enquiry |

---

## Prerequisites

- **Node.js** `>= 20` and `npm`
- **Android Studio** (with Android SDK & an Android Virtual Device / Emulator, API 24+) and **JDK 11+**
- **Docker** *(optional, recommended)* — required only for running Mailpit locally; you can alternatively use console email logging without Docker.

---

## How to Run the Project and test on Emulator

### Step 1: Open Terminal

Open either your system **Terminal** or the **Terminal** tab at the bottom of **Android Studio** in the project root (`ProductShop/`).

---

### Step 2: Start the Backend API

Run these commands (on first run, install dependencies with `npm install` and optionally copy `.env.example` to `.env`):

```bash
cd backend
cp .env.example .env   # optional — all values have safe defaults
npm install            # first run only if not install 
npm run dev
```

You should see:

```text
ProductShop API listening on http://localhost:3000 (email: smtp)
```

> **Leave this terminal window open.** Closing it or pressing `Ctrl + C` stops the server.

---

### Step 3: Verify the Backend in Your Browser

Open these URLs in your browser to confirm the backend is serving data:

1. **Health check**: `http://localhost:3000/api/health` → should return `{"status":"ok"}`
2. **Featured products**: `http://localhost:3000/api/products/featured` → should return a JSON list of 5 products
3. **Categories**: `http://localhost:3000/api/categories` → should return the category names

---

### Step 4: Load Data in the Android Emulator

1. Open the repository root folder (`ProductShop/`) in **Android Studio**, wait for Gradle Sync to finish, and start an Android Emulator (API 24 or higher; API 34–36 recommended).
2. Run the `app` configuration from Android Studio — or, if the app is already open on the emulator, tap **Retry**.
3. The app automatically calls `http://10.0.2.2:3000/` (configured in [app/build.gradle.kts](app/build.gradle.kts#L11)), which is the Android Emulator's special address that routes to your host machine's `localhost:3000`. Cleartext HTTP is explicitly permitted only for `10.0.2.2`, `localhost`, and `127.0.0.1` in `app/src/main/res/xml/network_security_config.xml`.
#### Build & Install from the Command Line (Optional)
With an Android Emulator already running (`adb devices` lists `emulator-5554`):


### Step 5: Enable Enquiry Emails (for the "Enquire" Form)

By default, `backend/.env` (see [backend/.env.example](backend/.env.example)) uses `SMTP_HOST=127.0.0.1` and `SMTP_PORT=1025` (Mailpit). Pick one option to test submitting an enquiry:

#### Option A — With Mailpit (recommended, see emails in a web inbox)

In a **second terminal** at the project root (with Docker Desktop running):

```bash
docker compose up -d
```

- Submit an enquiry in the Android app.
- Open [http://localhost:8025](http://localhost:8025) in your browser to view the email that arrived in the sales inbox.

#### Option B — Without Docker (print emails to the terminal)

1. Click inside the `backend` terminal and press **`Ctrl + C`** (hold `Control` and press `C`) until you see your shell prompt back:
   ```text
   backend %
   ```
2. Run:
   ```bash
   EMAIL_TRANSPORT=console npm run dev
   ```
3. Confirm the startup line says **`(email: console)`** (not `smtp`):
   ```text
   ProductShop API listening on http://localhost:3000 (email: console)
   ```
- Submitted enquiries will succeed and print the full email text directly in your backend terminal.
  

#### Android Unit Tests & Build (JUnit 4 + MockK + Coroutines Test)
From the repository root:

```bash
./gradlew testDebugUnitTest   # Run all Android unit tests
./gradlew assembleDebug       # Build the debug APK
```

---

## Troubleshooting (Emulator)

- **App shows a network/connection error on the emulator**:
  - Confirm the backend is running (`curl http://localhost:3000/api/health` on your host machine).
  - Verify you did not override `apiBaseUrl` with a non-reachable address; on an emulator it should remain `http://10.0.2.2:3000/`.
- **Submitting an enquiry fails with a delivery error (`502`)**:
  - Make sure Mailpit is running (`docker compose up -d`), or switch `EMAIL_TRANSPORT=console` in `backend/.env` and restart the backend.
- **Stop Mailpit when finished**:
  ```bash
  docker compose down
  ```

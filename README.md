# TeacherRental

![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase Spark](https://img.shields.io/badge/Firebase-Spark%20(Free%20Tier)-FFCA28?logo=firebase&logoColor=black)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-0F9D58)
![Video](https://img.shields.io/badge/Live%20Class-Jitsi%20Meet-17A0DB)
![Payments](https://img.shields.io/badge/Payments-Demo%20%7C%20Razorpay--Ready-3B5BDB)

**TeacherRental** is a full-stack Android tutoring marketplace built with **Kotlin**, **Jetpack Compose (Material 3)**, and **Firebase Spark (Free Tier)**. It connects **Students**, **Verified Teachers**, and **Admins** in a single app — complete with tutor discovery, booking & checkout, real-time in-app chat, live video classes, teacher verification via Google Drive links, earnings & payout tracking, and a dark-theme Admin Dashboard.

---

## Screenshots & Design Previews

> *UI design references guiding the Jetpack Compose screens (the live app uses INR `₹` pricing and real Firestore data).*

### Student Workspace (Dashboard & Find a Tutor)
![Student UI Preview](docs/screenshots/student-ui-preview.png)

### Admin Panel (Dark Theme Overview)
![Admin Dashboard Preview](docs/screenshots/admin-dashboard-preview.png)

### Admin Controls Overview
![Admin Features Overview](docs/screenshots/admin-features.png)

---

## Features

### Student Workspace
- **Dashboard:** Exam performance chart, syllabus coverage progress ring, grade summary, and upcoming reminders.
- **Find a Tutor:** Search by name or subject, plus dynamic filters for subject, class level, location, and hourly rate (`₹100–₹2,000/hr`).
- **Tutor Profile & Booking:** View bio, qualifications, languages, ratings & reviews; pick subject, date, time slot, and session duration (`1 hr`, `1.5 hr`, `2 hr`).
- **Checkout:** Polished in-app checkout modal (**UPI / Credit & Debit Card / Netbanking**) running in transparent **Demo Mode** on the free Spark tier, with built-in **Razorpay Checkout** support when an external backend URL is configured.
- **Real-Time Chat & Live Video Classes:** Chat directly with the tutor inside each booking (`bookings/{bookingId}/messages`) and join live **Jitsi Meet** or teacher-provided Google Meet/Zoom calls.
- **Class Management:** Upcoming & previous tabs, cancel/reschedule dialogs, tutor rating & reviews, report tutor flow, and payment receipts.

### Teacher Workspace
- **Studio Home:** Live KPIs (upcoming classes, total earnings, rating) and incoming booking requests.
- **Teacher Application (Zero Paid Storage):** Submit qualifications, subjects, classes, languages, hourly rate (`₹`), and **Google Drive verification links** — no paid Firebase Cloud Storage required.
- **Availability & Holidays:** Toggle availability, manage time slots, and block holiday dates.
- **Booking Management:** Accept/reject requests, **real-time chat** with students, auto-generate **Jitsi Meet** links, paste custom **Google Meet / Zoom** links, start classes, and mark sessions complete.
- **Earnings & Payouts:** Gross revenue, platform commission breakdown (calculated from `PAID` payments only), net earnings, and validated payout requests.
- **Profile Editing:** Update bio, subjects, classes, languages, location, and rate (subject changes automatically trigger admin re-verification).

### Admin Panel (Dark Theme)
- Full control over **Dashboard Overview**, **Teacher Verification** (clickable Drive links), **User Management**, **Booking Management**, **Payments & Payouts** (reference IDs, refunds, status updates), **Reports & Complaints**, **Subjects Catalog**, **Platform Settings** (brokerage %, cancellation window, auto-approve toggle), **Broadcast Announcements**, and **Audit Logs** — summarized in the [Admin Controls Overview](#admin-controls-overview) above.

---

## How Booking, Chat & Video Work

```mermaid
flowchart LR
    A["Student Picks Tutor & Slot"] --> B["Checkout (Demo Mode or Razorpay)"]
    B --> C["Firestore: booking + payment saved"]
    C --> D["Teacher Accepts Booking"]
    D --> E["Real-Time Booking Chat"]
    D --> F["Jitsi Meet / Google Meet Link"]
    E --> G["Session Completed"]
    F --> G
    G --> H["Rating, Earnings & Admin Analytics"]
```

---

## Website, Terms & Policies

The [`website/`](website/) folder contains the companion static site for TeacherRental. **[`website/terms.html`](website/terms.html)** ties all policy and info pages together in one place via its header and footer navigation:

| Page | Purpose |
| :--- | :--- |
| **[`website/terms.html`](website/terms.html)** | **Terms & Conditions hub** — service overview, accounts, INR bookings & payments, conduct & safety, and links to all other pages |
| [`website/index.html`](website/index.html) | Landing page, how it works, typical INR hourly rates |
| [`website/privacy.html`](website/privacy.html) | Privacy Policy (Firebase Auth, Firestore, Razorpay, data deletion) |
| [`website/refund.html`](website/refund.html) | Cancellation, Refund & Shipping Policy (digital delivery) |
| [`website/contact.html`](website/contact.html) | Support & business contact details *(replace placeholders before publishing)* |

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & UI** | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| **Architecture** | Clean Architecture (`feature`, `domain`, `data`, `core`, `di`) + MVVM + StateFlow |
| **Auth** | Firebase Authentication (Email/Password, Google Credential Manager, Phone OTP) + Admin Custom Claims (`{ "admin": true }`) |
| **Database & Chat** | Cloud Firestore (named database `asia-south2`, **Spark free tier**) with real-time snapshot listeners |
| **Notifications** | Firebase Cloud Messaging (FCM) |
| **Document Verification** | Google Drive links (replaces paid Firebase Cloud Storage) |
| **Video Classes** | Jitsi Meet (`https://meet.jit.si/TeacherRental-<bookingId>`) + custom Google Meet / Zoom link support |
| **Payments** | In-app Demo Checkout (default, free) + `com.razorpay:checkout:1.6.41` ready via optional `payment-backend/` |

---

## Project Structure

```text
TeacherRental/
├── app/
│   ├── build.gradle.kts                  # Compose, Firebase Spark BOM, Razorpay SDK, BuildConfig keys
│   ├── google-services.json              # Your Firebase config (gitignored; optional for Preview Mode)
│   └── src/main/java/com/teacherrental/
│       ├── core/                         # Navigation graphs, theme, charts, BookingChatDialog, validators, DateUtils (₹)
│       ├── data/                         # DTOs, mappers, Firebase/Razorpay data sources, repositories, InMemoryDataStore
│       ├── di/                           # AppModule, FirebaseModule (asia-south2), RepositoryModule
│       ├── domain/                       # Models, repository interfaces, use cases
│       ├── feature/                      # auth, student, teacher, admin, profile screens & ViewModels
│       ├── MainActivity.kt               # Hosts AppNavGraph + Razorpay PaymentResultWithDataListener
│       └── TeacherRentalApp.kt           # Initializes Firebase & preloads Razorpay Checkout
├── docs/screenshots/                     # UI previews & admin features overview used in this README
├── firebase/
│   ├── firestore.rules                   # Role-based rules including booking chat & Spark demo safeguards
│   └── firestore.indexes.json
├── firebase.json                         # Targets Firestore database `asia-south2` only
├── payment-backend/                      # Optional serverless Razorpay backend + `scripts/make-admin.mjs`
└── website/                              # Static companion site (`terms.html`, `index.html`, `privacy.html`, `refund.html`, `contact.html`)
```

---

## 100% Free Setup (No Credit Card Needed)

The app automatically detects `app/google-services.json` at build time and runtime:
- **With `app/google-services.json`**: Connects directly to Firebase Auth (Email, Google, Phone OTP), Cloud Firestore (`asia-south2`), and FCM on the **free Spark plan**.
- **Without `app/google-services.json`**: Runs seamlessly in local preview mode with seeded sample data and quick workspace buttons (**Student / Teacher / Admin**).

### 1. Deploy Firestore Rules & Indexes (Free)
```bash
firebase deploy --only firestore:rules,firestore:indexes
```

### 2. Optional: Real Razorpay Payments (When Ready to Launch)
The app already ships with the Razorpay Android SDK (`com.razorpay:checkout:1.6.41`) and an optional backend in `payment-backend/`.
- **Without `PAYMENT_BACKEND_URL` set**: Uses the in-app **Demo Checkout** (clearly labeled *"Demo Mode — no real money charged"*) and saves bookings + `demo_pay_...` payment records in Firestore.
- **With `PAYMENT_BACKEND_URL` + `RAZORPAY_KEY_ID` set in `gradle.properties`**: Automatically switches to real **Razorpay Checkout**. See [payment-backend/README.md](payment-backend/README.md). *(Lock down client `bookings`/`payments` creation to `allow create: if false;` in [firestore.rules](firebase/firestore.rules) when going live.)*

### 3. Log In as Admin
Sign in normally with your Gmail that has the `{ "admin": true }` custom claim (or run `node payment-backend/scripts/make-admin.mjs your-email@example.com`). The app opens the dark **Admin Panel** automatically.

---

## Build

```bash
gradle :app:assembleDebug
```
(Or open `TeacherRental/` directly in Android Studio.)

---

## Security Notes
- **Role-based Firestore rules** protect user profiles, teacher verification, payment reads (student, teacher, admin only), admin audit logs, and per-booking chat rooms (`bookings/{bookingId}/messages`).
- **Secrets excluded via `.gitignore`:** `app/google-services.json`, `service-account*.json`, and `.env` files are never committed.

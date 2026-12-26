# TeacherRental

A complete Jetpack Compose Android application with a layered Clean Architecture (`feature`, `domain`, `data`, `core`, `di`) running **100% FREE on Firebase Spark** (Auth, Cloud Firestore `asia-south2`, Cloud Messaging) — zero paid Cloud Storage, zero Cloud Functions, and zero external hosting required to run and demo every workflow end-to-end.

## Architecture Overview

- **Student Workspace**: Dashboard (performance chart, syllabus ring, reminders), Find a Tutor (dynamic subjects, class/location/INR price filters), Tutor Profile & Booking (date/slot/duration picker, in-app Demo Checkout with UPI/Card/Netbanking or optional Razorpay Live Checkout, **real-time booking chat**, **live Jitsi Meet / custom video call links**, reschedule dialog, rating & reviews, report teacher), Profile & Notifications.
- **Teacher Workspace**: Studio Home (KPIs & incoming requests), Teacher Application (Google Drive verification link input), Availability & Holidays management, Bookings management (accept/reject, **real-time chat**, **auto Jitsi Meet + paste custom Google Meet/Zoom link**, start class, complete), Earnings & Payouts (commission breakdown + payout request validation), Profile editing (subject changes trigger re-verification).
- **Admin Panel (Dark Theme)**: Dashboard Overview (KPIs, activity line chart, dynamic subject demand pie chart, audit logs), Teacher Verification (clickable Drive links, approve/reject/suspend), User Management (search, role filter, suspend/activate), Booking Management (filters, confirm/complete/dispute/cancel), Payments & Payouts (reference IDs, mark paid, refund, approve payouts), Reports & Complaints, Platform Settings (brokerage %, cancellation policy, auto-approve toggle, subjects catalog, broadcast announcements).

## 100% Free Setup (No Credit Card Needed)

The app automatically detects `app/google-services.json` at build time and runtime:
- **With `app/google-services.json`**: Connects directly to Firebase Auth (Email, Google, Phone OTP), Cloud Firestore (`asia-south2`), and FCM on the **free Spark plan**.
- **Without `app/google-services.json`**: Runs seamlessly in local preview mode with seeded sample data so every screen can be inspected immediately.

### 1. Deploy Firestore Rules & Indexes (Free)
```bash
firebase deploy --only firestore:rules,firestore:indexes
```

### 2. Optional: Real Razorpay Payments (When Ready to Launch)
The app already ships with the Razorpay Android SDK (`com.razorpay:checkout:1.6.41`) and an optional backend in `payment-backend/`.
- **Without `PAYMENT_BACKEND_URL` set**: Uses the polished in-app **Demo Checkout** (clearly labeled *"Demo Mode — no real money charged"*) and saves real bookings + `demo_pay_...` payment records in Firestore.
- **With `PAYMENT_BACKEND_URL` + `RAZORPAY_KEY_ID` set in `gradle.properties`**: Automatically switches to real **Razorpay Checkout**. See [payment-backend/README.md](payment-backend/README.md).

### 3. Log In as Admin
Sign in normally with your Gmail that has `{ "admin": true }` custom claim (or run `node payment-backend/scripts/make-admin.mjs your-email@example.com`). The app opens the dark **Admin Panel** automatically.

## Build

```bash
./gradlew :app:assembleDebug
```
(Or open `TeacherRental/` directly in Android Studio.)

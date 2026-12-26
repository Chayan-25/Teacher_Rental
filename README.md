# TeacherRental

A complete Jetpack Compose Android application with a layered Clean Architecture (`feature`, `domain`, `data`, `core`, `di`), **Firebase Spark (Free Tier)** integration (Auth, Cloud Firestore, Cloud Messaging), **Google Drive links** for teacher verification docs (no paid Cloud Storage needed), and **Razorpay Checkout** backed by a free Vercel serverless backend (`payment-backend/`).

## Architecture Overview

- **Student Workspace**: Dashboard (performance chart, syllabus ring, reminders), Find a Tutor (dynamic subjects, class/location/INR price filters), Tutor Profile & Booking (date/slot/duration picker, Razorpay Checkout, reschedule dialog, join meeting link, rating & reviews, report teacher), Profile & Notifications.
- **Teacher Workspace**: Studio Home (KPIs & incoming requests), Teacher Application (Google Drive verification link input), Availability & Holidays management, Bookings management (accept/reject, generate & start meeting links, complete), Earnings & Payouts (commission breakdown + payout request validation), Profile editing (subject changes trigger re-verification).
- **Admin Panel (Dark Theme)**: Dashboard Overview (KPIs, activity line chart, dynamic subject demand pie chart, audit logs), Teacher Verification (clickable Drive links, approve/reject/suspend), User Management (search, role filter, suspend/activate), Booking Management (filters, confirm/complete/dispute/cancel), Payments & Payouts (Razorpay payment IDs, mark paid, refund, approve payouts), Reports & Complaints, Platform Settings (brokerage %, cancellation policy, auto-approve toggle, subjects catalog, broadcast announcements).

## Free Setup (No Credit Card / No Firebase Blaze Needed)

The app automatically detects `app/google-services.json` at build time and runtime:
- **With `app/google-services.json`**: Connects directly to Firebase Auth (Email, Google, Phone OTP), Cloud Firestore, and FCM on the **free Spark plan**.
- **Without `app/google-services.json`**: Runs seamlessly in local preview mode with seeded sample data so every screen can be inspected immediately.

### 1. Firebase Spark Setup (Free)

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app with package name **`com.teacherrental`**.
3. Download **`google-services.json`** and place it at `TeacherRental/app/google-services.json`.
4. Enable **Authentication** (Email/Password, Google, Phone), **Cloud Firestore**, and **Cloud Messaging**. *(Do NOT enable Cloud Storage or Cloud Functions — not required.)*
5. Deploy free Firestore rules & indexes only:
   ```bash
   firebase deploy --only firestore
   ```

### 2. Connect Razorpay Payments (Free Vercel Backend)

Follow [payment-backend/README.md](payment-backend/README.md) to deploy the 3 serverless endpoints (`create-order`, `verify-payment`, `webhook`) on Vercel's free tier, then add to `gradle.properties`:
```properties
RAZORPAY_KEY_ID=rzp_test_xxxxxxxxxxxxx
PAYMENT_BACKEND_URL=https://your-backend.vercel.app
```

### 3. Log In as Admin (to Review Teacher Requests)

1. Register/sign in once in the app using the email you want as Admin.
2. Download your Firebase service account JSON and save it as `payment-backend/service-account.json`.
3. Run:
   ```bash
   cd payment-backend
   npm install
   node scripts/make-admin.mjs your-email@example.com
   ```
4. Sign **out** and sign **back in** inside the app — it detects `{ "admin": true }` and opens the Admin Panel automatically.

## Build

```bash
./gradlew :app:assembleDebug
```
(Or open `TeacherRental/` directly in Android Studio.)

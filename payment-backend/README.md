# TeacherRental Free Payment Backend (Razorpay + Vercel)

This backend replaces Firebase Cloud Functions so you stay on the **Firebase Spark (free, no credit card)** plan while accepting **real Razorpay payments** securely.

## 1. Make Yourself Admin (for Teacher Requests)
1. Register or sign in once in the Android app with the email you want as Admin.
2. Go to **Firebase Console → Project Settings → Service accounts → Generate new private key**.
3. Save the downloaded file as `payment-backend/service-account.json` *(never commit it to git!)*.
4. Run:
   ```bash
   cd payment-backend
   npm install
   node scripts/make-admin.mjs your-email@example.com
   ```
5. **Sign out** and **sign back in** inside the app — it checks the `{ admin: true }` custom claim and opens the **Admin Panel** automatically, where you can review pending teacher requests and tap their Google Drive links!

## 2. Deploy Razorpay Backend Free on Vercel (No Card Required)
1. Create a free account at [Razorpay](https://razorpay.com/) and copy your **Test Mode** API keys (`RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET`).
2. Push `payment-backend/` (without `service-account.json`) to GitHub, or deploy with `npx vercel`.
3. Add these Environment Variables in Vercel (see `.env.example`):
   - `FIREBASE_PROJECT_ID`
   - `FIREBASE_CLIENT_EMAIL`
   - `FIREBASE_PRIVATE_KEY`
   - `RAZORPAY_KEY_ID`
   - `RAZORPAY_KEY_SECRET`
   - `RAZORPAY_WEBHOOK_SECRET`
4. In **Razorpay Dashboard → Webhooks**, add:
   - URL: `https://<your-vercel-app>.vercel.app/api/webhook`
   - Secret: same value as `RAZORPAY_WEBHOOK_SECRET`
   - Events: `payment.captured`, `payment.failed`, `refund.processed`

## 3. Connect the Android App
Add these two lines to `TeacherRental/gradle.properties`:
```properties
RAZORPAY_KEY_ID=rzp_test_xxxxxxxxxxxxx
PAYMENT_BACKEND_URL=https://<your-vercel-app>.vercel.app
```
*(Never put `RAZORPAY_KEY_SECRET` inside the Android app!)*

Then sync and rebuild the Android app.

## 4. Deploy Free Firestore Rules Only
Since Cloud Storage and Cloud Functions are removed from `firebase.json`:
```bash
firebase deploy --only firestore
```

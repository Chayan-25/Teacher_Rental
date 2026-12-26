/**
 * Grants Admin access (`{ admin: true }` custom claim + Firestore role = "ADMIN")
 * to an existing Firebase Auth user — NO Firebase Blaze / Cloud Functions required!
 *
 * Usage:
 *   1. Download a service account JSON from:
 *      Firebase Console -> Project Settings -> Service accounts -> Generate new private key
 *   2. Save it as `payment-backend/service-account.json` (DO NOT commit it to git!)
 *   3. Register/sign in once in the Android app with the email you want as Admin.
 *   4. Run:
 *      cd payment-backend
 *      npm install
 *      node scripts/make-admin.mjs you@example.com
 *   5. Sign OUT and sign BACK IN inside the Android app -> it opens the Admin Panel automatically!
 */

import fs from "node:fs";
import path from "node:path";
import { cert, initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { getFirestore } from "firebase-admin/firestore";

const target = process.argv[2];
if (!target) {
  console.error("Usage: node scripts/make-admin.mjs <user-email-or-uid>");
  process.exit(1);
}

const keyPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || path.resolve("service-account.json");
if (!fs.existsSync(keyPath)) {
  console.error(
    `Service account JSON not found at: ${keyPath}\n` +
      "Download it from Firebase Console -> Project Settings -> Service accounts -> Generate new private key"
  );
  process.exit(1);
}

const serviceAccount = JSON.parse(fs.readFileSync(keyPath, "utf8"));
initializeApp({ credential: cert(serviceAccount) });

const auth = getAuth();
const databaseId = process.env.FIREBASE_DATABASE_ID || "asia-south2";
const db = getFirestore(databaseId);

const user = target.includes("@")
  ? await auth.getUserByEmail(target)
  : await auth.getUser(target);

await auth.setCustomUserClaims(user.uid, { admin: true });
await db.collection("users").doc(user.uid).set(
  {
    uid: user.uid,
    email: user.email ?? "",
    name: user.displayName ?? user.email?.split("@")[0] ?? "Admin",
    role: "ADMIN",
    status: "ACTIVE",
  },
  { merge: true }
);

console.log(`SUCCESS! ${user.email || user.uid} (uid: ${user.uid}) is now an ADMIN.`);
console.log("Sign OUT and sign BACK IN on the Android app to open the Admin Panel.");

import { initializeApp, cert, getApps } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import { getAuth } from "firebase-admin/auth";

if (getApps().length === 0) {
  const projectId = process.env.FIREBASE_PROJECT_ID;
  const clientEmail = process.env.FIREBASE_CLIENT_EMAIL;
  const privateKey = process.env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, "\n");

  if (!projectId || !clientEmail || !privateKey) {
    throw new Error(
      "Missing Firebase Admin env vars: FIREBASE_PROJECT_ID, FIREBASE_CLIENT_EMAIL, FIREBASE_PRIVATE_KEY"
    );
  }

  initializeApp({
    credential: cert({ projectId, clientEmail, privateKey }),
  });
}

const databaseId = process.env.FIREBASE_DATABASE_ID || "asia-south2";
export const db = getFirestore(databaseId);
export const authAdmin = getAuth();

export function computeCommission(amount: number, brokeragePercent: number) {
  const safePercent = Math.min(Math.max(brokeragePercent, 0), 50);
  const commission = Math.round(amount * (safePercent / 100) * 100) / 100;
  const teacherNet = Math.round((amount - commission) * 100) / 100;
  return { commission, teacherNet, brokeragePercent: safePercent };
}

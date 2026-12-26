import * as admin from "firebase-admin";
import { CallableRequest, HttpsError } from "firebase-functions/v2/https";

if (!admin.apps.length) {
  admin.initializeApp();
}

export const db = admin.firestore();
export const authAdmin = admin.auth();

export function verifyAdmin(request: CallableRequest<unknown>): string {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication is required.");
  }
  if (request.auth.token.admin !== true) {
    throw new HttpsError("permission-denied", "Admin privileges required.");
  }
  return request.auth.uid;
}

export async function writeAuditLog(action: string, actor: string, target: string): Promise<void> {
  const id = `log_${Date.now()}`;
  await db.collection("auditLogs").doc(id).set({
    id,
    action,
    actor,
    target,
    timestamp: new Date().toISOString(),
  });
}

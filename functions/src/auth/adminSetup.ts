import { onCall, HttpsError } from "firebase-functions/v2/https";
import { authAdmin, db, verifyAdmin, writeAuditLog } from "../utils/verifyAdmin";

/**
 * Grants or revokes the Firebase Admin custom claim (`{ admin: true }`).
 * Bootstrap the very first admin locally using the Firebase Admin SDK script.
 */
export const adminSetup = onCall(async (request) => {
  const actorUid = verifyAdmin(request);
  const { targetUid, isAdmin } = request.data as { targetUid?: string; isAdmin?: boolean };

  if (!targetUid) {
    throw new HttpsError("invalid-argument", "targetUid is required.");
  }

  await authAdmin.setCustomUserClaims(targetUid, { admin: Boolean(isAdmin) });
  await db.collection("users").doc(targetUid).set(
    { role: isAdmin ? "ADMIN" : "STUDENT" },
    { merge: true }
  );
  await writeAuditLog(
    isAdmin ? "Granted admin custom claim" : "Revoked admin custom claim",
    actorUid,
    targetUid
  );
  return { success: true, targetUid, admin: Boolean(isAdmin) };
});

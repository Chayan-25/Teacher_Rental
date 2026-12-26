import { onCall, HttpsError } from "firebase-functions/v2/https";
import { authAdmin, db, verifyAdmin, writeAuditLog } from "../utils/verifyAdmin";

export const setUserRole = onCall(async (request) => {
  const actorUid = verifyAdmin(request);
  const { uid, role } = request.data as { uid?: string; role?: string };

  if (!uid || !role || !["STUDENT", "TEACHER", "ADMIN"].includes(role)) {
    throw new HttpsError("invalid-argument", "Valid uid and role are required.");
  }

  await db.collection("users").doc(uid).update({ role });
  await authAdmin.setCustomUserClaims(uid, { admin: role === "ADMIN" });
  await writeAuditLog(`Updated role to ${role}`, actorUid, uid);

  return { success: true, uid, role };
});

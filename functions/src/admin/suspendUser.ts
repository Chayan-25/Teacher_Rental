import { onCall, HttpsError } from "firebase-functions/v2/https";
import { authAdmin, db, verifyAdmin, writeAuditLog } from "../utils/verifyAdmin";

export const suspendUser = onCall(async (request) => {
  const actorUid = verifyAdmin(request);
  const { uid, suspend } = request.data as { uid?: string; suspend?: boolean };

  if (!uid) {
    throw new HttpsError("invalid-argument", "uid is required.");
  }

  const nextStatus = suspend ? "SUSPENDED" : "ACTIVE";
  await db.collection("users").doc(uid).update({ status: nextStatus });
  await authAdmin.updateUser(uid, { disabled: Boolean(suspend) });
  await writeAuditLog(`${suspend ? "Suspended" : "Reactivated"} user`, actorUid, uid);

  return { success: true, uid, status: nextStatus };
});

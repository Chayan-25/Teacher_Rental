import { onCall, HttpsError } from "firebase-functions/v2/https";
import { db, verifyAdmin, writeAuditLog } from "../utils/verifyAdmin";

export const rejectTeacher = onCall(async (request) => {
  const actorUid = verifyAdmin(request);
  const { uid, reason } = request.data as { uid?: string; reason?: string };
  if (!uid) {
    throw new HttpsError("invalid-argument", "Teacher application uid is required.");
  }

  await db.collection("teacherApplications").doc(uid).update({
    status: "REJECTED",
    rejectionReason: reason ?? "",
  });
  await writeAuditLog("Rejected teacher application", actorUid, uid);

  return { success: true, uid };
});

import { onCall, HttpsError } from "firebase-functions/v2/https";
import { db, verifyAdmin, writeAuditLog } from "../utils/verifyAdmin";

export const approveTeacher = onCall(async (request) => {
  const actorUid = verifyAdmin(request);
  const { uid } = request.data as { uid?: string };
  if (!uid) {
    throw new HttpsError("invalid-argument", "Teacher application uid is required.");
  }

  const appRef = db.collection("teacherApplications").doc(uid);
  const snap = await appRef.get();
  if (!snap.exists) {
    throw new HttpsError("not-found", "Teacher application not found.");
  }

  const app = snap.data()!;
  await appRef.update({ status: "APPROVED" });
  await db.collection("teachers").doc(uid).set(
    {
      uid,
      name: app.applicantName ?? "Teacher",
      bio: app.qualifications ?? "",
      subjects: app.subjects ?? [],
      classesTaught: app.classesTaught ?? [],
      languages: app.languages ?? ["English"],
      location: "Remote",
      hourlyRate: Number(app.hourlyRate ?? 30),
      rating: 5.0,
      reviewCount: 0,
      verified: true,
      isAvailable: true,
      qualifications: app.qualifications ?? "",
    },
    { merge: true }
  );
  await db.collection("users").doc(uid).set({ role: "TEACHER" }, { merge: true });
  await writeAuditLog("Approved teacher application", actorUid, app.applicantName ?? uid);

  return { success: true, uid };
});

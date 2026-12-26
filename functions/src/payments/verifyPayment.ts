import { onCall, HttpsError } from "firebase-functions/v2/https";
import { db, verifyAdmin, writeAuditLog } from "../utils/verifyAdmin";

export const verifyPayment = onCall(async (request) => {
  const actorUid = verifyAdmin(request);
  const { paymentId, status } = request.data as { paymentId?: string; status?: string };

  if (!paymentId || !status || !["PAID", "PENDING", "REFUNDED"].includes(status)) {
    throw new HttpsError("invalid-argument", "Valid paymentId and status are required.");
  }

  await db.collection("payments").doc(paymentId).update({ status });
  await writeAuditLog(`Payment marked ${status}`, actorUid, paymentId);

  return { success: true, paymentId, status };
});

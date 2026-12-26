import crypto from "crypto";
import { db } from "./_lib/firebaseAdmin";
import { ApiRequest, ApiResponse, parseJsonBody, setCorsHeaders, verifyBearerToken } from "./_lib/http";

interface VerifyPaymentBody {
  bookingId?: string;
  paymentId?: string;
  razorpay_order_id?: string;
  razorpay_payment_id?: string;
  razorpay_signature?: string;
}

export default async function handler(req: ApiRequest, res: ApiResponse) {
  setCorsHeaders(res);
  if (req.method === "OPTIONS") {
    return res.status(204).json({});
  }
  if (req.method !== "POST") {
    return res.status(405).json({ error: "Method not allowed." });
  }

  let uid: string;
  try {
    uid = await verifyBearerToken(req);
  } catch {
    return res.status(401).json({ error: "Unauthorized." });
  }

  const keySecret = process.env.RAZORPAY_KEY_SECRET;
  if (!keySecret) {
    return res.status(500).json({ error: "RAZORPAY_KEY_SECRET is not configured." });
  }

  const body = parseJsonBody<VerifyPaymentBody>(req);
  const {
    bookingId,
    paymentId,
    razorpay_order_id: orderId,
    razorpay_payment_id: rzpPaymentId,
    razorpay_signature: signature,
  } = body;

  if (!bookingId || !paymentId || !orderId || !rzpPaymentId || !signature) {
    return res.status(400).json({ error: "Missing Razorpay verification fields." });
  }

  try {
    const paymentRef = db.collection("payments").doc(paymentId);
    const paymentSnap = await paymentRef.get();
    if (!paymentSnap.exists) {
      return res.status(404).json({ error: "Payment record not found." });
    }

    const payment = paymentSnap.data()!;
    if (payment.studentId && payment.studentId !== uid) {
      return res.status(403).json({ error: "You are not authorized to verify this payment." });
    }
    if (payment.gatewayOrderId && payment.gatewayOrderId !== orderId) {
      return res.status(400).json({ error: "Order ID mismatch." });
    }

    const expectedSignature = crypto
      .createHmac("sha256", keySecret)
      .update(`${orderId}|${rzpPaymentId}`)
      .digest("hex");

    const sigBuf = Buffer.from(signature, "utf8");
    const expectedBuf = Buffer.from(expectedSignature, "utf8");
    const isValid = sigBuf.length === expectedBuf.length && crypto.timingSafeEqual(sigBuf, expectedBuf);

    if (!isValid) {
      return res.status(400).json({ error: "Invalid Razorpay payment signature." });
    }

    await paymentRef.update({
      status: "PAID",
      gatewayOrderId: orderId,
      gatewayPaymentId: rzpPaymentId,
    });

    const logId = `log_${Date.now()}`;
    await db.collection("auditLogs").doc(logId).set({
      id: logId,
      action: "Payment verified via Razorpay",
      actor: uid,
      target: `${paymentId} (${rzpPaymentId})`,
      timestamp: new Date().toLocaleString("en-IN", {
        month: "short",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
      }),
    });

    return res.status(200).json({
      success: true,
      bookingId,
      paymentId,
      status: "PAID",
    });
  } catch (error) {
    console.error("verify-payment error:", error);
    return res.status(500).json({ error: "Failed to verify payment." });
  }
}

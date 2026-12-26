import crypto from "crypto";
import { db } from "./_lib/firebaseAdmin";
import { ApiRequest, ApiResponse, readRawBody } from "./_lib/http";

// Disable Vercel automatic body parsing so we can verify the exact raw webhook payload
export const config = {
  api: {
    bodyParser: false,
  },
};

export default async function handler(req: ApiRequest, res: ApiResponse) {
  if (req.method !== "POST") {
    return res.status(405).json({ error: "Method not allowed." });
  }

  const webhookSecret = process.env.RAZORPAY_WEBHOOK_SECRET;
  if (!webhookSecret) {
    return res.status(500).json({ error: "RAZORPAY_WEBHOOK_SECRET is not configured." });
  }

  const signature = req.headers["x-razorpay-signature"];
  if (!signature || typeof signature !== "string") {
    return res.status(400).json({ error: "Missing x-razorpay-signature header." });
  }

  try {
    const rawBody = await readRawBody(req);
    const expected = crypto
      .createHmac("sha256", webhookSecret)
      .update(rawBody)
      .digest("hex");

    const sigBuf = Buffer.from(signature, "utf8");
    const expectedBuf = Buffer.from(expected, "utf8");
    const isValid = sigBuf.length === expectedBuf.length && crypto.timingSafeEqual(sigBuf, expectedBuf);

    if (!isValid) {
      return res.status(400).json({ error: "Invalid webhook signature." });
    }

    const event = JSON.parse(rawBody) as {
      event?: string;
      payload?: {
        payment?: {
          entity?: {
            id?: string;
            order_id?: string;
            notes?: { paymentId?: string; bookingId?: string };
          };
        };
        refund?: {
          entity?: {
            payment_id?: string;
          };
        };
      };
    };

    const paymentEntity = event.payload?.payment?.entity;
    const paymentId = paymentEntity?.notes?.paymentId;

    if (event.event === "payment.captured" && paymentId) {
      await db.collection("payments").doc(paymentId).set(
        {
          status: "PAID",
          gatewayOrderId: paymentEntity?.order_id ?? "",
          gatewayPaymentId: paymentEntity?.id ?? "",
        },
        { merge: true }
      );
    } else if (event.event === "payment.failed" && paymentId) {
      const snap = await db.collection("payments").doc(paymentId).get();
      if (snap.exists && snap.data()?.status !== "PAID") {
        await db.collection("payments").doc(paymentId).update({
          status: "PENDING",
          gatewayPaymentId: paymentEntity?.id ?? "",
        });
      }
    } else if (event.event === "refund.processed") {
      const rzpPaymentId = event.payload?.refund?.entity?.payment_id;
      if (rzpPaymentId) {
        const matches = await db
          .collection("payments")
          .where("gatewayPaymentId", "==", rzpPaymentId)
          .limit(1)
          .get();
        if (!matches.empty) {
          await matches.docs[0].ref.update({ status: "REFUNDED" });
        }
      }
    }

    return res.status(200).json({ received: true });
  } catch (error) {
    console.error("webhook error:", error);
    return res.status(500).json({ error: "Webhook processing failed." });
  }
}

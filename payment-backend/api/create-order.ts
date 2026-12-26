import Razorpay from "razorpay";
import { computeCommission, db } from "./_lib/firebaseAdmin";
import { ApiRequest, ApiResponse, parseJsonBody, setCorsHeaders, verifyBearerToken } from "./_lib/http";

interface CreateOrderBody {
  teacherId?: string;
  subject?: string;
  date?: string;
  time?: string;
  durationHours?: number;
}

export default async function handler(req: ApiRequest, res: ApiResponse) {
  setCorsHeaders(res);
  if (req.method === "OPTIONS") {
    return res.status(204).json({});
  }
  if (req.method !== "POST") {
    return res.status(405).json({ error: "Method not allowed." });
  }

  let studentUid: string;
  try {
    studentUid = await verifyBearerToken(req);
  } catch {
    return res.status(401).json({ error: "Please sign in to create a booking order." });
  }

  const keyId = process.env.RAZORPAY_KEY_ID;
  const keySecret = process.env.RAZORPAY_KEY_SECRET;
  if (!keyId || !keySecret) {
    return res.status(500).json({ error: "Razorpay API keys are not configured on the server." });
  }

  const data = parseJsonBody<CreateOrderBody>(req);
  const durationHours = Number(data.durationHours ?? 0);
  if (!data.teacherId || !data.date || !data.time || !Number.isFinite(durationHours) || durationHours <= 0 || durationHours > 8) {
    return res.status(400).json({ error: "Missing or invalid booking details." });
  }

  try {
    const [teacherSnap, studentSnap, settingsSnap] = await Promise.all([
      db.collection("teachers").doc(data.teacherId).get(),
      db.collection("users").doc(studentUid).get(),
      db.collection("settings").doc("platform").get(),
    ]);

    if (!teacherSnap.exists) {
      return res.status(404).json({ error: "Teacher not found." });
    }

    const teacher = teacherSnap.data()!;
    if (teacher.isAvailable === false) {
      return res.status(409).json({ error: "This teacher is currently unavailable." });
    }

    const hourlyRate = Number(teacher.hourlyRate ?? 0);
    if (!Number.isFinite(hourlyRate) || hourlyRate <= 0) {
      return res.status(400).json({ error: "Invalid teacher hourly rate." });
    }

    const student = studentSnap.data() ?? {};
    const brokeragePercent = Number(settingsSnap.data()?.brokeragePercent ?? 15);
    const totalAmount = Math.round(hourlyRate * durationHours * 100) / 100;
    const amountPaise = Math.round(totalAmount * 100);
    if (amountPaise < 100) {
      return res.status(400).json({ error: "Minimum payable amount is ₹1." });
    }

    const { commission, teacherNet } = computeCommission(totalAmount, brokeragePercent);
    const suffix = `${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
    const bookingId = `bk_${suffix}`;
    const paymentId = `pay_${suffix}`;
    const subject = data.subject || teacher.subjects?.[0] || "Tutoring Session";
    const teacherName = teacher.name ?? "Teacher";
    const studentName = student.name ?? "Student";

    const razorpay = new Razorpay({ key_id: keyId, key_secret: keySecret });
    const order = await razorpay.orders.create({
      amount: amountPaise,
      currency: "INR",
      receipt: paymentId,
      notes: {
        bookingId,
        paymentId,
        studentId: studentUid,
        teacherId: data.teacherId,
        subject,
      },
    });

    const createdAt = new Date().toLocaleString("en-IN", {
      month: "short",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });

    await Promise.all([
      db.collection("bookings").doc(bookingId).set({
        bookingId,
        studentId: studentUid,
        studentName,
        teacherId: data.teacherId,
        teacherName,
        subject,
        date: data.date,
        time: data.time,
        durationHours,
        totalAmount,
        status: "PENDING",
        meetingLink: null,
        studentRated: false,
      }),
      db.collection("payments").doc(paymentId).set({
        paymentId,
        bookingId,
        studentId: studentUid,
        studentName,
        teacherId: data.teacherId,
        teacherName,
        amount: totalAmount,
        commission,
        teacherNet,
        status: "PENDING",
        createdAt,
        gatewayOrderId: order.id,
        gatewayPaymentId: "",
      }),
    ]);

    return res.status(200).json({
      bookingId,
      paymentId,
      orderId: order.id,
      amountPaise,
      currency: "INR",
      keyId,
      description: `${subject} with ${teacherName} (${durationHours} hr)`,
    });
  } catch (error) {
    console.error("create-order error:", error);
    return res.status(500).json({ error: "Failed to create Razorpay order." });
  }
}

import { onCall, HttpsError } from "firebase-functions/v2/https";
import { db } from "../utils/verifyAdmin";
import { computeCommission } from "../payments/calculateCommission";

export const createBooking = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Please sign in to book a session.");
  }

  const data = request.data as {
    teacherId?: string;
    subject?: string;
    date?: string;
    time?: string;
    durationHours?: number;
  };

  if (!data.teacherId || !data.date || !data.time || !data.durationHours || data.durationHours <= 0) {
    throw new HttpsError("invalid-argument", "Missing or invalid booking details.");
  }

  const [teacherSnap, studentSnap, settingsSnap] = await Promise.all([
    db.collection("teachers").doc(data.teacherId).get(),
    db.collection("users").doc(request.auth.uid).get(),
    db.collection("settings").doc("platform").get(),
  ]);

  if (!teacherSnap.exists) {
    throw new HttpsError("not-found", "Teacher not found.");
  }

  const teacher = teacherSnap.data()!;
  const student = studentSnap.data() ?? {};
  const brokeragePercent = Number(settingsSnap.data()?.brokeragePercent ?? 15);
  const totalAmount = Number(teacher.hourlyRate ?? 0) * Number(data.durationHours);
  const { commission, teacherNet } = computeCommission(totalAmount, brokeragePercent);

  const bookingId = `bk_${Date.now()}`;
  const paymentId = `pay_${Date.now()}`;

  await db.collection("bookings").doc(bookingId).set({
    bookingId,
    studentId: request.auth.uid,
    studentName: student.name ?? "Student",
    teacherId: data.teacherId,
    teacherName: teacher.name ?? "Teacher",
    subject: data.subject ?? (teacher.subjects?.[0] ?? "General"),
    date: data.date,
    time: data.time,
    durationHours: data.durationHours,
    totalAmount,
    status: "PENDING",
    meetingLink: null,
    studentRated: false,
  });

  await db.collection("payments").doc(paymentId).set({
    paymentId,
    bookingId,
    studentName: student.name ?? "Student",
    teacherId: data.teacherId,
    teacherName: teacher.name ?? "Teacher",
    amount: totalAmount,
    commission,
    teacherNet,
    status: "PENDING",
    createdAt: new Date().toISOString(),
  });

  return { bookingId, paymentId, totalAmount, commission, teacherNet };
});

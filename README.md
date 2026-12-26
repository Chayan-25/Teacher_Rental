# TeacherRental

A complete Jetpack Compose Android application with a layered Clean Architecture (`feature`, `domain`, `data`, `core`, `di`), **Firebase Spark (Free Tier)** integration (Auth, Cloud Firestore, Cloud Messaging), **Google Drive links** for teacher verification docs (no paid Cloud Storage needed), and **Razorpay Checkout** backed by a free Vercel serverless backend (`payment-backend/`).

## Architecture Overview

- **Student Workspace**: Dashboard (performance chart, syllabus ring, reminders), Find a Tutor (dynamic subjects, class/location/INR price filters), Tutor Profile & Booking (date/slot/duration picker, Razorpay Checkout, reschedule dialog, join meeting link, rating & reviews, report teacher), Profile & Notifications.
- **Teacher Workspace**: Studio Home (KPIs & incoming requests), Teacher Application (Google Drive verification link input), Availability & Holidays management, Bookings management (accept/reject, generate & start meeting links, complete), Earnings & Payouts (commission breakdown + payout request validation), Profile editing (subject changes trigger re-verification).
- **Admin Panel (Dark Theme)**: Dashboard Overview (KPIs, activity line chart, dynamic subject demand pie chart, audit logs), Teacher Verification (clickable Drive links, approve/reject/suspend), User Management (search, role filter, suspend/activate), Booking Management (filters, confirm/complete/dispute/cancel), Payments & Payouts (Razorpay payment IDs, mark paid, refund, approve payouts), Reports & Complaints, Platform Settings (brokerage %, cancellation policy, auto-approve toggle, subjects catalog, broadcast announcements).


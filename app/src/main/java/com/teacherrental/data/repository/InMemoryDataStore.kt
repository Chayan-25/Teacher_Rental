package com.teacherrental.data.repository

import com.teacherrental.domain.model.AccountStatus
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.AuditLogEntry
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.ChatMessage
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutRequest
import com.teacherrental.domain.model.PayoutStatus
import com.teacherrental.domain.model.PlatformSettings
import com.teacherrental.domain.model.ReportItem
import com.teacherrental.domain.model.ReportStatus
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.SubjectItem
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Shared in-memory store powering the UI-first build before database integration.
 */
object InMemoryDataStore {

    val studentUser = User(
        uid = "stu_01",
        name = "Aarav Sharma",
        email = "student@teacherrental.com",
        role = UserRole.STUDENT,
        phone = "+91 98765 43210",
        status = AccountStatus.ACTIVE
    )

    val teacherUser = User(
        uid = "tea_01",
        name = "Digory Kirke",
        email = "teacher@teacherrental.com",
        role = UserRole.TEACHER,
        phone = "+91 98111 22334",
        status = AccountStatus.ACTIVE
    )

    val adminUser = User(
        uid = "adm_01",
        name = "Admin User",
        email = "admin@teacherrental.com",
        role = UserRole.ADMIN,
        phone = "+91 90000 11111",
        status = AccountStatus.ACTIVE
    )

    val currentUser = MutableStateFlow<User?>(null)

    val users = MutableStateFlow(
        listOf(
            studentUser,
            User("stu_02", "Neha Verma", "neha@example.com", UserRole.STUDENT, "+91 98220 11223"),
            User("stu_03", "Rohan Das", "rohan@example.com", UserRole.STUDENT, "+91 98330 44556"),
            teacherUser,
            User("tea_02", "Mathew Simons", "mathew@example.com", UserRole.TEACHER, "+91 98440 77889"),
            User("tea_03", "Christina Sanders", "christina@example.com", UserRole.TEACHER, "+91 98550 99001"),
            adminUser
        )
    )

    val teachers = MutableStateFlow(
        listOf(
            Teacher(
                uid = "tea_01",
                name = "Digory Kirke",
                bio = "M.Sc. Mathematics & Physics educator with 8+ years preparing students for board and competitive exams.",
                subjects = listOf("Maths", "Science", "Physics"),
                classesTaught = listOf("Class 9", "Class 10", "Class 11", "Class 12"),
                languages = listOf("English", "Hindi"),
                location = "Bengaluru",
                hourlyRate = 500.0,
                rating = 4.9,
                reviewCount = 42,
                verified = true,
                isAvailable = true,
                qualifications = "M.Sc. Applied Mathematics, B.Ed."
            ),
            Teacher(
                uid = "tea_02",
                name = "Mathew Simons",
                bio = "Cambridge-certified English Literature and Academic Writing coach.",
                subjects = listOf("English", "Literature"),
                classesTaught = listOf("Class 6", "Class 8", "Class 10", "IELTS"),
                languages = listOf("English"),
                location = "Mumbai",
                hourlyRate = 400.0,
                rating = 4.8,
                reviewCount = 29,
                verified = true,
                isAvailable = true,
                qualifications = "M.A. English Literature, CELTA"
            ),
            Teacher(
                uid = "tea_03",
                name = "James Blunt",
                bio = "Specializing in Biology & Organic Chemistry conceptual mastery and NEET foundation.",
                subjects = listOf("Biology", "Chemistry"),
                classesTaught = listOf("Class 11", "Class 12", "NEET"),
                languages = listOf("English"),
                location = "Delhi",
                hourlyRate = 600.0,
                rating = 4.7,
                reviewCount = 19,
                verified = true,
                isAvailable = false,
                qualifications = "M.Sc. Biotechnology"
            ),
            Teacher(
                uid = "tea_04",
                name = "Christina Sanders",
                bio = "Full-stack engineer teaching Python, Kotlin, and Data Structures.",
                subjects = listOf("Computers", "Python", "DSA"),
                classesTaught = listOf("Class 9", "Class 10", "College"),
                languages = listOf("English", "Spanish"),
                location = "Remote",
                hourlyRate = 750.0,
                rating = 4.9,
                reviewCount = 35,
                verified = true,
                isAvailable = true,
                qualifications = "B.Tech Computer Science"
            ),
            Teacher(
                uid = "tea_05",
                name = "Emily Hunt",
                bio = "Interactive problem-solving sessions for STEM learners.",
                subjects = listOf("Maths", "Science"),
                classesTaught = listOf("Class 7", "Class 8", "Class 9"),
                languages = listOf("English", "French"),
                location = "Pune",
                hourlyRate = 450.0,
                rating = 4.6,
                reviewCount = 14,
                verified = true,
                isAvailable = true,
                qualifications = "M.Sc. Physics"
            )
        )
    )

    val reviews = MutableStateFlow(
        listOf(
            Review("rev_01", "stu_01", "Aarav Sharma", "tea_01", 5.0f, "Very clear explanations of calculus!", "Dec 2"),
            Review("rev_02", "stu_02", "Neha Verma", "tea_01", 4.8f, "Great practice worksheets every session.", "Nov 28"),
            Review("rev_03", "stu_01", "Aarav Sharma", "tea_04", 5.0f, "Made recursion easy to grasp.", "Nov 20")
        )
    )

    val bookings = MutableStateFlow(
        listOf(
            Booking(
                bookingId = "bk_101",
                studentId = "stu_01",
                studentName = "Aarav Sharma",
                teacherId = "tea_01",
                teacherName = "Digory Kirke",
                subject = "Maths",
                date = "Today",
                time = "05:30 PM",
                durationHours = 1.0,
                totalAmount = 500.0,
                status = BookingStatus.CONFIRMED,
                meetingLink = "https://meet.jit.si/TeacherRental-bk_101"
            ),
            Booking(
                bookingId = "bk_102",
                studentId = "stu_01",
                studentName = "Aarav Sharma",
                teacherId = "tea_04",
                teacherName = "Christina Sanders",
                subject = "Computers",
                date = "Tomorrow",
                time = "11:00 AM",
                durationHours = 1.5,
                totalAmount = 1125.0,
                status = BookingStatus.PENDING
            ),
            Booking(
                bookingId = "bk_103",
                studentId = "stu_02",
                studentName = "Neha Verma",
                teacherId = "tea_01",
                teacherName = "Digory Kirke",
                subject = "Physics",
                date = "Dec 04",
                time = "03:00 PM",
                durationHours = 1.0,
                totalAmount = 500.0,
                status = BookingStatus.COMPLETED,
                meetingLink = "https://meet.jit.si/TeacherRental-bk_103",
                studentRated = false
            )
        )
    )

    val chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                messageId = "msg_01",
                bookingId = "bk_101",
                senderId = "tea_01",
                senderName = "Digory Kirke",
                senderRole = "TEACHER",
                text = "Hi Aarav! Please keep your Calculus notebook ready before today's session.",
                timestampMillis = 1735000000000L,
                timeLabel = "04:45 PM"
            ),
            ChatMessage(
                messageId = "msg_02",
                bookingId = "bk_101",
                senderId = "stu_01",
                senderName = "Aarav Sharma",
                senderRole = "STUDENT",
                text = "Sure sir! I have a couple of doubts from integration by parts.",
                timestampMillis = 1735000120000L,
                timeLabel = "04:47 PM"
            )
        )
    )

    val payments = MutableStateFlow(
        listOf(
            Payment("pay_01", "bk_101", "Aarav Sharma", "Digory Kirke", 500.0, 75.0, 425.0, PaymentStatus.PAID, "Dec 10", teacherId = "tea_01", studentId = "stu_01"),
            Payment("pay_02", "bk_102", "Aarav Sharma", "Christina Sanders", 1125.0, 168.75, 956.25, PaymentStatus.PENDING, "Dec 10", teacherId = "tea_04", studentId = "stu_01"),
            Payment("pay_03", "bk_103", "Neha Verma", "Digory Kirke", 500.0, 75.0, 425.0, PaymentStatus.PAID, "Dec 04", teacherId = "tea_01", studentId = "stu_02")
        )
    )

    val payoutRequests = MutableStateFlow(
        listOf(
            PayoutRequest("po_01", "tea_01", "Digory Kirke", 425.0, PayoutStatus.REQUESTED, "Dec 09"),
            PayoutRequest("po_02", "tea_04", "Christina Sanders", 950.0, PayoutStatus.PAID, "Dec 02")
        )
    )

    val applications = MutableStateFlow(
        listOf(
            TeacherApplication(
                uid = "app_01",
                applicantName = "Dr. Kavita Nair",
                email = "kavita.nair@example.com",
                qualifications = "Ph.D. Organic Chemistry, 6 yrs tutoring",
                subjects = listOf("Chemistry", "Biology"),
                classesTaught = listOf("Class 11", "Class 12", "NEET"),
                languages = listOf("English", "Malayalam"),
                hourlyRate = 650.0,
                documents = listOf("https://drive.google.com/file/d/example-phd-degree/view"),
                status = ApplicationStatus.PENDING,
                submittedAt = "2 hours ago"
            ),
            TeacherApplication(
                uid = "app_02",
                applicantName = "Arjun Mehta",
                email = "arjun.mehta@example.com",
                qualifications = "B.Tech IIT Delhi, Maths Olympiad Mentor",
                subjects = listOf("Maths", "Physics"),
                classesTaught = listOf("Class 10", "JEE"),
                languages = listOf("English", "Hindi"),
                hourlyRate = 800.0,
                documents = listOf("https://drive.google.com/file/d/example-iitd-transcript/view"),
                status = ApplicationStatus.PENDING,
                submittedAt = "Yesterday"
            )
        )
    )

    val subjects = MutableStateFlow(
        listOf(
            SubjectItem("sub_1", "Maths", "STEM"),
            SubjectItem("sub_2", "Physics", "STEM"),
            SubjectItem("sub_3", "Biology", "STEM"),
            SubjectItem("sub_4", "Chemistry", "STEM"),
            SubjectItem("sub_5", "Computers", "Technology"),
            SubjectItem("sub_6", "English", "Languages")
        )
    )

    val reports = MutableStateFlow(
        listOf(
            ReportItem(
                reportId = "rep_01",
                reporterName = "Rohan Das",
                targetName = "James Blunt",
                reason = "Missed scheduled session",
                details = "Teacher did not join the meeting within 15 minutes.",
                status = ReportStatus.OPEN,
                createdAt = "Today, 09:40 AM"
            )
        )
    )

    val notifications = MutableStateFlow(
        listOf(
            NotificationItem("not_1", "stu_01", "Class Reminder", "Maths session with Digory Kirke starts today at 05:30 PM.", "15 mins ago"),
            NotificationItem("not_2", "tea_01", "New Booking Request", "Aarav Sharma requested a session for Tomorrow.", "1 hour ago"),
            NotificationItem("not_3", "all", "Platform Update", "Holiday scheduling is now live in Teacher Schedule.", "Yesterday", isRead = true)
        )
    )

    val settings = MutableStateFlow(PlatformSettings())

    val auditLogs = MutableStateFlow(
        listOf(
            AuditLogEntry("log_1", "User login", "admin@teacherrental.com", "Admin Panel", "2 minutes ago"),
            AuditLogEntry("log_2", "Verified teacher", "admin@teacherrental.com", "Christina Sanders", "15 minutes ago"),
            AuditLogEntry("log_3", "Updated brokerage to 15%", "admin@teacherrental.com", "Platform Settings", "1 hour ago")
        )
    )
}

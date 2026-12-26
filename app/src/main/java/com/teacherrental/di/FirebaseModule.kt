package com.teacherrental.di

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Central Firebase provider.
 *
 * When app/google-services.json is present, Firebase initializes automatically and
 * [isConfigured] becomes true so all repositories talk directly to Firebase Auth and
 * Cloud Firestore (Spark free tier). When absent, the app seamlessly falls back
 * to the in-memory preview store so every screen remains runnable.
 */
object FirebaseModule {
    private const val TAG = "FirebaseModule"

    private val _isConfigured = MutableStateFlow(false)
    val isConfigured: StateFlow<Boolean> = _isConfigured.asStateFlow()

    const val DATABASE_ID = "asia-south2"

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), DATABASE_ID)
    }

    object Collections {
        const val USERS = "users"
        const val TEACHER_APPLICATIONS = "teacherApplications"
        const val TEACHERS = "teachers"
        const val SUBJECTS = "subjects"
        const val BOOKINGS = "bookings"
        const val MESSAGES = "messages"
        const val PAYMENTS = "payments"
        const val PAYOUTS = "payouts"
        const val REVIEWS = "reviews"
        const val NOTIFICATIONS = "notifications"
        const val REPORTS = "reports"
        const val SETTINGS = "settings"
        const val AUDIT_LOGS = "auditLogs"
        const val PLATFORM_SETTINGS_DOC = "platform"
    }

    fun initialize(context: Context): Boolean {
        return try {
            val existing = FirebaseApp.getApps(context)
            val app = if (existing.isNotEmpty()) existing.first() else FirebaseApp.initializeApp(context)
            val ready = app != null
            _isConfigured.value = ready
            if (ready) {
                Log.i(TAG, "Firebase initialized for project: ${app.options.projectId}")
            } else {
                Log.w(TAG, "google-services.json not configured; running in local preview mode.")
            }
            ready
        } catch (t: Throwable) {
            Log.w(TAG, "Firebase unavailable; running in local preview mode: ${t.message}")
            _isConfigured.value = false
            false
        }
    }
}

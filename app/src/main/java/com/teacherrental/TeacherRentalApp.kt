package com.teacherrental

import android.app.Application
import com.razorpay.Checkout
import com.teacherrental.di.FirebaseModule

class TeacherRentalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseModule.initialize(this)
        runCatching { Checkout.preload(applicationContext) }
    }
}

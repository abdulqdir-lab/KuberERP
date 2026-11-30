package com.kubererp.app

import android.app.Application
import com.kubererp.app.data.db.AppDatabase

class KuberApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
    }
}

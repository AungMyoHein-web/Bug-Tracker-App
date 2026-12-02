
package com.example.bugtracker

import android.app.Application

class BugTrackerApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        AppContainer.initialize(this)
    }
}

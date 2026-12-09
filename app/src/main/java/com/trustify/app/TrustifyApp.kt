package com.trustify.app

import android.app.Application
import com.trustify.app.data.DecoyRepository
import com.trustify.app.security.SecurityManager

class TrustifyApp : Application() {
    lateinit var securityManager: SecurityManager
        private set

    lateinit var decoyRepository: DecoyRepository
        private set

    override fun onCreate() {
        super.onCreate()
        securityManager = SecurityManager(this)
        decoyRepository = DecoyRepository(this)
    }
}

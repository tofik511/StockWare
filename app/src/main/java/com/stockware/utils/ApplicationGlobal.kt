package com.stockware.utils

import android.app.Application
import android.util.Log
import com.google.gson.Gson
import com.stockware.webservices.PojoProfile

class ApplicationGlobal : Application() {
    companion object {
        lateinit var prefsManager: PrefsManager
        lateinit var sessionId: String
        var profile: PojoProfile? = null
        var isLogout=false
        var isChecked=false
    }

    override fun onCreate() {
        super.onCreate()
        prefsManager = PrefsManager(this)
        sessionId = prefsManager.getSessionId()
        Log.i("tokenSession", sessionId)

        if (prefsManager.getProfile().isNotEmpty()) {
            profile = Gson().fromJson(prefsManager.getProfile(), PojoProfile::class.java)
        }

    }
}

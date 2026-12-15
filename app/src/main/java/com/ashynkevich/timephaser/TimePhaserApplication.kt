package com.ashynkevich.timephaser

import android.app.Application
import android.content.Context
import com.ashynkevich.timephaser.data.ProfileRepository
import com.ashynkevich.timephaser.data.local.JsonProfileRepository
import com.ashynkevich.timephaser.platform.AndroidSessionFeedback
import com.ashynkevich.timephaser.ui.session.SessionFeedback
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Manual dependency container; small enough that a DI framework would be overhead. */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val profileRepository: ProfileRepository by lazy {
        JsonProfileRepository(File(appContext.filesDir, "profiles.json"), scope)
    }

    val sessionFeedback: SessionFeedback by lazy {
        AndroidSessionFeedback(appContext)
    }
}

class TimePhaserApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

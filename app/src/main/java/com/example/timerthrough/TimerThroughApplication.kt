package com.example.timerthrough

import android.app.Application
import android.content.Context
import com.example.timerthrough.data.ProfileRepository
import com.example.timerthrough.data.local.JsonProfileRepository
import com.example.timerthrough.platform.AndroidSessionFeedback
import com.example.timerthrough.ui.session.SessionFeedback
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

class TimerThroughApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

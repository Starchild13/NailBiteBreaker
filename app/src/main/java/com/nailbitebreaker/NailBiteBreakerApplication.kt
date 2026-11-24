package com.nailbitebreaker

import android.app.Application
import com.nailbitebreaker.core.data.AgentOrchestrator
import com.nailbitebreaker.core.data.HabitRepository
import com.nailbitebreaker.core.data.HasAgentOrchestrator
import com.nailbitebreaker.core.database.HabitDatabase
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.LogLevel
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * Custom Application class that acts as the root dependency container.
 */
class NailBiteBreakerApplication : Application(), HasAgentOrchestrator {

    val database: HabitDatabase by lazy {
        HabitDatabase.getInstance(this)
    }

    val repository: HabitRepository by lazy {
        HabitRepository(database.urgEventDao())
    }

    override val orchestrator: AgentOrchestrator by lazy {
        AgentOrchestrator(repository)
    }

    override fun onCreate() {
        super.onCreate()

        val savedThemeMode = com.nailbitebreaker.data.ThemePreferences.getSavedThemeMode(this)
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(savedThemeMode)

        Purchases.logLevel = LogLevel.DEBUG

        val initScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        initScope.launch {
            Purchases.configure(
                PurchasesConfiguration.Builder(this@NailBiteBreakerApplication, "goog_OffhHxMHhTRoSMOoLNbRKUfMQNz").build()
            )
            Purchases.sharedInstance.collectDeviceIdentifiers()
            
            yield()

            orchestrator.start()

            yield()

            withContext(Dispatchers.IO) {
                MobileAds.initialize(this@NailBiteBreakerApplication) {}
            }
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        orchestrator.stop()
    }
}

package app.yourbrand.browser

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings

const val PP = "pp-container"

/** Реестр PP-сессий + очистка без гонки: пока идёт wipe, новые PP-сессии не создаются. */
class PrivateSessions(private val runtime: GeckoRuntime) {
    private val sessions = mutableListOf<GeckoSession>()
    private val lock = Mutex()

    suspend fun open(): GeckoSession = lock.withLock {
        val s = GeckoSession(
            GeckoSessionSettings.Builder()
                .contextId(PP)
                .usePrivateMode(false)   // изоляция через contextId; поменяйте при необходимости
                .build()
        )
        s.historyDelegate = NoOpHistoryDelegate   // до первой загрузки
        s.open(runtime)
        sessions += s
        s
    }

    suspend fun wipe() = lock.withLock {
        // 1. закрываем все PP-сессии, чтобы они не накопили данные заново
        sessions.forEach { it.close() }
        sessions.clear()
        // 2. только потом чистим данные контекста
        runtime.storageController.clearDataForSessionContext(PP)
    }
}

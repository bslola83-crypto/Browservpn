package app.yourbrand.browser

/** ЗАГЛУШКА. Замените на реальное ядро: start() должен поднять локальный SOCKS и вернуть его порт. */
interface VpnCore {
    suspend fun start(): Int   // порт локального SOCKS
    suspend fun stop()
}

object FakeVpnCore : VpnCore {
    override suspend fun start(): Int = 1080
    override suspend fun stop() {}
}

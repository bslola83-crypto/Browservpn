package app.yourbrand.browser

/** ЗАГЛУШКА. Замените на реальное ядро: start() должен поднять локальный SOCKS и вернуть его порт. */
interface VpnCore {
    /** DEV: true = расширение пускает трафик напрямую, без прокси (сайты открываются без VPN-ядра). У настоящего ядра должно быть false. */
    val devDirect: Boolean get() = false
    suspend fun start(): Int   // порт локального SOCKS
    suspend fun stop()
}

object FakeVpnCore : VpnCore {
    override val devDirect: Boolean get() = true
    override suspend fun start(): Int = 1080
    override suspend fun stop() {}
}

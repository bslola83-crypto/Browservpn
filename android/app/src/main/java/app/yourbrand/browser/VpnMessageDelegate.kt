package app.yourbrand.browser

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.WebExtension

class VpnMessageDelegate(private val core: VpnCore) : WebExtension.MessageDelegate {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onMessage(
        nativeApp: String, message: Any, sender: WebExtension.MessageSender
    ): GeckoResult<Any>? {
        val cmd = (message as? JSONObject)?.optString("cmd") ?: return null
        // Незавершённый результат: завершаем, когда ядро ответило
        val result = GeckoResult<Any>()
        scope.launch {
            try {
                when (cmd) {
                    "start" -> {
                        val port = core.start()
                        result.complete(JSONObject().put("ok", true).put("host", "127.0.0.1").put("port", port).put("direct", core.devDirect))
                    }
                    "stop" -> {
                        core.stop()
                        result.complete(JSONObject().put("ok", true))
                    }
                    else -> result.complete(JSONObject().put("ok", false))
                }
            } catch (e: Throwable) {
                result.completeExceptionally(e)
            }
        }
        return result
    }
}

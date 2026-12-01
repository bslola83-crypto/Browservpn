package app.yourbrand.browser

import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.mozilla.geckoview.GeckoPreferenceController
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : AppCompatActivity() {
    companion object {
        // Runtime один на процесс
        private var runtime: GeckoRuntime? = null
        private val vpnDelegate = VpnMessageDelegate(FakeVpnCore)
    }

    private lateinit var geckoView: GeckoView
    private lateinit var url: EditText
    private lateinit var pp: PrivateSessions
    private var current: GeckoSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rt = runtime ?: GeckoRuntime.create(this, GeckoRuntimeSettings.Builder().build()).also { runtime = it }
        pp = PrivateSessions(rt)

        geckoView = GeckoView(this)
        url = EditText(this).apply {
            hint = "https://"; setSingleLine()
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    current?.loadUri(normalize(text.toString())); true
                } else false
            }
        }
        val bNormal = Button(this).apply { text = "Обычная" }
        val bPP = Button(this).apply { text = "PP" }
        val bWipe = Button(this).apply { text = "Wipe PP" }
        val row = LinearLayout(this).apply { addView(bNormal); addView(bPP); addView(bWipe) }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(url); addView(row)
            addView(geckoView, LinearLayout.LayoutParams(-1, 0, 1f))
        })

        lifecycleScope.launch {
            initVpnExtension(rt)
            show(GeckoSession().also { it.open(rt) }, "about:blank")
        }

        bNormal.setOnClickListener {
            val s = GeckoSession().also { it.open(rt) }
            show(s, normalize(url.text.toString()))
        }
        bPP.setOnClickListener {
            lifecycleScope.launch { show(pp.open(), normalize(url.text.toString())) }
        }
        bWipe.setOnClickListener {
            lifecycleScope.launch {
                if (current?.settings?.contextId == PP) current = null
                pp.wipe()
            }
        }
    }

    /** Порядок: pref -> ensureBuiltIn -> setMessageDelegate. Делегат не персистентен: ставим при КАЖДОМ запуске. */
    private suspend fun initVpnExtension(rt: GeckoRuntime) {
        try {
            // Если у вас setGeckoPref возвращает void (а не GeckoResult), уберите .await()
            GeckoPreferenceController.setGeckoPref(
                "extensions.webextensions.early_background_wakeup_on_request",
                true,
                GeckoPreferenceController.PREF_BRANCH_DEFAULT
            ).await()

            val ext = rt.webExtensionController
                .ensureBuiltIn("resource://android/assets/vpn-ext/", "vpn@yourbrand.app")
                .await()
            ext?.setMessageDelegate(vpnDelegate, "browser")
        } catch (e: Throwable) {
            Log.e("VPN", "extension init failed", e)
        }
    }

    private fun show(session: GeckoSession, uri: String) {
        if (current?.settings?.contextId != PP) current?.close()
        current = session
        geckoView.setSession(session)
        session.loadUri(uri)
    }

    private fun normalize(s: String) =
        if (s.isBlank()) "about:blank" else if ("://" in s) s else "https://$s"
}

package app.yourbrand.browser

import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession

/** История PP: ничего не пишем, ничего не считаем посещённым. */
object NoOpHistoryDelegate : GeckoSession.HistoryDelegate {
    override fun onVisited(
        session: GeckoSession, url: String, lastVisitedURL: String?, flags: Int
    ): GeckoResult<Boolean>? = GeckoResult.fromValue(false)

    override fun getVisited(
        session: GeckoSession, urls: Array<String>
    ): GeckoResult<BooleanArray>? = GeckoResult.fromValue(BooleanArray(urls.size)) // все false, той же длины
}

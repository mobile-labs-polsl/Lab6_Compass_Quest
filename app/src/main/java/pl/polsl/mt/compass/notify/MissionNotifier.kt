package pl.polsl.mt.compass.notify

import android.content.Context

/**
 * Local notifications. Android 8+ requires a channel, Android 13+ (our minSdk) requires the
 * POST_NOTIFICATIONS runtime permission. Tapping a notification should open [launchActivity].
 */
class MissionNotifier(
    @Suppress("unused") private val context: Context,
    @Suppress("unused") private val launchActivity: Class<*>,
) {

    init {
        // TODO Part 8: notification channel
    }

    fun canPost(): Boolean {
        // TODO Part 8
        return false
    }

    fun post(@Suppress("UNUSED_PARAMETER") id: Int, @Suppress("UNUSED_PARAMETER") title: String, @Suppress("UNUSED_PARAMETER") text: String) {
        // TODO Part 8
    }

    companion object {
        const val CHANNEL_ID = "missions"
    }
}

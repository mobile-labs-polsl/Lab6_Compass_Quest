package pl.polsl.mt.compass.geo

/**
 * "Hold the phone towards the target" detector.
 * The player must keep the arrow within [toleranceDeg] of the target for [holdMs].
 * Pure Kotlin: the caller passes the current time, which makes it easy to test.
 */
class LockTracker(
    @Suppress("unused") private val toleranceDeg: Float = 10f,
    @Suppress("unused") private val holdMs: Long = 1500L,
) {
    private var since: Long? = null

    /** @param relative angle to turn (target - heading) or null when unknown. @return progress 0..1 */
    fun update(relative: Float?, nowMs: Long): Float {
        // TODO Part 6
        return 0f
    }

    fun reset() {
        since = null
    }
}

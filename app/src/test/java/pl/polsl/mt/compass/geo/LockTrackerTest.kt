package pl.polsl.mt.compass.geo

import org.junit.Assert.assertEquals
import org.junit.Test

class LockTrackerTest {

    @Test
    fun progressGrowsWhileOnTarget() {
        val lock = LockTracker(toleranceDeg = 10f, holdMs = 1000)
        assertEquals(0f, lock.update(5f, 0), 1e-6f)
        assertEquals(0.5f, lock.update(-3f, 500), 1e-6f)
        assertEquals(1f, lock.update(0f, 1500), 1e-6f)
    }

    @Test
    fun leavingToleranceResetsProgress() {
        val lock = LockTracker(toleranceDeg = 10f, holdMs = 1000)
        lock.update(0f, 0)
        assertEquals(0f, lock.update(25f, 600), 1e-6f)
        assertEquals(0f, lock.update(0f, 700), 1e-6f)
        assertEquals(0.3f, lock.update(0f, 1000), 1e-6f)
    }

    @Test
    fun unknownHeadingGivesNoProgress() {
        val lock = LockTracker()
        assertEquals(0f, lock.update(null, 0), 1e-6f)
    }
}

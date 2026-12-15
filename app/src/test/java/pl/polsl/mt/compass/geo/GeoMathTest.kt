package pl.polsl.mt.compass.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** In the starter project most of these tests FAIL. Your goal is to make all of them pass. */
class GeoMathTest {

    // Gliwice (AEI) -> Eiffel Tower: about 1190 km along the great circle.
    @Test
    fun distanceGliwiceParis() {
        val d = GeoMath.distanceKm(50.2887, 18.6776, 48.8584, 2.2945)
        assertTrue("was $d", d in 1180.0..1200.0)
    }

    @Test
    fun bearingToNorthPoleIsZero() {
        assertEquals(0f, GeoMath.initialBearing(50.0, 18.0, 90.0, 0.0), 0.01f)
    }

    @Test
    fun bearingToTheEastOnEquator() {
        assertEquals(90f, GeoMath.initialBearing(0.0, 0.0, 0.0, 10.0), 0.01f)
    }

    @Test
    fun bearingFromGliwiceToTokyoIsNorthEast() {
        val b = GeoMath.initialBearing(50.2887, 18.6776, 35.6586, 139.7454)
        assertTrue("was $b", b in 35f..55f)
    }

    @Test
    fun signedDiffWrapsAround() {
        assertEquals(20f, GeoMath.signedDiff(10f, 350f), 1e-4f)
        assertEquals(-20f, GeoMath.signedDiff(350f, 10f), 1e-4f)
        assertEquals(180f, GeoMath.signedDiff(180f, 0f), 1e-4f)
    }

    @Test
    fun unwrapTakesShortestWay() {
        assertEquals(370f, GeoMath.unwrap(350f, 10f), 1e-4f)
        assertEquals(-10f, GeoMath.unwrap(0f, 350f), 1e-4f)
    }

    @Test
    fun parsesGeoUriWithName() {
        val d = GeoMath.parseGeoUri("geo:48.8584,2.2945?q=Eiffel%20Tower%2C%20Paris")!!
        assertEquals("Eiffel Tower, Paris", d.name)
        assertEquals(48.8584, d.lat, 1e-9)
        assertEquals(2.2945, d.lon, 1e-9)
    }

    @Test
    fun parsesNegativeCoordinatesWithoutName() {
        val d = GeoMath.parseGeoUri("GEO:-33.8568,151.2153")!!
        assertEquals(-33.8568, d.lat, 1e-9)
        assertEquals("-33.8568, 151.2153", d.name)
    }

    @Test
    fun rejectsInvalidInput() {
        assertNull(GeoMath.parseGeoUri("Hello world"))
        assertNull(GeoMath.parseGeoUri("geo:95.0,10.0"))
        assertNull(GeoMath.parseGeoUri("https://example.com"))
    }

    @Test
    fun formatsDistances() {
        assertEquals("850 m", GeoMath.formatDistance(0.85))
        assertEquals("12.3 km", GeoMath.formatDistance(12.34))
        assertEquals("1 234 km", GeoMath.formatDistance(1234.4))
    }

    @Test
    fun cardinalDirections() {
        assertEquals("N", GeoMath.cardinal(359f))
        assertEquals("NE", GeoMath.cardinal(40f))
        assertEquals("W", GeoMath.cardinal(271f))
    }
}

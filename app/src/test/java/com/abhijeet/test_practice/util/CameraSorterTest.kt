package com.abhijeet.test_practice.util

import com.abhijeet.test_practice.data.model.CameraUrl
import com.abhijeet.test_practice.data.model.TrafficCamera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraSorterTest {

    // -----------------------------------------------------------------------
    // Helper – builds a minimal TrafficCamera for test purposes
    // -----------------------------------------------------------------------
    private fun camera(location: String, quadrant: String): TrafficCamera =
        TrafficCamera(
            cameraLocation = location,
            quadrant = quadrant,
            cameraUrl = CameraUrl(url = "http://example.com/img.jpg", description = null),
            point = null
        )

    // -----------------------------------------------------------------------
    // normalizeQuadrant
    // -----------------------------------------------------------------------

    @Test
    fun `normalizeQuadrant returns simple quadrant unchanged`() {
        assertEquals("NW", CameraSorter.normalizeQuadrant("NW"))
        assertEquals("NE", CameraSorter.normalizeQuadrant("NE"))
        assertEquals("SW", CameraSorter.normalizeQuadrant("SW"))
        assertEquals("SE", CameraSorter.normalizeQuadrant("SE"))
    }

    @Test
    fun `normalizeQuadrant extracts first token from composite quadrant`() {
        assertEquals("NW", CameraSorter.normalizeQuadrant("NW/NE"))
        assertEquals("SW", CameraSorter.normalizeQuadrant("SW/SE"))
    }

    @Test
    fun `normalizeQuadrant trims whitespace`() {
        assertEquals("NW", CameraSorter.normalizeQuadrant("  NW "))
        assertEquals("NE", CameraSorter.normalizeQuadrant(" NE/NW"))
    }

    // -----------------------------------------------------------------------
    // sort – empty and single-element edge cases
    // -----------------------------------------------------------------------

    @Test
    fun `sort returns empty list when given empty list`() {
        val result = CameraSorter.sort(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `sort returns single item unchanged`() {
        val input = listOf(camera("Main St / 1 Ave NW", "NW"))
        val result = CameraSorter.sort(input)
        assertEquals(1, result.size)
        assertEquals("Main St / 1 Ave NW", result[0].cameraLocation)
    }

    // -----------------------------------------------------------------------
    // sort – quadrant ordering: NW → NE → SW → SE
    // -----------------------------------------------------------------------

    @Test
    fun `sort orders quadrants NW then NE then SW then SE`() {
        val input = listOf(
            camera("Z Road SE", "SE"),
            camera("Z Road SW", "SW"),
            camera("Z Road NE", "NE"),
            camera("Z Road NW", "NW")
        )

        val result = CameraSorter.sort(input)

        assertEquals("NW", result[0].quadrant)
        assertEquals("NE", result[1].quadrant)
        assertEquals("SW", result[2].quadrant)
        assertEquals("SE", result[3].quadrant)
    }

    // -----------------------------------------------------------------------
    // sort – alphabetical ordering within a quadrant
    // -----------------------------------------------------------------------

    @Test
    fun `sort orders cameras alphabetically within the same quadrant`() {
        val input = listOf(
            camera("Crowchild Trail NW", "NW"),
            camera("Airport Trail NW", "NW"),
            camera("Bow Trail NW", "NW")
        )

        val result = CameraSorter.sort(input)

        assertEquals("Airport Trail NW", result[0].cameraLocation)
        assertEquals("Bow Trail NW", result[1].cameraLocation)
        assertEquals("Crowchild Trail NW", result[2].cameraLocation)
    }

    @Test
    fun `sort is case-insensitive when ordering alphabetically within quadrant`() {
        val input = listOf(
            camera("zoo Road NW", "NW"),
            camera("Alpha Road NW", "NW")
        )

        val result = CameraSorter.sort(input)

        assertEquals("Alpha Road NW", result[0].cameraLocation)
        assertEquals("zoo Road NW", result[1].cameraLocation)
    }

    // -----------------------------------------------------------------------
    // sort – combined quadrant + alphabetical ordering
    // -----------------------------------------------------------------------

    @Test
    fun `sort applies quadrant order first then alphabetical within quadrant`() {
        val input = listOf(
            camera("Zoo Ave SE", "SE"),
            camera("Bow Trail NW", "NW"),
            camera("Alpha St SE", "SE"),
            camera("16 Ave NE", "NE"),
            camera("Airport Rd NW", "NW")
        )

        val result = CameraSorter.sort(input)

        val expectedLocations = listOf(
            "Airport Rd NW",   // NW – first alphabetically
            "Bow Trail NW",    // NW – second alphabetically
            "16 Ave NE",       // NE – only one
            "Alpha St SE",     // SE – first alphabetically
            "Zoo Ave SE"       // SE – second alphabetically
        )
        assertEquals(expectedLocations, result.map { it.cameraLocation })
    }

    // -----------------------------------------------------------------------
    // sort – composite quadrant cameras
    // -----------------------------------------------------------------------

    @Test
    fun `sort places composite quadrant camera using first token`() {
        val input = listOf(
            camera("Centre Street N", "NW/NE"),   // normalised to NW → sorts first
            camera("Deerfoot Trail S", "SE"),
            camera("Glenmore Trail", "SW")
        )

        val result = CameraSorter.sort(input)

        // NW (from NW/NE) < SW < SE
        assertEquals("Centre Street N", result[0].cameraLocation)
        assertEquals("Glenmore Trail", result[1].cameraLocation)
        assertEquals("Deerfoot Trail S", result[2].cameraLocation)
    }

    // -----------------------------------------------------------------------
    // sort – unknown / unrecognised quadrant
    // -----------------------------------------------------------------------

    @Test
    fun `sort places camera with unrecognised quadrant at end of list`() {
        val input = listOf(
            camera("Unknown Location", "CENTRAL"),
            camera("South Cam", "SE"),
            camera("North Cam", "NW")
        )

        val result = CameraSorter.sort(input)

        assertEquals("North Cam", result[0].cameraLocation)
        assertEquals("South Cam", result[1].cameraLocation)
        assertEquals("Unknown Location", result[2].cameraLocation)
    }
}

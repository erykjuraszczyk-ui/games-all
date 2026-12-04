package com.eryk.jumanji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldEvolutionTest {
    @Test fun mapsCoordinatesToTenAtlasRegions() {
        assertEquals(0, WorldEvolution.regionAt(0f, 0f, 2500f, 1700f))
        assertEquals(4, WorldEvolution.regionAt(2499f, 0f, 2500f, 1700f))
        assertEquals(5, WorldEvolution.regionAt(0f, 1699f, 2500f, 1700f))
        assertEquals(9, WorldEvolution.regionAt(2499f, 1699f, 2500f, 1700f))
    }

    @Test fun clampsCoordinatesAtWorldEdges() {
        assertEquals(0, WorldEvolution.regionAt(-50f, -10f, 2500f, 1700f))
        assertEquals(9, WorldEvolution.regionAt(9000f, 9000f, 2500f, 1700f))
    }

    @Test fun discoveryIsUniqueAndRejectsInvalidIds() {
        val discovered = mutableSetOf<Int>()
        assertTrue(WorldEvolution.discover(3, discovered, 10))
        assertFalse(WorldEvolution.discover(3, discovered, 10))
        assertFalse(WorldEvolution.discover(10, discovered, 10))
        assertEquals(setOf(3), discovered)
    }

    @Test fun calculatesDiscoveryCompletionPercentage() {
        assertEquals(20, WorldEvolution.discoveryPercent(setOf(0, 1, 99), 10))
        assertEquals(0, WorldEvolution.discoveryPercent(setOf(0), 0))
    }
}

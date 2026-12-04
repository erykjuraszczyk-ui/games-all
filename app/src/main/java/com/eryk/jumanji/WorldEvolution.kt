package com.eryk.jumanji

import kotlin.math.floor

/**
 * Deterministic world-atlas rules shared by the Android client and future UE content tooling.
 * The current mobile world is partitioned into a 5 x 2 atlas.
 */
object WorldEvolution {
    fun regionAt(
        x: Float,
        y: Float,
        worldWidth: Float,
        worldHeight: Float,
        columns: Int = 5,
        rows: Int = 2
    ): Int {
        require(worldWidth > 0f && worldHeight > 0f)
        require(columns > 0 && rows > 0)
        val safeX = x.coerceIn(0f, worldWidth - 0.001f)
        val safeY = y.coerceIn(0f, worldHeight - 0.001f)
        val column = floor(safeX / (worldWidth / columns)).toInt().coerceIn(0, columns - 1)
        val row = floor(safeY / (worldHeight / rows)).toInt().coerceIn(0, rows - 1)
        return row * columns + column
    }

    /** Returns true only for the first valid discovery of a region. */
    fun discover(regionId: Int, discovered: MutableSet<Int>, regionCount: Int): Boolean {
        if (regionId !in 0 until regionCount) return false
        return discovered.add(regionId)
    }

    fun discoveryPercent(discovered: Set<Int>, regionCount: Int): Int {
        if (regionCount <= 0) return 0
        val validCount = discovered.count { it in 0 until regionCount }
        return (validCount * 100f / regionCount).toInt()
    }
}

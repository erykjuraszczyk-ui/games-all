package com.eryk.jumanji

import kotlin.math.sqrt

object GameRules {
    fun nextSpirit(current: Int, count: Int): Int =
        if (count <= 0) 0 else (current + 1) % count

    fun movementVector(dx: Float, dy: Float): Pair<Float, Float> {
        val length = sqrt(dx * dx + dy * dy)
        if (length < 0.001f) return 0f to 0f
        val scale = if (length > 1f) 1f / length else 1f
        return dx * scale to dy * scale
    }

    fun experienceToNextLevel(level: Int): Int = 100 + (level - 1) * 50

    fun grantExperience(progress: PlayerProgress, amount: Int): Boolean {
        progress.experience += amount.coerceAtLeast(0)
        var leveledUp = false
        while (progress.experience >= experienceToNextLevel(progress.level)) {
            progress.experience -= experienceToNextLevel(progress.level)
            progress.level += 1
            progress.energy = 100
            leveledUp = true
        }
        return leveledUp
    }

    fun completeRune(progress: PlayerProgress, runeId: Int): Boolean {
        if (!progress.completedRunes.add(runeId)) return false
        progress.energy = (progress.energy + 12).coerceAtMost(100)
        grantExperience(progress, 35)
        return true
    }
}

package com.eryk.jumanji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesTest {
    @Test fun spiritSelectionWrapsAtNine() {
        assertEquals(0, GameRules.nextSpirit(8, 9))
        assertEquals(1, GameRules.nextSpirit(0, 9))
    }

    @Test fun movementVectorIsNormalized() {
        val vector = GameRules.movementVector(3f, 4f)
        assertEquals(0.6f, vector.first, 0.001f)
        assertEquals(0.8f, vector.second, 0.001f)
    }

    @Test fun runeCanOnlyBeCompletedOnce() {
        val progress = PlayerProgress()
        assertTrue(GameRules.completeRune(progress, 2))
        assertFalse(GameRules.completeRune(progress, 2))
        assertEquals(35, progress.experience)
        assertEquals(100, progress.energy)
    }

    @Test fun experienceAdvancesLevelAndCarriesRemainder() {
        val progress = PlayerProgress(experience = 90)
        assertTrue(GameRules.grantExperience(progress, 20))
        assertEquals(2, progress.level)
        assertEquals(10, progress.experience)
    }
}

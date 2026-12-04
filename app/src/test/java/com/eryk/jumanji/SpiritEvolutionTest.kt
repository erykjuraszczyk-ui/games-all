package com.eryk.jumanji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpiritEvolutionTest {
    @Test fun runeMasteryLevelsUpAndCarriesRemainder() {
        val mastery = SpiritMastery(experience = 40)
        assertTrue(SpiritEvolution.grantMastery(mastery, 15))
        assertEquals(2, mastery.level)
        assertEquals(5, mastery.experience)
    }

    @Test fun masteryIsCapped() {
        val mastery = SpiritMastery(level = SpiritEvolution.MAX_MASTERY_LEVEL, experience = 0)
        assertFalse(SpiritEvolution.grantMastery(mastery, 500))
        assertEquals(SpiritEvolution.MAX_MASTERY_LEVEL, mastery.level)
    }

    @Test fun allNineSpiritsHaveDistinctAbilityProfiles() {
        val messages = (0..8).map { id ->
            val progress = PlayerProgress(energy = 100)
            SpiritEvolution.activate(progress, id)?.message
        }
        assertEquals(9, messages.toSet().size)
        assertFalse(messages.contains(null))
    }

    @Test fun abilityRequiresEnoughEnergy() {
        val progress = PlayerProgress(energy = 0)
        assertNull(SpiritEvolution.activate(progress, 0))
        assertEquals(0, progress.energy)
    }

    @Test fun masteryPersistenceRoundTrips() {
        val original = PlayerProgress()
        original.spiritMastery[2] = SpiritMastery(level = 3, experience = 17)
        original.spiritMastery[7] = SpiritMastery(level = 2, experience = 4)
        val restored = PlayerProgress()
        SpiritEvolution.restore(restored, SpiritEvolution.encode(original))
        assertEquals(3, restored.spiritMastery[2]?.level)
        assertEquals(17, restored.spiritMastery[2]?.experience)
        assertEquals(2, restored.spiritMastery[7]?.level)
        assertNotNull(restored.spiritMastery[7])
    }
}

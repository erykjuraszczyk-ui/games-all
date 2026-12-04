package com.eryk.jumanji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdventureEvolutionTest {
    @Test fun matchingEventsAdvanceQuestAndGrantRewardAtTarget() {
        val progress = PlayerProgress()
        AdventureEvolution.initialize(progress)

        repeat(2) {
            assertTrue(AdventureEvolution.recordEvent(progress, AdventureEvent.RUNE_ACTIVATED).isEmpty())
        }
        assertEquals(2, progress.questProgress["rune_keeper"]?.progress)

        val rewards = AdventureEvolution.recordEvent(progress, AdventureEvent.RUNE_ACTIVATED)
        assertEquals(1, rewards.size)
        assertTrue(progress.questProgress["rune_keeper"]?.completed == true)
        assertEquals(1, progress.inventory["ancient_shard"])
        assertEquals(2, progress.level)
        assertEquals(0, progress.experience)
    }

    @Test fun completedQuestCannotGrantRewardsTwice() {
        val progress = PlayerProgress()
        AdventureEvolution.initialize(progress)
        repeat(3) { AdventureEvolution.recordEvent(progress, AdventureEvent.SPIRIT_ABILITY_USED) }

        assertTrue(progress.questProgress["spirit_bond"]?.completed == true)
        val xpAfterCompletion = progress.experience
        assertTrue(AdventureEvolution.recordEvent(progress, AdventureEvent.SPIRIT_ABILITY_USED).isEmpty())
        assertEquals(xpAfterCompletion, progress.experience)
        assertEquals(1, progress.inventory["spirit_essence"])
    }

    @Test fun inventoryEnforcesCapacityAndRejectsUnknownItems() {
        val progress = PlayerProgress()
        assertEquals(25, AdventureEvolution.addItem(progress, "healing_herb", 25))
        assertEquals(5, AdventureEvolution.addItem(progress, "moonstone", 10))
        assertEquals(0, AdventureEvolution.addItem(progress, "unknown_item", 1))
        assertEquals(0, AdventureEvolution.addItem(progress, "sunleaf", 1))
        assertEquals(AdventureEvolution.INVENTORY_CAPACITY, progress.inventory.values.sum())
    }

    @Test fun questAndInventoryStateRoundTrip() {
        val original = PlayerProgress()
        AdventureEvolution.initialize(original)
        repeat(2) { AdventureEvolution.recordEvent(original, AdventureEvent.REGION_DISCOVERED) }
        AdventureEvolution.addItem(original, "sunleaf", 4)

        val restored = PlayerProgress()
        AdventureEvolution.restore(
            restored,
            AdventureEvolution.encodeQuests(original),
            AdventureEvolution.encodeInventory(original)
        )

        assertEquals(2, restored.questProgress["jungle_scout"]?.progress)
        assertFalse(restored.questProgress["jungle_scout"]?.completed == true)
        assertEquals(4, restored.inventory["sunleaf"])
    }

    @Test fun legacySaveCompletesQuestsAlreadySatisfiedByWorldProgress() {
        val progress = PlayerProgress()
        AdventureEvolution.restore(progress, "", "", discoveredRegionCount = 10, activatedRuneCount = 0)

        assertTrue(progress.questProgress["jungle_scout"]?.completed == true)
        assertTrue(progress.questProgress["world_cartographer"]?.completed == true)
        assertEquals(1, progress.inventory["compass_fragment"])
    }

    @Test fun oldSaveCanSeedPriorExplorationAndRunes() {
        val progress = PlayerProgress()
        AdventureEvolution.restore(progress, "", "", discoveredRegionCount = 2, activatedRuneCount = 1)
        assertEquals(2, progress.questProgress["jungle_scout"]?.progress)
        assertEquals(1, progress.questProgress["rune_keeper"]?.progress)
    }
}

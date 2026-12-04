package com.eryk.jumanji

/** Events emitted by the world and player systems and consumed by the quest journal. */
enum class AdventureEvent {
    REGION_DISCOVERED,
    RUNE_ACTIVATED,
    SPIRIT_ABILITY_USED
}

data class QuestProgress(
    var progress: Int = 0,
    var completed: Boolean = false
)

data class AdventureQuest(
    val id: String,
    val title: String,
    val description: String,
    val event: AdventureEvent,
    val target: Int,
    val rewardExperience: Int,
    val rewardEnergy: Int,
    val rewardItemId: String,
    val rewardItemCount: Int
)

data class AdventureReward(
    val questTitle: String,
    val experience: Int,
    val energy: Int,
    val itemSummary: String
)

data class InventoryItem(
    val id: String,
    val name: String,
    val description: String
)

object AdventureEvolution {
    const val INVENTORY_CAPACITY = 30

    val items = listOf(
        InventoryItem("healing_herb", "Zioło życia", "Roślina o właściwościach regenerujących."),
        InventoryItem("ancient_shard", "Odłamek runy", "Fragment pradawnego zapisu."),
        InventoryItem("spirit_essence", "Esencja ducha", "Skupiona energia jednego z Duchów."),
        InventoryItem("compass_fragment", "Fragment kompasu", "Część wskazująca drogę przez dżunglę."),
        InventoryItem("moonstone", "Kamień księżycowy", "Rzadki minerał z ukrytych ścieżek."),
        InventoryItem("sunleaf", "Liść słońca", "Złoty liść spotykany na tarasach świtu.")
    )

    val quests = listOf(
        AdventureQuest(
            "jungle_scout", "Oczy zwiadowcy",
            "Odkryj trzy różne regiony Szmaragdowego Świata.",
            AdventureEvent.REGION_DISCOVERED, 3, 80, 5, "healing_herb", 2
        ),
        AdventureQuest(
            "rune_keeper", "Strażnik run",
            "Aktywuj trzy pradawne runy.",
            AdventureEvent.RUNE_ACTIVATED, 3, 100, 10, "ancient_shard", 1
        ),
        AdventureQuest(
            "spirit_bond", "Więź z Duchem",
            "Użyj zdolności Duchów trzy razy.",
            AdventureEvent.SPIRIT_ABILITY_USED, 3, 70, 20, "spirit_essence", 1
        ),
        AdventureQuest(
            "world_cartographer", "Kartograf świata",
            "Odkryj wszystkie dziesięć regionów.",
            AdventureEvent.REGION_DISCOVERED, 10, 200, 15, "compass_fragment", 1
        )
    )

    fun initialize(
        progress: PlayerProgress,
        discoveredRegionCount: Int = 0,
        activatedRuneCount: Int = 0
    ) {
        quests.forEach { quest ->
            if (!progress.questProgress.containsKey(quest.id)) {
                val priorProgress = when (quest.event) {
                    AdventureEvent.REGION_DISCOVERED -> discoveredRegionCount
                    AdventureEvent.RUNE_ACTIVATED -> activatedRuneCount
                    AdventureEvent.SPIRIT_ABILITY_USED -> 0
                }
                val seededProgress = priorProgress.coerceIn(0, quest.target)
                val alreadyComplete = seededProgress >= quest.target
                progress.questProgress[quest.id] = QuestProgress(
                    progress = seededProgress,
                    completed = alreadyComplete
                )
                if (alreadyComplete) {
                    GameRules.grantExperience(progress, quest.rewardExperience)
                    progress.energy = (progress.energy + quest.rewardEnergy).coerceAtMost(100)
                    addItem(progress, quest.rewardItemId, quest.rewardItemCount)
                }
            }
        }
        sanitizeInventory(progress)
    }

    /** Updates all matching unfinished quests and grants each completed quest exactly once. */
    fun recordEvent(progress: PlayerProgress, event: AdventureEvent): List<AdventureReward> {
        initialize(progress)
        val rewards = mutableListOf<AdventureReward>()
        quests.filter { it.event == event }.forEach { quest ->
            val state = progress.questProgress.getOrPut(quest.id) { QuestProgress() }
            if (state.completed) return@forEach

            state.progress = (state.progress + 1).coerceAtMost(quest.target)
            if (state.progress >= quest.target) {
                state.completed = true
                GameRules.grantExperience(progress, quest.rewardExperience)
                progress.energy = (progress.energy + quest.rewardEnergy).coerceAtMost(100)
                val added = addItem(progress, quest.rewardItemId, quest.rewardItemCount)
                val itemName = items.firstOrNull { it.id == quest.rewardItemId }?.name ?: quest.rewardItemId
                val itemText = if (added > 0) "+$added: $itemName" else "brak miejsca w ekwipunku: $itemName"
                rewards += AdventureReward(
                    quest.title,
                    quest.rewardExperience,
                    quest.rewardEnergy,
                    itemText
                )
            }
        }
        return rewards
    }

    /** Adds as many items as fit; returns the accepted quantity. */
    fun addItem(progress: PlayerProgress, itemId: String, quantity: Int): Int {
        if (items.none { it.id == itemId } || quantity <= 0) return 0
        val current = progress.inventory.values.sum()
        val accepted = quantity.coerceAtMost((INVENTORY_CAPACITY - current).coerceAtLeast(0))
        if (accepted > 0) {
            progress.inventory[itemId] = (progress.inventory[itemId] ?: 0) + accepted
        }
        return accepted
    }

    fun itemName(itemId: String): String =
        items.firstOrNull { it.id == itemId }?.name ?: itemId

    fun encodeQuests(progress: PlayerProgress): String {
        initialize(progress)
        return quests.joinToString(";") { quest ->
            val state = progress.questProgress[quest.id] ?: QuestProgress()
            "${quest.id}:${state.progress}:${state.completed}"
        }
    }

    fun encodeInventory(progress: PlayerProgress): String {
        sanitizeInventory(progress)
        return progress.inventory.entries
            .filter { it.value > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }
    }

    fun restore(
        progress: PlayerProgress,
        questsData: String,
        inventoryData: String,
        discoveredRegionCount: Int = 0,
        activatedRuneCount: Int = 0
    ) {
        progress.questProgress.clear()
        if (questsData.isNotBlank()) {
            questsData.split(";").forEach { record ->
                val parts = record.split(":")
                if (parts.size == 3) {
                    val definition = quests.firstOrNull { it.id == parts[0] } ?: return@forEach
                    val count = parts[1].toIntOrNull()?.coerceIn(0, definition.target) ?: 0
                    val completed = parts[2].toBoolean() || count >= definition.target
                    progress.questProgress[definition.id] = QuestProgress(
                        progress = if (completed) definition.target else count,
                        completed = completed
                    )
                }
            }
        }
        progress.inventory.clear()
        if (inventoryData.isNotBlank()) {
            inventoryData.split(",").forEach { record ->
                val parts = record.split(":")
                if (parts.size == 2) {
                    val id = parts[0]
                    val quantity = parts[1].toIntOrNull() ?: 0
                    if (items.any { it.id == id } && quantity > 0) {
                        progress.inventory[id] = quantity
                    }
                }
            }
        }
        sanitizeInventory(progress)
        initialize(progress, discoveredRegionCount, activatedRuneCount)
    }

    private fun sanitizeInventory(progress: PlayerProgress) {
        val safeEntries = progress.inventory.entries
            .filter { entry -> items.any { it.id == entry.key } && entry.value > 0 }
            .sortedBy { it.key }
        progress.inventory.clear()
        var remaining = INVENTORY_CAPACITY
        safeEntries.forEach { entry ->
            val accepted = entry.value.coerceAtMost(remaining)
            if (accepted > 0) {
                progress.inventory[entry.key] = accepted
                remaining -= accepted
            }
        }
    }
}

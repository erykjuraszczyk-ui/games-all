package com.eryk.jumanji

import kotlin.math.max

data class SpiritMastery(
    var level: Int = 1,
    var experience: Int = 0
)

data class SpiritAbilityResult(
    val energyCost: Int,
    val energyRestore: Int = 0,
    val bonusExperience: Int = 0,
    val speedBoostSeconds: Float = 0f,
    val message: String
)

object SpiritEvolution {
    const val MAX_MASTERY_LEVEL = 10

    fun experienceToNextLevel(level: Int): Int = 50 + (level - 1).coerceAtLeast(0) * 25

    fun grantMastery(mastery: SpiritMastery, amount: Int): Boolean {
        mastery.experience += amount.coerceAtLeast(0)
        var leveledUp = false
        while (mastery.level < MAX_MASTERY_LEVEL &&
            mastery.experience >= experienceToNextLevel(mastery.level)
        ) {
            mastery.experience -= experienceToNextLevel(mastery.level)
            mastery.level += 1
            leveledUp = true
        }
        if (mastery.level == MAX_MASTERY_LEVEL) {
            mastery.experience = mastery.experience.coerceAtMost(experienceToNextLevel(mastery.level) - 1)
        }
        return leveledUp
    }

    fun masteryFor(progress: PlayerProgress, spiritId: Int): SpiritMastery =
        progress.spiritMastery.getOrPut(spiritId) { SpiritMastery() }

    fun awardRune(progress: PlayerProgress, spiritId: Int): Boolean =
        grantMastery(masteryFor(progress, spiritId), 30)

    fun activate(progress: PlayerProgress, spiritId: Int): SpiritAbilityResult? {
        val mastery = masteryFor(progress, spiritId)
        val reduction = (mastery.level - 1).coerceAtMost(5)
        val result = when (spiritId) {
            0 -> SpiritAbilityResult(max(8, 18 - reduction), energyRestore = 10, message = "Korzenna osłona: energia +10")
            1 -> SpiritAbilityResult(max(10, 24 - reduction), energyRestore = 22, message = "Fala odnowy: energia +22")
            2 -> SpiritAbilityResult(max(8, 16 - reduction), energyRestore = 8, message = "Kamienny krok: energia +8")
            3 -> SpiritAbilityResult(max(8, 20 - reduction), speedBoostSeconds = 4f, message = "Impuls burzy: przyspieszenie na 4 sekundy")
            4 -> SpiritAbilityResult(max(8, 22 - reduction), bonusExperience = 15, message = "Iskra światła: +15 doświadczenia")
            5 -> SpiritAbilityResult(max(8, 18 - reduction), bonusExperience = 10, message = "Promień świtu: +10 doświadczenia")
            6 -> SpiritAbilityResult(max(6, 14 - reduction), energyRestore = 4, message = "Zasłona cienia: oszczędność energii")
            7 -> SpiritAbilityResult(max(10, 24 - reduction), energyRestore = 28, message = "Puls życia: energia +28")
            8 -> SpiritAbilityResult(max(8, 16 - reduction), energyRestore = 14, message = "Mroźna bariera: energia +14")
            else -> return null
        }
        if (progress.energy < result.energyCost) return null
        progress.energy = (progress.energy - result.energyCost + result.energyRestore).coerceIn(0, 100)
        if (result.bonusExperience > 0) GameRules.grantExperience(progress, result.bonusExperience)
        return result
    }

    fun encode(progress: PlayerProgress): String =
        progress.spiritMastery.toSortedMap().entries.joinToString(";") {
            "${it.key}:${it.value.level}:${it.value.experience}"
        }

    fun restore(progress: PlayerProgress, encoded: String) {
        progress.spiritMastery.clear()
        encoded.split(";").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 3) {
                val id = parts[0].toIntOrNull()
                val level = parts[1].toIntOrNull()
                val xp = parts[2].toIntOrNull()
                if (id != null && id in 0..8 && level != null && xp != null && level in 1..MAX_MASTERY_LEVEL && xp >= 0) {
                    progress.spiritMastery[id] = SpiritMastery(level, xp)
                }
            }
        }
    }
}

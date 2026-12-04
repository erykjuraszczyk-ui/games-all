package com.eryk.jumanji

import kotlin.math.hypot

data class Spirit(
    val id: Int,
    val name: String,
    val element: String,
    val role: String,
    val color: Int,
    val ability: String
)

data class Region(
    val id: Int,
    val name: String,
    val subtitle: String,
    val color: Int
)

data class RuneNode(
    val id: Int,
    val x: Float,
    val y: Float,
    val title: String
)

object GameCatalog {
    val spirits = listOf(
        Spirit(0, "Duch Korzeni", "Korzeń", "Strażnik", 0xFF75C66B.toInt(), "Korzenna osłona"),
        Spirit(1, "Duch Przypływu", "Woda", "Wsparcie", 0xFF54C7E8.toInt(), "Fala odnowy"),
        Spirit(2, "Duch Kamienia", "Kamień", "Obrońca", 0xFFB7A58A.toInt(), "Kamienny krok"),
        Spirit(3, "Duch Burzy", "Burza", "Kontrola", 0xFF9D9BEB.toInt(), "Impuls burzy"),
        Spirit(4, "Duch Żaru", "Żar", "Atak", 0xFFFF9863.toInt(), "Iskra światła"),
        Spirit(5, "Duch Świtu", "Świt", "Zwiadowca", 0xFFFFD978.toInt(), "Promień świtu"),
        Spirit(6, "Duch Cienia", "Cień", "Pojedynek", 0xFF9B8BCB.toInt(), "Zasłona cienia"),
        Spirit(7, "Duch Życia", "Życie", "Uzdrowiciel", 0xFF83D8A5.toInt(), "Puls życia"),
        Spirit(8, "Duch Mrozu", "Mróz", "Obrońca", 0xFF9AD9F5.toInt(), "Mroźna bariera")
    )

    val regions = listOf(
        Region(0, "Szmaragdowa Dżungla", "Serce pradawnego lasu", 0xFF2F8054.toInt()),
        Region(1, "Zatoka Przypływu", "Woda pamięta", 0xFF287C9B.toInt()),
        Region(2, "Kamienne Schody", "Ścieżka prób", 0xFF81745F.toInt()),
        Region(3, "Grzbiet Burz", "Wiatr niesie znaki", 0xFF656B91.toInt()),
        Region(4, "Dolina Żaru", "Ogród ciepłego światła", 0xFF9B6042.toInt()),
        Region(5, "Tarasy Świtu", "Pierwsze promienie", 0xFFAA9855.toInt()),
        Region(6, "Las Cieni", "Zagubione ścieżki", 0xFF4F496C.toInt()),
        Region(7, "Ogród Życia", "Źródło odnowy", 0xFF397B61.toInt()),
        Region(8, "Mroźne Wrota", "Cisza lodu", 0xFF658DA4.toInt()),
        Region(9, "Korona Świata", "Próba dziewięciu duchów", 0xFF7C7A54.toInt())
    )

    val runes = listOf(
        RuneNode(0, 440f, 430f, "Ziarno"),
        RuneNode(1, 780f, 670f, "Pnącze"),
        RuneNode(2, 1120f, 420f, "Korona"),
        RuneNode(3, 1510f, 790f, "Przypływ"),
        RuneNode(4, 1920f, 470f, "Świt")
    )

    fun distance(ax: Float, ay: Float, bx: Float, by: Float): Float =
        hypot(ax - bx, ay - by)
}

data class PlayerProgress(
    var x: Float = 250f,
    var y: Float = 260f,
    var level: Int = 1,
    var experience: Int = 0,
    var energy: Int = 100,
    var selectedSpirit: Int = 0,
    val completedRunes: MutableSet<Int> = mutableSetOf(),
    val spiritMastery: MutableMap<Int, SpiritMastery> = mutableMapOf(),
    val questProgress: MutableMap<String, QuestProgress> = mutableMapOf(),
    val inventory: MutableMap<String, Int> = mutableMapOf()
)

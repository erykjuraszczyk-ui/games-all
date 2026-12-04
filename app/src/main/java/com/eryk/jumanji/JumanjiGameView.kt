package com.eryk.jumanji

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class JumanjiGameView(
    context: Context,
    private val prefs: SharedPreferences
) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val progress = PlayerProgress()
    private val discoveredRegions = mutableSetOf<Int>()
    private var currentRegionId = 0
    private var spiritSpeedBoost = 0f
    private var lastFrameNanos = 0L
    private var moveX = 0f
    private var moveY = 0f
    private var joystickPointer = -1
    private var actionPointer = -1
    private var joystickX = 0f
    private var joystickY = 0f
    private var actionPulse = 0f
    private var message = "Znajdź pradawne runy i obudź serce dżungli."
    private var messageTimer = 5f
    private var showMap = false
    private var showAdventurePanel = false
    private var cameraX = 0f
    private var cameraY = 0f
    private val worldWidth = 2500f
    private val worldHeight = 1700f
    private val playerRadius = 23f
    private val runeRadius = 30f
    private val joystickBase = RectF()
    private val actionButton = RectF()
    private val spiritButton = RectF()
    private val mapButton = RectF()

    init {
        isFocusable = true
        progress.x = prefs.getFloat("player_x", 250f)
        progress.y = prefs.getFloat("player_y", 260f)
        progress.level = prefs.getInt("level", 1).coerceAtLeast(1)
        progress.experience = prefs.getInt("experience", 0).coerceAtLeast(0)
        progress.energy = prefs.getInt("energy", 100).coerceIn(0, 100)
        progress.selectedSpirit = prefs.getInt("spirit", 0).coerceIn(0, 8)
        val saved = prefs.getString("runes", "") ?: ""
        saved.split(",").mapNotNull { it.toIntOrNull() }.forEach { progress.completedRunes.add(it) }
        val knownRegions = prefs.getString("regions", "") ?: ""
        knownRegions.split(",").mapNotNull { it.toIntOrNull() }.forEach { discoveredRegions.add(it) }
        currentRegionId = WorldEvolution.regionAt(progress.x, progress.y, worldWidth, worldHeight)
        discoveredRegions.add(currentRegionId)
        SpiritEvolution.restore(progress, prefs.getString("spirit_mastery", "") ?: "")
        AdventureEvolution.restore(
            progress,
            prefs.getString("quest_progress", "") ?: "",
            prefs.getString("inventory", "") ?: "",
            discoveredRegions.size,
            progress.completedRunes.size
        )
    }

    fun saveProgress() {
        prefs.edit()
            .putFloat("player_x", progress.x)
            .putFloat("player_y", progress.y)
            .putInt("level", progress.level)
            .putInt("experience", progress.experience)
            .putInt("energy", progress.energy)
            .putInt("spirit", progress.selectedSpirit)
            .putString("runes", progress.completedRunes.joinToString(","))
            .putString("regions", discoveredRegions.sorted().joinToString(","))
            .putString("spirit_mastery", SpiritEvolution.encode(progress))
            .putString("quest_progress", AdventureEvolution.encodeQuests(progress))
            .putString("inventory", AdventureEvolution.encodeInventory(progress))
            .apply()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val now = System.nanoTime()
        val dt = if (lastFrameNanos == 0L) 0f else ((now - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
        lastFrameNanos = now
        update(dt)
        drawWorld(canvas)
        drawHud(canvas)
        postInvalidateOnAnimation()
    }

    private fun update(dt: Float) {
        if (dt <= 0f) return
        if (spiritSpeedBoost > 0f) spiritSpeedBoost = (spiritSpeedBoost - dt).coerceAtLeast(0f)
        val speed = 245f * if (spiritSpeedBoost > 0f) 1.5f else 1f
        progress.x = (progress.x + moveX * speed * dt).coerceIn(45f, worldWidth - 45f)
        progress.y = (progress.y + moveY * speed * dt).coerceIn(45f, worldHeight - 45f)
        val nextRegionId = WorldEvolution.regionAt(progress.x, progress.y, worldWidth, worldHeight)
        if (nextRegionId != currentRegionId) {
            currentRegionId = nextRegionId
            if (WorldEvolution.discover(nextRegionId, discoveredRegions, GameCatalog.regions.size)) {
                val region = GameCatalog.regions[nextRegionId]
                message = "Odkryto: ${region.name}"
                val questRewards = AdventureEvolution.recordEvent(progress, AdventureEvent.REGION_DISCOVERED)
                if (questRewards.isNotEmpty()) message = questRewards.joinToString(" • ") { "Misja ukończona: ${it.questTitle}" }
                messageTimer = 3.5f
                saveProgress()
            }
        }
        cameraX = (progress.x - width * 0.5f).coerceIn(0f, max(0f, worldWidth - width))
        cameraY = (progress.y - height * 0.5f).coerceIn(0f, max(0f, worldHeight - height))
        if (messageTimer > 0f) messageTimer -= dt
        actionPulse = (actionPulse - dt * 2.8f).coerceAtLeast(0f)
    }

    private fun drawWorld(canvas: Canvas) {
        canvas.drawColor(0xFF183B31.toInt())
        canvas.save()
        canvas.translate(-cameraX, -cameraY)

        // Ten authored regions arranged as a readable 5 x 2 world atlas.
        val cellW = worldWidth / 5f
        val cellH = worldHeight / 2f
        GameCatalog.regions.forEachIndexed { index, region ->
            val col = index % 5
            val row = index / 5
            p.color = region.color
            canvas.drawRect(col * cellW, row * cellH, (col + 1) * cellW, (row + 1) * cellH, p)
            p.color = 0x183A2118
            for (i in 0..5) {
                val tx = col * cellW + 70f + i * 95f
                val ty = row * cellH + 110f + (i % 3) * 125f
                drawTree(canvas, tx, ty, 0.8f + (i % 2) * 0.25f)
            }
            p.color = 0x22FFFFFF
            p.textSize = 34f
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(region.name.uppercase(), col * cellW + 34f, row * cellH + 52f, p)
        }

        // A winding river gives the first map a strong navigation landmark.
        p.color = 0xFF4AA6B8.toInt()
        p.strokeWidth = 44f
        p.strokeCap = Paint.Cap.ROUND
        p.style = Paint.Style.STROKE
        val river = android.graphics.Path().apply {
            moveTo(600f, 0f)
            cubicTo(720f, 350f, 420f, 650f, 720f, 900f)
            cubicTo(940f, 1150f, 700f, 1380f, 920f, 1700f)
        }
        canvas.drawPath(river, p)
        p.style = Paint.Style.FILL

        GameCatalog.runes.forEach { rune ->
            val complete = progress.completedRunes.contains(rune.id)
            p.color = if (complete) 0xFFB8E9A0.toInt() else 0xFFFFD77A.toInt()
            canvas.drawCircle(rune.x, rune.y, runeRadius + if (complete) 3f else 10f * actionPulse, p)
            p.color = 0xFF243A32.toInt()
            canvas.drawCircle(rune.x, rune.y, runeRadius * 0.48f, p)
            p.color = 0xFFFFFFFF.toInt()
            p.textSize = 17f
            p.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText(if (complete) "✓" else "✦", rune.x - 7f, rune.y + 6f, p)
        }

        // Gentle wandering wisps are environmental hazards to avoid, not combat targets.
        drawWisp(canvas, 1040f, 930f)
        drawWisp(canvas, 1770f, 1180f)
        drawWisp(canvas, 2160f, 760f)

        drawPlayer(canvas, progress.x, progress.y)
        canvas.restore()
    }

    private fun drawTree(canvas: Canvas, x: Float, y: Float, scale: Float) {
        p.color = 0xFF563F31.toInt()
        canvas.drawRoundRect(x - 7f * scale, y, x + 7f * scale, y + 42f * scale, 6f, 6f, p)
        p.color = 0xFF1E553B.toInt()
        canvas.drawCircle(x, y - 10f * scale, 30f * scale, p)
        p.color = 0xFF36764B.toInt()
        canvas.drawCircle(x - 14f * scale, y - 22f * scale, 19f * scale, p)
        canvas.drawCircle(x + 16f * scale, y - 18f * scale, 21f * scale, p)
    }

    private fun drawWisp(canvas: Canvas, x: Float, y: Float) {
        p.color = 0x8879DDF0.toInt()
        canvas.drawCircle(x, y, 35f, p)
        p.color = 0xFFE4FBFF.toInt()
        canvas.drawCircle(x, y, 11f, p)
    }

    private fun drawPlayer(canvas: Canvas, x: Float, y: Float) {
        val spirit = GameCatalog.spirits[progress.selectedSpirit]
        p.color = 0x55000000
        canvas.drawOval(x - 24f, y + 17f, x + 24f, y + 30f, p)
        p.color = spirit.color
        canvas.drawCircle(x, y, playerRadius, p)
        p.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(x - 7f, y - 5f, 4f, p)
        canvas.drawCircle(x + 7f, y - 5f, 4f, p)
        p.color = 0xFF18352D.toInt()
        canvas.drawCircle(x - 7f, y - 5f, 1.8f, p)
        canvas.drawCircle(x + 7f, y - 5f, 1.8f, p)
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 15f
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(spirit.element, x, y - 34f, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun drawHud(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val spirit = GameCatalog.spirits[progress.selectedSpirit]

        drawPanel(canvas, 22f, 20f, min(440f, w * 0.42f), 118f)
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 25f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("JUMANJI  2.114.0", 42f, 54f, p)
        p.textSize = 17f
        p.typeface = Typeface.DEFAULT
        canvas.drawText("${spirit.name}  •  Poziom ${progress.level}", 42f, 82f, p)
        val mastery = SpiritEvolution.masteryFor(progress, progress.selectedSpirit)
        p.textSize = 14f
        canvas.drawText("Mistrzostwo ducha: ${mastery.level}/10", 42f, 105f, p)
        canvas.drawText("Energia", 42f, 111f, p)
        drawBar(canvas, 112f, 96f, 170f, 13f, progress.energy / 100f, 0xFF76D7B0.toInt())
        val xpNeed = GameRules.experienceToNextLevel(progress.level)
        drawBar(canvas, 300f, 96f, 105f, 13f, progress.experience.toFloat() / xpNeed, 0xFFFFD477.toInt())

        drawPanel(canvas, w * 0.5f - 190f, 20f, w * 0.5f + 190f, 82f)
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 18f
        p.textAlign = Paint.Align.CENTER
        canvas.drawText("RUNY  ${progress.completedRunes.size}/${GameCatalog.runes.size}", w * 0.5f, 48f, p)
        p.textSize = 14f
        canvas.drawText("DZIENNIK • dotknij, aby otworzyć", w * 0.5f, 68f, p)
        p.textAlign = Paint.Align.LEFT

        drawPanel(canvas, w - 260f, 20f, w - 22f, 118f)
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 17f
        canvas.drawText("DUCH: ${spirit.element}", w - 242f, 50f, p)
        canvas.drawText("Zmień postać  ↻", w - 242f, 76f, p)
        val rightMastery = SpiritEvolution.masteryFor(progress, progress.selectedSpirit)
        p.textSize = 14f
        canvas.drawText("Mistrzostwo ${rightMastery.level}/10", w - 242f, 101f, p)

        if (messageTimer > 0f) {
            drawPanel(canvas, w * 0.5f - 260f, h - 92f, w * 0.5f + 260f, h - 40f)
            p.color = 0xFFFFFFFF.toInt()
            p.textSize = 17f
            p.textAlign = Paint.Align.CENTER
            canvas.drawText(message, w * 0.5f, h - 60f, p)
            p.textAlign = Paint.Align.LEFT
        }

        drawControls(canvas)
        if (showMap) drawMiniMap(canvas)
        if (showAdventurePanel) drawAdventurePanel(canvas)
    }

    private fun drawControls(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val baseX = w * 0.16f
        val baseY = h * 0.78f
        joystickBase.set(baseX - 68f, baseY - 68f, baseX + 68f, baseY + 68f)
        p.color = 0x55333333
        canvas.drawCircle(baseX, baseY, 68f, p)
        p.color = 0x99FFFFFF.toInt()
        canvas.drawCircle(baseX + moveX * 35f, baseY + moveY * 35f, 29f, p)

        actionButton.set(w - 170f, h - 158f, w - 42f, h - 30f)
        p.color = if (actionPulse > 0f) 0xFFFFE29A.toInt() else 0xCC2B5545.toInt()
        canvas.drawCircle(actionButton.centerX(), actionButton.centerY(), 64f, p)
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 19f
        p.textAlign = Paint.Align.CENTER
        canvas.drawText("AKCJA", actionButton.centerX(), actionButton.centerY() + 7f, p)
        p.textAlign = Paint.Align.LEFT

        mapButton.set(w - 105f, h * 0.40f, w - 34f, h * 0.40f + 64f)
        p.color = 0xAA203E34.toInt()
        canvas.drawRoundRect(mapButton, 20f, 20f, p)
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 16f
        p.textAlign = Paint.Align.CENTER
        canvas.drawText("MAPA", mapButton.centerX(), mapButton.centerY() + 5f, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun drawMiniMap(canvas: Canvas) {
        val w = width.toFloat()
        val left = w - 310f
        val top = 112f
        drawPanel(canvas, left, top, left + 285f, top + 185f)
        p.color = 0xFF315D48.toInt()
        canvas.drawRect(left + 12f, top + 12f, left + 273f, top + 173f, p)
        val cellW = 261f / 5f
        val cellH = 161f / 2f
        GameCatalog.regions.forEach { region ->
            val col = region.id % 5
            val row = region.id / 5
            p.color = if (discoveredRegions.contains(region.id)) 0xFF9AD9A7.toInt() else 0xFF52685B.toInt()
            canvas.drawRect(left + 12f + col * cellW + 2f, top + 12f + row * cellH + 2f, left + 12f + (col + 1) * cellW - 2f, top + 12f + (row + 1) * cellH - 2f, p)
        }
        p.color = 0xFF64B7C3.toInt()
        canvas.drawLine(left + 85f, top + 12f, left + 125f, top + 173f, p)
        p.color = 0xFFFFE08A.toInt()
        val px = left + 12f + (progress.x / worldWidth) * 261f
        val py = top + 12f + (progress.y / worldHeight) * 161f
        canvas.drawCircle(px, py, 6f, p)
    }

    private fun drawAdventurePanel(canvas: Canvas) {
        val left = width * 0.5f - 245f
        val top = 118f
        val right = width * 0.5f + 245f
        val bottom = 475f
        drawPanel(canvas, left, top, right, bottom)
        p.color = 0xFFFFFFFF.toInt()
        p.typeface = Typeface.DEFAULT_BOLD
        p.textSize = 21f
        canvas.drawText("DZIENNIK PRZYGÓD", left + 22f, top + 32f, p)
        p.typeface = Typeface.DEFAULT
        var y = top + 66f
        AdventureEvolution.quests.forEach { quest ->
            val state = progress.questProgress[quest.id] ?: QuestProgress()
            p.color = if (state.completed) 0xFF9BE3B0.toInt() else 0xFFFFD98A.toInt()
            p.textSize = 16f
            canvas.drawText(if (state.completed) "✓ ${quest.title}" else "○ ${quest.title}", left + 22f, y, p)
            p.color = 0xFFE2EEE8.toInt()
            p.textSize = 12f
            canvas.drawText(quest.description, left + 22f, y + 17f, p)
            canvas.drawText("${state.progress.coerceAtMost(quest.target)}/${quest.target}", right - 58f, y, p)
            y += 52f
        }
        p.color = 0xFFFFFFFF.toInt()
        p.typeface = Typeface.DEFAULT_BOLD
        p.textSize = 17f
        canvas.drawText("EKWIPUNEK ${progress.inventory.values.sum()}/${AdventureEvolution.INVENTORY_CAPACITY}", left + 22f, y + 3f, p)
        p.typeface = Typeface.DEFAULT
        p.textSize = 13f
        val entries = progress.inventory.entries.toList()
        if (entries.isEmpty()) {
            p.color = 0xFFCFDDD5.toInt()
            canvas.drawText("Pusty — nagrody z misji pojawią się tutaj.", left + 22f, y + 25f, p)
        } else {
            entries.take(4).forEachIndexed { index, entry ->
                p.color = 0xFFCFDDD5.toInt()
                canvas.drawText("${AdventureEvolution.itemName(entry.key)} × ${entry.value}", left + 22f + (index % 2) * 215f, y + 26f + (index / 2) * 20f, p)
            }
        }
    }

    private fun drawPanel(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        p.color = 0xCC10251F.toInt()
        canvas.drawRoundRect(RectF(left, top, right, bottom), 18f, 18f, p)
        p.color = 0x557CE0B1
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(left, top, right, bottom), 18f, 18f, p)
        p.style = Paint.Style.FILL
    }

    private fun drawBar(canvas: Canvas, x: Float, y: Float, width: Float, height: Float, value: Float, color: Int) {
        p.color = 0xFF33483F.toInt()
        canvas.drawRoundRect(x, y, x + width, y + height, 7f, 7f, p)
        p.color = color
        canvas.drawRoundRect(x, y, x + width * value.coerceIn(0f, 1f), y + height, 7f, 7f, p)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val w = width.toFloat()
        val h = height.toFloat()
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                val x = event.getX(index)
                val y = event.getY(index)
                val id = event.getPointerId(index)
                if (y > h * 0.55f && x < w * 0.42f && joystickPointer == -1) {
                    joystickPointer = id
                    joystickX = x
                    joystickY = y
                    updateJoystick(x, y)
                } else if (actionButton.contains(x, y) && actionPointer == -1) {
                    actionPointer = id
                    performAction()
                } else if (mapButton.contains(x, y)) {
                    showMap = !showMap
                } else if (x > w - 270f && y < 130f) {
                    progress.selectedSpirit = GameRules.nextSpirit(progress.selectedSpirit, GameCatalog.spirits.size)
                    message = "Wybrano: ${GameCatalog.spirits[progress.selectedSpirit].name}"
                    messageTimer = 2.5f
                    saveProgress()
                } else if (x > w * 0.38f && x < w * 0.65f && y < 95f) {
                    showAdventurePanel = !showAdventurePanel
                }
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    if (id == joystickPointer) updateJoystick(event.getX(i), event.getY(i))
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val id = event.getPointerId(event.actionIndex)
                if (id == joystickPointer) {
                    joystickPointer = -1
                    moveX = 0f
                    moveY = 0f
                }
                if (id == actionPointer) actionPointer = -1
                invalidate()
                return true
            }
        }
        return true
    }

    private fun updateJoystick(x: Float, y: Float) {
        val dx = (x - joystickX) / 58f
        val dy = (y - joystickY) / 58f
        val vector = GameRules.movementVector(dx, dy)
        moveX = vector.first
        moveY = vector.second
    }

    private fun performAction() {
        actionPulse = 1f
        val nearest = GameCatalog.runes
            .filterNot { progress.completedRunes.contains(it.id) }
            .minByOrNull { GameCatalog.distance(progress.x, progress.y, it.x, it.y) }
        if (nearest != null && GameCatalog.distance(progress.x, progress.y, nearest.x, nearest.y) < 115f) {
            if (GameRules.completeRune(progress, nearest.id)) {
                val masteryLevelled = SpiritEvolution.awardRune(progress, progress.selectedSpirit)
                val mastery = SpiritEvolution.masteryFor(progress, progress.selectedSpirit)
                message = if (masteryLevelled) {
                    "${GameCatalog.spirits[progress.selectedSpirit].name}: mistrzostwo ${mastery.level}!"
                } else {
                    "Runa ${nearest.title} aktywowana! +35 XP, +30 mistrzostwa ducha."
                }
                val questRewards = AdventureEvolution.recordEvent(progress, AdventureEvent.RUNE_ACTIVATED)
                if (questRewards.isNotEmpty()) message = questRewards.joinToString(" • ") { "Misja: ${it.questTitle} ukończona" }
                messageTimer = 3.2f
                saveProgress()
                if (progress.completedRunes.size == GameCatalog.runes.size) {
                    message = "Serce dżungli przebudziło się. Pierwszy rozdział ukończony!"
                    messageTimer = 7f
                }
            }
            return
        }
        val result = SpiritEvolution.activate(progress, progress.selectedSpirit)
        if (result != null) {
            spiritSpeedBoost = max(spiritSpeedBoost, result.speedBoostSeconds)
            val questRewards = AdventureEvolution.recordEvent(progress, AdventureEvent.SPIRIT_ABILITY_USED)
            message = if (questRewards.isNotEmpty()) questRewards.joinToString(" • ") { "Misja: ${it.questTitle} ukończona" } else result.message
            messageTimer = 2.8f
            saveProgress()
        } else {
            message = "Za mało energii na zdolność ducha."
            messageTimer = 2.5f
        }
    }
}

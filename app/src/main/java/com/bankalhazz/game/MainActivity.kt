
package com.bankalhazz.game

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = Color.rgb(9, 11, 19)
        window.navigationBarColor = Color.rgb(9, 11, 19)
        setContentView(BankGameView(this))
    }
}

private data class Player(
    val name: String,
    val color: Int,
    var money: Int = 15000,
    var position: Int = 0,
    var bankrupt: Boolean = false,
    var inJail: Boolean = false,
    var jailTurns: Int = 0,
    var startPasses: Int = 0
)

private data class Property(
    val name: String,
    val price: Int,
    val rent: Int,
    val color: Int,
    var owner: Int = -1,
    var level: Int = 0
)

private class BankGameView(context: Context) : View(context) {

    private val bg = Color.rgb(9, 11, 19)
    private val panel = Color.rgb(21, 26, 41)
    private val purple = Color.rgb(139, 124, 255)
    private val cyan = Color.rgb(85, 214, 232)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 173, 195)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val players = mutableListOf(
        Player("أحمر", Color.rgb(255, 91, 91)),
        Player("أزرق", Color.rgb(76, 157, 255)),
        Player("أخضر", Color.rgb(70, 210, 139)),
        Player("أصفر", Color.rgb(255, 204, 77))
    )

    private val properties = arrayOf(
        Property("شارع النيل", 1200, 200, Color.rgb(115, 190, 230)),
        Property("شارع الهرم", 1400, 250, Color.rgb(115, 190, 230)),
        Property("ميدان الجيزة", 1600, 300, Color.rgb(115, 190, 230)),
        Property("محطة القطار", 2000, 400, Color.LTGRAY),
        Property("شارع التحرير", 1800, 350, Color.rgb(240, 120, 120)),
        Property("وسط البلد", 2200, 450, Color.rgb(240, 120, 120)),
        Property("شارع قصر النيل", 2400, 500, Color.rgb(240, 120, 120)),
        Property("فرصة", 0, 0, Color.rgb(85, 214, 232)),
        Property("شارع الجامعة", 2600, 550, Color.rgb(235, 170, 80)),
        Property("شارع السودان", 2800, 600, Color.rgb(235, 170, 80)),
        Property("المطار", 3000, 650, Color.LTGRAY),
        Property("شارع المعادي", 3200, 700, Color.rgb(100, 190, 130)),
        Property("حدائق المعادي", 3400, 750, Color.rgb(100, 190, 130)),
        Property("ضريبة", 0, 0, Color.rgb(255, 100, 100)),
        Property("شارع الإسكندرية", 3600, 800, Color.rgb(100, 160, 240)),
        Property("كورنيش البحر", 3800, 850, Color.rgb(100, 160, 240)),
        Property("محطة المترو", 2000, 400, Color.LTGRAY),
        Property("شارع الساحل", 4000, 900, Color.rgb(190, 120, 230)),
        Property("شارع القلعة", 4200, 950, Color.rgb(190, 120, 230)),
        Property("فرصة", 0, 0, Color.rgb(85, 214, 232)),
        Property("مدينة نصر", 4400, 1000, Color.rgb(230, 190, 80)),
        Property("مكرم عبيد", 4600, 1050, Color.rgb(230, 190, 80)),
        Property("السجن", 0, 0, Color.GRAY),
        Property("شارع عباس العقاد", 4800, 1100, Color.rgb(100, 190, 130)),
        Property("شارع الطيران", 5000, 1150, Color.rgb(100, 190, 130)),
        Property("الميناء", 2000, 400, Color.LTGRAY),
        Property("الزمالك", 5200, 1200, Color.rgb(170, 120, 230)),
        Property("شارع أبو الفدا", 5400, 1250, Color.rgb(170, 120, 230)),
        Property("صندوق الحظ", 0, 0, Color.rgb(85, 214, 232)),
        Property("العاصمة الجديدة", 6000, 1400, Color.rgb(240, 150, 80)),
        Property("البرج التجاري", 6500, 1500, Color.rgb(240, 150, 80)),
        Property("ضريبة", 0, 0, Color.rgb(255, 100, 100)),
        Property("المدينة الساحلية", 7000, 1600, Color.rgb(100, 180, 220)),
        Property("المنتجع السياحي", 7500, 1800, Color.rgb(100, 180, 220)),
        Property("فرصة", 0, 0, Color.rgb(85, 214, 232)),
        Property("المنطقة الصناعية", 8000, 2000, Color.rgb(160, 160, 170)),
        Property("المصنع الكبير", 8500, 2200, Color.rgb(160, 160, 170)),
        Property("المحطة المركزية", 2500, 500, Color.LTGRAY),
        Property("الحي الملكي", 9500, 2500, Color.rgb(220, 180, 80)),
        Property("القصر الكبير", 11000, 3000, Color.rgb(220, 180, 80))
    )

    private var currentPlayer = 0
    private var dice1 = 1
    private var dice2 = 1
    private var hasRolled = false
    private var moving = false
    private var message = "ابدأ اللعب! اضغط على زر رمي النرد"
    private var round = 1
    private var gameOver = false

    private var boardLeft = 0f
    private var boardTop = 0f
    private var boardSize = 0f
    private var cell = 0f
    private var sideLeft = 0f
    private var sideWidth = 0f

    private var buttonRoll = RectF()
    private var buttonBuy = RectF()
    private var buttonBuild = RectF()
    private var buttonEnd = RectF()
    private var buttonCards = RectF()
    private var buttonReset = RectF()

    private val random = Random(System.currentTimeMillis())

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bg)

        val w = width.toFloat()
        val h = height.toFloat()

        val margin = 18f
        boardSize = minOf(h - margin * 2, w * 0.67f)
        boardLeft = margin
        boardTop = (h - boardSize) / 2f
        cell = boardSize / 11f

        sideLeft = boardLeft + boardSize + 22f
        sideWidth = w - sideLeft - margin

        drawBoard(canvas)
        drawPlayers(canvas)
        drawSidePanel(canvas)
    }

    private fun text(
        canvas: Canvas,
        value: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int = white,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT
    ) {
        paint.color = color
        paint.textSize = size
        paint.typeface = if (bold)
            Typeface.create("sans-serif", Typeface.BOLD)
        else
            Typeface.create("sans-serif", Typeface.NORMAL)
        paint.textAlign = align
        paint.style = Paint.Style.FILL
        canvas.drawText(value, x, y, paint)
    }

    private fun rounded(
        canvas: Canvas,
        rect: RectF,
        color: Int,
        radius: Float = 12f
    ) {
        paint.color = color
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(rect, radius, radius, paint)
    }

    private fun drawBoard(canvas: Canvas) {
        val outer = RectF(
            boardLeft,
            boardTop,
            boardLeft + boardSize,
            boardTop + boardSize
        )

        rounded(canvas, outer, Color.rgb(33, 43, 60), 18f)

        for (i in 0 until 40) {
            val rect = getCellRect(i)
            val prop = properties[i]

            val ownerColor = if (prop.owner >= 0) {
                players[prop.owner].color
            } else {
                Color.rgb(239, 235, 218)
            }

            rounded(canvas, rect, ownerColor, 4f)

            if (prop.price > 0) {
                paint.color = prop.color
                paint.style = Paint.Style.FILL
                canvas.drawRect(
                    rect.left + 2f,
                    rect.top + 2f,
                    rect.right - 2f,
                    rect.top + 9f,
                    paint
                )
            }

            if (i == 0) {
                text(canvas, "بداية", rect.centerX(), rect.centerY(),
                    11f, Color.BLACK, true, Paint.Align.CENTER)
            } else if (i == 10) {
                text(canvas, "السجن", rect.centerX(), rect.centerY(),
                    10f, Color.BLACK, true, Paint.Align.CENTER)
            } else if (i == 20) {
                text(canvas, "زيارة", rect.centerX(), rect.centerY(),
                    10f, Color.BLACK, true, Paint.Align.CENTER)
            } else if (i == 30) {
                text(canvas, "اذهب للسجن", rect.centerX(), rect.centerY(),
                    8f, Color.BLACK, true, Paint.Align.CENTER)
            } else {
                text(
                    canvas,
                    prop.name.take(12),
                    rect.centerX(),
                    rect.centerY() + 3f,
                    8f,
                    Color.DKGRAY,
                    true,
                    Paint.Align.CENTER
                )
            }

            if (prop.owner >= 0) {
                paint.color = Color.BLACK
                canvas.drawCircle(rect.right - 7f, rect.top + 15f, 4f, paint)
            }

            if (prop.level > 0) {
                text(canvas, "★${prop.level}", rect.centerX(),
                    rect.bottom - 4f, 8f, Color.rgb(180, 80, 20),
                    true, Paint.Align.CENTER)
            }
        }

        val center = RectF(
            boardLeft + cell * 2f,
            boardTop + cell * 2f,
            boardLeft + cell * 9f,
            boardTop + cell * 9f
        )

        rounded(canvas, center, Color.rgb(17, 25, 39), 12f)

        text(canvas, "بنك الحظ", center.centerX(),
            center.centerY() - 22f, 32f, purple, true, Paint.Align.CENTER)

        text(canvas, "لعبة العقارات والتجارة", center.centerX(),
            center.centerY() + 12f, 15f, white, true, Paint.Align.CENTER)

        text(canvas, "الجولة $round", center.centerX(),
            center.centerY() + 38f, 13f, cyan, true, Paint.Align.CENTER)
    }

    private fun getCellRect(index: Int): RectF {
        val x: Int
        val y: Int

        when {
            index in 0..10 -> {
                x = 10 - index
                y = 10
            }
            index in 11..20 -> {
                x = 0
                y = 9 - (index - 11)
            }
            index in 21..30 -> {
                x = index - 20
                y = 0
            }
            else -> {
                x = 10
                y = index - 30
            }
        }

        return RectF(
            boardLeft + x * cell,
            boardTop + y * cell,
            boardLeft + (x + 1) * cell,
            boardTop + (y + 1) * cell
        )
    }

    private fun drawPlayers(canvas: Canvas) {
        for ((index, player) in players.withIndex()) {
            if (player.bankrupt) continue

            val rect = getCellRect(player.position)
            val offset = index % 4

            val cx = rect.centerX() + when (offset) {
                0 -> -cell * 0.22f
                1 -> cell * 0.22f
                2 -> -cell * 0.22f
                else -> cell * 0.22f
            }

            val cy = rect.centerY() + when (offset) {
                0, 1 -> -cell * 0.12f
                else -> cell * 0.20f
            }

            paint.color = Color.BLACK
            canvas.drawCircle(cx + 1f, cy + 2f, 7f, paint)

            paint.color = player.color
            canvas.drawCircle(cx, cy, 6f, paint)

            paint.color = white
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f
            canvas.drawCircle(cx, cy, 6f, paint)
            paint.style = Paint.Style.FILL
        }
    }

    private fun drawSidePanel(canvas: Canvas) {
        val panelRect = RectF(
            sideLeft,
            15f,
            sideLeft + sideWidth,
            height - 15f
        )

        rounded(canvas, panelRect, panel, 18f)

        val x = sideLeft + 16f
        val right = sideLeft + sideWidth - 16f
        var y = 42f

        text(canvas, "بنك الحظ", x, y, 23f, purple, true)
        y += 27f

        text(canvas, "دور اللاعب: ${players[currentPlayer].name}",
            x, y, 15f, players[currentPlayer].color, true)
        y += 25f

        for (p in players) {
            val status = if (p.bankrupt) "مفلس" else "${p.money} جنيه"
            text(canvas, "${p.name}: $status", x, y, 12f,
                if (p.bankrupt) Color.GRAY else white, true)
            y += 20f
        }

        y += 5f

        val diceRect = RectF(x, y, right, y + 55f)
        rounded(canvas, diceRect, Color.rgb(33, 42, 61), 10f)

        text(canvas, "🎲  $dice1     $dice2",
            diceRect.centerX(), diceRect.centerY() + 8f,
            24f, cyan, true, Paint.Align.CENTER)

        y += 68f

        text(canvas, message.take(55), x, y, 12f, muted, true)
        y += 22f

        val gap = 8f
        val buttonHeight = 39f
        val buttonWidth = (sideWidth - 32f - gap) / 2f

        buttonRoll = RectF(x, y, x + buttonWidth, y + buttonHeight)
        buttonBuy = RectF(x + buttonWidth + gap, y, right, y + buttonHeight)

        drawButton(canvas, buttonRoll, "رمي النرد", purple)
        drawButton(canvas, buttonBuy, "شراء", Color.rgb(40, 150, 110))

        y += buttonHeight + 8f

        buttonBuild = RectF(x, y, x + buttonWidth, y + buttonHeight)
        buttonCards = RectF(x + buttonWidth + gap, y, right, y + buttonHeight)

        drawButton(canvas, buttonBuild, "تطوير", Color.rgb(180, 120, 45))
        drawButton(canvas, buttonCards, "عقاراتي", Color.rgb(50, 125, 165))

        y += buttonHeight + 8f

        buttonEnd = RectF(x, y, x + buttonWidth, y + buttonHeight)
        buttonReset = RectF(x + buttonWidth + gap, y, right, y + buttonHeight)

        drawButton(canvas, buttonEnd, "إنهاء الدور", Color.rgb(90, 95, 120))
        drawButton(canvas, buttonReset, "القواعد / إعادة", Color.rgb(130, 70, 90))

        y += buttonHeight + 12f

        text(canvas, "العقار الحالي:", x, y, 12f, cyan, true)
        y += 19f

        val prop = properties[players[currentPlayer].position]
        text(canvas, prop.name, x, y, 12f, white, true)
        y += 18f

        if (prop.price > 0) {
            text(canvas, "السعر: ${prop.price} جنيه", x, y, 11f, muted)
            y += 17f
            text(canvas, "الإيجار: ${prop.rent} جنيه", x, y, 11f, muted)
        } else {
            text(canvas, "خانة خاصة", x, y, 11f, muted)
        }
    }

    private fun drawButton(
        canvas: Canvas,
        rect: RectF,
        label: String,
        color: Int
    ) {
        rounded(canvas, rect, color, 9f)
        text(canvas, label, rect.centerX(), rect.centerY() + 5f,
            12f, white, true, Paint.Align.CENTER)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_UP) return true

        val x = event.x
        val y = event.y

        if (buttonRoll.contains(x, y)) {
            rollDice()
        } else if (buttonBuy.contains(x, y)) {
            buyProperty()
        } else if (buttonBuild.contains(x, y)) {
            upgradeProperty()
        } else if (buttonEnd.contains(x, y)) {
            endTurn()
        } else if (buttonCards.contains(x, y)) {
            showProperties()
        } else if (buttonReset.contains(x, y)) {
            if (gameOver) {
                resetGame()
            } else {
                message = "الهدف: شراء العقارات وجمع الإيجار!"
            }
        }

        invalidate()
        return true
    }

    private fun rollDice() {
        if (gameOver || moving) return

        if (hasRolled) {
            message = "أنهِ دورك أولاً"
            invalidate()
            return
        }

        val player = players[currentPlayer]

        if (player.bankrupt) {
            endTurn()
            return
        }

        if (player.inJail) {
            player.jailTurns--

            if (player.jailTurns > 0) {
                message = "أنت في السجن! انتظر دورًا آخر"
                hasRolled = true
                invalidate()
                return
            }

            player.inJail = false
            message = "خرجت من السجن!"
        }

        dice1 = random.nextInt(1, 7)
        dice2 = random.nextInt(1, 7)

        hasRolled = true
        val steps = dice1 + dice2

        message = "${player.name} رمى النرد: $steps"
        movePlayer(steps)
    }

    private fun movePlayer(steps: Int) {
        val player = players[currentPlayer]
        moving = true

        var moved = 0

        val runnable = object : Runnable {
            override fun run() {
                if (moved < steps) {
                    player.position = (player.position + 1) % 40

                    if (player.position == 0) {
                        player.startPasses++

                        if (player.startPasses <= 30) {
                            player.money += 200
                            message = "مررت بالبداية! حصلت على 200 جنيه من البنك"
                        } else {
                            message = "انتهى تمويل البنك بعد 30 مرة مرور"
                        }
                    }

                    moved++
                    invalidate()
                    postDelayed(this, 180)
                } else {
                    moving = false
                    landOnProperty()
                    invalidate()
                }
            }
        }

        post(runnable)
    }

    private fun landOnProperty() {
        val player = players[currentPlayer]
        val index = player.position
        val prop = properties[index]

        when (index) {
            0 -> {
                message = if (player.startPasses <= 30) {
                    "مررت بالبداية! حصلت على 200 جنيه"
                } else {
                    "انتهى تمويل البنك بعد 30 مرة مرور"
                }
            }

            10, 20 -> {
                message = "زيارة مجانية"
            }

            30 -> {
                player.position = 10
                player.inJail = true
                player.jailTurns = 1
                message = "ذهبت إلى السجن!"
            }

            7, 19, 28, 34 -> {
                drawChanceCard()
            }

            13, 31 -> {
                player.money -= 1000
                message = "دفعت ضريبة 1000 جنيه"
                checkBankruptcy()
            }

            else -> {
                if (prop.owner >= 0 && prop.owner != currentPlayer) {
                    val rent = prop.rent * (prop.level + 1)
                    player.money -= rent
                    players[prop.owner].money += rent
                    message = "دفعت إيجارًا ${rent} جنيه إلى ${players[prop.owner].name}"
                    checkBankruptcy()
                } else if (prop.owner == currentPlayer) {
                    message = "هذا العقار ملكك بالفعل"
                } else if (prop.price > 0) {
                    message = "يمكنك شراء ${prop.name} مقابل ${prop.price}"
                } else {
                    message = "خانة خاصة"
                }
            }
        }

        invalidate()
    }

    private fun buyProperty() {
        if (!hasRolled || moving || gameOver) {
            message = "ارمِ النرد أولاً"
            invalidate()
            return
        }

        val player = players[currentPlayer]
        val prop = properties[player.position]

        if (prop.price <= 0) {
            message = "لا يمكن شراء هذه الخانة"
        } else if (prop.owner >= 0) {
            message = "هذا العقار مملوك بالفعل"
        } else if (player.money < prop.price) {
            message = "رصيدك لا يكفي لشراء العقار"
        } else {
            player.money -= prop.price
            prop.owner = currentPlayer
            message = "مبروك! اشتريت ${prop.name}"
        }

        invalidate()
    }

    private fun upgradeProperty() {
        val player = players[currentPlayer]
        val prop = properties[player.position]

        if (!hasRolled || moving) {
            message = "ارمِ النرد أولاً"
        } else if (prop.owner != currentPlayer) {
            message = "يجب أن تقف على عقار تملكه"
        } else if (prop.level >= 3) {
            message = "وصل العقار لأقصى تطوير"
        } else {
            val cost = prop.price / 2

            if (player.money >= cost) {
                player.money -= cost
                prop.level++
                message = "تم تطوير ${prop.name} إلى المستوى ${prop.level}"
            } else {
                message = "لا تملك مالًا كافيًا للتطوير"
            }
        }

        invalidate()
    }

    private fun drawChanceCard() {
        val player = players[currentPlayer]

        when (random.nextInt(6)) {
            0 -> {
                player.money += 1500
                message = "بطاقة حظ: ربحت 1500 جنيه!"
            }

            1 -> {
                player.money -= 1000
                message = "بطاقة حظ: دفعت غرامة 1000 جنيه"
            }

            2 -> {
                player.money += 2500
                message = "مكافأة استثمار: ربحت 2500 جنيه!"
            }

            3 -> {
                player.position = 0
                player.money += 2000
                message = "عدت إلى البداية وربحت 2000 جنيه"
            }

            4 -> {
                player.inJail = true
                player.jailTurns = 1
                player.position = 10
                message = "بطاقة حظ: اذهب إلى السجن!"
            }

            else -> {
                player.money += 500
                message = "هدية من البنك: 500 جنيه"
            }
        }

        checkBankruptcy()
    }

    private fun showProperties() {
        val owned = properties.filter { it.owner == currentPlayer }

        message = if (owned.isEmpty()) {
            "لا تملك أي عقارات حتى الآن"
        } else {
            "عقاراتك: " + owned.take(3).joinToString("، ") { it.name }
        }

        invalidate()
    }

    private fun endTurn() {
        if (moving || gameOver) return

        hasRolled = false

        var attempts = 0

        do {
            currentPlayer = (currentPlayer + 1) % players.size
            attempts++
        } while (players[currentPlayer].bankrupt && attempts < players.size)

        if (players.count { !it.bankrupt } <= 1) {
            finishGame()
            return
        }

        if (currentPlayer == 0) round++

        message = "دور ${players[currentPlayer].name}"
        invalidate()
    }

    private fun checkBankruptcy() {
        val player = players[currentPlayer]

        if (player.money < 0) {
            player.bankrupt = true
            player.money = 0

            for (prop in properties) {
                if (prop.owner == currentPlayer) {
                    prop.owner = -1
                    prop.level = 0
                }
            }

            message = "${player.name} أعلن إفلاسه!"
        }

        if (players.count { !it.bankrupt } <= 1) {
            finishGame()
        }
    }

    private fun finishGame() {
        gameOver = true

        val winner = players.firstOrNull { !it.bankrupt }

        message = if (winner != null) {
            "الفائز هو ${winner.name}! اضغط إعادة لبدء لعبة جديدة"
        } else {
            "انتهت اللعبة! اضغط إعادة"
        }
    }

    private fun resetGame() {
        for (p in players) {
            p.money = 15000
            p.position = 0
            p.bankrupt = false
            p.inJail = false
            p.jailTurns = 0
            p.startPasses = 0
        }

        for (prop in properties) {
            prop.owner = -1
            prop.level = 0
        }

        currentPlayer = 0
        dice1 = 1
        dice2 = 1
        hasRolled = false
        moving = false
        gameOver = false
        round = 1
        message = "لعبة جديدة! ارمِ النرد للبدء"

        invalidate()
    }
}

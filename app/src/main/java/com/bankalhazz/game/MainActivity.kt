package com.bankalhazz.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.BitmapFactory
import android.view.View
import android.view.MotionEvent
import android.content.pm.ActivityInfo
import android.view.WindowManager
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity() {

    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        game = GameView()
        setContentView(game)
    }

    inner class GameView : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val names = arrayOf(
            "أنت", "أحمد", "سارة", "محمود"
        )

        private val colors = intArrayOf(
            Color.rgb(20, 130, 255),
            Color.rgb(235, 45, 45),
            Color.rgb(190, 45, 220),
            Color.rgb(20, 180, 90)
        )

        private val money = intArrayOf(
            15000, 12500, 13700, 14200
        )

        private val positions = IntArray(4)

        // عدد مرات المرور من خانة البداية لكل لاعب
        private val startPasses = IntArray(4)

        private val owners = IntArray(40) { -1 }

        private val levels = IntArray(40)

        private val prices = intArrayOf(
            0, 600, 800, 900, 1000,
            1100, 1200, 1300, 1400, 1500,
            0, 1600, 1700, 1800, 1900,
            2000, 2100, 2200, 2300, 2400,
            0, 2500, 2600, 2700, 2800,
            2900, 3000, 3100, 3200, 3300,
            0, 3400, 3500, 3600, 3700,
            3800, 3900, 4000, 4100, 4200
        )

        private val places = arrayOf(
            "البداية",
            "القاهرة",
            "الجيزة",
            "الاتصالات",
            "أسيوط",
            "سوهاج",
            "قنا",
            "الأقصر",
            "محطة القطار",
            "أسوان",
            "السجن",
            "المنيا",
            "بني سويف",
            "الفيوم",
            "طنطا",
            "المنصورة",
            "السكة الحديد",
            "بورسعيد",
            "الإسماعيلية",
            "السويس",
            "الاستراحة",
            "دمياط",
            "دمنهور",
            "الإسكندرية",
            "الكهرباء",
            "طنطا",
            "المنوفية",
            "كفر الشيخ",
            "مطروح",
            "العلمين",
            "اذهب للسجن",
            "مرسى مطروح",
            "شرم الشيخ",
            "الغردقة",
            "الأقصر",
            "بني سويف",
            "المنيا",
            "أسوان",
            "المياه",
            "القاهرة الجديدة"
        )

        private var currentPlayer = 0
        private var rolled = false

        private var die1 = 1
        private var die2 = 1

        private var message =
            "أهلاً بك في بنك الحظ!"

        private var sx = 1f
        private var ox = 0f
        private var oy = 0f

        private val W = 1536f
        private val H = 864f

        private var boardImage =
            try {
                assets.open("board.png").use {
                    BitmapFactory.decodeStream(it)
                }
            } catch (_: Exception) {
                null
            }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            canvas.drawColor(Color.rgb(8, 10, 24))

            sx = minOf(
                width / W,
                height / H
            )

            ox = (width - W * sx) / 2f
            oy = (height - H * sx) / 2f

            canvas.save()

            canvas.translate(ox, oy)
            canvas.scale(sx, sx)

            if (boardImage != null) {
                paint.style = Paint.Style.FILL

                canvas.drawBitmap(
                    boardImage!!,
                    null,
                    RectF(0f, 0f, W, H),
                    paint
                )
            } else {
                drawBoard(canvas)
            }

            drawPlayers(canvas)
            drawOwnedProperties(canvas)
            drawDice(canvas)
            drawInterface(canvas)

            canvas.restore()
        }

        private fun drawBoard(canvas: Canvas) {

            paint.color = Color.rgb(12, 20, 35)

            canvas.drawRect(
                0f, 0f, W, H, paint
            )

            paint.color = Color.rgb(145, 92, 36)

            canvas.drawRoundRect(
                150f, 100f,
                1380f, 780f,
                35f, 35f,
                paint
            )

            paint.color = Color.rgb(10, 75, 100)

            canvas.drawRoundRect(
                330f, 245f,
                1200f, 660f,
                35f, 35f,
                paint
            )

            text(
                canvas,
                "بنك الحظ",
                765f, 430f,
                65f,
                Color.WHITE
            )

            text(
                canvas,
                "مصر أجمل بلاد الدنيا",
                765f, 490f,
                25f,
                Color.YELLOW
            )

            for (i in 0 until 40) {
                val p = tile(i)

                paint.color = Color.rgb(
                    245, 210, 150
                )

                canvas.drawRoundRect(
                    p.first - 38f,
                    p.second - 25f,
                    p.first + 38f,
                    p.second + 25f,
                    7f, 7f, paint
                )

                text(
                    canvas,
                    (i + 1).toString(),
                    p.first,
                    p.second + 7f,
                    18f,
                    Color.BLACK
                )
            }
        }

        private fun text(
            canvas: Canvas,
            value: String,
            x: Float,
            y: Float,
            size: Float,
            color: Int
        ) {
            paint.color = color
            paint.textSize = size
            paint.textAlign = Paint.Align.CENTER
            paint.typeface =
                android.graphics.Typeface.DEFAULT_BOLD

            canvas.drawText(
                value,
                x, y, paint
            )
        }

        private fun drawInterface(canvas: Canvas) {

            val x = floatArrayOf(
                150f, 480f, 800f, 1120f
            )

            for (i in names.indices) {

                text(
                    canvas,
                    names[i],
                    x[i],
                    52f,
                    27f,
                    Color.WHITE
                )

                text(
                    canvas,
                    money[i].toString(),
                    x[i],
                    85f,
                    25f,
                    Color.YELLOW
                )
            }

            text(
                canvas,
                "الدور الحالي",
                105f, 175f,
                24f,
                Color.WHITE
            )

            text(
                canvas,
                names[currentPlayer],
                105f, 215f,
                30f,
                Color.YELLOW
            )

            drawButton(
                canvas, 1400f, 130f,
                "🎲 رمي النرد"
            )

            drawButton(
                canvas, 1400f, 235f,
                "🏠 شراء العقار"
            )

            drawButton(
                canvas, 1400f, 340f,
                "⬆ التطوير"
            )

            drawButton(
                canvas, 1400f, 445f,
                "💰 دفع الإيجار"
            )

            drawButton(
                canvas, 1400f, 550f,
                "العقارات"
            )

            drawButton(
                canvas, 1400f, 655f,
                "إنهاء الدور"
            )

            text(
                canvas,
                message,
                760f, 840f,
                25f,
                Color.WHITE
            )

            text(
                canvas,
                "الأموال المتبقية: " +
                    money[currentPlayer],
                180f, 825f,
                26f,
                Color.YELLOW
            )
        }

        private fun drawButton(
            canvas: Canvas,
            x: Float,
            y: Float,
            label: String
        ) {
            paint.color = Color.rgb(15, 40, 75)

            canvas.drawRoundRect(
                x - 100f, y - 35f,
                x + 100f, y + 35f,
                22f, 22f, paint
            )

            paint.color = Color.rgb(255, 195, 60)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f

            canvas.drawRoundRect(
                x - 100f, y - 35f,
                x + 100f, y + 35f,
                22f, 22f, paint
            )

            paint.style = Paint.Style.FILL

            text(
                canvas,
                label,
                x, y + 9f,
                23f,
                Color.WHITE
            )
        }        private fun drawPlayers(canvas: Canvas) {

            for (i in positions.indices) {

                val p = tile(positions[i])

                val dx =
                    if (i % 2 == 0) -16f else 16f

                val dy =
                    if (i < 2) -12f else 12f

                paint.color = Color.BLACK

                canvas.drawCircle(
                    p.first + dx,
                    p.second + dy,
                    19f, paint
                )

                paint.color = colors[i]

                canvas.drawCircle(
                    p.first + dx,
                    p.second + dy,
                    16f, paint
                )

                paint.color = Color.WHITE
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f

                canvas.drawCircle(
                    p.first + dx,
                    p.second + dy,
                    16f, paint
                )

                paint.style = Paint.Style.FILL

                text(
                    canvas,
                    (i + 1).toString(),
                    p.first + dx,
                    p.second + dy + 6f,
                    15f,
                    Color.WHITE
                )
            }
        }

        private fun drawOwnedProperties(
            canvas: Canvas
        ) {
            for (i in owners.indices) {

                if (owners[i] >= 0) {

                    val p = tile(i)

                    val ownerColor = colors[owners[i]]

                    // تلوين خلفية خانة العقار بلون مالكه
                    paint.style = Paint.Style.FILL
                    paint.color = Color.argb(
                        105,
                        Color.red(ownerColor),
                        Color.green(ownerColor),
                        Color.blue(ownerColor)
                    )

                    canvas.drawRoundRect(
                        p.first - 46f,
                        p.second - 29f,
                        p.first + 46f,
                        p.second + 29f,
                        8f,
                        8f,
                        paint
                    )

                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 4f
                    paint.color = ownerColor

                    canvas.drawRoundRect(
                        p.first - 46f,
                        p.second - 29f,
                        p.first + 46f,
                        p.second + 29f,
                        8f,
                        8f,
                        paint
                    )

                    paint.style = Paint.Style.FILL
                    paint.color = ownerColor

                    canvas.drawCircle(
                        p.first + 25f,
                        p.second - 22f,
                        9f,
                        paint
                    )
                }
            }
        }

        private fun drawDice(canvas: Canvas) {

            drawDie(
                canvas, 690f, 390f, die1
            )

            drawDie(
                canvas, 800f, 390f, die2
            )
        }

        private fun drawDie(
            canvas: Canvas,
            x: Float,
            y: Float,
            number: Int
        ) {
            paint.color = Color.WHITE

            canvas.drawRoundRect(
                x, y,
                x + 75f, y + 75f,
                14f, 14f, paint
            )

            val dots = when (number) {
                1 -> listOf(37f to 37f)
                2 -> listOf(18f to 18f, 56f to 56f)
                3 -> listOf(
                    18f to 18f,
                    37f to 37f,
                    56f to 56f
                )
                4 -> listOf(
                    18f to 18f,
                    56f to 18f,
                    18f to 56f,
                    56f to 56f
                )
                5 -> listOf(
                    18f to 18f,
                    56f to 18f,
                    37f to 37f,
                    18f to 56f,
                    56f to 56f
                )
                else -> listOf(
                    18f to 18f,
                    18f to 37f,
                    18f to 56f,
                    56f to 18f,
                    56f to 37f,
                    56f to 56f
                )
            }

            paint.color = Color.BLACK

            for (dot in dots) {
                canvas.drawCircle(
                    x + dot.first,
                    y + dot.second,
                    6f,
                    paint
                )
            }
        }

        private fun tile(i: Int): Pair<Float, Float> {

            return when {
                i < 10 ->
                    Pair(
                        1230f - i * 105f,
                        710f
                    )

                i < 20 ->
                    Pair(
                        285f,
                        710f - (i - 10) * 65f
                    )

                i < 30 ->
                    Pair(
                        285f + (i - 20) * 105f,
                        125f
                    )

                else ->
                    Pair(
                        1230f,
                        125f + (i - 30) * 65f
                    )
            }
        }

        override fun onTouchEvent(
            event: MotionEvent
        ): Boolean {

            if (
                event.action !=
                MotionEvent.ACTION_UP
            ) return true

            val x = (event.x - ox) / sx
            val y = (event.y - oy) / sx

            if (x > 1290f) {

                when {
                    y in 90f..185f ->
                        rollDice()

                    y in 190f..290f ->
                        buyProperty()

                    y in 295f..395f ->
                        upgradeProperty()

                    y in 400f..500f ->
                        message =
                            "الإيجار يتم دفعه تلقائياً"

                    y in 505f..610f ->
                        showProperties()

                    y in 615f..720f ->
                        endTurn()
                }
            }

            invalidate()
            return true
        }

        private fun rollDice() {

            if (rolled) {
                message =
                    "أنهِ دورك أولاً"
                return
            }

            die1 = Random.nextInt(1, 7)
            die2 = Random.nextInt(1, 7)

            val steps = die1 + die2

            val old = positions[currentPlayer]

            val next = (old + steps) % 40

            if (old + steps >= 40) {
                startPasses[currentPlayer]++

                if (startPasses[currentPlayer] <= 30) {
                    money[currentPlayer] += 200
                    message = "مررت بالبداية! حصلت على 200 جنيه من البنك"
                } else {
                    message = "انتهى تمويل البنك بعد 30 مرة مرور"
                }
            }

            positions[currentPlayer] = next

            rolled = true

            resolvePosition(next)

            invalidate()
        }

        private fun resolvePosition(p: Int) {

            val owner = owners[p]

            if (owner >= 0 &&
                owner != currentPlayer
            ) {

                val rent =
                    250 + levels[p] * 200

                money[currentPlayer] -= rent
                money[owner] += rent

                message =
                    "دفعت $rent جنيه إيجاراً إلى ${names[owner]}"

            } else if (owner == currentPlayer) {

                message =
                    "هذا العقار ملكك بالفعل"

            } else if (prices[p] > 0) {

                message =
                    "وصلت إلى ${places[p]}"

            } else {

                when (p) {
                    10 -> message = "زيارة السجن"

                    20 -> message = "استراحة مجانية"

                    30 -> {
                        positions[currentPlayer] = 10
                        message = "اذهب إلى السجن!"
                    }

                    else -> message = "خانة خاصة"
                }
            }
        }

        private fun buyProperty() {

            if (!rolled) {
                message = "ارمِ النرد أولاً"
                return
            }

            val p = positions[currentPlayer]
            val price = prices[p]

            if (price <= 0 || owners[p] >= 0) {
                message = "العقار غير متاح للشراء"
            } else if (money[currentPlayer] < price) {
                message = "رصيدك غير كافٍ"
            } else {
                money[currentPlayer] -= price
                owners[p] = currentPlayer

                message =
                    "اشتريت ${places[p]} مقابل $price جنيه"
            }

            invalidate()
        }

        private fun upgradeProperty() {

            if (!rolled) {
                message = "ارمِ النرد أولاً"
                return
            }

            val p = positions[currentPlayer]

            if (owners[p] != currentPlayer) {
                message = "هذا العقار ليس ملكك"
            } else if (levels[p] >= 4) {
                message = "وصل العقار لأعلى مستوى"
            } else if (money[currentPlayer] < 1000) {
                message = "رصيدك غير كافٍ"
            } else {
                money[currentPlayer] -= 1000
                levels[p]++

                message =
                    "تم تطوير ${places[p]}"
            }

            invalidate()
        }

        private fun showProperties() {

            val list = owners.indices.filter {
                owners[it] == currentPlayer
            }

            val result = if (list.isEmpty()) {
                "لا تمتلك عقارات"
            } else {
                list.joinToString("، ") {
                    places[it]
                }
            }

            Toast.makeText(
                this@MainActivity,
                result,
                Toast.LENGTH_LONG
            ).show()
        }

        private fun endTurn() {

            if (!rolled) {
                message = "ارمِ النرد أولاً"
                return
            }

            rolled = false

            currentPlayer =
                (currentPlayer + 1) % 4

            message =
                "دور ${names[currentPlayer]}"

            invalidate()
        }
    }
}

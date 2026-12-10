
package com.bankalhazz.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.random.Random

class MainActivity : Activity() {

    private val names = listOf("أنت", "أحمد", "سارة", "محمود")
    private val colors = listOf(
        Color.RED,
        Color.BLUE,
        Color.MAGENTA,
        Color.GREEN
    )

    private val positions = IntArray(4)
    private val money = intArrayOf(15000, 12500, 13700, 14200)
    private val properties = mutableSetOf<Int>()

    private var currentPlayer = 0
    private var lastRoll = 0
    private var message = "أهلاً بك في بنك الحظ!"

    private lateinit var board: BoardView
    private lateinit var status: TextView
    private lateinit var playersInfo: TextView
    private lateinit var rollButton: Button
    private lateinit var buyButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(12, 16, 29))
        }

        val title = TextView(this).apply {
            text = "🎲 بنك الحظ"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = message
            textSize = 17f
            setTextColor(Color.YELLOW)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 12)
        }

        board = BoardView()

        playersInfo = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 12)
        }

        rollButton = Button(this).apply {
            text = "🎲 ارمي النرد"
            textSize = 18f
            setOnClickListener { rollDice() }
        }

        buyButton = Button(this).apply {
            text = "🏠 شراء العقار"
            textSize = 18f
            isEnabled = false
            setOnClickListener { buyProperty() }
        }

        root.addView(title)
        root.addView(status)
        root.addView(
            board,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        root.addView(playersInfo)
        root.addView(rollButton)
        root.addView(buyButton)

        setContentView(root)
        updateScreen()
    }

    private fun rollDice() {
        if (lastRoll != 0) return

        lastRoll = Random.nextInt(1, 7) +
                Random.nextInt(1, 7)

        val oldPosition = positions[currentPlayer]
        positions[currentPlayer] =
            (oldPosition + lastRoll) % 40

        if (positions[currentPlayer] < oldPosition) {
            money[currentPlayer] += 2000
            message = "مبروك! حصلت على 2000 عند المرور بالبداية."
        } else {
            message = "${names[currentPlayer]} رمى النرد: $lastRoll"
        }

        rollButton.isEnabled = false
        buyButton.isEnabled =
            positions[currentPlayer] !in properties &&
            money[currentPlayer] >= 1000

        updateScreen()
    }

    private fun buyProperty() {
        val position = positions[currentPlayer]

        if (lastRoll == 0) return

        if (position !in properties && money[currentPlayer] >= 1000) {
            properties.add(position)
            money[currentPlayer] -= 1000
            message = "تم شراء العقار بنجاح مقابل 1000!"
        } else {
            message = "لا يمكن شراء هذا العقار."
        }

        nextTurn()
    }

    private fun nextTurn() {
        lastRoll = 0
        currentPlayer = (currentPlayer + 1) % 4
        rollButton.isEnabled = true
        buyButton.isEnabled = false
        updateScreen()
    }

    private fun updateScreen() {
        status.text = message

        playersInfo.text = names.indices.joinToString("\n") {
            "${names[it]}: ${money[it]} جنيه | خانة ${positions[it] + 1}"
        }

        board.invalidate()
    }

    private inner class BoardView : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val cellColors = listOf(
            Color.rgb(244, 210, 130),
            Color.rgb(120, 190, 230),
            Color.rgb(240, 150, 160),
            Color.rgb(150, 210, 150),
            Color.rgb(200, 170, 230)
        )

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val side = minOf(width, height).toFloat()
            val left = (width - side) / 2f
            val top = (height - side) / 2f
            val cell = side / 11f

            paint.color = Color.rgb(28, 37, 57)
            canvas.drawRect(
                left, top, left + side, top + side, paint
            )

            for (i in 0 until 40) {
                val rect = getCellRect(i, left, top, cell)

                paint.color = cellColors[i % cellColors.size]
                canvas.drawRoundRect(rect, 5f, 5f, paint)

                paint.color = Color.BLACK
                paint.textSize = cell * 0.25f
                paint.textAlign = Paint.Align.CENTER

                canvas.drawText(
                    "${i + 1}",
                    rect.centerX(),
                    rect.centerY() + cell * 0.08f,
                    paint
                )

                if (i in properties) {
                    paint.color = Color.YELLOW
                    canvas.drawCircle(
                        rect.right - cell * 0.15f,
                        rect.top + cell * 0.15f,
                        cell * 0.09f,
                        paint
                    )
                }
            }

            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = cell * 0.65f
            canvas.drawText(
                "بنك الحظ",
                left + side / 2f,
                top + side / 2f,
                paint
            )

            paint.textSize = cell * 0.22f
            canvas.drawText(
                "اضغط على النرد للعب",
                left + side / 2f,
                top + side / 2f + cell * 0.6f,
                paint
            )

            for (player in positions.indices) {
                val rect = getCellRect(positions[player], left, top, cell)

                val offset = player % 2
                val x = rect.centerX() +
                    if (offset == 0) -cell * 0.18f else cell * 0.18f
                val y = rect.centerY() +
                    if (player < 2) -cell * 0.18f else cell * 0.18f

                paint.color = colors[player]
                canvas.drawCircle(x, y, cell * 0.13f, paint)

                paint.color = Color.WHITE
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                canvas.drawCircle(x, y, cell * 0.13f, paint)
                paint.style = Paint.Style.FILL
            }
        }

        private fun getCellRect(
            index: Int,
            left: Float,
            top: Float,
            cell: Float
        ): RectF {
            val coordinate = when {
                index < 11 -> Pair(10 - index, 10)
                index < 20 -> Pair(0, 19 - index)
                index < 30 -> Pair(index - 19, 0)
                else -> Pair(10, index - 29)
            }

            val x = left + coordinate.first * cell
            val y = top + coordinate.second * cell

            return RectF(
                x + 2f,
                y + 2f,
                x + cell - 2f,
                y + cell - 2f
            )
        }
    }
}

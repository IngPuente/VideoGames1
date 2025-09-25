package com.example.videogamesapp.juegos

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.videogamesapp.R
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.max
import java.util.*

class Juego8Activity : AppCompatActivity() {

    // Variables declaradas a nivel de clase
    private lateinit var meat: ImageView
    private lateinit var snake: ImageView
    private val snakeSegments = mutableListOf<ImageView>()
    private val handler = Handler()
    private var delayMillis = 200L
    private var currentDirection = "right"
    private var lastDirection = "right"
    private var scorex = 0
    private val step = 20
    private val random = Random()

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego8)

        val board = findViewById<RelativeLayout>(R.id.board)
        val border = findViewById<RelativeLayout>(R.id.relativeLayout)
        val lilu = findViewById<LinearLayout>(R.id.lilu)
        val upButton = findViewById<Button>(R.id.up)
        val downButton = findViewById<Button>(R.id.down)
        val leftButton = findViewById<Button>(R.id.left)
        val rightButton = findViewById<Button>(R.id.right)
        val pauseButton = findViewById<Button>(R.id.pause)
        val newgame = findViewById<Button>(R.id.new_game)
        val resume = findViewById<Button>(R.id.resume)
        val playagain = findViewById<Button>(R.id.playagain)
        val score = findViewById<Button>(R.id.score)
        val score2 = findViewById<Button>(R.id.score2)

        // Inicializar las ImageViews
        meat = ImageView(this)
        snake = ImageView(this)
        snakeSegments.clear()
        snakeSegments.add(snake)

        board.visibility = View.INVISIBLE
        playagain.visibility = View.INVISIBLE
        score.visibility = View.INVISIBLE
        score2.visibility = View.INVISIBLE

        newgame.setOnClickListener {
            startNewGame(board, border, lilu, newgame, resume, score2, score, playagain)
        }

        // controles
        upButton.setOnClickListener { if (lastDirection != "down") currentDirection = "up" }
        downButton.setOnClickListener { if (lastDirection != "up") currentDirection = "down" }
        leftButton.setOnClickListener { if (lastDirection != "right") currentDirection = "left" }
        rightButton.setOnClickListener { if (lastDirection != "left") currentDirection = "right" }

        pauseButton.setOnClickListener {
            currentDirection = "pause"
            board.visibility = View.INVISIBLE
            newgame.visibility = View.VISIBLE
            resume.visibility = View.VISIBLE
        }

        resume.setOnClickListener {
            currentDirection = lastDirection
            board.visibility = View.VISIBLE
            newgame.visibility = View.INVISIBLE
            resume.visibility = View.INVISIBLE
        }

        playagain.setOnClickListener {
            recreate()
        }
    }

    private fun startNewGame(
        board: RelativeLayout,
        border: RelativeLayout,
        lilu: LinearLayout,
        newgame: Button,
        resume: Button,
        score2: Button,
        score: Button,
        playagain: Button
    ) {
        // Resetear el juego
        board.removeAllViews()
        snakeSegments.clear()
        snakeSegments.add(snake)
        currentDirection = "right"
        lastDirection = "right"
        scorex = 0
        delayMillis = 200L
        score2.text = "Score: $scorex"

        board.visibility = View.VISIBLE
        newgame.visibility = View.INVISIBLE
        resume.visibility = View.INVISIBLE
        score2.visibility = View.VISIBLE
        border.setBackgroundColor(ContextCompat.getColor(this, android.R.color.white))
        lilu.visibility = View.VISIBLE
        score.visibility = View.INVISIBLE
        playagain.visibility = View.INVISIBLE

        // cabeza de la serpiente
        snake.setImageResource(R.drawable.snake)
        snake.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        // Posición inicial de la serpiente
        board.addView(snake)

        // Esperar a que el layout esté medido para colocar la serpiente
        board.post {
            snake.x = (board.width / 2 - 50).toFloat()
            snake.y = (board.height / 2 - 50).toFloat()
        }

        // comida
        meat.setImageResource(R.drawable.meet)
        meat.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        board.addView(meat)

        placeFood(board)

        val runnable = object : Runnable {
            override fun run() {
                if (currentDirection != "pause") {
                    // mover segmentos desde cola hacia cabeza
                    for (i in snakeSegments.size - 1 downTo 1) {
                        snakeSegments[i].x = snakeSegments[i - 1].x
                        snakeSegments[i].y = snakeSegments[i - 1].y
                    }

                    // mover cabeza
                    val head = snakeSegments[0]
                    when (currentDirection) {
                        "up" -> head.y -= step
                        "down" -> head.y += step
                        "left" -> head.x -= step
                        "right" -> head.x += step
                    }

                    // colisión con comida
                    val headCenterX = head.x + head.width / 2
                    val headCenterY = head.y + head.height / 2
                    val meatCenterX = meat.x + meat.width / 2
                    val meatCenterY = meat.y + meat.height / 2
                    val distance = sqrt((headCenterX - meatCenterX).pow(2) + (headCenterY - meatCenterY).pow(2))

                    if (distance < 50) {
                        placeFood(board)

                        // agregar segmento nuevo al final
                        val newSegment = ImageView(this@Juego8Activity)
                        newSegment.setImageResource(R.drawable.snake)
                        newSegment.layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        val lastSegment = snakeSegments.last()
                        newSegment.x = lastSegment.x
                        newSegment.y = lastSegment.y
                        snakeSegments.add(newSegment)
                        board.addView(newSegment)

                        scorex++
                        score2.text = "Score: $scorex"

                        // aumentar velocidad progresivamente
                        delayMillis = max(50L, (delayMillis * 0.95).toLong())
                    }

                    // colisión consigo misma (solo si tiene más de 3 segmentos)
                    if (snakeSegments.size > 3) {
                        for (i in 1 until snakeSegments.size) {
                            val segment = snakeSegments[i]
                            val segmentCenterX = segment.x + segment.width / 2
                            val segmentCenterY = segment.y + segment.height / 2
                            val dist = sqrt((headCenterX - segmentCenterX).pow(2) + (headCenterY - segmentCenterY).pow(2))
                            if (dist < step / 2) {
                                gameOver(border, lilu, playagain, score, score2)
                                return
                            }
                        }
                    }

                    // colisión con bordes
                    if (head.x < 0 || head.y < 0 || head.x + head.width > board.width || head.y + head.height > board.height) {
                        gameOver(border, lilu, playagain, score, score2)
                        return
                    }

                    lastDirection = currentDirection
                }

                handler.postDelayed(this, delayMillis)
            }
        }

        handler.postDelayed(runnable, delayMillis)
    }

    private fun placeFood(board: RelativeLayout) {
        val maxX = (board.width - meat.width).coerceAtLeast(1)
        val maxY = (board.height - meat.height).coerceAtLeast(1)
        if (maxX > 0 && maxY > 0) {
            val randomX = random.nextInt(maxX)
            val randomY = random.nextInt(maxY)
            meat.x = randomX.toFloat()
            meat.y = randomY.toFloat()
        }
    }

    private fun gameOver(
        border: RelativeLayout,
        lilu: LinearLayout,
        playagain: Button,
        score: Button,
        score2: Button
    ) {
        border.setBackgroundColor(ContextCompat.getColor(this, R.color.red))
        playagain.visibility = View.VISIBLE
        lilu.visibility = View.INVISIBLE
        score.text = "Your score is $scorex"
        score.visibility = View.VISIBLE
        score2.visibility = View.INVISIBLE
        currentDirection = "pause"
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
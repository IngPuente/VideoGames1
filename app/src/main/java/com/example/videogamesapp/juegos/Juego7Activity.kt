package com.example.videogamesapp.juegos

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.R
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import kotlin.math.absoluteValue

class Juego7Activity : AppCompatActivity() {

    private lateinit var gameLayout: FrameLayout
    private lateinit var playerPaddle: View
    private lateinit var aiPaddle: View
    private lateinit var ball: View
    private lateinit var scoreText: TextView
    private lateinit var pointMessage: TextView
    private lateinit var menuLayout: LinearLayout
    private lateinit var resetGameBtn: Button
    private lateinit var backToMenuBtn: Button
    private lateinit var restartAfterWinBtn: Button

    private var ballSpeedX = 7f
    private var ballSpeedY = 7f
    private var playerScore = 0
    private var aiScore = 0
    private var gameStarted = false

    private var isTwoPlayers = false
    private var aiSpeed = 3f
    private var aiError = 0f
    private var aiReactionChance = 1f  // 1f = siempre sigue, 0f = nunca sigue

    private val handler = Handler(Looper.getMainLooper())
    private val frameRate = 16L

    private val gameLoop = object : Runnable {
        override fun run() {
            if (gameStarted) updateGame()
            handler.postDelayed(this, frameRate)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego7)

        gameLayout = findViewById(R.id.gameLayout)
        playerPaddle = findViewById(R.id.playerPaddle)
        aiPaddle = findViewById(R.id.aiPaddle)
        ball = findViewById(R.id.ball)
        scoreText = findViewById(R.id.scoreText)
        pointMessage = findViewById(R.id.pointMessage)
        menuLayout = findViewById(R.id.menuLayout)
        resetGameBtn = findViewById(R.id.resetGameBtn)
        backToMenuBtn = findViewById(R.id.backToMenuBtn)
        restartAfterWinBtn = findViewById(R.id.restartAfterWinBtn)

        val startVsAiBtn: Button = findViewById(R.id.startVsAiBtn)
        val start2PlayersBtn: Button = findViewById(R.id.start2PlayersBtn)
        val easyBtn: Button = findViewById(R.id.easyBtn)
        val mediumBtn: Button = findViewById(R.id.mediumBtn)
        val hardBtn: Button = findViewById(R.id.hardBtn)

        handler.post(gameLoop)

        // Controles multitouch
        gameLayout.setOnTouchListener { _, event ->
            if (gameStarted) {
                val paddleWidth = playerPaddle.width
                for (i in 0 until event.pointerCount) {
                    val x = event.getX(i)
                    val y = event.getY(i)
                    if (isTwoPlayers) {
                        if (y > gameLayout.height / 2) {
                            playerPaddle.x = max(0f, min(gameLayout.width - paddleWidth.toFloat(), x - paddleWidth / 2))
                        } else {
                            aiPaddle.x = max(0f, min(gameLayout.width - aiPaddle.width.toFloat(), x - aiPaddle.width / 2))
                        }
                    } else {
                        if (y > gameLayout.height / 2) {
                            playerPaddle.x = max(0f, min(gameLayout.width - paddleWidth.toFloat(), x - paddleWidth / 2))
                        }
                    }
                }
            }
            true
        }

        // Selección de modo de juego
        startVsAiBtn.setOnClickListener {
            isTwoPlayers = false
            startGame()
        }
        start2PlayersBtn.setOnClickListener {
            isTwoPlayers = true
            startGame()
        }

        // Dificultad IA
        easyBtn.setOnClickListener {
            aiSpeed = 2f
            aiError = 50f
            aiReactionChance = 0.6f // 60% de reaccionar
            ballSpeedX = 7f
            ballSpeedY = 7f
        }
        mediumBtn.setOnClickListener {
            aiSpeed = 4.5f
            aiError = 20f
            aiReactionChance = 0.85f // 85% de reaccionar
            ballSpeedX = 7f
            ballSpeedY = 7f
        }
        hardBtn.setOnClickListener {
            aiSpeed = 7f
            aiError = 0f
            aiReactionChance = 1f // siempre sigue
            ballSpeedX = 8f
            ballSpeedY = 8f
        }

        // Botones de reinicio
        resetGameBtn.setOnClickListener { resetToMenu() }
        backToMenuBtn.setOnClickListener { resetToMenu() }
        restartAfterWinBtn.setOnClickListener {
            restartAfterWinBtn.visibility = View.GONE
            backToMenuBtn.visibility = View.VISIBLE
            gameStarted = true
            resetGame()
        }
    }

    private fun resetToMenu() {
        gameStarted = false
        menuLayout.visibility = View.VISIBLE
        resetGameBtn.visibility = View.GONE
        backToMenuBtn.visibility = View.GONE
        restartAfterWinBtn.visibility = View.GONE
        resetGame()
    }

    private fun startGame() {
        menuLayout.visibility = View.GONE
        resetGameBtn.visibility = View.VISIBLE
        backToMenuBtn.visibility = View.VISIBLE
        restartAfterWinBtn.visibility = View.GONE
        gameStarted = true
        resetGame()
    }

    private fun updateGame() {
        ball.x += ballSpeedX
        ball.y += ballSpeedY

        // Rebotes paredes
        if (ball.x <= 0 || ball.x + ball.width >= gameLayout.width) ballSpeedX *= -1

        // Rebote jugador
        if (ball.y + ball.height >= playerPaddle.y &&
            ball.y + ball.height <= playerPaddle.y + playerPaddle.height &&
            ball.x + ball.width >= playerPaddle.x &&
            ball.x <= playerPaddle.x + playerPaddle.width
        ) {
            ballSpeedY *= -1.05f
            ballSpeedX = (ball.x + ball.width / 2 - (playerPaddle.x + playerPaddle.width / 2)) / 15
        }

        // Rebote IA
        if (ball.y <= aiPaddle.y + aiPaddle.height &&
            ball.y >= aiPaddle.y &&
            ball.x + ball.width >= aiPaddle.x &&
            ball.x <= aiPaddle.x + aiPaddle.width
        ) {
            ballSpeedY *= -1.05f
            ballSpeedX = (ball.x + ball.width / 2 - (aiPaddle.x + aiPaddle.width / 2)) / 15
        }

        // Movimiento IA
        if (!isTwoPlayers && Random.nextFloat() <= aiReactionChance) {
            val targetX = ball.x + ball.width / 2
            val errorOffset = Random.nextFloat() * aiError - aiError / 2
            val desiredX = targetX + errorOffset - aiPaddle.width / 2

            val diff = desiredX - aiPaddle.x
            val moveStep = max(-aiSpeed, min(aiSpeed, diff)) // Limitar velocidad
            aiPaddle.x += moveStep
            aiPaddle.x = max(0f, min(gameLayout.width - aiPaddle.width.toFloat(), aiPaddle.x))
        }

        // Puntaje
        if (ball.y > gameLayout.height) {
            aiScore++
            showPointMessage("Punto para Rival")
            resetBall()
        } else if (ball.y < 0) {
            playerScore++
            showPointMessage("Punto para Jugador")
            resetBall()
        }

        scoreText.text = "$playerScore : $aiScore"

        // Verificar ganador
        if (playerScore >= 10 || aiScore >= 10) {
            gameStarted = false
            val winner = if (playerScore >= 10) "Jugador" else "Rival"
            pointMessage.text = "$winner ganó!"
            pointMessage.visibility = View.VISIBLE
            backToMenuBtn.visibility = View.VISIBLE
            restartAfterWinBtn.visibility = View.VISIBLE
        }
    }

    private fun resetBall() {
        ball.x = (gameLayout.width / 2 - ball.width / 2).toFloat()
        ball.y = (gameLayout.height / 2 - ball.height / 2).toFloat()
        ballSpeedY = if (ballSpeedY > 0) -ballSpeedY.absoluteValue else ballSpeedY.absoluteValue
        ballSpeedX = ballSpeedX.absoluteValue
    }

    private fun showPointMessage(message: String) {
        pointMessage.text = message
        pointMessage.visibility = View.VISIBLE
        handler.postDelayed({ pointMessage.visibility = View.GONE }, 1000)
    }

    private fun resetGame() {
        playerScore = 0
        aiScore = 0
        scoreText.text = "$playerScore : $aiScore"
        resetBall()
    }
}
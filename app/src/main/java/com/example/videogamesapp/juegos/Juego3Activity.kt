package com.example.videogamesapp.juegos

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.R
import kotlin.random.Random

// Clase para un solo bloque
data class Block(var x: Int, var y: Int, val color: Int)

// Definición de las piezas de Tetris con sus rotaciones
enum class TetrominoType(val color: Int, val shapes: List<List<Pair<Int, Int>>>) {
    I(Color.CYAN, listOf(
        listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(3, 1)),
        listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2), Pair(1, 3))
    )),
    O(Color.YELLOW, listOf(
        listOf(Pair(0, 0), Pair(1, 0), Pair(0, 1), Pair(1, 1))
    )),
    T(Color.MAGENTA, listOf(
        listOf(Pair(1, 0), Pair(0, 1), Pair(1, 1), Pair(2, 1)),
        listOf(Pair(1, 0), Pair(1, 1), Pair(2, 1), Pair(1, 2)),
        listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(1, 2)),
        listOf(Pair(1, 0), Pair(0, 1), Pair(1, 1), Pair(1, 2))
    )),
    S(Color.GREEN, listOf(
        listOf(Pair(1, 0), Pair(2, 0), Pair(0, 1), Pair(1, 1)),
        listOf(Pair(0, 1), Pair(1, 1), Pair(1, 2), Pair(2, 2))
    )),
    Z(Color.RED, listOf(
        listOf(Pair(0, 0), Pair(1, 0), Pair(1, 1), Pair(2, 1)),
        listOf(Pair(2, 0), Pair(1, 1), Pair(2, 1), Pair(1, 2))
    )),
    J(Color.BLUE, listOf(
        listOf(Pair(0, 0), Pair(0, 1), Pair(1, 1), Pair(2, 1)),
        listOf(Pair(1, 0), Pair(2, 0), Pair(1, 1), Pair(1, 2)),
        listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(2, 2)),
        listOf(Pair(1, 0), Pair(1, 1), Pair(0, 2), Pair(1, 2))
    )),
    L(Color.parseColor("#FFA500"), listOf(
        listOf(Pair(2, 0), Pair(0, 1), Pair(1, 1), Pair(2, 1)),
        listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2), Pair(2, 2)),
        listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(0, 2)),
        listOf(Pair(0, 0), Pair(1, 0), Pair(1, 1), Pair(1, 2))
    ))
}

// Clase para la pieza actual del juego
class Tetromino(val type: TetrominoType, var x: Int, var y: Int) {
    var rotationIndex = 0

    fun rotate() {
        rotationIndex = (rotationIndex + 1) % type.shapes.size
    }

    fun getBlocks(): List<Block> {
        val blocks = mutableListOf<Block>()
        val shape = type.shapes[rotationIndex]
        for (pair in shape) {
            blocks.add(Block(x + pair.first, y + pair.second, type.color))
        }
        return blocks
    }
}

// Clase para el tablero de juego (maneja el estado y el dibujo)
class GameBoard(context: Context) : View(context) {
    private val boardWidth = 10
    private val boardHeight = 20
    private val cellSize = 50
    private val board = Array(boardHeight) { IntArray(boardWidth) { 0 } }
    private val paint = Paint()
    var currentTetromino: Tetromino? = null

    init {
        layoutParams = FrameLayout.LayoutParams(boardWidth * cellSize, boardHeight * cellSize)
    }

    // Verifica si un movimiento o rotación es válido
    fun canMove(block: Tetromino, dx: Int, dy: Int): Boolean {
        for (b in block.getBlocks()) {
            val newX = b.x + dx
            val newY = b.y + dy
            if (newX < 0 || newX >= boardWidth || newY >= boardHeight || newY < 0 || board[newY][newX] != 0) {
                return false
            }
        }
        return true
    }

    // Coloca una pieza en el tablero de forma permanente
    fun placeBlock(block: Tetromino) {
        for (b in block.getBlocks()) {
            if (b.y >= 0 && b.y < boardHeight && b.x >= 0 && b.x < boardWidth) {
                board[b.y][b.x] = b.color
            }
        }
    }

    // Revisa y elimina líneas completas
    fun checkAndClearLines(): Int {
        var linesCleared = 0
        var y = boardHeight - 1
        while (y >= 0) {
            if (board[y].all { it != 0 }) {
                linesCleared++
                for (i in y downTo 1) {
                    for (j in 0 until boardWidth) {
                        board[i][j] = board[i - 1][j]
                    }
                }
                for (j in 0 until boardWidth) {
                    board[0][j] = 0
                }
            } else {
                y--
            }
        }
        return linesCleared
    }

    // Verifica si el juego ha terminado
    fun isGameOver(): Boolean {
        for (x in 0 until boardWidth) {
            if (board[0][x] != 0) {
                return true
            }
        }
        return false
    }

    // Reinicia el tablero
    fun reset() {
        for (y in 0 until boardHeight) {
            for (x in 0 until boardWidth) {
                board[y][x] = 0
            }
        }
    }

    // Dibuja el tablero y la pieza actual
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Dibujar el tablero
        for (y in 0 until boardHeight) {
            for (x in 0 until boardWidth) {
                if (board[y][x] != 0) {
                    paint.color = board[y][x]
                    canvas.drawRect(
                        (x * cellSize).toFloat(),
                        (y * cellSize).toFloat(),
                        ((x + 1) * cellSize).toFloat(),
                        ((y + 1) * cellSize).toFloat(),
                        paint
                    )
                }
            }
        }
        // Dibujar la pieza actual
        if (currentTetromino != null) {
            for (b in currentTetromino!!.getBlocks()) {
                paint.color = b.color
                canvas.drawRect(
                    (b.x * cellSize).toFloat(),
                    (b.y * cellSize).toFloat(),
                    ((b.x + 1) * cellSize).toFloat(),
                    ((b.y + 1) * cellSize).toFloat(),
                    paint
                )
            }
        }
    }
}

class Juego3Activity : AppCompatActivity() {

    private lateinit var welcomeScreen: LinearLayout
    private lateinit var gameScreen: LinearLayout
    private lateinit var scoreTextView: TextView
    private lateinit var gameOverTextView: TextView
    private lateinit var restartButton: Button
    private lateinit var gameBoardContainer: FrameLayout
    private lateinit var btnLeft: ImageButton
    private lateinit var btnRotate: ImageButton
    private lateinit var btnRight: ImageButton
    private lateinit var btnDown: ImageButton

    private var score = 0
    private var isPlaying = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var gameBoard: GameBoard
    private var currentTetromino: Tetromino? = null

    // El bucle principal del juego
    private val gameLoopRunnable = object : Runnable {
        override fun run() {
            if (isPlaying) {
                moveDown()
                handler.postDelayed(this, 500) // Velocidad de caída
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego3)

        // Conectar las vistas del XML
        welcomeScreen = findViewById(R.id.welcome_screen)
        gameScreen = findViewById(R.id.game_screen)
        scoreTextView = findViewById(R.id.score_text)
        gameOverTextView = findViewById(R.id.game_over_text)
        restartButton = findViewById(R.id.restart_button)
        gameBoardContainer = findViewById(R.id.game_board_container)
        btnLeft = findViewById(R.id.btn_left)
        btnRotate = findViewById(R.id.btn_rotate)
        btnRight = findViewById(R.id.btn_right)
        btnDown = findViewById(R.id.btn_down)

        // Inicializar el tablero de juego y añadirlo al contenedor
        gameBoard = GameBoard(this)
        gameBoardContainer.addView(gameBoard)

        welcomeScreen.setOnClickListener {
            startGame()
        }

        restartButton.setOnClickListener {
            startGame()
        }

        btnLeft.setOnClickListener {
            if (isPlaying) {
                moveHorizontally(-1)
            }
        }

        btnRotate.setOnClickListener {
            if (isPlaying) {
                rotate()
            }
        }

        btnRight.setOnClickListener {
            if (isPlaying) {
                moveHorizontally(1)
            }
        }

        btnDown.setOnClickListener {
            if (isPlaying) {
                dropBlock()
            }
        }
    }

    private fun startGame() {
        welcomeScreen.visibility = View.GONE
        gameScreen.visibility = View.VISIBLE
        score = 0
        updateScore()
        isPlaying = true
        gameOverTextView.visibility = View.GONE
        restartButton.visibility = View.GONE
        gameBoard.reset()
        currentTetromino = createNewTetromino()
        gameBoard.currentTetromino = currentTetromino
        handler.post(gameLoopRunnable)
    }

    private fun updateScore() {
        scoreTextView.text = "Puntuación: $score"
    }

    private fun gameOver() {
        isPlaying = false
        gameOverTextView.visibility = View.VISIBLE
        restartButton.visibility = View.VISIBLE
        handler.removeCallbacks(gameLoopRunnable)
    }

    private fun createNewTetromino(): Tetromino {
        val randomType = TetrominoType.values().random()
        return Tetromino(randomType, 3, 0)
    }

    private fun moveDown() {
        if (currentTetromino != null) {
            if (gameBoard.canMove(currentTetromino!!, 0, 1)) {
                currentTetromino!!.y++
            } else {
                gameBoard.placeBlock(currentTetromino!!)
                val linesCleared = gameBoard.checkAndClearLines()
                if (linesCleared > 0) {
                    score += linesCleared * 100
                    updateScore()
                }
                currentTetromino = createNewTetromino()
                if (!gameBoard.canMove(currentTetromino!!, 0, 0)) {
                    gameOver()
                }
            }
            gameBoard.currentTetromino = currentTetromino
            gameBoard.invalidate()
        }
    }

    private fun moveHorizontally(dx: Int) {
        if (currentTetromino != null && gameBoard.canMove(currentTetromino!!, dx, 0)) {
            currentTetromino!!.x += dx
            gameBoard.invalidate()
        }
    }

    private fun rotate() {
        if (currentTetromino != null) {
            val originalIndex = currentTetromino!!.rotationIndex
            currentTetromino!!.rotate()
            if (!gameBoard.canMove(currentTetromino!!, 0, 0)) {
                currentTetromino!!.rotationIndex = originalIndex
            }
            gameBoard.invalidate()
        }
    }

    private fun dropBlock() {
        if (currentTetromino != null) {
            while (gameBoard.canMove(currentTetromino!!, 0, 1)) {
                currentTetromino!!.y++
            }
            moveDown()
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(gameLoopRunnable)
    }

    override fun onResume() {
        super.onResume()
        if (isPlaying) {
            handler.post(gameLoopRunnable)
        }
    }
}
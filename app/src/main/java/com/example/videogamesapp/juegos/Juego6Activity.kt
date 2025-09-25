package com.example.videogamesapp.juegos

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.R
import kotlin.random.Random

class Juego6Activity : AppCompatActivity() {

    private lateinit var tvMines: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvLives: TextView
    private lateinit var btnRestart: Button
    private lateinit var gridBoard: GridLayout

    private val rows = 8
    private val cols = 8
    private val totalMines = 10
    private var minesLeft = totalMines
    private var lives = 3
    private var timeCounter = 0
    private var timer: CountDownTimer? = null
    private var cellsRevealed = 0
    private val totalSafeCells get() = rows * cols - totalMines

    private lateinit var board: Array<Array<Cell>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego6)

        // Referencias a la UI
        tvMines = findViewById(R.id.tvMines)
        tvTimer = findViewById(R.id.tvTimer)
        tvLives = findViewById(R.id.tvLives)
        btnRestart = findViewById(R.id.btnRestart)
        gridBoard = findViewById(R.id.gridBoard)

        // Configurar el GridLayout
        gridBoard.rowCount = rows
        gridBoard.columnCount = cols

        // Inicializamos el juego
        resetGame()

        btnRestart.setOnClickListener {
            resetGame()
        }
    }

    // Reiniciar juego
    private fun resetGame() {
        lives = 3
        minesLeft = totalMines
        cellsRevealed = 0
        timeCounter = 0

        tvMines.text = "💣 $minesLeft"
        tvLives.text = "❤❤❤"
        tvTimer.text = "⏱ 00:00"

        timer?.cancel()
        startTimer()
        createBoard()
    }

    // Generar tablero dinámico
    private fun createBoard() {
        gridBoard.removeAllViews()

        // Inicializar tablero de celdas
        board = Array(rows) { i ->
            Array(cols) { j ->
                Cell(false, 0, false)
            }
        }

        // Colocar minas aleatorias
        placeMines()

        // Calcular números alrededor de las minas
        calculateNumbers()

        // Agregar botones al GridLayout
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val cell = board[i][j]
                val button = Button(this).apply {
                    text = ""
                    setBackgroundResource(android.R.drawable.btn_default)
                    textSize = 14f
                    setPadding(4, 4, 4, 4)

                    setOnClickListener {
                        handleCellClick(i, j)
                    }

                    setOnLongClickListener {
                        handleLongClick(i, j)
                        true
                    }
                }

                cell.button = button

                val params = GridLayout.LayoutParams().apply {
                    rowSpec = GridLayout.spec(i, 1f)
                    columnSpec = GridLayout.spec(j, 1f)
                    width = 0
                    height = 0
                    setMargins(4, 4, 4, 4)
                }

                gridBoard.addView(button, params)
            }
        }
    }

    private fun placeMines() {
        var placed = 0
        while (placed < totalMines) {
            val i = Random.nextInt(rows)
            val j = Random.nextInt(cols)
            if (!board[i][j].hasMine) {
                board[i][j].hasMine = true
                placed++
            }
        }
    }

    private fun calculateNumbers() {
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                if (!board[i][j].hasMine) {
                    var count = 0
                    // Revisar las 8 celdas alrededor
                    for (dx in -1..1) {
                        for (dy in -1..1) {
                            if (dx == 0 && dy == 0) continue
                            val ni = i + dx
                            val nj = j + dy
                            if (ni in 0 until rows && nj in 0 until cols && board[ni][nj].hasMine) {
                                count++
                            }
                        }
                    }
                    board[i][j].number = count
                }
            }
        }
    }

    private fun handleCellClick(i: Int, j: Int) {
        val cell = board[i][j]

        if (cell.isRevealed || cell.isFlagged) return

        if (cell.hasMine) {
            // ¡Mina!
            cell.button.text = "💣"
            cell.button.setBackgroundColor(0xFFFF4444.toInt()) // Rojo
            cell.isRevealed = true

            lives--
            updateLivesUI()

            if (lives <= 0) {
                gameOver(false)
            } else {
                Toast.makeText(this, "¡Boom! Pierdes una vida", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Celda segura
            revealCell(i, j)

            if (cellsRevealed == totalSafeCells) {
                gameOver(true)
            }
        }
    }

    private fun handleLongClick(i: Int, j: Int): Boolean {
        val cell = board[i][j]

        if (!cell.isRevealed) {
            cell.isFlagged = !cell.isFlagged
            if (cell.isFlagged) {
                cell.button.text = "🚩"
                cell.button.setBackgroundColor(0xFFFFFF00.toInt()) // Amarillo
                minesLeft--
            } else {
                cell.button.text = ""
                cell.button.setBackgroundResource(android.R.drawable.btn_default)
                minesLeft++
            }
            tvMines.text = "💣 $minesLeft"
        }
        return true
    }

    private fun revealCell(i: Int, j: Int) {
        if (i !in 0 until rows || j !in 0 until cols) return

        val cell = board[i][j]
        if (cell.isRevealed || cell.isFlagged) return

        cell.isRevealed = true
        cellsRevealed++
        cell.button.isEnabled = false

        when (cell.number) {
            0 -> {
                cell.button.text = ""
                cell.button.setBackgroundColor(0xFF666666.toInt()) // Gris oscuro
                // Revelar celdas adyacentes (expansión)
                for (dx in -1..1) {
                    for (dy in -1..1) {
                        if (dx != 0 || dy != 0) {
                            revealCell(i + dx, j + dy)
                        }
                    }
                }
            }
            else -> {
                cell.button.text = cell.number.toString()
                // Colores diferentes para cada número
                val color = when (cell.number) {
                    1 -> 0xFF0000FF.toInt() // Azul
                    2 -> 0xFF008000.toInt() // Verde
                    3 -> 0xFFFF0000.toInt() // Rojo
                    4 -> 0xFF000080.toInt() // Azul oscuro
                    5 -> 0xFF800000.toInt() // Marrón
                    6 -> 0xFF008080.toInt() // Teal
                    7 -> 0xFF000000.toInt() // Negro
                    8 -> 0xFF808080.toInt() // Gris
                    else -> 0xFF000000.toInt()
                }
                cell.button.setTextColor(color)
                cell.button.setBackgroundColor(0xFFCCCCCC.toInt()) // Gris claro
            }
        }
    }

    private fun updateLivesUI() {
        tvLives.text = when (lives) {
            3 -> "❤❤❤"
            2 -> "❤❤"
            1 -> "❤"
            else -> "💀"
        }
    }

    private fun gameOver(won: Boolean) {
        timer?.cancel()

        // Revelar todo el tablero
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val cell = board[i][j]
                cell.button.isEnabled = false

                if (cell.hasMine) {
                    cell.button.text = "💣"
                    cell.button.setBackgroundColor(0xFFFF4444.toInt())
                } else if (cell.number > 0 && !cell.isRevealed) {
                    cell.button.text = cell.number.toString()
                    cell.button.setBackgroundColor(0xFFCCCCCC.toInt())
                }
            }
        }

        if (won) {
            Toast.makeText(this, "🎉 ¡Ganaste! Todas las minas evitadas", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "💀 ¡Game Over! Minas encontradas", Toast.LENGTH_LONG).show()
        }
    }

    // Iniciar temporizador
    private fun startTimer() {
        timer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeCounter++
                val minutes = timeCounter / 60
                val seconds = timeCounter % 60
                tvTimer.text = String.format("⏱ %02d:%02d", minutes, seconds)
            }

            override fun onFinish() {}
        }
        timer?.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    // Clase interna para manejar celdas
    data class Cell(
        var hasMine: Boolean,
        var number: Int,
        var isRevealed: Boolean,
        var isFlagged: Boolean = false
    ) {
        lateinit var button: Button
    }
}
package com.example.videogamesapp.juegos

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.gridlayout.widget.GridLayout
import com.example.videogamesapp.R
import kotlin.random.Random

class Juego4Activity : AppCompatActivity() {

    private lateinit var sudokuGridLayout: GridLayout
    private lateinit var keypad: GridLayout
    private lateinit var titleTextView: TextView
    private lateinit var cells: Array<TextView?>

    private var selectedCell: TextView? = null
    private lateinit var board: Array<IntArray>
    private lateinit var initialBoard: Array<IntArray>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego4) // Cambiado a juego4

        initializeViews()
        generateSudokuBoard()
        setupSudokuBoardViews()
        setupKeypad()
    }

    private fun initializeViews() {
        sudokuGridLayout = findViewById(R.id.sudokuGridLayout)
        keypad = findViewById(R.id.keypad)
        titleTextView = findViewById(R.id.titleTextView)

        // Inicializa la matriz del tablero y el array de vistas
        board = Array(9) { IntArray(9) }
        initialBoard = Array(9) { IntArray(9) }
        cells = arrayOfNulls(9 * 9)
    }

    private fun generateSudokuBoard() {
        // Limpiar el tablero
        for (i in 0 until 9) {
            for (j in 0 until 9) {
                board[i][j] = 0
                initialBoard[i][j] = 0
            }
        }

        // Generar un Sudoku más válido (nivel fácil - 30-35 números dados)
        fillDiagonalBoxes()
        solveSudoku(board)
        removeNumbers(35) // Dejar 35 números visibles (nivel fácil)

        // Copiar al tablero inicial
        for (i in 0 until 9) {
            for (j in 0 until 9) {
                initialBoard[i][j] = board[i][j]
            }
        }
    }

    private fun fillDiagonalBoxes() {
        for (box in 0 until 3) {
            fillBox(box * 3, box * 3)
        }
    }

    private fun fillBox(row: Int, col: Int) {
        val numbers = (1..9).shuffled()
        var index = 0
        for (i in 0 until 3) {
            for (j in 0 until 3) {
                board[row + i][col + j] = numbers[index++]
            }
        }
    }

    private fun solveSudoku(board: Array<IntArray>): Boolean {
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (board[row][col] == 0) {
                    for (num in 1..9) {
                        if (isValidPlacement(row, col, num, board)) {
                            board[row][col] = num
                            if (solveSudoku(board)) {
                                return true
                            }
                            board[row][col] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    private fun removeNumbers(numbersToKeep: Int) {
        var numbersRemoved = 81 - numbersToKeep
        while (numbersRemoved > 0) {
            val row = Random.nextInt(9)
            val col = Random.nextInt(9)
            if (board[row][col] != 0) {
                board[row][col] = 0
                numbersRemoved--
            }
        }
    }

    private fun setupSudokuBoardViews() {
        sudokuGridLayout.removeAllViews() // Limpiar vistas anteriores

        for (i in 0 until 81) {
            val row = i / 9
            val col = i % 9
            val cell = TextView(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    columnSpec = GridLayout.spec(col, 1f)
                    rowSpec = GridLayout.spec(row, 1f)
                    setMargins(1, 1, 1, 1)
                }
                background = getCellBackground(row, col)
                gravity = Gravity.CENTER
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD

                if (initialBoard[row][col] != 0) {
                    text = initialBoard[row][col].toString()
                    setTextColor(Color.parseColor("#000000"))
                    isClickable = false
                } else {
                    setTextColor(Color.BLUE)
                    isClickable = true
                    setOnClickListener {
                        selectCell(this)
                    }
                }
            }
            sudokuGridLayout.addView(cell)
            cells[i] = cell
        }
    }

    private fun getCellBackground(row: Int, col: Int): GradientDrawable {
        val drawable = GradientDrawable().apply {
            setColor(Color.WHITE)
            setStroke(1, Color.GRAY)

            val borderWidth = 3
            if (row % 3 == 0) setStroke(borderWidth, Color.BLACK)
            if (col % 3 == 0) setStroke(borderWidth, Color.BLACK)
            if (row == 8) setStroke(borderWidth, Color.BLACK)
            if (col == 8) setStroke(borderWidth, Color.BLACK)
        }
        return drawable
    }

    private fun selectCell(cell: TextView) {
        selectedCell?.let { prevCell ->
            val position = cells.indexOf(prevCell)
            if (position != -1) {
                val row = position / 9
                val col = position % 9
                prevCell.background = getCellBackground(row, col)
            }
        }

        val selectedDrawable = GradientDrawable().apply {
            setColor(Color.parseColor("#E3F2FD"))
            setStroke(3, Color.BLUE)
        }
        cell.background = selectedDrawable
        selectedCell = cell
    }

    private fun setupKeypad() {
        for (i in 0 until keypad.childCount) {
            val child = keypad.getChildAt(i)
            if (child is Button) {
                child.setOnClickListener {
                    onKeypadButtonClick(child)
                }
            }
        }
    }

    private fun onKeypadButtonClick(button: Button) {
        selectedCell?.let { cell ->
            val position = cells.indexOf(cell)
            if (position == -1) return

            val row = position / 9
            val col = position % 9

            if (initialBoard[row][col] != 0) {
                Toast.makeText(this, "No puedes cambiar números iniciales", Toast.LENGTH_SHORT).show()
                return
            }

            val buttonText = button.text.toString()

            if (buttonText == "Del") {
                cell.text = ""
                board[row][col] = 0
                cell.setTextColor(Color.BLUE)
            } else {
                val number = buttonText.toInt()
                if (isValidPlacement(row, col, number, board)) {
                    cell.text = buttonText
                    board[row][col] = number
                    cell.setTextColor(Color.BLUE)
                    checkIfGameIsSolved()
                } else {
                    Toast.makeText(this, "Movimiento inválido", Toast.LENGTH_SHORT).show()
                    cell.setTextColor(Color.RED)
                    // No actualizamos el tablero para movimientos inválidos
                }
            }
        }
    }

    private fun isValidPlacement(row: Int, col: Int, number: Int, currentBoard: Array<IntArray>): Boolean {
        // Verificar fila
        for (c in 0 until 9) {
            if (currentBoard[row][c] == number) return false
        }

        // Verificar columna
        for (r in 0 until 9) {
            if (currentBoard[r][col] == number) return false
        }

        // Verificar subcuadrícula 3x3
        val startRow = (row / 3) * 3
        val startCol = (col / 3) * 3
        for (r in startRow until startRow + 3) {
            for (c in startCol until startCol + 3) {
                if (r == row && c == col) continue
                if (currentBoard[r][c] == number) return false
            }
        }

        return true
    }

    private fun checkIfGameIsSolved() {
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (board[row][col] == 0 || !isValidPlacement(row, col, board[row][col], board)) {
                    return
                }
            }
        }

        // Si llegamos aquí, el Sudoku está resuelto
        Toast.makeText(this, "¡Felicidades! Sudoku resuelto", Toast.LENGTH_LONG).show()

        // Opcional: Deshabilitar el tablero
        cells.forEach { cell ->
            cell?.isClickable = false
        }
    }
}
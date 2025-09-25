package com.example.videogamesapp.juegos

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.R

class Juego1Activity : AppCompatActivity() {

    private lateinit var botones: Array<Button>
    private lateinit var txtTurno: TextView
    private var turnoX = true
    private var tablero = Array(9) { "" }
    private val combinacionesGanadoras = arrayOf(
        intArrayOf(0, 1, 2),
        intArrayOf(3, 4, 5),
        intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6),
        intArrayOf(1, 4, 7),
        intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8),
        intArrayOf(2, 4, 6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego1)

        txtTurno = findViewById(R.id.txtTurno)
        botones = arrayOf(
            findViewById(R.id.btn0),
            findViewById(R.id.btn1),
            findViewById(R.id.btn2),
            findViewById(R.id.btn3),
            findViewById(R.id.btn4),
            findViewById(R.id.btn5),
            findViewById(R.id.btn6),
            findViewById(R.id.btn7),
            findViewById(R.id.btn8)
        )

        botones.forEachIndexed { index, button ->
            button.setOnClickListener { jugar(index, button) }
        }

        // Botón Reiniciar
        findViewById<Button>(R.id.btnReiniciar).setOnClickListener {
            reiniciarJuego()
        }

        // Botón Regresar al Menú
        findViewById<Button>(R.id.btnMenu).setOnClickListener {
            finish() // Regresa a la actividad anterior (MenuActivity)
        }

        actualizarTurnoTexto()
    }

    private fun jugar(index: Int, button: Button) {
        if (tablero[index].isNotEmpty()) return

        tablero[index] = if (turnoX) "X" else "O"
        button.text = tablero[index]

        // Cambiar color según el jugador
        if (turnoX) {
            button.setTextColor(Color.RED) // X en rojo
        } else {
            button.setTextColor(Color.BLUE) // O en azul
        }

        if (hayGanador()) {
            val mensaje = "¡Ganó ${tablero[index]}! 🎉"
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            resaltarCombinacionGanadora()
            desactivarBotones()
            return
        }

        if (tablero.all { it.isNotEmpty() }) {
            Toast.makeText(this, "¡Empate! 🤝", Toast.LENGTH_LONG).show()
            return
        }

        turnoX = !turnoX
        actualizarTurnoTexto()
    }

    private fun hayGanador(): Boolean {
        for (combo in combinacionesGanadoras) {
            val (a, b, c) = combo
            if (tablero[a].isNotEmpty() && tablero[a] == tablero[b] && tablero[a] == tablero[c]) {
                return true
            }
        }
        return false
    }

    private fun resaltarCombinacionGanadora() {
        for (combo in combinacionesGanadoras) {
            val (a, b, c) = combo
            if (tablero[a].isNotEmpty() && tablero[a] == tablero[b] && tablero[a] == tablero[c]) {
                // Resaltar celdas ganadoras con color verde
                botones[a].setBackgroundColor(Color.GREEN)
                botones[b].setBackgroundColor(Color.GREEN)
                botones[c].setBackgroundColor(Color.GREEN)

                // Cambiar color del texto a blanco p
                botones[a].setTextColor(Color.WHITE)
                botones[b].setTextColor(Color.WHITE)
                botones[c].setTextColor(Color.WHITE)
                break
            }
        }
    }

    private fun desactivarBotones() {
        botones.forEach { it.isEnabled = false }
    }

    private fun reiniciarJuego() {
        tablero = Array(9) { "" }
        botones.forEach {
            it.text = ""
            it.isEnabled = true
            it.setBackgroundResource(R.drawable.button_border) // Volver al fondo original
            it.setTextColor(Color.BLACK)
        }
        turnoX = true
        actualizarTurnoTexto()
    }

    private fun actualizarTurnoTexto() {
        val jugador = if (turnoX) "X" else "O"
        val color = if (turnoX) Color.RED else Color.BLUE
        txtTurno.text = "Turno: $jugador"
        txtTurno.setTextColor(color)
    }

}
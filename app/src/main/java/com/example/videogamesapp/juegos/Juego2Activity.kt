package com.example.videogamesapp.juegos

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.R

class Juego2Activity : AppCompatActivity() {

    private lateinit var gridView: GridView
    private lateinit var tvMovimientos: TextView
    private lateinit var btnReiniciar: Button
    private lateinit var btnMenu: Button

    private var movimientos = 0
    private var primeraCarta: Int = -1
    private var segundaCarta: Int = -1
    private var puedeJugar = true
    private var parejasEncontradas = 0

    // IMÁGENES de Disney (nombres CORREGIDOS)
    private val imagenesDisney = listOf(
        R.drawable.disney1, R.drawable.disney2, R.drawable.disney3, R.drawable.disney4,
        R.drawable.disney5, R.drawable.disney6, R.drawable.disney7, R.drawable.disney8
    )

    private val cartas = mutableListOf<Int>()
    private val cartasVolteadas = BooleanArray(16) { false }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego2) // CORREGIDO: activity_juego2

        inicializarVistas()
        configurarListeners()
        iniciarJuego()
    }

    private fun inicializarVistas() {
        gridView = findViewById(R.id.gridView)
        tvMovimientos = findViewById(R.id.tvMovimientos)
        btnReiniciar = findViewById(R.id.btnReiniciar)
        btnMenu = findViewById(R.id.btnMenu)
    }

    private fun configurarListeners() {
        btnReiniciar.setOnClickListener { reiniciarJuego() }
        btnMenu.setOnClickListener { finish() }
    }

    private fun iniciarJuego() {
        movimientos = 0
        primeraCarta = -1
        segundaCarta = -1
        puedeJugar = true
        parejasEncontradas = 0

        // Reiniciar estado de las cartas
        for (i in cartasVolteadas.indices) {
            cartasVolteadas[i] = false
        }

        // Crear y mezclar las cartas
        cartas.clear()
        cartas.addAll(imagenesDisney)
        cartas.addAll(imagenesDisney)
        cartas.shuffle()

        tvMovimientos.text = "Movimientos: $movimientos"

        gridView.adapter = MemoramaAdapter()

        gridView.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            if (puedeJugar && !cartasVolteadas[position]) {
                manejarClicCarta(position)
            }
        }
    }

    private fun manejarClicCarta(posicion: Int) {
        cartasVolteadas[posicion] = true

        if (primeraCarta == -1) {
            primeraCarta = posicion
        } else {
            segundaCarta = posicion
            puedeJugar = false
            movimientos++
            tvMovimientos.text = "Movimientos: $movimientos"
            verificarCoincidencia()
        }

        (gridView.adapter as MemoramaAdapter).notifyDataSetChanged()
    }

    private fun verificarCoincidencia() {
        val handler = Handler(Looper.getMainLooper())

        handler.postDelayed({
            val imagen1 = cartas[primeraCarta]
            val imagen2 = cartas[segundaCarta]

            if (imagen1 == imagen2) {
                parejasEncontradas++
                if (parejasEncontradas == 8) {
                    Toast.makeText(this, "¡Ganaste en $movimientos movimientos! 🎉", Toast.LENGTH_LONG).show()
                }
            } else {
                cartasVolteadas[primeraCarta] = false
                cartasVolteadas[segundaCarta] = false
            }

            primeraCarta = -1
            segundaCarta = -1
            puedeJugar = true
            (gridView.adapter as MemoramaAdapter).notifyDataSetChanged()
        }, 1000)
    }

    private fun reiniciarJuego() {
        iniciarJuego()
    }

    inner class MemoramaAdapter : BaseAdapter() {
        override fun getCount(): Int = cartas.size

        override fun getItem(position: Int): Any = cartas[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val imageView: ImageView = if (convertView == null) {
                ImageView(this@Juego2Activity).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setPadding(8, 8, 8, 8)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        250 // Aumentado para mejor visualización
                    )
                }
            } else {
                convertView as ImageView
            }

            if (cartasVolteadas[position]) {
                imageView.setImageResource(cartas[position])
                imageView.setBackgroundResource(R.drawable.carta_volteada)
            } else {
                imageView.setImageResource(R.drawable.dorso_carta)
                imageView.setBackgroundResource(R.drawable.carta_borde)
            }

            return imageView
        }
    }
}
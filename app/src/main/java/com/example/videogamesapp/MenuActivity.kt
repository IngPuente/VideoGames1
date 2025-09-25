package com.example.videogamesapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.juegos.Juego1Activity
import com.example.videogamesapp.juegos.Juego2Activity
import com.example.videogamesapp.juegos.Juego3Activity
import com.example.videogamesapp.juegos.Juego4Activity
import com.example.videogamesapp.juegos.Juego5Activity
import com.example.videogamesapp.juegos.Juego6Activity
import com.example.videogamesapp.juegos.Juego7Activity
import com.example.videogamesapp.juegos.Juego8Activity

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        findViewById<Button>(R.id.btnJuego1).setOnClickListener {
            startActivity(Intent(this, Juego1Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego2).setOnClickListener {
            startActivity(Intent(this, Juego2Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego3).setOnClickListener {
            startActivity(Intent(this, Juego3Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego4).setOnClickListener {
            startActivity(Intent(this, Juego4Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego5).setOnClickListener {
            startActivity(Intent(this, Juego5Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego6).setOnClickListener {
            startActivity(Intent(this, Juego6Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego7).setOnClickListener {
            startActivity(Intent(this, Juego7Activity::class.java))
        }
        findViewById<Button>(R.id.btnJuego8).setOnClickListener {
            startActivity(Intent(this, Juego8Activity::class.java))
        }
    }
}

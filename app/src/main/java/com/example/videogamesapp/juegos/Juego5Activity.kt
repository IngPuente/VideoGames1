package com.example.videogamesapp.juegos

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.videogamesapp.R
import kotlin.random.Random

class Juego5Activity : AppCompatActivity() {

    private lateinit var tvPlayerScore: TextView
    private lateinit var tvDealerScore: TextView
    private lateinit var tvResult: TextView
    private lateinit var llPlayerCards: LinearLayout
    private lateinit var llDealerCards: LinearLayout
    private lateinit var tvMoney: TextView
    private lateinit var tvBet: TextView
    private lateinit var btnHit: Button
    private lateinit var btnStand: Button
    private lateinit var btnRestart: Button

    private var playerScore = 0
    private var dealerScore = 0
    private val playerCards = mutableListOf<Int>()
    private val dealerCards = mutableListOf<Int>()
    private var dealerHiddenCard: Int? = null

    private val cardDeck = mutableListOf<Int>().apply {
        // Crear mazo de cartas (valores del 1 al 13, 4 palos = 52 cartas)
        addAll(List(4) { (1..13).toList() }.flatten())
    }

    private var money = 1000
    private var bet = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego5)

        tvPlayerScore = findViewById(R.id.tv_player_score)
        tvDealerScore = findViewById(R.id.tv_dealer_score)
        tvResult = findViewById(R.id.tv_result)
        llPlayerCards = findViewById(R.id.ll_player_cards)
        llDealerCards = findViewById(R.id.ll_dealer_cards)
        tvMoney = findViewById(R.id.tv_money)
        tvBet = findViewById(R.id.tv_bet)
        btnHit = findViewById(R.id.btn_hit)
        btnStand = findViewById(R.id.btn_stand)
        btnRestart = findViewById(R.id.btn_restart)

        btnHit.setOnClickListener { playerHit() }
        btnStand.setOnClickListener { playerStand() }
        btnRestart.setOnClickListener { startGame() }

        updateMoney()
        startGame()
    }

    private fun startGame() {
        if (money < bet) {
            tvResult.text = "💰 No tienes suficiente dinero!"
            disableButtons()
            return
        }

        playerScore = 0
        dealerScore = 0
        playerCards.clear()
        dealerCards.clear()
        llPlayerCards.removeAllViews()
        llDealerCards.removeAllViews()
        tvResult.text = ""
        tvDealerScore.text = "Dealer: 0"
        tvPlayerScore.text = "Jugador: 0"
        dealerHiddenCard = null

        btnHit.isEnabled = true
        btnStand.isEnabled = true

        cardDeck.clear()
        cardDeck.addAll(List(4) { (1..13).toList() }.flatten())
        cardDeck.shuffle()

        repeat(2) { playerHit() }
        dealerHiddenCard = drawCard()
        addCardView(dealerHiddenCard!!, llDealerCards, hidden = true)
        dealerHit()
    }

    private fun drawCard(): Int = cardDeck.removeAt(Random.nextInt(cardDeck.size))

    private fun getCardValue(value: Int, currentScore: Int): Int = when (value) {
        in 2..10 -> value
        in 11..13 -> 10
        1 -> if (currentScore + 11 <= 21) 11 else 1
        else -> value
    }

    private fun getCardEmoji(value: Int): String {
        return when (value) {
            1 -> "A" // As
            11 -> "J" // Jack
            12 -> "Q" // Queen
            13 -> "K" // King
            else -> value.toString()
        }
    }

    private fun addCardView(value: Int, container: LinearLayout, hidden: Boolean = false) {
        val textView = TextView(this)

        if (hidden) {
            textView.text = "🂠" // Carta oculta
            textView.setTextColor(Color.GRAY)
        } else {
            textView.text = getCardEmoji(value)
            textView.setTextColor(Color.WHITE)

            // Colores según el tipo de carta
            when (value) {
                1 -> textView.setTextColor(Color.YELLOW) // As amarillo
                11, 12, 13 -> textView.setTextColor(Color.CYAN) // Figuras cyan
                else -> textView.setTextColor(Color.WHITE) // Números blancos
            }
        }

        textView.textSize = 20f
        textView.setBackgroundColor(Color.DKGRAY)
        textView.setPadding(16, 8, 16, 8)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(4, 4, 4, 4)
        textView.layoutParams = params

        container.addView(textView)
    }

    private fun playerHit() {
        val card = drawCard()
        val value = getCardValue(card, playerScore)
        playerCards.add(value)
        playerScore = playerCards.sum()
        addCardView(card, llPlayerCards)
        tvPlayerScore.text = "Jugador: $playerScore"

        if (playerScore > 21) {
            tvResult.text = "❌ Te pasaste de 21! Pierdes $bet$"
            money -= bet
            updateMoney()
            disableButtons()
        } else if (playerScore == 21) {
            tvResult.text = "🎉 ¡Blackjack! +${bet * 2}$"
            playerStand()
        }
    }

    private fun dealerHit(hidden: Boolean = false) {
        val card = drawCard()
        val value = getCardValue(card, dealerScore)
        dealerCards.add(value)
        dealerScore = dealerCards.sum()
        addCardView(card, llDealerCards, hidden)
    }

    private fun playerStand() {
        // Revelar carta oculta del dealer
        llDealerCards.removeAllViews()
        dealerCards.clear()
        dealerScore = 0

        dealerHiddenCard?.let {
            val value = getCardValue(it, dealerScore)
            dealerCards.add(value)
            dealerScore = dealerCards.sum()
            addCardView(it, llDealerCards)
        }

        // Dealer pide cartas hasta llegar a 17 o más
        while (dealerScore < 17) {
            val card = drawCard()
            val value = getCardValue(card, dealerScore)
            dealerCards.add(value)
            dealerScore = dealerCards.sum()
            addCardView(card, llDealerCards)
        }

        tvDealerScore.text = "Dealer: $dealerScore"
        decideWinner()
    }

    private fun decideWinner() {
        when {
            dealerScore > 21 -> {
                tvResult.text = "🎉 Dealer se pasó! Ganas ${bet * 2}$"
                money += bet * 2
            }
            playerScore > dealerScore -> {
                tvResult.text = "🎉 Ganaste! +${bet * 2}$"
                money += bet * 2
            }
            dealerScore > playerScore -> {
                tvResult.text = "❌ Perdiste! -$bet$"
                money -= bet
            }
            else -> {
                tvResult.text = "🤝 Empate! Dinero devuelto"
                // En empate, no se pierde ni gana dinero
            }
        }
        updateMoney()
        disableButtons()
    }

    private fun updateMoney() {
        tvMoney.text = "Dinero: $money$"
        tvBet.text = "Apuesta: $bet$"
    }

    private fun disableButtons() {
        btnHit.isEnabled = false
        btnStand.isEnabled = false
    }
}
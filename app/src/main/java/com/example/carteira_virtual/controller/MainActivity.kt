package com.example.carteira_virtual.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.carteira_virtual.R
import com.example.carteira_virtual.carteira.Carteira
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvSaldoBRL: TextView
    private lateinit var tvSaldoUSD: TextView
    private lateinit var tvSaldoBTC: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSaldoBRL = findViewById(R.id.tvSaldoBRL)
        tvSaldoUSD = findViewById(R.id.tvSaldoUSD)
        tvSaldoBTC = findViewById(R.id.tvSaldoBTC)
    }

    override fun onResume() {
        super.onResume()
        atualizarSaldos()
    }

    private fun atualizarSaldos() {
        tvSaldoBRL.text = String.format(Locale.US, "R$ %.2f", Carteira.brl)
        tvSaldoUSD.text = String.format(Locale.US, "$ %.2f", Carteira.usd)
        tvSaldoBTC.text = String.format(Locale.US, "BTC %.4f", Carteira.btc)
    }

    fun irParaConversao(view: View) {
        val intent = Intent(this, ConversaoActivity::class.java)
        startActivity(intent)
    }
}
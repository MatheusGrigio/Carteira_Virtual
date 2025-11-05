package com.example.carteira_virtual.controller

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.carteira_virtual.R
import com.example.carteira_virtual.api.ClienteRetrofit
import com.example.carteira_virtual.carteira.Carteira
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class ConversaoActivity : AppCompatActivity() {

    private lateinit var spinnerOrigem: Spinner
    private lateinit var spinnerDestino: Spinner
    private lateinit var etValorConversao: EditText
    private lateinit var tvResultado: TextView
    private lateinit var progressBar: ProgressBar

    private val servicoApi = ClienteRetrofit.instancia

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversao)

        spinnerOrigem = findViewById(R.id.spinnerOrigem)
        spinnerDestino = findViewById(R.id.spinnerDestino)
        etValorConversao = findViewById(R.id.etValorConversao)
        tvResultado = findViewById(R.id.tvResultadoConversao)
        progressBar = findViewById(R.id.progressBar)
    }

    fun realizarConversao(view: View) {
        var moedaOrigem = spinnerOrigem.selectedItem.toString()
        var moedaDestino = spinnerDestino.selectedItem.toString()
        val valorStr = etValorConversao.text.toString()

        if (valorStr.isBlank()) {
            mostrarAlerta("Erro", "Por favor, insira um valor.")
            return
        }
        val valor = valorStr.toDouble()

        if (moedaOrigem == moedaDestino) {
            mostrarAlerta("Erro", "As moedas de origem e destino não podem ser iguais.")
            return
        }

        if (!temSaldoSuficiente(moedaOrigem, valor)) {
            mostrarAlerta("Saldo Insuficiente", "Você não tem saldo suficiente para esta operação.")
            return
        }

        var taxaReversa = false

        if (moedaDestino == "BTC" && (moedaOrigem == "BRL" || moedaOrigem == "USD")) {
            taxaReversa = true
            val temp = moedaOrigem
            moedaOrigem = moedaDestino
            moedaDestino = temp
        }

        progressBar.visibility = View.VISIBLE
        tvResultado.text = ""

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val parMoedas = "$moedaOrigem-$moedaDestino"

                val resposta = servicoApi.buscarCotacao(parMoedas)
                println("API chamada com o par: $parMoedas. Resposta: $resposta")

                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE

                    if (resposta.isSuccessful) {
                        val cotacao = resposta.body()?.values?.firstOrNull()
                        if (cotacao != null) {
                            var taxaFinal = cotacao.bid.toDouble()

                            if (taxaReversa) {
                                if (taxaFinal == 0.0) {
                                    mostrarAlerta("Erro de Cotação", "A taxa de conversão retornada pela API é zero.")
                                    return@withContext
                                }
                                taxaFinal = 1 / taxaFinal
                            }

                            val moedaOriginalUsuario = spinnerOrigem.selectedItem.toString()
                            val moedaDestinoUsuario = spinnerDestino.selectedItem.toString()

                            processarConversao(moedaOriginalUsuario, moedaDestinoUsuario, valor, taxaFinal)

                        } else {
                            mostrarAlerta("Erro de API", "Não foi possível obter a cotação (Resposta vazia).")
                        }
                    } else {
                        if (resposta.code() == 404) {
                            mostrarAlerta("Erro de API", "Par de moedas inválido. A API não suporta esta conversão direta ou reversa.")
                        } else {
                            mostrarAlerta("Erro de API", "Falha na comunicação: ${resposta.code()}")
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    mostrarAlerta("Erro de Conexão", "Não foi possível conectar à API. Verifique sua internet.")
                }
            }
        }
    }

    private fun temSaldoSuficiente(moeda: String, valor: Double): Boolean {
        return when (moeda) {
            "BRL" -> Carteira.brl >= valor
            "USD" -> Carteira.usd >= valor
            "BTC" -> Carteira.btc >= valor
            else -> false
        }
    }

    private fun processarConversao(origem: String, destino: String, valor: Double, taxa: Double) {
        val valorConvertido = valor * taxa

        when (origem) {
            "BRL" -> Carteira.brl -= valor
            "USD" -> Carteira.usd -= valor
            "BTC" -> Carteira.btc -= valor
        }

        when (destino) {
            "BRL" -> Carteira.brl += valorConvertido
            "USD" -> Carteira.usd += valorConvertido
            "BTC" -> Carteira.btc += valorConvertido
        }

        tvResultado.text = String.format(Locale.US, "Valor convertido: %.4f %s", valorConvertido, destino)
        Toast.makeText(this, "Conversão efetuada com sucesso!", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun mostrarAlerta(titulo: String, mensagem: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(titulo)
        builder.setMessage(mensagem)
        builder.setPositiveButton("OK", null)
        builder.setCancelable(false)
        builder.show()
    }
}
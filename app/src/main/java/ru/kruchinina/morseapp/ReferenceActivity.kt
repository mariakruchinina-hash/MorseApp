package ru.kruchinina.morseapp

import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.RadioGroup
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ReferenceActivity : AppCompatActivity() {
    private lateinit var lvSymbols: ListView
    private lateinit var player: SignalPlayer
    private var symbols = listOf<MorseSymbol>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reference)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reference)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        player = SignalPlayer(this)
        lvSymbols = findViewById(R.id.lvSymbols)
        lvSymbols.setOnItemClickListener { _, _, position, _ ->
            player.playSound(symbols[position].code)
        }

        findViewById<RadioGroup>(R.id.rgAlphabet).setOnCheckedChangeListener { _, checkedId ->
            showSymbols(if (checkedId == R.id.rbRussian) "morse_ru.txt" else "morse_en.txt")
        }
        showSymbols("morse_ru.txt")
    }

    override fun onStop() {
        super.onStop()
        player.stop()
    }

    private fun showSymbols(fileName: String) {
        symbols = loadSymbols(this, fileName)
        val rows = symbols.map { mapOf("char" to it.char.toString(), "code" to it.code) }
        lvSymbols.adapter = SimpleAdapter(
            this,
            rows,
            R.layout.item_symbol,
            arrayOf("char", "code"),
            intArrayOf(R.id.tvChar, R.id.tvCode)
        )
    }
}

package ru.kruchinina.morseapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TranslatorActivity : AppCompatActivity() {
    private lateinit var etInput: EditText
    private lateinit var tvResult: TextView
    private lateinit var tvMessage: TextView
    private lateinit var rgAlphabet: RadioGroup

    private lateinit var russian: MorseTranslator
    private lateinit var english: MorseTranslator
    private lateinit var player: SignalPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_translator)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.translator)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        etInput = findViewById(R.id.etInput)
        tvResult = findViewById(R.id.tvResult)
        tvMessage = findViewById(R.id.tvMessage)
        rgAlphabet = findViewById(R.id.rgAlphabet)

        russian = MorseTranslator(loadSymbols(this, "morse_ru.txt"))
        english = MorseTranslator(loadSymbols(this, "morse_en.txt"))
        player = SignalPlayer(this)

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnTranslate).setOnClickListener { translate() }
        findViewById<Button>(R.id.btnSound).setOnClickListener { playSound() }
        findViewById<Button>(R.id.btnVibration).setOnClickListener { vibrate() }
        findViewById<Button>(R.id.btnStop).setOnClickListener { player.stop() }
    }

    override fun onStop() {
        super.onStop()
        player.stop()
    }

    private fun getTranslator(): MorseTranslator {
        return if (rgAlphabet.checkedRadioButtonId == R.id.rbRussian) russian else english
    }

    private fun translate() {
        val text = etInput.text.toString()
        val translator = getTranslator()
        tvMessage.text = ""

        if (text.isBlank()) {
            tvResult.text = ""
            tvMessage.text = getString(R.string.empty_input)
        } else if (translator.isMorse(text)) {
            val result = translator.decode(text)
            tvResult.text = result
            if (MorseTranslator.UNKNOWN in result) {
                tvMessage.text = getString(R.string.unknown_codes)
            }
        } else {
            tvResult.text = translator.encode(text)
            val unknown = translator.findUnknown(text)
            if (unknown.isNotEmpty()) {
                tvMessage.text = getString(R.string.unknown_symbols, unknown.joinToString(" "))
            }
        }
    }

    private fun getCode(): String {
        val text = etInput.text.toString()
        val translator = getTranslator()
        return if (translator.isMorse(text)) translator.prepare(text) else translator.encode(text)
    }

    private fun playSound() {
        val code = getCode()
        if (makeTimings(code).isEmpty()) {
            tvMessage.text = getString(R.string.nothing_to_play)
        } else {
            player.playSound(code)
        }
    }

    private fun vibrate() {
        val code = getCode()
        if (makeTimings(code).isEmpty()) {
            tvMessage.text = getString(R.string.nothing_to_play)
        } else if (!player.hasVibrator()) {
            tvMessage.text = getString(R.string.no_vibrator)
        } else {
            player.vibrate(code)
        }
    }
}

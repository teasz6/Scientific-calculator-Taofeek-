package com.eunice.ScientificCalculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var displayEditText: EditText
    private lateinit var resultTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        displayEditText = findViewById(R.id.displayEditText)
        resultTextView = findViewById(R.id.resultTextView)

        // Prevent keyboard from showing up
        displayEditText.showSoftInputOnFocus = false
    }

    fun buttonClickAction(view: View) {
        val button = view as Button
        val text = button.text.toString()
        val currentText = displayEditText.text.toString()
        displayEditText.setText(currentText + text)
        displayEditText.setSelection(displayEditText.text.length)
    }

    fun scientificClickAction(view: View) {
        val button = view as Button
        val text = button.text.toString()
        val currentText = displayEditText.text.toString()
        displayEditText.setText("$currentText$text(")
        displayEditText.setSelection(displayEditText.text.length)
    }

    fun clearClick(view: View) {
        displayEditText.setText("")
        resultTextView.text = ""
    }

    fun equalClick(view: View) {
        val expression = displayEditText.text.toString()
        if (expression.isEmpty()) return
        
        try {
            val result = evaluate(expression)
            val formattedResult = if (result % 1.0 == 0.0) {
                result.toLong().toString()
            } else {
                // Limits to 10 decimal places and trims trailing zeros
                String.format(Locale.US, "%.10f", result).trimEnd('0').trimEnd('.')
            }
            resultTextView.text = formattedResult
        } catch (e: Exception) {
            resultTextView.text = "Error"
        }
    }

    private fun evaluate(expression: String): Double {
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < expression.length) expression[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expression.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm()
                    else if (eat('-'.code)) x -= parseTerm()
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor()
                    else if (eat('/'.code)) x /= parseFactor()
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) {
                    while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                    x = expression.substring(startPos, pos).toDouble()
                } else if (ch >= 'a'.code && ch <= 'z'.code) {
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = expression.substring(startPos, pos)
                    x = parseFactor()
                    x = when (func) {
                        "sqrt" -> sqrt(x)
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "log" -> log10(x)
                        "ln" -> ln(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor())

                return x
            }
        }.parse()
    }
}

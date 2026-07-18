package com.example.util

import kotlin.math.floor

object ExpressionEvaluator {

    fun evaluate(expression: String): Double {
        val sanitized = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace(" ", "")

        if (sanitized.isEmpty()) throw IllegalArgumentException("Empty expression")

        val state = EvalState(sanitized)
        state.nextChar()
        val result = parseExpression(state)
        if (state.pos < sanitized.length) {
            throw IllegalArgumentException("Unexpected trailing text")
        }
        return result
    }

    private class EvalState(val str: String) {
        var pos = -1
        var ch = -1

        fun nextChar() {
            ch = if (++pos < str.length) str[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }
    }

    private fun parseExpression(state: EvalState): Double {
        var x = parseTerm(state)
        while (true) {
            if (state.eat('+'.code)) x += parseTerm(state) // addition
            else if (state.eat('-'.code)) x -= parseTerm(state) // subtraction
            else return x
        }
    }

    private fun parseTerm(state: EvalState): Double {
        var x = parseFactor(state)
        while (true) {
            if (state.eat('*'.code)) x *= parseFactor(state) // multiplication
            else if (state.eat('/'.code)) {
                val divisor = parseFactor(state)
                if (divisor == 0.0) throw ArithmeticException("Division by zero")
                x /= divisor // division
            } else return x
        }
    }

    private fun parseFactor(state: EvalState): Double {
        if (state.eat('+'.code)) return parseFactor(state) // unary plus
        if (state.eat('-'.code)) return -parseFactor(state) // unary minus

        var x: Double
        val startPos = state.pos
        if (state.eat('('.code)) { // parentheses
            x = parseExpression(state)
            state.eat(')'.code)
        } else if ((state.ch >= '0'.code && state.ch <= '9'.code) || state.ch == '.'.code) { // numbers
            while ((state.ch >= '0'.code && state.ch <= '9'.code) || state.ch == '.'.code) {
                state.nextChar()
            }
            val numStr = state.str.substring(startPos, state.pos)
            x = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number")
        } else {
            throw IllegalArgumentException("Unexpected character")
        }

        // Handle percentage as postfix operator (e.g. 50%)
        if (state.eat('%'.code)) {
            x /= 100.0
        }

        return x
    }

    fun formatResult(value: Double): String {
        if (value.isInfinite() || value.isNaN()) return "Erreur"
        // If it's a whole number, format without decimal point
        return if (value == floor(value)) {
            value.toLong().toString()
        } else {
            // Trim trailing zeros for a cleaner representation
            val str = String.format(java.util.Locale.US, "%.10f", value)
            if (str.contains(".")) {
                val trimmed = str.dropLastWhile { it == '0' }.dropLastWhile { it == '.' }
                if (trimmed.isEmpty()) "0" else trimmed
            } else {
                str
            }
        }
    }
}

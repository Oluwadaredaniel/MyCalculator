package com.example.calculator

import kotlin.math.*

class ExpressionEvaluator {
    private var pos = -1
    private var ch = 0

    private fun nextChar(str: String) {
        ch = if (++pos < str.length) str[pos].toInt() else -1
    }

    private fun eat(str: String, charToEat: Int): Boolean {
        while (ch == ' '.toInt()) nextChar(str)
        if (ch == charToEat) {
            nextChar(str)
            return true
        }
        return false
    }

    fun eval(str: String): Double {
        pos = -1
        nextChar(str)
        val x = parseExpression(str)
        if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
        return x
    }

    private fun parseExpression(str: String): Double {
        var x = parseTerm(str)
        while (true) {
            if (eat(str, '+'.toInt())) x += parseTerm(str) // addition
            else if (eat(str, '-'.toInt())) x -= parseTerm(str) // subtraction
            else return x
        }
    }

    private fun parseTerm(str: String): Double {
        var x = parseFactor(str)
        while (true) {
            if (eat(str, '*'.toInt())) x *= parseFactor(str) // multiplication
            else if (eat(str, '/'.toInt())) x /= parseFactor(str) // division
            else return x
        }
    }

    private fun parseFactor(str: String): Double {
        if (eat(str, '+'.toInt())) return parseFactor(str) // unary plus
        if (eat(str, '-'.toInt())) return -parseFactor(str) // unary minus

        var x: Double
        val startPos = pos
        if (eat(str, '('.toInt())) { // parentheses
            x = parseExpression(str)
            eat(str, ')'.toInt())
        } else if ((ch >= '0'.toInt() && ch <= '9'.toInt()) || ch == '.'.toInt()) { // numbers
            while ((ch >= '0'.toInt() && ch <= '9'.toInt()) || ch == '.'.toInt()) nextChar(str)
            x = str.substring(startPos, pos).toDouble()
        } else if (ch >= 'a'.toInt() && ch <= 'z'.toInt()) { // functions
            while (ch >= 'a'.toInt() && ch <= 'z'.toInt()) nextChar(str)
            val func = str.substring(startPos, pos)
            
            if (eat(str, '('.toInt())) {
                val args = mutableListOf<Double>()
                args.add(parseExpression(str))
                while (eat(str, ','.toInt())) {
                    args.add(parseExpression(str))
                }
                eat(str, ')'.toInt())
                
                x = when (func) {
                    "sqrt" -> sqrt(args[0])
                    "sin" -> sin(Math.toRadians(args[0]))
                    "cos" -> cos(Math.toRadians(args[0]))
                    "tan" -> tan(Math.toRadians(args[0]))
                    "sinh" -> sinh(args[0])
                    "cosh" -> cosh(args[0])
                    "tanh" -> tanh(args[0])
                    "log" -> log10(args[0])
                    "ln" -> ln(args[0])
                    "nCr" -> nCr(args[0].toInt(), args[1].toInt()).toDouble()
                    "nPr" -> nPr(args[0].toInt(), args[1].toInt()).toDouble()
                    "fact" -> factorial(args[0].toInt()).toDouble()
                    else -> throw RuntimeException("Unknown function: $func")
                }
            } else {
                throw RuntimeException("Expected '(' after function $func")
            }
        } else {
            throw RuntimeException("Unexpected: " + ch.toChar())
        }

        if (eat(str, '^'.toInt())) x = x.pow(parseFactor(str)) // exponentiation

        return x
    }
}

fun factorial(n: Int): Double {
    if (n < 0) return 0.0
    var res = 1.0
    for (i in 2..n) res *= i
    return res
}

fun nCr(n: Int, r: Int): Long {
    if (r < 0 || r > n) return 0
    return (factorial(n) / (factorial(r) * factorial(n - r))).toLong()
}

fun nPr(n: Int, r: Int): Long {
    if (r < 0 || r > n) return 0
    return (factorial(n) / factorial(n - r)).toLong()
}

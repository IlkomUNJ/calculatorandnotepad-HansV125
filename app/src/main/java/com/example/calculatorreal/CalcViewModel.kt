package com.example.calculatorreal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.math.*

class CalculatorViewModel : ViewModel() {

    var displayValue by mutableStateOf("")
        private set

    fun onButtonClick(buttonText: String) {
        val currentDisplay = displayValue
        val openParenthesesCount = currentDisplay.count { it == '(' }
        val closeParenthesesCount = currentDisplay.count { it == ')' }

        when (buttonText) {
            "AC" -> displayValue = ""
            "⌫" -> {
                if (currentDisplay.isNotEmpty()) {
                    displayValue = currentDisplay.dropLast(1)
                }
            }
            "=" -> {
                if (displayValue.isNotEmpty()) {
                    displayValue = evaluateExpression(displayValue)
                }
            }
            "()" -> {
                if (currentDisplay.isEmpty() || currentDisplay.last().toString() in "+−×÷%(") {
                    displayValue += "("
                } else if (openParenthesesCount > closeParenthesesCount && (currentDisplay.last().isDigit() || currentDisplay.last() == ')')) {
                    displayValue += ")"
                }
            }
            "√" -> {
                val lastNumber = currentDisplay.toDoubleOrNull()
                if (lastNumber != null && lastNumber >= 0) {
                    displayValue = sqrt(lastNumber).toString()
                } else {
                    displayValue = "Error"
                }
            }
            "!" -> {
                val lastNumber = currentDisplay.toDoubleOrNull()?.toLong()
                if (lastNumber != null && lastNumber >= 0) {
                    displayValue = factorial(lastNumber).toString()
                } else {
                    displayValue = "Error"
                }
            }
            "1/x" -> {
                val lastNumber = currentDisplay.toDoubleOrNull()
                if (lastNumber != null && lastNumber != 0.0) {
                    displayValue = (1 / lastNumber).toString()
                } else {
                    displayValue = "Error"
                }
            }
            "sin", "cos", "tan" -> {
                displayValue += "$buttonText("
            }
            "ln" -> {
                val lastNumber = currentDisplay.toDoubleOrNull()
                if (lastNumber != null && lastNumber > 0) {
                    displayValue = ln(lastNumber).toString()
                } else {
                    displayValue = "Error"
                }
            }
            "log" -> {
                val lastNumber = currentDisplay.toDoubleOrNull()
                if (lastNumber != null && lastNumber > 0) {
                    displayValue = log10(lastNumber).toString()
                } else {
                    displayValue = "Error"
                }
            }
            else -> {
                displayValue += buttonText
            }
        }
    }
    private fun evaluateExpression(expression: String): String {
        val expression = expression
            .replace("−", "-")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("(-", "(0-")
            .replace(" ", "")
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < expression.length) {
            val char = expression[i]
            if (char.isDigit() || char == '.') {
                val start = i
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                    i++
                }
                tokens.add(expression.substring(start, i))
            } else if (char in "+-*/%^") {
                if (char == '-' && (i == 0 || expression[i - 1] in "+-*/%(")) {
                    val start = i
                    i++
                    while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                        i++
                    }
                    tokens.add(expression.substring(start, i))
                } else {
                    tokens.add(char.toString())
                    i++
                }
            } else if (char in "()") {
                tokens.add(char.toString())
                i++
            } else if (char.isLetter()) {
                val start = i
                while (i < expression.length && expression[i].isLetter()){
                    i++
                }
                val functionName = expression.substring(start, i)
                tokens.add(functionName)
            } else {
                throw IllegalArgumentException("Invalid character: $char")
            }
        }
        val numbers = ArrayDeque<Double>()
        val operators = ArrayDeque<String>()
        val precedence = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2, "%" to 2, "^" to 3, "sin" to 4, "cos" to 4, "tan" to 4)
        val functions = setOf("sin", "cos", "tan")
        try {
            for (token in tokens) {
                when {
                    token.toDoubleOrNull() != null -> {
                        numbers.addLast(token.toDouble())
                    }
                    token == "(" -> operators.addLast(token)
                    token == ")" -> {
                        while (operators.isNotEmpty() && operators.last() != "(") {
                            performOperation(numbers, operators)
                        }
                        if (operators.isNotEmpty() && operators.last() == "("){
                            operators.removeLast()
                            if (operators.isNotEmpty() && operators.last() in functions){
                                performFunction(numbers, operators)
                            }
                        }
                    }
                    token in precedence.keys -> {
                        while (operators.isNotEmpty() &&
                            operators.last() != "(" &&
                            precedence.getOrDefault(operators.last(), 0) >= precedence.getOrDefault(token, 0)
                        ) {
                            performOperation(numbers, operators)
                        }
                        operators.addLast(token)
                    }
                }
            }

            while (operators.isNotEmpty()) {
                performOperation(numbers, operators)
            }
            if (numbers.size != 1) return "Error"
            val result = numbers.last()
            if (abs(result) < 1e-12) {
                return "0"
            }
            val formattedResult = "%.8f".format(result).trimEnd('0','.')
            return formattedResult
        } catch (e: Exception) {
            return "Error"
        }
    }

    private fun performOperation(numbers: ArrayDeque<Double>, operators: ArrayDeque<String>) {
        val operator = operators.removeLast()
        val rightOperand = numbers.removeLast()
        if (operator == "%") {
            numbers.addLast(rightOperand / 100.0)
            return
        }
        val leftOperand = numbers.removeLast()
        val result = when (operator) {
            "+" -> leftOperand + rightOperand
            "-" -> leftOperand - rightOperand
            "*" -> leftOperand * rightOperand
            "/" -> {
                if (rightOperand == 0.0) throw ArithmeticException("Division by zero")
                leftOperand / rightOperand
            }
            "^" -> leftOperand.pow(rightOperand)
            else -> 0.0
        }
        numbers.addLast(result)
    }

    private fun performFunction(numbers: ArrayDeque<Double>, operators: ArrayDeque<String>){
        val function = operators.removeLast()
        val operand = numbers.removeLast()
        val result = when (function) {
            "sin" -> sin(Math.toRadians(operand))
            "cos" -> cos(Math.toRadians(operand))
            "tan" -> {
                if ((operand % 180.0) == 90.0) {
                    throw ArithmeticException("Error")
                }
                tan(Math.toRadians(operand))
            }
            else -> throw IllegalArgumentException("Unknown function: $function")
        }
        numbers.addLast(result)
    }

    private fun factorial(n: Long): Long {
        if (n < 0) return -1
        if (n == 0L) return 1
        var result: Long = 1
        for (i in 1..n) {
            result *= i
        }
        return result
    }
}

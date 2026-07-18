package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CalculationEntity
import com.example.data.CalculationRepository
import com.example.util.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalculatorViewModel(private val repository: CalculationRepository) : ViewModel() {

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    // Real-time calculation preview
    private val _previewResult = MutableStateFlow("")
    val previewResult: StateFlow<String> = _previewResult.asStateFlow()

    // Error status (e.g., if final calculation failed)
    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    // Calculation history
    val history: StateFlow<List<CalculationEntity>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Automatically calculate real-time preview whenever expression changes
        viewModelScope.launch {
            _expression.collect { expr ->
                _isError.value = false
                if (expr.isBlank() || isJustOperatorsOrBrackets(expr)) {
                    _previewResult.value = ""
                } else {
                    try {
                        val resultVal = ExpressionEvaluator.evaluate(expr)
                        _previewResult.value = ExpressionEvaluator.formatResult(resultVal)
                    } catch (e: Exception) {
                        _previewResult.value = "" // No preview for invalid/incomplete expressions
                    }
                }
            }
        }
    }

    private fun isJustOperatorsOrBrackets(expr: String): Boolean {
        val operatorsAndBrackets = setOf('+', '-', '×', '÷', '*', '/', '(', ')', ' ', '%')
        return expr.all { it in operatorsAndBrackets }
    }

    fun onDigit(digit: String) {
        if (_isError.value || _expression.value == "Erreur") {
            _expression.value = ""
            _isError.value = false
        }
        _expression.value += digit
    }

    fun onOperator(operator: String) {
        _isError.value = false
        val current = _expression.value
        if (current.isEmpty()) {
            if (operator == "-") {
                _expression.value = "-"
            }
            return
        }

        val lastChar = current.last()
        if (lastChar in setOf('+', '-', '×', '÷')) {
            // Replace last operator with the new one
            _expression.value = current.dropLast(1) + operator
        } else {
            _expression.value += operator
        }
    }

    fun onDecimal() {
        if (_isError.value || _expression.value == "Erreur") {
            _expression.value = "0"
            _isError.value = false
        }
        val current = _expression.value
        if (current.isEmpty()) {
            _expression.value = "0."
            return
        }

        // Only allow decimal if the last segment/number doesn't already have one
        val segments = current.split(Regex("[+\\-×÷()]"))
        val lastSegment = segments.lastOrNull() ?: ""
        if (!lastSegment.contains(".")) {
            if (lastSegment.isEmpty() || current.last() in setOf('+', '-', '×', '÷', '(')) {
                _expression.value += "0."
            } else {
                _expression.value += "."
            }
        }
    }

    fun onParentheses() {
        if (_isError.value || _expression.value == "Erreur") {
            _expression.value = ""
            _isError.value = false
        }
        val current = _expression.value
        if (current.isEmpty()) {
            _expression.value = "("
            return
        }

        val openCount = current.count { it == '(' }
        val closeCount = current.count { it == ')' }
        val lastChar = current.last()

        if (lastChar in setOf('+', '-', '×', '÷', '(')) {
            _expression.value += "("
        } else if (openCount > closeCount) {
            _expression.value += ")"
        } else {
            _expression.value += "("
        }
    }

    fun onPercentage() {
        if (_isError.value || _expression.value == "Erreur") return
        val current = _expression.value
        if (current.isNotEmpty() && (current.last().isDigit() || current.last() == ')')) {
            _expression.value += "%"
        }
    }

    fun onToggleSign() {
        _isError.value = false
        val current = _expression.value
        if (current.isEmpty()) {
            _expression.value = "-"
            return
        }

        // Smart sign toggle: find the last number block and toggle its sign
        val regex = Regex("(-?\\d+\\.?\\d*%?)$")
        val match = regex.find(current)
        if (match != null) {
            val matchedValue = match.value
            val prefix = current.substring(0, match.range.first)
            val toggled = if (matchedValue.startsWith("-")) {
                matchedValue.substring(1)
            } else {
                "-$matchedValue"
            }
            _expression.value = prefix + toggled
        } else {
            _expression.value += "-"
        }
    }

    fun onClear() {
        _expression.value = ""
        _previewResult.value = ""
        _isError.value = false
    }

    fun onBackspace() {
        if (_isError.value || _expression.value == "Erreur") {
            onClear()
            return
        }
        val current = _expression.value
        if (current.isNotEmpty()) {
            _expression.value = current.dropLast(1)
        }
    }

    fun onEvaluate() {
        val expr = _expression.value.trim()
        if (expr.isEmpty() || expr == "Erreur") return

        try {
            val resultVal = ExpressionEvaluator.evaluate(expr)
            val formattedResult = ExpressionEvaluator.formatResult(resultVal)
            
            // Save to history in background thread
            viewModelScope.launch {
                repository.insert(expr, formattedResult)
            }

            _expression.value = formattedResult
            _previewResult.value = ""
            _isError.value = false
        } catch (e: Exception) {
            _expression.value = "Erreur"
            _previewResult.value = ""
            _isError.value = true
        }
    }

    fun onLoadHistoryItem(item: CalculationEntity) {
        _expression.value = item.expression
        _isError.value = false
    }

    fun onDeleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun onClearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = AppDatabase.getDatabase(context)
                    val repository = CalculationRepository(db.calculationDao())
                    return CalculatorViewModel(repository) as T
                }
            }
        }
    }
}

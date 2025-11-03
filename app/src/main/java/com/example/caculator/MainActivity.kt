package com.example.caculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.caculator.databinding.ActivityMainBinding
import kotlin.math.round

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Dùng Double để hỗ trợ số thập phân
    private var currentInput = StringBuilder("0")
    private var operand1: Double? = null
    private var pendingOperator: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateDisplay()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Numbers
        binding.button0.setOnClickListener { onNumberClick("0") }
        binding.button1.setOnClickListener { onNumberClick("1") }
        binding.button2.setOnClickListener { onNumberClick("2") }
        binding.button3.setOnClickListener { onNumberClick("3") }
        binding.button4.setOnClickListener { onNumberClick("4") }
        binding.button5.setOnClickListener { onNumberClick("5") }
        binding.button6.setOnClickListener { onNumberClick("6") }
        binding.button7.setOnClickListener { onNumberClick("7") }
        binding.button8.setOnClickListener { onNumberClick("8") }
        binding.button9.setOnClickListener { onNumberClick("9") }

        // Decimal
        binding.buttonDecimal.setOnClickListener { onDecimalClick() }

        // Operators
        binding.buttonAdd.setOnClickListener { onOperatorClick("+") }
        binding.buttonSubtract.setOnClickListener { onOperatorClick("-") }
        binding.buttonMultiply.setOnClickListener { onOperatorClick("x") }
        binding.buttonDivide.setOnClickListener { onOperatorClick("/") }

        // Equals
        binding.buttonEquals.setOnClickListener { onEqualsClick() }

        // Clear/back
        binding.buttonC.setOnClickListener { onClearClick() }
        binding.buttonCE.setOnClickListener { onClearEntryClick() }
        binding.buttonBS.setOnClickListener { onBackspaceClick() }

        // Toggle sign
        binding.buttonToggleSign.setOnClickListener { onToggleSignClick() }
    }

    private fun onNumberClick(number: String) {
        if (currentInput.toString() == "0") {
            currentInput = StringBuilder(number)
        } else {
            currentInput.append(number)
        }
        updateDisplay()
    }

    private fun onDecimalClick() {
        if (!currentInput.contains('.')) {
            currentInput.append('.')
        }
        updateDisplay()
    }

    private fun onToggleSignClick() {
        if (currentInput.toString() == "0") return
        if (currentInput.startsWith("-")) {
            currentInput.deleteCharAt(0)
        } else {
            currentInput.insert(0, "-")
        }
        updateDisplay()
    }

    private fun safeParseDouble(value: String): Double? {
        return value.toDoubleOrNull()
    }

    private fun onOperatorClick(operator: String) {
        val currentVal = safeParseDouble(currentInput.toString()) ?: return

        if (operand1 != null && pendingOperator != null) {
            val result = performCalculation(operand1!!, currentVal, pendingOperator!!)
            operand1 = result
            currentInput = StringBuilder(formatNumber(result))
            updateDisplay()
        } else {
            operand1 = currentVal
        }

        pendingOperator = operator
        currentInput = StringBuilder("0")
    }

    private fun onEqualsClick() {
        val op1 = operand1
        val op = pendingOperator
        val currentVal = safeParseDouble(currentInput.toString())

        if (op1 != null && op != null && currentVal != null) {
            val result = performCalculation(op1, currentVal, op)
            currentInput = StringBuilder(formatNumber(result))
            operand1 = null
            pendingOperator = null
            updateDisplay()
        }
    }

    private fun performCalculation(op1: Double, op2: Double, operator: String): Double {
        return when (operator) {
            "+" -> op1 + op2
            "-" -> op1 - op2
            "x" -> op1 * op2
            "/" -> {
                if (op2 == 0.0) {
                    Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show()
                    onClearClick()
                    0.0
                } else {
                    op1 / op2
                }
            }
            else -> 0.0
        }
    }

    private fun onClearClick() {
        currentInput = StringBuilder("0")
        operand1 = null
        pendingOperator = null
        updateDisplay()
    }

    private fun onClearEntryClick() {
        currentInput = StringBuilder("0")
        updateDisplay()
    }

    private fun onBackspaceClick() {
        if (currentInput.length > 1) {
            currentInput.deleteCharAt(currentInput.length - 1)
        } else {
            currentInput = StringBuilder("0")
        }
        updateDisplay()
    }

    private fun formatNumber(value: Double): String {
        // Nếu là integer, hiển thị không có .0
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            // Giới hạn 8 chữ số thập phân để đỡ dài quá
            String.format("%.8f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun updateDisplay() {
        binding.displayTextView.text = currentInput.toString()
    }
}

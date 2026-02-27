package com.example.calculator

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                CalculatorApp()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun CalculatorApp() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }
    var showHistory by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.Top
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calculator",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(text = { Text("Basic") }, onClick = { menuExpanded = false })
                    DropdownMenuItem(text = { Text("Scientific") }, onClick = { menuExpanded = false })
                    DropdownMenuItem(text = { Text("Programmer") }, onClick = { menuExpanded = false })
                    DropdownMenuItem(text = { Text("Convert") }, onClick = { menuExpanded = false })
                    DropdownMenuItem(text = { Text("RPN Mode") }, onClick = { menuExpanded = false })
                    DropdownMenuItem(text = { Text("Math Notes") }, onClick = { menuExpanded = false })
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = input.ifEmpty { "0" },
            fontSize = 64.sp,
            fontWeight = FontWeight.Light,
            color = Color.White,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        )

        Text(
            text = result.ifEmpty { "" },
            fontSize = 32.sp,
            color = Color.Gray,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        )


        Spacer(modifier = Modifier.height(12.dp))

        // History toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Box {
                IconButton(
                    onClick = { showHistory = !showHistory }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "History",
                        tint = if (showHistory) Color(0xFFFF9800) else Color.LightGray
                    )
                }

                DropdownMenu(
                    expanded = showHistory,
                    onDismissRequest = { showHistory = false },
                    modifier = Modifier.width(220.dp)
                ) {
                    if (history.isEmpty()) {
                        DropdownMenuItem(text = { Text("No history") }, onClick = { })
                    } else {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 240.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            history.reversed().forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(text = item, fontSize = 14.sp) },
                                    onClick = { showHistory = false }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Improved Layout with larger symbols for arithmetic operators ---
        val rows = listOf(
            listOf("⌫", "C", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { label ->

                    val isOperator = label in listOf("÷", "×", "−", "+", "=")
                    val isClear = label == "C"
                    val isBackspace = label == "⌫"
                    val isFunction = label in listOf("%", "±")

                    Button(
                        onClick = {
                            when (label) {
                                "=" -> {
                                    val res = calculate(input)
                                    if (input.isNotBlank() && res.isNotBlank() && res != "Error") {
                                        history.add("$input = $res")
                                    }
                                    result = res
                                }
                                "C" -> {
                                    input = ""
                                    result = ""
                                }
                                "⌫" -> {
                                    if (input.isNotEmpty()) input = input.dropLast(1)
                                }
                                "%" -> {
                                    input = try {
                                        if (input.isNotEmpty()) {
                                            (input.toDouble() / 100).toString()
                                        } else input
                                    } catch (_: Exception) { input }
                                }
                                "±" -> {
                                    input = if (input.startsWith("-")) {
                                        input.drop(1)
                                    } else {
                                        if (input.isNotEmpty()) "-$input" else input
                                    }
                                }
                                else -> input += label
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isClear -> Color(0xFFFF5252)
                                isBackspace -> Color(0xFF505050)
                                isOperator -> Color(0xFFFF9F0A)
                                isFunction -> Color(0xFFA5A5A5)
                                else -> Color(0xFF333333)
                            },
                            contentColor = if (isFunction) Color.Black else Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        Text(
                            text = label,
                            fontSize = if (isOperator || isFunction || isBackspace) 32.sp else 28.sp,
                            fontWeight = if (isOperator) FontWeight.Medium else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
fun calculate(expression: String): String {
    return try {
        if (expression.isBlank()) return ""

        // Map UI symbols to math operators
        val cleaned = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")

        val output = mutableListOf<String>()
        val ops = mutableListOf<Char>()

        fun precedence(op: Char) = when (op) {
            '+', '-' -> 1
            '*', '/' -> 2
            else -> 0
        }

        var number = ""
        var i = 0
        while (i < cleaned.length) {
            val ch = cleaned[i]
            when {
                ch.isDigit() || ch == '.' -> number += ch
                ch == '-' && (i == 0 || (cleaned[i-1] in "+-*/")) -> number += ch
                ch in "+-*/" -> {
                    if (number.isNotEmpty()) {
                        output.add(number)
                        number = ""
                    }
                    while (ops.isNotEmpty() && precedence(ops.last()) >= precedence(ch)) {
                        output.add(ops.removeAt(ops.lastIndex).toString())
                    }
                    ops.add(ch)
                }
            }
            i++
        }

        if (number.isNotEmpty()) output.add(number)
        while (ops.isNotEmpty()) output.add(ops.removeAt(ops.lastIndex).toString())

        val stack = mutableListOf<Double>()
        for (token in output) {
            when (token) {
                "+", "-", "*", "/" -> {
                    if (stack.size < 2) {
                        if (token == "-" && stack.size == 1) {
                            val a = stack.removeLast()
                            stack.add(-a)
                            continue
                        }
                        return "Error"
                    }
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    val value = when (token) {
                        "+" -> a + b
                        "-" -> a - b
                        "*" -> a * b
                        "/" -> if (b == 0.0) return "Error" else a / b
                        else -> 0.0
                    }
                    stack.add(value)
                }
                else -> {
                    val d = token.toDoubleOrNull() ?: return "Error"
                    stack.add(d)
                }
            }
        }

        val resultValue = stack.firstOrNull() ?: return ""
        if (resultValue % 1.0 == 0.0) resultValue.toLong().toString() else "%.10g".format(resultValue).trimEnd('0').trimEnd('.')
    } catch (_: Exception) {
        "Error"
    }
}

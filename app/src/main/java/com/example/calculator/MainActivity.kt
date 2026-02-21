package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import com.example.calculator.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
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
                    DropdownMenuItem(
                        text = { Text("Basic") },
                        onClick = { menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Scientific") },
                        onClick = { menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Programmer") },
                        onClick = { menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Convert") },
                        onClick = { menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("RPN Mode") },
                        onClick = { menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Math Notes") },
                        onClick = { menuExpanded = false }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = if (input.isEmpty()) "0" else input,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        )

        Text(
            text = if (result.isEmpty()) "0" else result,
            fontSize = 28.sp,
            color = Color.LightGray,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        )


        Spacer(modifier = Modifier.height(12.dp))

        // History toggle button (above backspace area)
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
                    modifier = Modifier
                        .width(220.dp)
                ) {
                    if (history.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No history") },
                            onClick = { }
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 240.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            history.reversed().forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = item,
                                            fontSize = 14.sp
                                        )
                                    },
                                    onClick = {
                                        showHistory = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- iPhone-style layout ---
        val rows = listOf(
            listOf("⌫", "C", "%", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { label ->

                    val isOperator = label in listOf("/", "*", "-", "+", "=")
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
                                    result = "0"
                                }

                                "⌫" -> {
                                    if (input.isNotEmpty()) input = input.dropLast(1)
                                }

                                "%" -> {
                                    input = try {
                                        (input.toDouble() / 100).toString()
                                    } catch (e: Exception) { input }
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
                                isClear -> Color(0xFFFF6B6B)
                                isBackspace -> Color(0xFF6E6E6E)
                                isOperator -> Color(0xFFFF9800)
                                isFunction -> Color(0xFF4A4A4A)
                                else -> Color(0xFF1F1F1F)
                            },
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        Text(
                            text = label,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

fun calculate(expression: String): String {
    return try {
        if (expression.isBlank()) return ""

        val cleaned = expression.replace("×", "*").replace("÷", "/")

        val output = mutableListOf<String>()
        val ops = mutableListOf<Char>()

        fun precedence(op: Char) = when (op) {
            '+', '-' -> 1
            '*', '/' -> 2
            else -> 0
        }

        var number = ""

        for (ch in cleaned) {
            when {
                ch.isDigit() || ch == '.' -> number += ch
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
        }

        if (number.isNotEmpty()) output.add(number)
        while (ops.isNotEmpty()) output.add(ops.removeAt(ops.lastIndex).toString())

        val stack = mutableListOf<Double>()

        for (token in output) {
            when (token) {
                "+", "-", "*", "/" -> {
                    if (stack.size < 2) return "Error"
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
                else -> stack.add(token.toDoubleOrNull() ?: return "Error")
            }
        }

        val result = stack.firstOrNull() ?: return ""
        if (result % 1.0 == 0.0) result.toInt().toString() else result.toString()
    } catch (e: Exception) {
        "Error"
    }
}

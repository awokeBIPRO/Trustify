package com.trustify.app.ui.decoy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DecoyCalculatorApp(onBackToHome: () -> Unit) {
    BackHandler { onBackToHome() }

    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun formatResult(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            String.format("%.6f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun onKey(key: String) {
        when (key) {
            "AC" -> {
                display = "0"
                firstOperand = null
                operator = null
                resetNext = false
            }
            "⌫" -> {
                display = if (display.length > 1) display.dropLast(1) else "0"
            }
            "+", "-", "×", "÷" -> {
                firstOperand = display.toDoubleOrNull()
                operator = key
                resetNext = true
            }
            "=" -> {
                val a = firstOperand
                val b = display.toDoubleOrNull()
                val op = operator
                if (a != null && b != null && op != null) {
                    val res = when (op) {
                        "+" -> a + b
                        "-" -> a - b
                        "×" -> a * b
                        "÷" -> if (b != 0.0) a / b else Double.NaN
                        else -> b
                    }
                    display = if (res.isNaN()) "Error" else formatResult(res)
                    firstOperand = null
                    operator = null
                    resetNext = true
                }
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: return
                display = formatResult(v / 100.0)
            }
            "." -> {
                if (resetNext) {
                    display = "0."
                    resetNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                if (resetNext || display == "0" || display == "Error") {
                    display = key
                    resetNext = false
                } else if (display.length < 12) {
                    display += key
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackToHome) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text("Calculator", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (operator != null && firstOperand != null) {
            Text(
                text = "${formatResult(firstOperand!!)} $operator",
                color = Color(0xFF94A3B8),
                fontSize = 22.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(
            text = display,
            color = Color.White,
            fontSize = 56.sp,
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        val grid = listOf(
            listOf("AC", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            grid.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        val isTop = key in listOf("AC", "⌫", "%")
                        val bgColor = when {
                            key == "=" -> Color(0xFF0EA5E9)
                            isOp -> Color(0xFF1E3A5F)
                            isTop -> Color(0xFF283142)
                            else -> Color(0xFF171D28)
                        }
                        Box(
                            modifier = Modifier
                                .weight(if (key == "0") 2f else 1f)
                                .aspectRatio(if (key == "0") 2.15f else 1f)
                                .clip(CircleShape)
                                .background(bgColor)
                                .clickable { onKey(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = if (isOp) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

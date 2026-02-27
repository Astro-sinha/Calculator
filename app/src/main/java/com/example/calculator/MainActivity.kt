package com.example.calculator

import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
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

enum class ButtonType { NUMBER, OPERATOR, EQUALS, UTILITY, TOGGLE }

fun getButtonType(label: String): ButtonType = when (label) {
    "=" -> ButtonType.EQUALS
    "÷", "×", "−", "+" -> ButtonType.OPERATOR
    "C", "⌫" -> ButtonType.UTILITY
    "%", "±" -> ButtonType.TOGGLE
    else -> ButtonType.NUMBER
}

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun CalculatorApp() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }

    // Live result preview — computed while the user types, before pressing =
    val livePreview = remember(input, result) {
        if (result.isEmpty() && input.length > 1 &&
            input.last() !in listOf('+', '\u2212', '\u00D7', '\u00F7')
        ) {
            val r = calculate(input)
            if (r != "Error" && r != input) r else ""
        } else ""
    }

    // Display shimmer transition for the glass panel
    val displayShimmerTransition = rememberInfiniteTransition(label = "displayShimmer")
    val displayShimmerPos by displayShimmerTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "displayShimmerPos"
    )

    // Slowly breathing ambient glow
    val ambientTransition = rememberInfiniteTransition(label = "ambient")
    val ambientPulse by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0D))
    ) {
        // Blue ambient glow — top-left, drifts slowly
        Box(
            modifier = Modifier
                .offset(x = (-100 + ambientPulse * 30).dp, y = (40 + ambientPulse * 20).dp)
                .size(520.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1A4080).copy(alpha = 0.28f + ambientPulse * 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .blur(150.dp)
        )
        // Purple ambient glow — bottom-right, counter-drifts
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (90 - ambientPulse * 30).dp, y = (-60 - ambientPulse * 20).dp)
                .size(480.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF5A1E80).copy(alpha = 0.22f + (1f - ambientPulse) * 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .blur(130.dp)
        )
        // Warm gold glow — center-bottom, breathes in opposite phase to blue
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (20 + (1f - ambientPulse) * 30).dp)
                .size(380.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF9F0A).copy(alpha = 0.10f + ambientPulse * 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .blur(110.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Calculator",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = Color.White.copy(alpha = 0.30f)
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
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Liquid glass display panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f)
                            )
                        )
                    )
                    .border(
                        width = 0.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.30f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.01f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                // Slow diagonal shimmer sweep across the display
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.05f),
                                    Color.Transparent
                                ),
                                start = Offset(displayShimmerPos * 700f - 80f, 0f),
                                end   = Offset(displayShimmerPos * 700f + 80f, 300f)
                            )
                        )
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    // Subtle expression echo — shown while a result is active
                    AnimatedContent(
                        targetState = if (result.isNotEmpty()) input else "",
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                        label = "exprEchoAnim"
                    ) { expr ->
                        Text(
                            text = expr,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White.copy(alpha = if (expr.isNotEmpty()) 0.28f else 0f),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val displayInput = input.ifEmpty { "0" }
                    AnimatedContent(
                        targetState = displayInput,
                        transitionSpec = {
                            fadeIn(tween(80)) togetherWith fadeOut(tween(60))
                        },
                        label = "inputAnim"
                    ) { text ->
                        Text(
                            text = text,
                            fontSize = when {
                                text.length > 14 -> 36.sp
                                text.length > 10 -> 50.sp
                                text.length > 7  -> 62.sp
                                else             -> 72.sp
                            },
                            fontWeight = FontWeight.ExtraLight,
                            color = Color.White,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Live preview while typing, or the final result after =
                    val displaySecondary = if (result.isNotEmpty()) result else livePreview
                    AnimatedContent(
                        targetState = displaySecondary,
                        transitionSpec = {
                            (fadeIn(tween(250)) + slideInVertically { it / 3 }) togetherWith
                                (fadeOut(tween(150)) + slideOutVertically { -it / 3 })
                        },
                        label = "resultAnim"
                    ) { res ->
                        Text(
                            text = res,
                            fontSize = 30.sp,
                            color = when {
                                res == "Error"   -> Color(0xFFFF453A).copy(alpha = 0.85f)
                                res == result && res.isNotEmpty() -> Color(0xFFFF9F0A).copy(alpha = 0.85f)
                                res.isNotEmpty() -> Color(0xFFFF9F0A).copy(alpha = 0.42f)
                                else             -> Color.Transparent
                            },
                            fontWeight = if (res == result && res.isNotEmpty()) FontWeight.Light else FontWeight.ExtraLight,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Button grid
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
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    row.forEach { label ->
                        LiquidGlassButton(
                            label = label,
                            type = getButtonType(label),
                            onClick = {
                                when (label) {
                                    "=" -> {
                                        val res = calculate(input)
                                        if (input.isNotBlank() && res.isNotBlank() && res != "Error") {
                                            history.add("$input = $res")
                                        }
                                        result = res
                                    }
                                    "C"  -> { input = ""; result = "" }
                                    "⌫"  -> { if (input.isNotEmpty()) input = input.dropLast(1) }
                                    "%"  -> {
                                        input = try {
                                            if (input.isNotEmpty()) {
                                                (calculate(input).toDouble() / 100).toString()
                                            } else input
                                        } catch (_: Exception) { input }
                                    }
                                    "±"  -> {
                                        input = if (input.startsWith("-")) input.drop(1)
                                        else if (input.isNotEmpty()) "-$input" else input
                                    }
                                    else -> input += label
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun LiquidGlassButton(
    label: String,
    type: ButtonType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Liquid press: compresses inward with elastic overshoot on release
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "scale"
    )

    // Corner radius morphs like viscous liquid under pressure
    val cornerDp by animateFloatAsState(
        targetValue = if (isPressed) 17f else 26f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
        label = "corner"
    )

    // Specular top-left highlight brightens on touch
    val specularAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.22f else 0.07f,
        animationSpec = tween(if (isPressed) 55 else 280),
        label = "specular"
    )

    // White contact flash — instant on, slow fade off
    val pressFlash by animateFloatAsState(
        targetValue = if (isPressed) 0.11f else 0f,
        animationSpec = tween(if (isPressed) 30 else 200),
        label = "pressFlash"
    )

    // Continuous shimmer sweep (used only on amber buttons)
    val shimmerTransition = rememberInfiniteTransition(label = "shimmer_$label")
    val shimmerPos by shimmerTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerPos"
    )

    // Pulsing glow — only visible on EQUALS
    val equalsGlowTransition = rememberInfiniteTransition(label = "equalsGlow_$label")
    val equalsGlowAlpha by equalsGlowTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "equalsGlowAlpha"
    )

    val accentColor = when (type) {
        ButtonType.EQUALS, ButtonType.OPERATOR -> Color(0xFFFF9F0A)
        ButtonType.UTILITY -> Color(0xFF8E8E93)
        ButtonType.TOGGLE  -> Color(0xFF636366)
        ButtonType.NUMBER  -> Color(0xFFB8CCFF)  // cool blue-white tint
    }

    val bgAlpha = when (type) {
        ButtonType.EQUALS    -> if (isPressed) 0.50f else 0.28f
        ButtonType.OPERATOR  -> if (isPressed) 0.34f else 0.18f
        ButtonType.UTILITY   -> if (isPressed) 0.24f else 0.14f
        ButtonType.TOGGLE    -> if (isPressed) 0.22f else 0.12f
        ButtonType.NUMBER    -> if (isPressed) 0.16f else 0.08f
    }

    // Dynamic haptic — each button category fires a distinct pattern
    LaunchedEffect(isPressed) {
        if (isPressed) {
            when (type) {
                ButtonType.NUMBER ->
                    // Crisp keyboard tap
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)

                ButtonType.OPERATOR ->
                    // Slightly heavier virtual-key thud
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

                ButtonType.EQUALS ->
                    // Satisfying double-pulse confirm on API 30+
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    } else {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    }

                ButtonType.UTILITY ->
                    // Rejection bump (clear / backspace) on API 30+
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                    } else {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY_RELEASE)
                    }

                ButtonType.TOGGLE ->
                    // Soft clock-tick for ± and %
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(cornerDp.dp))
            // Frosted top-to-bottom shimmer — mimics iOS glass diffraction
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.11f),
                        Color.Transparent
                    )
                )
            )
            // Tinted glass base
            .background(accentColor.copy(alpha = bgAlpha))
            // Prismatic border — bright top-left corner, fades diagonally
            .border(
                width = 0.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.11f),
                        Color.White.copy(alpha = 0.02f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = RoundedCornerShape(cornerDp.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Equals pulsing radial glow — amber halo that breathes
        if (type == ButtonType.EQUALS) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF9F0A).copy(alpha = equalsGlowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Specular highlight — top-left glow intensifies on press like light refracting through glass
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = specularAlpha),
                            Color.Transparent,
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(100f, 100f)
                    )
                )
        )

        // Moving shimmer sweep — only on amber (operator / equals) buttons
        if (type == ButtonType.OPERATOR || type == ButtonType.EQUALS) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            start = Offset(shimmerPos * 320f - 60f, 0f),
                            end   = Offset(shimmerPos * 320f + 60f, 220f)
                        )
                    )
            )
        }

        // Instant white contact flash on press
        if (pressFlash > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = pressFlash))
            )
        }

        Text(
            text = label,
            fontSize = when {
                label == "⌫" || label.length > 1 -> 22.sp
                else -> 28.sp
            },
            fontWeight = when (type) {
                ButtonType.EQUALS   -> FontWeight.SemiBold
                ButtonType.OPERATOR -> FontWeight.Normal
                ButtonType.NUMBER   -> FontWeight.Light
                else                -> FontWeight.Normal
            },
            color = when (type) {
                ButtonType.EQUALS, ButtonType.OPERATOR -> Color(0xFFFF9F0A)
                ButtonType.UTILITY  -> Color(0xFFE0E0E5)
                ButtonType.TOGGLE   -> Color(0xFFCCCCD5)
                else                -> Color.White
            },
            textAlign = TextAlign.Center
        )
    }
}

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
fun calculate(expression: String): String {
    return try {
        if (expression.isBlank()) return ""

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

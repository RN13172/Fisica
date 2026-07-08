package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.material3.MaterialTheme

/**
 * Format raw text containing physics concepts and formulas into a beautifully styled
 * AnnotatedString with proper subscripts, superscripts, Greek letter symbols, math operators,
 * and high-contrast monospace formula callouts.
 */
@Composable
fun formatPhysicsFormulas(
    text: String,
    primaryColor: Color = MaterialTheme.colorScheme.primary
): AnnotatedString {
    // 1. Basic symbol and Greek alphabet replacements on the string level
    var processed = text
        .replace(" * ", " · ")
        .replace(" *", " ·")
        .replace("* ", "· ")
        .replace("*", "·")
        .replace(" / ", " ∕ ")
        .replace(" >= ", " ≥ ")
        .replace(" <= ", " ≤ ")
        .replace(" != ", " ≠ ")
        .replace(" approx ", " ≈ ")
        .replace(" -> ", " → ")
        .replace(" <- ", " ← ")

    val greekReplacements = mapOf(
        "\\bDelta\\b" to "Δ",
        "\\bdelta\\b" to "δ",
        "\\btheta\\b" to "θ",
        "\\bomega\\b" to "ω",
        "\\blambda\\b" to "λ",
        "\\balpha\\b" to "α",
        "\\bbeta\\b" to "β",
        "\\bgamma\\b" to "γ",
        "\\bphi\\b" to "φ",
        "\\bpsi\\b" to "ψ",
        "\\bpi\\b" to "π",
        "\\bmu\\b" to "μ",
        "\\btau\\b" to "τ"
    )
    for ((regexStr, replacement) in greekReplacements) {
        processed = processed.replace(Regex(regexStr), replacement)
    }

    // 2. Multi-pass state machine scanner to build formatted annotated string
    return buildAnnotatedString {
        var i = 0
        val n = processed.length
        var inBackticks = false

        while (i < n) {
            val c = processed[i]

            when {
                c == '`' -> {
                    inBackticks = !inBackticks
                    i++ // skip backtick character
                }
                c == '_' && i + 1 < n -> {
                    i++ // skip underscore
                    val start = i
                    while (i < n && (processed[i].isLetterOrDigit() || processed[i] in listOf('+', '-', '='))) {
                        i++
                    }
                    val subText = processed.substring(start, i)
                    if (subText.isNotEmpty()) {
                        withStyle(
                            SpanStyle(
                                baselineShift = BaselineShift.Subscript,
                                fontSize = 0.78.em,
                                fontWeight = FontWeight.Bold,
                                color = if (inBackticks) primaryColor else Color.Unspecified
                            )
                        ) {
                            append(subText)
                        }
                    }
                }
                c == '^' && i + 1 < n -> {
                    i++ // skip caret
                    val start = i
                    while (i < n && (processed[i].isLetterOrDigit() || processed[i] in listOf('+', '-', '='))) {
                        i++
                    }
                    val superText = processed.substring(start, i)
                    if (superText.isNotEmpty()) {
                        withStyle(
                            SpanStyle(
                                baselineShift = BaselineShift.Superscript,
                                fontSize = 0.78.em,
                                fontWeight = FontWeight.Bold,
                                color = if (inBackticks) primaryColor else Color.Unspecified
                            )
                        ) {
                            append(superText)
                        }
                    }
                }
                else -> {
                    if (inBackticks) {
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        ) {
                            append(c.toString())
                        }
                    } else {
                        append(c.toString())
                    }
                    i++
                }
            }
        }
    }
}

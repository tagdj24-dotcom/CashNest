package com.example.util

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class CalcOperator(val symbol: String) {
  ADD("+"),
  SUBTRACT("-"),
  MULTIPLY("×"),
  DIVIDE("÷"),
}

data class CalculatorState(
  val firstOperandRaw: String = "",
  val operator: CalcOperator? = null,
  val secondOperandRaw: String = "",
  val secondIsPercent: Boolean = false,
  val firstIsPercent: Boolean = false,
  val justEvaluated: Boolean = false,
  val evaluatedExpression: String = "",
  val evaluatedResult: BigDecimal? = null,
  val errorMessage: String? = null,
) {
  val topExpression: String
    get() {
      if (errorMessage != null) return evaluatedExpression
      if (justEvaluated) return evaluatedExpression
      if (firstOperandRaw.isEmpty()) return ""
      val firstDisplay = formatInputToken(firstOperandRaw) + if (firstIsPercent) "%" else ""
      val op = operator ?: return firstDisplay
      if (secondOperandRaw.isEmpty()) return "$firstDisplay ${op.symbol}"
      val secondDisplay = formatInputToken(secondOperandRaw) + if (secondIsPercent) "%" else ""
      return "$firstDisplay ${op.symbol} $secondDisplay"
    }

  val mainDisplay: String
    get() {
      if (errorMessage != null) return errorMessage
      if (justEvaluated && evaluatedResult != null) {
        return CalculatorEngine.formatResult(evaluatedResult)
      }
      if (firstOperandRaw.isEmpty()) return "0"

      val op = operator
      if (op == null) {
        if (firstIsPercent) {
          val pct = CalculatorEngine.parseDecimal(firstOperandRaw)?.divide(BigDecimal(100), MathContext.DECIMAL64)
          return if (pct != null) CalculatorEngine.formatResult(pct) else "0"
        }
        return formatInputToken(firstOperandRaw)
      }

      if (secondOperandRaw.isEmpty()) {
        val firstVal = CalculatorEngine.effectiveFirstValue(firstOperandRaw, firstIsPercent)
        return if (firstVal != null) CalculatorEngine.formatResult(firstVal) else formatInputToken(firstOperandRaw)
      }

      val liveResult =
        CalculatorEngine.evaluate(
          firstRaw = firstOperandRaw,
          firstPercent = firstIsPercent,
          operator = op,
          secondRaw = secondOperandRaw,
          secondPercent = secondIsPercent,
        )
      return if (liveResult != null) {
        CalculatorEngine.formatResult(liveResult)
      } else {
        "০ দিয়ে ভাগ হয় না"
      }
    }

  private fun formatInputToken(raw: String): String {
    if (raw.isEmpty()) return "0"
    val negative = raw.startsWith("-")
    val unsigned = if (negative) raw.substring(1) else raw
    val parts = unsigned.split(".", limit = 2)
    val intPart = parts[0].ifEmpty { "0" }
    val groupedInt =
      try {
        val bd = BigDecimal(intPart)
        DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).format(bd)
      } catch (_: NumberFormatException) {
        intPart
      }
    val prefix = if (negative) "-" else ""
    return if (parts.size == 2) {
      "$prefix$groupedInt.${parts[1]}"
    } else {
      "$prefix$groupedInt"
    }
  }
}

object CalculatorEngine {
  private val CALC_CONTEXT = MathContext(16, RoundingMode.HALF_UP)
  private val HUNDRED = BigDecimal("100")

  fun onDigit(state: CalculatorState, digit: String): CalculatorState {
    if (state.errorMessage != null || state.justEvaluated) {
      val initial =
        when (digit) {
          "." -> "0."
          "00", "0" -> "0"
          else -> digit
        }
      return CalculatorState(firstOperandRaw = initial)
    }

    if (state.operator == null) {
      if (state.firstIsPercent) return state
      val updated = appendDigit(state.firstOperandRaw, digit) ?: return state
      return state.copy(firstOperandRaw = updated)
    } else {
      if (state.secondIsPercent) return state
      val updated = appendDigit(state.secondOperandRaw, digit) ?: return state
      return state.copy(secondOperandRaw = updated)
    }
  }

  fun onOperator(state: CalculatorState, op: CalcOperator): CalculatorState {
    if (state.errorMessage != null) return state

    if (state.justEvaluated && state.evaluatedResult != null) {
      val carriedRaw = toPlainRaw(state.evaluatedResult)
      return CalculatorState(
        firstOperandRaw = carriedRaw,
        operator = op,
      )
    }

    // Do not allow operator on completely empty expression
    if (state.firstOperandRaw.isEmpty()) return state

    // Do not allow wrong input like ++ or +- (already waiting for second operand)
    if (state.operator != null && state.secondOperandRaw.isEmpty()) return state

    // If first operand ends with just a lone decimal point like "12.", normalize to "12"
    if (state.operator == null) {
      val normalizedFirst = normalizeTrailingDot(state.firstOperandRaw)
      return state.copy(firstOperandRaw = normalizedFirst, operator = op)
    }

    // Chain operation: compute current pair first, then continue with new operator
    val intermediate =
      evaluate(
        firstRaw = state.firstOperandRaw,
        firstPercent = state.firstIsPercent,
        operator = state.operator,
        secondRaw = state.secondOperandRaw,
        secondPercent = state.secondIsPercent,
      )
        ?: return state.copy(
          evaluatedExpression = state.topExpression,
          errorMessage = "০ দিয়ে ভাগ হয় না",
        )

    return CalculatorState(
      firstOperandRaw = toPlainRaw(intermediate),
      operator = op,
    )
  }

  fun onPercent(state: CalculatorState): CalculatorState {
    if (state.errorMessage != null) return state

    if (state.justEvaluated && state.evaluatedResult != null) {
      val pct = state.evaluatedResult.divide(HUNDRED, CALC_CONTEXT)
      return CalculatorState(
        firstOperandRaw = toPlainRaw(pct),
        justEvaluated = true,
        evaluatedExpression = "${formatResult(state.evaluatedResult)}%",
        evaluatedResult = pct,
      )
    }

    if (state.operator == null) {
      if (state.firstOperandRaw.isEmpty() || state.firstIsPercent) return state
      return state.copy(
        firstOperandRaw = normalizeTrailingDot(state.firstOperandRaw),
        firstIsPercent = true,
      )
    }

    if (state.secondOperandRaw.isEmpty() || state.secondIsPercent) return state
    return state.copy(
      secondOperandRaw = normalizeTrailingDot(state.secondOperandRaw),
      secondIsPercent = true,
    )
  }

  fun onEquals(state: CalculatorState): CalculatorState {
    if (state.errorMessage != null) return state
    if (state.justEvaluated) return state

    val op = state.operator
    if (op == null) {
      // If user applied % to first operand (e.g. 50%), allow = to finalize; otherwise ignore empty =
      if (state.firstOperandRaw.isNotEmpty() && state.firstIsPercent) {
        val result = effectiveFirstValue(state.firstOperandRaw, true) ?: return state
        return CalculatorState(
          firstOperandRaw = toPlainRaw(result),
          justEvaluated = true,
          evaluatedExpression = state.topExpression,
          evaluatedResult = result,
        )
      }
      return state
    }

    // Ignore incomplete expression like "500 + ="
    if (state.secondOperandRaw.isEmpty()) return state

    val expr = state.topExpression
    val result =
      evaluate(
        firstRaw = state.firstOperandRaw,
        firstPercent = state.firstIsPercent,
        operator = op,
        secondRaw = state.secondOperandRaw,
        secondPercent = state.secondIsPercent,
      )
        ?: return CalculatorState(
          evaluatedExpression = expr,
          errorMessage = "০ দিয়ে ভাগ হয় না",
        )

    return CalculatorState(
      firstOperandRaw = toPlainRaw(result),
      justEvaluated = true,
      evaluatedExpression = expr,
      evaluatedResult = result,
    )
  }

  fun onBackspace(state: CalculatorState): CalculatorState {
    if (state.errorMessage != null) return CalculatorState()
    if (state.justEvaluated) {
      val resultRaw = state.evaluatedResult?.let { toPlainRaw(it) } ?: ""
      val trimmed = if (resultRaw.length <= 1) "" else resultRaw.dropLast(1)
      return CalculatorState(firstOperandRaw = trimmed)
    }

    if (state.secondIsPercent) {
      return state.copy(secondIsPercent = false)
    }
    if (state.secondOperandRaw.isNotEmpty()) {
      return state.copy(secondOperandRaw = state.secondOperandRaw.dropLast(1))
    }
    if (state.operator != null) {
      return state.copy(operator = null)
    }
    if (state.firstIsPercent) {
      return state.copy(firstIsPercent = false)
    }
    if (state.firstOperandRaw.isNotEmpty()) {
      return state.copy(firstOperandRaw = state.firstOperandRaw.dropLast(1))
    }
    return state
  }

  fun onClear(): CalculatorState = CalculatorState()

  internal fun parseDecimal(raw: String): BigDecimal? {
    if (raw.isEmpty() || raw == "." || raw == "-") return null
    val normalized = normalizeTrailingDot(raw)
    return try {
      BigDecimal(normalized)
    } catch (_: NumberFormatException) {
      null
    }
  }

  internal fun effectiveFirstValue(firstRaw: String, firstPercent: Boolean): BigDecimal? {
    val base = parseDecimal(firstRaw) ?: return null
    return if (firstPercent) base.divide(HUNDRED, CALC_CONTEXT) else base
  }

  internal fun evaluate(
    firstRaw: String,
    firstPercent: Boolean,
    operator: CalcOperator,
    secondRaw: String,
    secondPercent: Boolean,
  ): BigDecimal? {
    val a = effectiveFirstValue(firstRaw, firstPercent) ?: return null
    val rawB = parseDecimal(secondRaw) ?: return null

    val b =
      if (secondPercent) {
        when (operator) {
          CalcOperator.ADD,
          CalcOperator.SUBTRACT, -> a.multiply(rawB, CALC_CONTEXT).divide(HUNDRED, CALC_CONTEXT)
          CalcOperator.MULTIPLY,
          CalcOperator.DIVIDE, -> rawB.divide(HUNDRED, CALC_CONTEXT)
        }
      } else {
        rawB
      }

    return when (operator) {
      CalcOperator.ADD -> a.add(b, CALC_CONTEXT)
      CalcOperator.SUBTRACT -> a.subtract(b, CALC_CONTEXT)
      CalcOperator.MULTIPLY -> a.multiply(b, CALC_CONTEXT)
      CalcOperator.DIVIDE -> {
        if (b.compareTo(BigDecimal.ZERO) == 0) null
        else a.divide(b, 6, RoundingMode.HALF_UP)
      }
    }
  }

  fun formatResult(value: BigDecimal): String {
    val rounded = value.setScale(2, RoundingMode.HALF_UP)
    val stripped = rounded.stripTrailingZeros()
    val symbols = DecimalFormatSymbols(Locale.US)
    return if (stripped.scale() <= 0) {
      DecimalFormat("#,##0", symbols).format(rounded)
    } else {
      DecimalFormat("#,##0.00", symbols).format(rounded)
    }
  }

  private fun appendDigit(current: String, digit: String): String? {
    if (current.length >= 15) return null
    return when (digit) {
      "." -> {
        if (current.contains(".")) null
        else if (current.isEmpty()) "0." else "$current."
      }
      "00" -> {
        if (current.isEmpty() || current == "0") "0" else "${current}00"
      }
      "0" -> {
        if (current == "0") "0" else "${current}0"
      }
      else -> {
        if (current == "0") digit else "$current$digit"
      }
    }
  }

  private fun normalizeTrailingDot(raw: String): String {
    return if (raw.endsWith(".")) raw.dropLast(1).ifEmpty { "0" } else raw
  }

  private fun toPlainRaw(value: BigDecimal): String {
    val rounded = value.setScale(6, RoundingMode.HALF_UP).stripTrailingZeros()
    return if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
  }
}

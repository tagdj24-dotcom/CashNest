package com.example

import com.example.util.CalcOperator
import com.example.util.CalculatorEngine
import com.example.util.CalculatorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `decimal calculation avoids floating point drift and formats money accurately`() {
    var s = CalculatorState()
    listOf("0", ".", "1").forEach { s = CalculatorEngine.onDigit(s, it) }
    s = CalculatorEngine.onOperator(s, CalcOperator.ADD)
    listOf("0", ".", "2").forEach { s = CalculatorEngine.onDigit(s, it) }
    assertEquals("0.30", s.mainDisplay)

    s = CalculatorEngine.onEquals(s)
    assertEquals("0.30", s.mainDisplay)

    var s2 = CalculatorState()
    listOf("1", "0", "0").forEach { s2 = CalculatorEngine.onDigit(s2, it) }
    s2 = CalculatorEngine.onOperator(s2, CalcOperator.ADD)
    listOf("2", "5", ".", "5").forEach { s2 = CalculatorEngine.onDigit(s2, it) }
    s2 = CalculatorEngine.onEquals(s2)
    assertEquals("125.50", s2.mainDisplay)
  }

  @Test
  fun `live calculation displays expression on top and live result below`() {
    var s = CalculatorState()
    listOf("5", "0", "0").forEach { s = CalculatorEngine.onDigit(s, it) }
    s = CalculatorEngine.onOperator(s, CalcOperator.ADD)
    listOf("2", "0", "0").forEach { s = CalculatorEngine.onDigit(s, it) }

    assertEquals("500 + 200", s.topExpression)
    assertEquals("700", s.mainDisplay)

    s = CalculatorEngine.onEquals(s)
    assertEquals("500 + 200", s.topExpression)
    assertEquals("700", s.mainDisplay)
  }

  @Test
  fun `wrong inputs like double operator double dot and empty equals do nothing`() {
    var s = CalculatorState()
    // Empty = does nothing
    assertEquals(s, CalculatorEngine.onEquals(s))
    // Leading operator on empty does nothing
    assertEquals(s, CalculatorEngine.onOperator(s, CalcOperator.ADD))

    // Double dot ignored
    s = CalculatorEngine.onDigit(s, "5")
    s = CalculatorEngine.onDigit(s, ".")
    val withSecondDot = CalculatorEngine.onDigit(s, ".")
    assertEquals("5.", withSecondDot.firstOperandRaw)

    // Double operator ignored
    s = CalculatorEngine.onOperator(s, CalcOperator.ADD)
    val withSecondOp = CalculatorEngine.onOperator(s, CalcOperator.ADD)
    assertEquals(s, withSecondOp)

    // Incomplete equals (5 + =) does nothing
    assertEquals(s, CalculatorEngine.onEquals(s))
  }

  @Test
  fun `after equals number starts fresh and operator continues with result`() {
    var s = CalculatorState()
    listOf("5", "0", "0").forEach { s = CalculatorEngine.onDigit(s, it) }
    s = CalculatorEngine.onOperator(s, CalcOperator.ADD)
    listOf("2", "0", "0").forEach { s = CalculatorEngine.onDigit(s, it) }
    s = CalculatorEngine.onEquals(s)
    assertEquals("700", s.mainDisplay)

    // Pressing number starts new calculation
    val fresh = CalculatorEngine.onDigit(s, "4")
    assertEquals("4", fresh.topExpression)
    assertEquals("4", fresh.mainDisplay)
    assertNull(fresh.operator)

    // Pressing operator continues with 700
    var continued = CalculatorEngine.onOperator(s, CalcOperator.SUBTRACT)
    listOf("1", "5", "0").forEach { continued = CalculatorEngine.onDigit(continued, it) }
    continued = CalculatorEngine.onEquals(continued)
    assertEquals("550", continued.mainDisplay)
  }

  @Test
  fun `percent and backspace and divide by zero work safely`() {
    var s = CalculatorState()
    listOf("1", "0", "0", "0").forEach { s = CalculatorEngine.onDigit(s, it) }
    s = CalculatorEngine.onOperator(s, CalcOperator.ADD)
    listOf("1", "0").forEach { s = CalculatorEngine.onDigit(s, it) }
    s = CalculatorEngine.onPercent(s)
    s = CalculatorEngine.onEquals(s)
    assertEquals("1,100", s.mainDisplay)

    // Divide by zero handled gracefully
    var d = CalculatorState()
    d = CalculatorEngine.onDigit(d, "5")
    d = CalculatorEngine.onOperator(d, CalcOperator.DIVIDE)
    d = CalculatorEngine.onDigit(d, "0")
    d = CalculatorEngine.onEquals(d)
    assertEquals("০ দিয়ে ভাগ হয় না", d.mainDisplay)

    // Backspace & clear
    var b = CalculatorState()
    listOf("1", "2", "3").forEach { b = CalculatorEngine.onDigit(b, it) }
    b = CalculatorEngine.onBackspace(b)
    assertEquals("12", b.mainDisplay)
    b = CalculatorEngine.onClear()
    assertEquals("0", b.mainDisplay)
    assertEquals("", b.topExpression)
  }
}

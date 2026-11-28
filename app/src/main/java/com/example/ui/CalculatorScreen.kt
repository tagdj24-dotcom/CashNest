package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.LightGreenCard
import com.example.ui.theme.PureWhite
import com.example.util.CalcOperator
import com.example.util.CalculatorEngine
import com.example.util.CalculatorState

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
  var calcState by remember { mutableStateOf(CalculatorState()) }
  val haptics = LocalHapticFeedback.current

  val expressionText = calcState.topExpression
  val resultText = calcState.mainDisplay
  val hasError = calcState.errorMessage != null

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 520.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Display screen: LIGHT GREEN background, small live calculation on top, BIG BLACK result below
      Card(
        modifier = Modifier.fillMaxWidth().weight(1f),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreenCard),
        border = BorderStroke(1.5.dp, LightGreenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
          verticalArrangement = Arrangement.Bottom,
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = expressionText.ifEmpty { "সহজ হিসাব" },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = EmeraldDeep,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("calculator_expression"),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = resultText,
            fontSize =
              when {
                resultText.length > 14 -> 28.sp
                resultText.length > 10 -> 36.sp
                else -> 46.sp
              },
            lineHeight = 52.sp,
            fontWeight = FontWeight.Bold,
            color = if (hasError) ExpenseRed else Color.Black,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("calculator_display"),
          )
        }
      }

      // Big, smooth, haptic-enabled rounded keypad
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CalcRow(
          keys = listOf("C", "⌫", "%", "÷"),
          onKeyPress = { key ->
            val next =
              when (key) {
                "C" -> CalculatorEngine.onClear()
                "⌫" -> CalculatorEngine.onBackspace(calcState)
                "%" -> CalculatorEngine.onPercent(calcState)
                "÷" -> CalculatorEngine.onOperator(calcState, CalcOperator.DIVIDE)
                else -> calcState
              }
            if (next != calcState || key == "C") {
              haptics.performHapticFeedback(
                if (key == "C") HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
              )
              calcState = next
            }
          },
        )
        CalcRow(
          keys = listOf("7", "8", "9", "×"),
          onKeyPress = { key ->
            val next =
              if (key == "×") CalculatorEngine.onOperator(calcState, CalcOperator.MULTIPLY)
              else CalculatorEngine.onDigit(calcState, key)
            if (next != calcState) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              calcState = next
            }
          },
        )
        CalcRow(
          keys = listOf("4", "5", "6", "-"),
          onKeyPress = { key ->
            val next =
              if (key == "-") CalculatorEngine.onOperator(calcState, CalcOperator.SUBTRACT)
              else CalculatorEngine.onDigit(calcState, key)
            if (next != calcState) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              calcState = next
            }
          },
        )
        CalcRow(
          keys = listOf("1", "2", "3", "+"),
          onKeyPress = { key ->
            val next =
              if (key == "+") CalculatorEngine.onOperator(calcState, CalcOperator.ADD)
              else CalculatorEngine.onDigit(calcState, key)
            if (next != calcState) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              calcState = next
            }
          },
        )
        CalcRow(
          keys = listOf("00", "0", ".", "="),
          onKeyPress = { key ->
            val next =
              if (key == "=") CalculatorEngine.onEquals(calcState)
              else CalculatorEngine.onDigit(calcState, key)
            if (next != calcState) {
              haptics.performHapticFeedback(
                if (key == "=") HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
              )
              calcState = next
            }
          },
        )
      }
    }
  }
}

@Composable
private fun CalcRow(
  keys: List<String>,
  onKeyPress: (String) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    keys.forEach { key ->
      CalcKeyButton(
        key = key,
        onClick = { onKeyPress(key) },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun CalcKeyButton(
  key: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "calc_key_scale",
    )

  val isEquals = key == "="
  val isClear = key == "C"
  val isOp = key in listOf("÷", "×", "-", "+", "%", "⌫")

  val bgColor: Color
  val textColor: Color
  val border: BorderStroke?

  when {
    isEquals -> {
      bgColor = EmeraldPrimary
      textColor = PureWhite
      border = null
    }
    isClear -> {
      bgColor = ExpenseRed
      textColor = PureWhite
      border = null
    }
    isOp -> {
      bgColor = LightGreenCard
      textColor = EmeraldDeep
      border = BorderStroke(1.dp, LightGreenBorder)
    }
    else -> {
      bgColor = PureWhite
      textColor = Color.Black
      border = BorderStroke(1.dp, LightGreenBorder)
    }
  }

  Button(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(18.dp),
    colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = textColor),
    border = border,
    contentPadding = PaddingValues(0.dp),
    elevation =
      ButtonDefaults.buttonElevation(
        defaultElevation = if (isEquals || isClear) 2.dp else 1.dp,
        pressedElevation = 0.dp,
      ),
    modifier =
      modifier
        .height(64.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .testTag("calc_key_$key"),
  ) {
    Text(
      text = key,
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      color = textColor,
    )
  }
}

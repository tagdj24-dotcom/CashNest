package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CashNestLightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = EmeraldBright,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceVariantMint,
    onSecondaryContainer = TextPrimary,
    background = SoftMintSurface,
    onBackground = Color.Black,
    surface = PureWhite,
    onSurface = Color.Black,
    surfaceVariant = SurfaceVariantMint,
    onSurfaceVariant = TextSecondary,
    outline = EmeraldSoftBorder,
    error = ExpenseRed,
    onError = PureWhite,
    errorContainer = ExpenseRedBg,
    onErrorContainer = ExpenseRed,
  )

val CashNestShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun CashNestTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = CashNestLightColorScheme,
    typography = Typography,
    shapes = CashNestShapes,
    content = content,
  )
}

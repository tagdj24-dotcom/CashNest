package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.LightGreenCard
import com.example.ui.theme.PureWhite
import com.example.util.formatTaka
import com.example.util.formatTimeOnly

@Composable
fun HomeScreen(
  uiState: HomeUiState,
  onAddTransaction: (name: String, amount: Double, isIncome: Boolean) -> Unit,
  onDeleteTransaction: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var nameInput by rememberSaveable { mutableStateOf("") }
  var amountInput by rememberSaveable { mutableStateOf("") }
  var errorText by rememberSaveable { mutableStateOf<String?>(null) }

  fun submitTransaction(isIncome: Boolean) {
    val cleanName = nameInput.trim()
    val parsedAmount = amountInput.trim().toDoubleOrNull()
    when {
      cleanName.isEmpty() -> errorText = "অনুগ্রহ করে নাম বা বিবরণ লিখুন"
      parsedAmount == null || parsedAmount <= 0.0 ->
        errorText = "সঠিক টাকার পরিমাণ লিখুন"
      else -> {
        onAddTransaction(cleanName, parsedAmount, isIncome)
        nameInput = ""
        amountInput = ""
        errorText = null
      }
    }
  }

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LazyColumn(
      modifier = Modifier.weight(1f).widthIn(max = 600.dp).fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Top big dark green rounded box: Total Balance in big white text
      item { TotalBalanceCard(totalBalance = uiState.totalBalance) }

      // 2. Below that 2 light green boxes side by side: Today's Income, Today's Expense
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          LightGreenSummaryCard(
            title = "আজকের আয়",
            amount = uiState.todayIncome,
            isIncome = true,
            modifier = Modifier.weight(1f).testTag("today_income_card"),
          )
          LightGreenSummaryCard(
            title = "আজকের খরচ",
            amount = uiState.todayExpense,
            isIncome = false,
            modifier = Modifier.weight(1f).testTag("today_expense_card"),
          )
        }
      }

      // 3. Add New Transaction Box: Name, Amount, 2 buttons: Income (+) green, Expense (-) red
      item {
        AddTransactionCard(
          nameInput = nameInput,
          onNameChange = {
            nameInput = it
            errorText = null
          },
          amountInput = amountInput,
          onAmountChange = {
            amountInput = it
            errorText = null
          },
          errorText = errorText,
          onAddIncome = { submitTransaction(true) },
          onAddExpense = { submitTransaction(false) },
        )
      }

      // 4. Today's Transaction List below with delete option
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "আজকের লেনদেন",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Surface(
            color = LightGreenCard,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, LightGreenBorder),
          ) {
            Text(
              text = "${uiState.todayTransactions.size} টি",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldDeep,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      if (uiState.todayTransactions.isEmpty()) {
        item { EmptyTransactionsCard() }
      } else {
        items(items = uiState.todayTransactions, key = { it.id }) { transaction ->
          TransactionRowCard(
            transaction = transaction,
            onDelete = { onDeleteTransaction(transaction.id) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(4.dp)) }
    }

    // 5. Small AD banner at the very bottom
    SmallAdBanner(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth())
  }
}

@Composable
private fun TotalBalanceCard(totalBalance: Double) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .testTag("home_total_balance")
        .clip(RoundedCornerShape(24.dp))
        .background(
          brush =
            Brush.linearGradient(
              colors = listOf(EmeraldPrimary, EmeraldDeep),
            )
        )
        .drawBehind {
          drawCircle(
            color = Color.White.copy(alpha = 0.09f),
            radius = size.height * 0.85f,
            center = Offset(size.width * 0.92f, size.height * 0.15f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = size.height * 0.55f,
            center = Offset(size.width * 0.10f, size.height * 0.95f),
          )
        }
        .padding(22.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = PureWhite.copy(alpha = 0.20f),
            shape = CircleShape,
            modifier = Modifier.size(36.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = "মোট টাকা",
                tint = PureWhite,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Text(
            text = "মোট টাকা",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite.copy(alpha = 0.95f),
          )
        }

        Surface(
          color = PureWhite.copy(alpha = 0.18f),
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = "অফলাইন",
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = formatTaka(totalBalance),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        color = PureWhite,
      )
      Text(
        text = "CashNest • আপনার সহজ হিসাব খাতা",
        style = MaterialTheme.typography.bodyMedium,
        color = PureWhite.copy(alpha = 0.86f),
      )
    }
  }
}

@Composable
private fun LightGreenSummaryCard(
  title: String,
  amount: Double,
  isIncome: Boolean,
  modifier: Modifier = Modifier,
) {
  val amountColor = if (isIncome) IncomeGreen else ExpenseRed
  val badgeBg = if (isIncome) PureWhite else ExpenseRedBg
  val icon = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward

  Card(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = LightGreenCard),
    border = BorderStroke(1.dp, LightGreenBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          color = badgeBg,
          shape = CircleShape,
          modifier = Modifier.size(30.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = title,
              tint = amountColor,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = EmeraldDeep,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = formatTaka(amount),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = amountColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AddTransactionCard(
  nameInput: String,
  onNameChange: (String) -> Unit,
  amountInput: String,
  onAmountChange: (String) -> Unit,
  errorText: String?,
  onAddIncome: () -> Unit,
  onAddExpense: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, LightGreenBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "নতুন হিসাব যোগ করুন",
        style = MaterialTheme.typography.titleMedium,
        color = EmeraldDeep,
      )

      OutlinedTextField(
        value = nameInput,
        onValueChange = onNameChange,
        label = { Text("নাম / বিবরণ") },
        placeholder = { Text("যেমন: ধান বিক্রি, বাজার, চা") },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
          ),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = LightGreenBorder,
            focusedLabelColor = EmeraldDeep,
            unfocusedLabelColor = EmeraldDeep,
            cursorColor = EmeraldPrimary,
          ),
        modifier = Modifier.fillMaxWidth().testTag("transaction_name_input"),
      )

      OutlinedTextField(
        value = amountInput,
        onValueChange = { value ->
          if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            onAmountChange(value)
          }
        },
        label = { Text("টাকার পরিমাণ") },
        placeholder = { Text("যেমন: 500") },
        prefix = { Text("৳ ", fontWeight = FontWeight.Bold, color = EmeraldPrimary) },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done,
          ),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = LightGreenBorder,
            focusedLabelColor = EmeraldDeep,
            unfocusedLabelColor = EmeraldDeep,
            cursorColor = EmeraldPrimary,
          ),
        modifier = Modifier.fillMaxWidth().testTag("transaction_amount_input"),
      )

      if (errorText != null) {
        Text(
          text = errorText,
          style = MaterialTheme.typography.bodyMedium,
          color = ExpenseRed,
        )
      }

      // 2 big rounded buttons: Income (+) green, Expense (-) red
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onAddIncome,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = EmeraldPrimary,
              contentColor = PureWhite,
            ),
          modifier = Modifier.weight(1f).height(52.dp).testTag("add_income_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "আয় (+)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        Button(
          onClick = onAddExpense,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ExpenseRed,
              contentColor = PureWhite,
            ),
          modifier = Modifier.weight(1f).height(52.dp).testTag("add_expense_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "খরচ (-)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun TransactionRowCard(
  transaction: TransactionEntity,
  onDelete: () -> Unit,
) {
  val accentColor = if (transaction.isIncome) IncomeGreen else ExpenseRed
  val badgeBg = if (transaction.isIncome) IncomeGreenBg else ExpenseRedBg
  val sign = if (transaction.isIncome) "+ " else "- "

  Card(
    modifier = Modifier.fillMaxWidth().testTag("transaction_item_${transaction.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, LightGreenBorder.copy(alpha = 0.8f)),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = badgeBg,
        shape = CircleShape,
        modifier = Modifier.size(42.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector =
              if (transaction.isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
            contentDescription = if (transaction.isIncome) "আয়" else "খরচ",
            tint = accentColor,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = transaction.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = formatTimeOnly(transaction.timestampMillis),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = "$sign${formatTaka(transaction.amount)}",
        style = MaterialTheme.typography.titleMedium,
        color = accentColor,
        fontWeight = FontWeight.Bold,
      )

      IconButton(
        onClick = onDelete,
        modifier = Modifier.size(48.dp).testTag("delete_transaction_${transaction.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "হিসাব মুছুন",
          tint = ExpenseRed,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun EmptyTransactionsCard() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = LightGreenCard.copy(alpha = 0.55f)),
    border = BorderStroke(1.dp, LightGreenBorder),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        color = PureWhite,
        shape = CircleShape,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.ReceiptLong,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }
      Text(
        text = "আজ এখনো কোনো হিসাব নেই",
        style = MaterialTheme.typography.titleMedium,
        color = EmeraldDeep,
      )
      Text(
        text = "উপরে নাম ও টাকা লিখে আয় (+) বা খরচ (-) চাপুন।",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SmallAdBanner(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.height(48.dp).testTag("home_ad_banner"),
    color = LightGreenCard,
    border = BorderStroke(1.dp, LightGreenBorder),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color = EmeraldPrimary,
        shape = RoundedCornerShape(6.dp),
      ) {
        Text(
          text = "বিজ্ঞাপন",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = PureWhite,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
      }
      Text(
        text = "CashNest • ইন্টারনেট ছাড়াই সহজ ও নিরাপদ হিসাব",
        style = MaterialTheme.typography.bodyMedium,
        color = EmeraldDeep,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

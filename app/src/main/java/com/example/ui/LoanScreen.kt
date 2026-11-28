package com.example.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LoanEntity
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.LightGreenCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import com.example.util.formatDateOnly
import com.example.util.formatDateTime
import com.example.util.formatPlainAmount
import com.example.util.formatTaka
import com.example.util.formatTimeOnly
import java.util.Calendar

@Composable
fun LoanScreen(
  loans: List<LoanEntity>,
  hasNotificationPermission: Boolean,
  canScheduleExactAlarms: Boolean,
  onRequestNotificationPermission: () -> Unit,
  onRequestExactAlarmPermission: () -> Unit,
  onAddLoan: (personName: String, amount: Double, reminderAtMillis: Long) -> Unit,
  onChangeLoanTime: (LoanEntity, Long) -> Unit,
  onMoneyReceivedDelete: (LoanEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  val defaultCal = remember {
    Calendar.getInstance().apply {
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, 9)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
  }

  var personName by rememberSaveable { mutableStateOf("") }
  var amountInput by rememberSaveable { mutableStateOf("") }
  var selectedYear by rememberSaveable { mutableIntStateOf(defaultCal.get(Calendar.YEAR)) }
  var selectedMonth by rememberSaveable { mutableIntStateOf(defaultCal.get(Calendar.MONTH)) }
  var selectedDay by rememberSaveable { mutableIntStateOf(defaultCal.get(Calendar.DAY_OF_MONTH)) }
  var selectedHour by rememberSaveable { mutableIntStateOf(defaultCal.get(Calendar.HOUR_OF_DAY)) }
  var selectedMinute by rememberSaveable { mutableIntStateOf(defaultCal.get(Calendar.MINUTE)) }
  var errorText by rememberSaveable { mutableStateOf<String?>(null) }

  val selectedMillis =
    remember(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute) {
      Calendar.getInstance()
        .apply {
          set(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute, 0)
          set(Calendar.MILLISECOND, 0)
        }
        .timeInMillis
    }

  val totalLoanAmount = remember(loans) { loans.sumOf { it.amount } }

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top dark green summary card
      item {
        LoanHeaderCard(
          activeLoanCount = loans.size,
          totalReceivable = totalLoanAmount,
        )
      }

      if (!hasNotificationPermission) {
        item {
          PermissionNoticeCard(
            title = "নোটিফিকেশন চালু করুন",
            description = "টাকা ফেরত নেওয়ার সময় মনে করিয়ে দিতে নোটিফিকেশন অনুমতি দিন।",
            buttonLabel = "চালু করুন",
            onClick = onRequestNotificationPermission,
          )
        }
      } else if (!canScheduleExactAlarms) {
        item {
          PermissionNoticeCard(
            title = "সঠিক সময়ে অ্যালার্ম চালু করুন",
            description = "নির্দিষ্ট তারিখে ও সময়ে রিমাইন্ডার পেতে অ্যালার্ম অনুমতি দিন।",
            buttonLabel = "অনুমতি দিন",
            onClick = onRequestExactAlarmPermission,
          )
        }
      }

      // Add New Loan Box
      item {
        AddLoanCard(
          personName = personName,
          onPersonNameChange = {
            personName = it
            errorText = null
          },
          amountInput = amountInput,
          onAmountChange = {
            amountInput = it
            errorText = null
          },
          formattedDate = formatDateOnly(selectedMillis),
          formattedTime = formatTimeOnly(selectedMillis),
          errorText = errorText,
          onPickDate = {
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                  selectedYear = year
                  selectedMonth = month
                  selectedDay = dayOfMonth
                  errorText = null
                },
                selectedYear,
                selectedMonth,
                selectedDay,
              )
              .show()
          },
          onPickTime = {
            TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                  selectedHour = hourOfDay
                  selectedMinute = minute
                  errorText = null
                },
                selectedHour,
                selectedMinute,
                false,
              )
              .show()
          },
          onSaveLoan = {
            val cleanName = personName.trim()
            val parsedAmount = amountInput.trim().toDoubleOrNull()
            when {
              cleanName.isEmpty() -> errorText = "অনুগ্রহ করে ব্যক্তির নাম লিখুন (যেমন: রহিম)"
              parsedAmount == null || parsedAmount <= 0.0 ->
                errorText = "সঠিক টাকার পরিমাণ লিখুন"
              selectedMillis <= System.currentTimeMillis() ->
                errorText = "দয়া করে ভবিষ্যতের তারিখ ও সময় বেছে নিন"
              else -> {
                if (!hasNotificationPermission) {
                  onRequestNotificationPermission()
                }
                onAddLoan(cleanName, parsedAmount, selectedMillis)
                personName = ""
                amountInput = ""
                errorText = null
              }
            }
          },
        )
      }

      // Loan list header
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "ধার / ঋণের তালিকা",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Surface(
            color = LightGreenCard,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, LightGreenBorder),
          ) {
            Text(
              text = "${loans.size} টি বাকি",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldDeep,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      if (loans.isEmpty()) {
        item { EmptyLoansCard() }
      } else {
        items(items = loans, key = { it.id }) { loan ->
          LoanItemCard(
            loan = loan,
            onChangeTimeClick = {
              val cal = Calendar.getInstance().apply { timeInMillis = loan.reminderAtMillis }
              TimePickerDialog(
                  context,
                  { _, newHour, newMinute ->
                    val updatedCal =
                      Calendar.getInstance().apply {
                        timeInMillis = loan.reminderAtMillis
                        set(Calendar.HOUR_OF_DAY, newHour)
                        set(Calendar.MINUTE, newMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                      }
                    onChangeLoanTime(loan, updatedCal.timeInMillis)
                  },
                  cal.get(Calendar.HOUR_OF_DAY),
                  cal.get(Calendar.MINUTE),
                  false,
                )
                .show()
            },
            onMoneyReceivedDeleteClick = { onMoneyReceivedDelete(loan) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun LoanHeaderCard(
  activeLoanCount: Int,
  totalReceivable: Double,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "মোট পাওনা টাকা",
          style = MaterialTheme.typography.labelLarge,
          color = PureWhite.copy(alpha = 0.92f),
        )
        Text(
          text = formatTaka(totalReceivable),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = PureWhite,
        )
        Text(
          text =
            if (activeLoanCount == 0) "কোনো ধার বাকি নেই"
            else "$activeLoanCount জন থেকে টাকা পাওয়া বাকি",
          style = MaterialTheme.typography.bodyMedium,
          color = PureWhite.copy(alpha = 0.86f),
        )
      }

      Surface(
        color = PureWhite.copy(alpha = 0.20f),
        shape = CircleShape,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.NotificationsActive,
            contentDescription = "ঋণ / ধার রিমাইন্ডার",
            tint = PureWhite,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun PermissionNoticeCard(
  title: String,
  description: String,
  buttonLabel: String,
  onClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = WarningAmberBg),
    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = WarningAmber,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp),
      ) {
        Text(buttonLabel)
      }
    }
  }
}

@Composable
private fun AddLoanCard(
  personName: String,
  onPersonNameChange: (String) -> Unit,
  amountInput: String,
  onAmountChange: (String) -> Unit,
  formattedDate: String,
  formattedTime: String,
  errorText: String?,
  onPickDate: () -> Unit,
  onPickTime: () -> Unit,
  onSaveLoan: () -> Unit,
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
        text = "নতুন ঋণ / ধার যোগ করুন",
        style = MaterialTheme.typography.titleMedium,
        color = EmeraldDeep,
      )

      OutlinedTextField(
        value = personName,
        onValueChange = onPersonNameChange,
        label = { Text("ব্যক্তির নাম") },
        placeholder = { Text("যেমন: রহিম") },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next,
          ),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = androidx.compose.ui.graphics.Color.Black,
            unfocusedTextColor = androidx.compose.ui.graphics.Color.Black,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = LightGreenBorder,
            focusedLabelColor = EmeraldDeep,
            unfocusedLabelColor = EmeraldDeep,
            cursorColor = EmeraldPrimary,
          ),
        modifier = Modifier.fillMaxWidth().testTag("loan_person_input"),
      )

      OutlinedTextField(
        value = amountInput,
        onValueChange = { value ->
          if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            onAmountChange(value)
          }
        },
        label = { Text("টাকার পরিমাণ") },
        placeholder = { Text("যেমন: 5000") },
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
            focusedTextColor = androidx.compose.ui.graphics.Color.Black,
            unfocusedTextColor = androidx.compose.ui.graphics.Color.Black,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = LightGreenBorder,
            focusedLabelColor = EmeraldDeep,
            unfocusedLabelColor = EmeraldDeep,
            cursorColor = EmeraldPrimary,
          ),
        modifier = Modifier.fillMaxWidth().testTag("loan_amount_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PickerSelectorBox(
          label = "ফেরতের তারিখ",
          value = formattedDate,
          icon = Icons.Outlined.CalendarToday,
          onClick = onPickDate,
          modifier = Modifier.weight(1f).testTag("loan_date_button"),
        )
        PickerSelectorBox(
          label = "রিমাইন্ডার সময়",
          value = formattedTime,
          icon = Icons.Outlined.Schedule,
          onClick = onPickTime,
          modifier = Modifier.weight(1f).testTag("loan_time_button"),
        )
      }

      if (errorText != null) {
        Text(
          text = errorText,
          style = MaterialTheme.typography.bodyMedium,
          color = ExpenseRed,
        )
      }

      Button(
        onClick = onSaveLoan,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PureWhite),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_loan_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.AddAlert,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "রিমাইন্ডার সেভ করুন",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun PickerSelectorBox(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
    color = LightGreenCard,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, LightGreenBorder),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = EmeraldPrimary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = EmeraldDeep,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun LoanItemCard(
  loan: LoanEntity,
  onChangeTimeClick: () -> Unit,
  onMoneyReceivedDeleteClick: () -> Unit,
) {
  val isOverdue = loan.reminderAtMillis <= System.currentTimeMillis()
  val initial = loan.personName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

  Card(
    modifier = Modifier.fillMaxWidth().testTag("loan_item_${loan.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, LightGreenBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = LightGreenCard,
          shape = CircleShape,
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = initial,
              style = MaterialTheme.typography.titleLarge,
              color = EmeraldDeep,
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = loan.personName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Schedule,
              contentDescription = null,
              tint = if (isOverdue) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = formatDateTime(loan.reminderAtMillis),
              style = MaterialTheme.typography.bodyMedium,
              color = if (isOverdue) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "${formatPlainAmount(loan.amount)} টাকা",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = IncomeGreen,
          )
          if (isOverdue) {
            Surface(
              color = WarningAmberBg,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = "সময় হয়েছে",
                style = MaterialTheme.typography.labelSmall,
                color = WarningAmber,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
        }
      }

      // Action buttons: Change Time & Money Received - Delete (No Call, No Premium)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onChangeTimeClick,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, EmeraldPrimary),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
          modifier = Modifier.weight(0.95f).height(50.dp).testTag("change_time_${loan.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "সময় বদলান",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Button(
          onClick = onMoneyReceivedDeleteClick,
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = EmeraldPrimary,
              contentColor = PureWhite,
            ),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
          modifier = Modifier.weight(1.3f).height(50.dp).testTag("money_received_delete_${loan.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircleOutline,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "টাকা পেয়েছি - মুছুন",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.width(2.dp))
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyLoansCard() {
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
            imageVector = Icons.Rounded.EventNote,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }
      Text(
        text = "কোনো ধারের রিমাইন্ডার নেই",
        style = MaterialTheme.typography.titleMedium,
        color = EmeraldDeep,
      )
      Text(
        text = "উপরে নাম, টাকা, তারিখ ও সময় দিয়ে রিমাইন্ডার সেভ করুন।",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

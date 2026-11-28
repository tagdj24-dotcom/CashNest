package com.example.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notifications.LoanReminderScheduler
import com.example.notifications.NotificationHelper
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LightGreenCard
import com.example.ui.theme.PureWhite

enum class CashNestTab {
  HOME,
  LIST,
  LOANS,
  CALCULATOR,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashNestApp(
  initialTab: CashNestTab = CashNestTab.HOME,
  useNavigationRail: Boolean = false,
  viewModel: CashNestViewModel = viewModel(),
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current

  var currentTab by rememberSaveable { mutableStateOf(initialTab) }
  LaunchedEffect(initialTab) { currentTab = initialTab }

  var hasNotificationPermission by remember {
    mutableStateOf(NotificationHelper.hasNotificationPermission(context))
  }
  var canScheduleExactAlarms by remember {
    mutableStateOf(LoanReminderScheduler.canScheduleExactAlarms(context))
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        hasNotificationPermission = NotificationHelper.hasNotificationPermission(context)
        canScheduleExactAlarms = LoanReminderScheduler.canScheduleExactAlarms(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted
    }

  val requestNotificationPermission: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      hasNotificationPermission = true
    }
  }

  val requestExactAlarmPermission: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val intent =
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
          data = Uri.parse("package:${context.packageName}")
        }
      context.startActivity(intent)
    }
  }

  val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
  val notes by viewModel.notes.collectAsStateWithLifecycle()
  val loans by viewModel.loans.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  if (currentTab != CashNestTab.HOME) {
    BackHandler { currentTab = CashNestTab.HOME }
  }

  val topTitle =
    when (currentTab) {
      CashNestTab.HOME -> "CashNest"
      CashNestTab.LIST -> "আমার তালিকা"
      CashNestTab.LOANS -> "ঋণ / ধার রিমাইন্ডার"
      CashNestTab.CALCULATOR -> "ক্যালকুলেটর"
    }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = topTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        },
        colors =
          TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = PureWhite,
            titleContentColor = EmeraldDeep,
          ),
      )
    },
    bottomBar = {
      if (!useNavigationRail) {
        NavigationBar(
          containerColor = PureWhite,
          contentColor = EmeraldPrimary,
        ) {
          val navColors =
            NavigationBarItemDefaults.colors(
              selectedIconColor = EmeraldDeep,
              selectedTextColor = EmeraldDeep,
              indicatorColor = LightGreenCard,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )

          NavigationBarItem(
            selected = currentTab == CashNestTab.HOME,
            onClick = { currentTab = CashNestTab.HOME },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                contentDescription = "হোম",
              )
            },
            label = {
              Text(
                "হোম",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            colors = navColors,
            modifier = Modifier.testTag("nav_home"),
          )

          NavigationBarItem(
            selected = currentTab == CashNestTab.LIST,
            onClick = { currentTab = CashNestTab.LIST },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.LIST) Icons.Rounded.Checklist
                  else Icons.Outlined.Checklist,
                contentDescription = "তালিকা",
              )
            },
            label = {
              Text(
                "তালিকা",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            colors = navColors,
            modifier = Modifier.testTag("nav_list"),
          )

          NavigationBarItem(
            selected = currentTab == CashNestTab.LOANS,
            onClick = { currentTab = CashNestTab.LOANS },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.LOANS) Icons.Rounded.NotificationsActive
                  else Icons.Outlined.NotificationsActive,
                contentDescription = "ঋণ / ধার",
              )
            },
            label = {
              Text(
                "ঋণ / ধার",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            colors = navColors,
            modifier = Modifier.testTag("nav_loans"),
          )

          NavigationBarItem(
            selected = currentTab == CashNestTab.CALCULATOR,
            onClick = { currentTab = CashNestTab.CALCULATOR },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.CALCULATOR) Icons.Rounded.Calculate
                  else Icons.Outlined.Calculate,
                contentDescription = "ক্যালকুলেটর",
              )
            },
            label = {
              Text(
                "ক্যালকুলেটর",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            colors = navColors,
            modifier = Modifier.testTag("nav_calculator"),
          )
        }
      }
    },
  ) { innerPadding ->
    Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      if (useNavigationRail) {
        val railColors =
          NavigationRailItemDefaults.colors(
            selectedIconColor = EmeraldDeep,
            selectedTextColor = EmeraldDeep,
            indicatorColor = LightGreenCard,
          )
        NavigationRail(containerColor = PureWhite) {
          NavigationRailItem(
            selected = currentTab == CashNestTab.HOME,
            onClick = { currentTab = CashNestTab.HOME },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                contentDescription = "হোম",
              )
            },
            label = { Text("হোম") },
            colors = railColors,
            modifier = Modifier.testTag("nav_home"),
          )
          NavigationRailItem(
            selected = currentTab == CashNestTab.LIST,
            onClick = { currentTab = CashNestTab.LIST },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.LIST) Icons.Rounded.Checklist
                  else Icons.Outlined.Checklist,
                contentDescription = "তালিকা",
              )
            },
            label = { Text("তালিকা") },
            colors = railColors,
            modifier = Modifier.testTag("nav_list"),
          )
          NavigationRailItem(
            selected = currentTab == CashNestTab.LOANS,
            onClick = { currentTab = CashNestTab.LOANS },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.LOANS) Icons.Rounded.NotificationsActive
                  else Icons.Outlined.NotificationsActive,
                contentDescription = "ঋণ / ধার",
              )
            },
            label = { Text("ঋণ / ধার") },
            colors = railColors,
            modifier = Modifier.testTag("nav_loans"),
          )
          NavigationRailItem(
            selected = currentTab == CashNestTab.CALCULATOR,
            onClick = { currentTab = CashNestTab.CALCULATOR },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == CashNestTab.CALCULATOR) Icons.Rounded.Calculate
                  else Icons.Outlined.Calculate,
                contentDescription = "ক্যালকুলেটর",
              )
            },
            label = { Text("হিসাব") },
            colors = railColors,
            modifier = Modifier.testTag("nav_calculator"),
          )
        }
      }

      Box(modifier = Modifier.weight(1f).fillMaxSize()) {
        when (currentTab) {
          CashNestTab.HOME ->
            HomeScreen(
              uiState = homeUiState,
              onAddTransaction = { name, amount, isIncome ->
                viewModel.addTransaction(name, amount, isIncome)
              },
              onDeleteTransaction = { id -> viewModel.deleteTransaction(id) },
            )
          CashNestTab.LIST ->
            ListScreen(
              notes = notes,
              onAddNote = { text -> viewModel.addNote(text) },
              onToggleNote = { note -> viewModel.toggleNoteDone(note) },
              onDeleteNote = { id -> viewModel.deleteNote(id) },
            )
          CashNestTab.LOANS ->
            LoanScreen(
              loans = loans,
              hasNotificationPermission = hasNotificationPermission,
              canScheduleExactAlarms = canScheduleExactAlarms,
              onRequestNotificationPermission = requestNotificationPermission,
              onRequestExactAlarmPermission = requestExactAlarmPermission,
              onAddLoan = { personName, amount, reminderAtMillis ->
                viewModel.addLoan(personName, amount, reminderAtMillis)
              },
              onChangeLoanTime = { loan, newMillis ->
                viewModel.updateLoanReminderTime(loan, newMillis)
              },
              onMoneyReceivedDelete = { loan -> viewModel.markMoneyReceivedAndDelete(loan) },
            )
          CashNestTab.CALCULATOR -> CalculatorScreen()
        }
      }
    }
  }
}

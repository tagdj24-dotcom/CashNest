package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notifications.NotificationHelper
import com.example.ui.CashNestApp
import com.example.ui.CashNestTab
import com.example.ui.theme.CashNestTheme

class MainActivity : ComponentActivity() {
  private var openLoansOnLaunch by mutableStateOf(false)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    NotificationHelper.ensureChannel(this)
    openLoansOnLaunch = intent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_LOANS, false) == true

    enableEdgeToEdge()
    setContent {
      CashNestTheme {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useRail = maxWidth >= 840.dp
          CashNestApp(
            initialTab = if (openLoansOnLaunch) CashNestTab.LOANS else CashNestTab.HOME,
            useNavigationRail = useRail,
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (intent.getBooleanExtra(NotificationHelper.EXTRA_OPEN_LOANS, false)) {
      openLoansOnLaunch = true
    }
  }
}

package it.mauriziopinotti.notizy

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import it.mauriziopinotti.notizy.data.NotificationModel
import it.mauriziopinotti.notizy.data.NotificationRepository
import it.mauriziopinotti.notizy.navigation.Main
import it.mauriziopinotti.notizy.navigation.Onboarding
import it.mauriziopinotti.notizy.ui.onboarding.OnboardingScreen
import it.mauriziopinotti.notizy.ui.theme.NotifizyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotifizyTheme {
                val backStack = remember { mutableStateListOf<Any>() }
                
                var isPermissionGranted by remember {
                    mutableStateOf(isNotificationServiceEnabled(this))
                }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    isPermissionGranted = isNotificationServiceEnabled(this)
                }

                LaunchedEffect(isPermissionGranted) {
                    backStack.clear()
                    if (isPermissionGranted) {
                        backStack.add(Main)
                    } else {
                        backStack.add(Onboarding)
                    }
                }

                if (backStack.isNotEmpty()) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        entryProvider = { key ->
                            when (key) {
                                is Onboarding -> NavEntry(key) {
                                    OnboardingScreen(onPermissionGranted = {
                                        isPermissionGranted = true
                                    })
                                }
                                is Main -> NavEntry(key) {
                                    MainScreen()
                                }
                                else -> NavEntry(Unit) { Text("Unknown destination") }
                            }
                        }
                    )
                }
            }
        }
    }

    private fun isNotificationServiceEnabled(context: Context): Boolean {
        val pkgName = context.packageName
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
        if (!flat.isNullOrEmpty()) {
            val names = flat.split(":").toTypedArray()
            for (i in names.indices) {
                val cn = ComponentName.unflattenFromString(names[i])
                if (cn != null) {
                    if (pkgName == cn.packageName) {
                        return true
                    }
                }
            }
        }
        return false
    }
}

@Composable
fun MainScreen() {
    val notifications by NotificationRepository.notifications.collectAsState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Active Notifications",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(notifications) { notification ->
                NotificationItem(notification)
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun NotificationItem(notification: NotificationModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = notification.appName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(notification.postTime)),
                style = MaterialTheme.typography.labelSmall
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = notification.title ?: "No Title",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = notification.text ?: "No Content",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

package com.griffith.restock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.griffith.restock.R

@Composable
fun SettingsScreen(padding: PaddingValues, shakeEnabled: Boolean = false, hasAccelerometer: Boolean = true, onShakeEnabled: (Boolean) -> Unit = {},
    reminders: Boolean = false, onReminders: (Boolean) -> Unit = {}) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
        contentPadding = pagePadding(padding),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            ScreenHeading(stringResource(R.string.settings_title), stringResource(R.string.settings_subtitle))
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Shake to open shopping list", Modifier.weight(1f))
                    Switch(modifier = Modifier.semantics { contentDescription = "Shake to open shopping list" }, checked = shakeEnabled && hasAccelerometer, enabled = hasAccelerometer,
                        onCheckedChange = onShakeEnabled)
                }
                Text(if (hasAccelerometer) "Works while this screen or the Home or Shopping tab is open. You can turn it off at any time."
                    else "This device does not have an accelerometer. Use the Shopping tab instead.")
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Expiry reminders", Modifier.weight(1f))
                    Switch(checked = reminders, onCheckedChange = onReminders,
                        modifier = Modifier.semantics { contentDescription = "Expiry reminders" })
                }
                Text("Receive a local notification for products expiring today or in the next two days.")
            }
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(R.drawable.ic_home), contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.about_title), style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.about_description),
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        item {
            Text("Products and shopping items are saved on this device.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

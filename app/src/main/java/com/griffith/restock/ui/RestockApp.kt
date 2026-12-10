package com.griffith.restock.ui

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.restock.R
import com.griffith.restock.data.ShoppingItem
import com.griffith.restock.ui.theme.RestockTheme

private enum class Screen(val title: Int, val icon: Int) {
    HOME(R.string.home, R.drawable.ic_home),
    SHOPPING(R.string.shopping, R.drawable.ic_shopping),
    SETTINGS(R.string.settings, R.drawable.ic_settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestockApp(
    products: List<SampleProduct> = sampleProducts,
    manualItems: List<ShoppingItem> = emptyList(),
    busy: Boolean = false,
    error: String? = null,
    reminders: Boolean = false,
    onReminders: (Boolean) -> Unit = {},
    shakeCount: Int = 0,
    shakeEnabled: Boolean = false,
    hasAccelerometer: Boolean = true,
    onShakeEnabled: (Boolean) -> Unit = {},
    onOpenProduct: (Long?) -> Unit = {},
    onShare: () -> Unit = {},
    onStatusChange: (Long, StockStatus) -> Unit = { _, _ -> },
    onRestock: (Long) -> Unit = {},
    onAddItem: (String, () -> Unit) -> Unit = { _, _ -> },
    onRemoveItem: (Long) -> Unit = {}
) {
    var currentScreen by rememberSaveable { mutableStateOf(Screen.HOME) }
    // Keep the filter and scroll position when switching tabs.
    val screenState = rememberSaveableStateHolder()
    val addProductLabel = stringResource(R.string.add_product)

    LaunchedEffect(shakeCount) {
        if (shakeCount > 0) currentScreen = Screen.SHOPPING
    }
    BackHandler(enabled = currentScreen != Screen.HOME) {
        currentScreen = Screen.HOME
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge) },
                actions = {
                    if (currentScreen == Screen.SHOPPING) {
                        val hasItems = manualItems.isNotEmpty() || products.any { it.status != StockStatus.IN_STOCK }
                        TextButton(enabled = hasItems, onClick = onShare) { Text("Share") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                for (screen in Screen.entries) {
                    NavigationBarItem(
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen },
                        icon = { Icon(painterResource(screen.icon), contentDescription = null) },
                        label = { Text(stringResource(screen.title)) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentScreen == Screen.HOME) {
                ExtendedFloatingActionButton(
                    // A null ID opens a blank product form.
                    onClick = { onOpenProduct(null) },
                    modifier = Modifier.semantics { contentDescription = addProductLabel },
                    icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                    text = { Text(addProductLabel) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 680.dp).fillMaxSize()) {
                screenState.SaveableStateProvider(currentScreen.name) {
                    when (currentScreen) {
                        Screen.HOME -> HomeScreen(padding, products, busy, onStatusChange) { onOpenProduct(it.id) }
                        Screen.SHOPPING -> ShoppingScreen(
                            padding = padding, products = products, manualItems = manualItems,
                            busy = busy, error = error,
                            onRestock = onRestock, onAddItem = onAddItem, onRemoveItem = onRemoveItem,
                            onProductClick = { onOpenProduct(it.id) }
                        )
                        Screen.SETTINGS -> SettingsScreen(padding, shakeEnabled, hasAccelerometer, onShakeEnabled, reminders, onReminders)
                    }
                }
            }
        }
    }
}

@Preview(name = "Home · light", showBackground = true, widthDp = 393, heightDp = 852)
@Preview(name = "Home · dark", showBackground = true, widthDp = 393, heightDp = 852,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun RestockPreview() {
    RestockTheme { RestockApp() }
}

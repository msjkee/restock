package com.griffith.restock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.griffith.restock.R

@Composable
fun HomeScreen(padding: PaddingValues, products: List<SampleProduct> = sampleProducts,
    busy: Boolean = false, onStatusChange: (Long, StockStatus) -> Unit = { _, _ -> }, onProductClick: (SampleProduct) -> Unit) {
    var selectedCategory by rememberSaveable { mutableStateOf<ProductCategory?>(null) }
    val cutoff by produceState(com.griffith.restock.data.calendarDate(2)) {
        while (true) {
            value = com.griffith.restock.data.calendarDate(2)
            kotlinx.coroutines.delay(60_000)
        }
    }
    val useSoon = products.filter {
        it.status != StockStatus.OUT_OF_STOCK && it.expiryDate != null && it.expiryDate <= cutoff
    }.sortedBy { it.expiryDate }
    val visibleCategories = if (selectedCategory == null) {
        ProductCategory.entries.toList()
    } else {
        listOfNotNull(selectedCategory)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
        contentPadding = pagePadding(padding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeading(stringResource(R.string.home_title), stringResource(R.string.home_subtitle))
        }
        item { Spacer(Modifier.height(8.dp)) }
        item { InventorySummary(products) }
        if (useSoon.isNotEmpty()) {
            item {
                Text("Use soon", style = MaterialTheme.typography.titleLarge)
                Text("Past dates and the next two days", style = MaterialTheme.typography.bodySmall)
            }
            items(useSoon, key = { "expiry-" + it.id }) { product ->
                ProductCard(product) { onProductClick(product) }
            }
        }
        if (products.isEmpty()) item { Text("No products yet. Tap Add product to get started.") }
        item {
            Column(Modifier.padding(top = 16.dp, bottom = 4.dp)) {
                Text(stringResource(R.string.inventory_title), style = MaterialTheme.typography.titleLarge)
                Text("Saved on this device", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(stringResource(R.string.all_items)) }
                    )
                }
                items(ProductCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(stringResource(category.label)) }
                    )
                }
            }
        }
        for (category in visibleCategories) {
            val categoryProducts = products.filter { it.category == category }
            if (categoryProducts.isEmpty() && selectedCategory == null) continue
            if (categoryProducts.isEmpty()) item { Text("No products in this category.") }
            item(key = category.name) {
                Text(
                    stringResource(category.label),
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(categoryProducts, key = { it.id }) { product ->
                ProductCard(product, busy, onStatusChange) { onProductClick(product) }
            }
        }
    }
}

@Composable
private fun InventorySummary(products: List<SampleProduct>) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(stringResource(R.string.overview_label), style = MaterialTheme.typography.labelSmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StockStatus.entries.forEach { status ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            products.count { it.status == status }.toString(),
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(stringResource(status.label), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun ShoppingScreen(
    padding: PaddingValues, products: List<SampleProduct> = sampleProducts,
    manualItems: List<com.griffith.restock.data.ShoppingItem> = emptyList(),
    busy: Boolean = false,
    error: String? = null,
    onRestock: (Long) -> Unit = {},
    onAddItem: (String, () -> Unit) -> Unit = { _, _ -> },
    onRemoveItem: (Long) -> Unit = {},
    onProductClick: (SampleProduct) -> Unit
) {
    var newItem by rememberSaveable { mutableStateOf("") }
    val shoppingProducts = products.filter { it.status != StockStatus.IN_STOCK }
    LazyColumn(
        modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
        contentPadding = pagePadding(padding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeading(stringResource(R.string.shopping_title), stringResource(R.string.shopping_subtitle))
        }
        item {
            Surface(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(R.drawable.ic_shopping), contentDescription = null, modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.shopping_summary), style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.shopping_explanation),
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        item {
            Text(stringResource(R.string.shopping_count, shoppingProducts.size + manualItems.size),
                style = MaterialTheme.typography.titleMedium)
        }
        items(shoppingProducts, key = { it.id }) { product ->
            Column {
                ProductCard(product) { onProductClick(product) }
                TextButton(enabled = !busy, onClick = { onRestock(product.id) }) { Text("Mark as restocked") }
            }
        }
        item {
            OutlinedTextField(value = newItem, onValueChange = { newItem = it },
                label = { Text("Add to shopping list") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(enabled = newItem.isNotBlank() && !busy, onClick = { onAddItem(newItem) { newItem = "" } }) { Text("Add item") }
        }
        if (error != null) item { Text(error, color = MaterialTheme.colorScheme.error) }
        items(manualItems, key = { "manual-" + it.id }) { item ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.name, modifier = Modifier.weight(1f))
                TextButton(enabled = !busy, onClick = { onRemoveItem(item.id) }) { Text("Bought") }
            }
        }
        item {
            Text(
                if (shoppingProducts.isEmpty() && manualItems.isEmpty()) "Your shopping list is empty." else "Mark items as bought after shopping.",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

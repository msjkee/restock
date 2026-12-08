package com.griffith.restock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.griffith.restock.R

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    product: SampleProduct?, padding: PaddingValues,
    busy: Boolean = false, error: String? = null,
    onSave: (SampleProduct) -> Unit = {},
    onDelete: (Long) -> Unit = {}
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    if (confirmDelete && product != null) {
        AlertDialog(onDismissRequest = { confirmDelete = false },
            title = { Text("Delete product?") },
            text = { Text("Remove " + product.name + " from your inventory?") },
            confirmButton = { TextButton(enabled = !busy, onClick = { confirmDelete = false; onDelete(product.id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } })
    }
    var name by rememberSaveable { mutableStateOf(product?.name.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(product?.category ?: ProductCategory.PANTRY) }
    var status by rememberSaveable { mutableStateOf(product?.status ?: StockStatus.IN_STOCK) }

    var expiry by rememberSaveable { mutableStateOf(product?.expiryDate) }
    var pickingDate by rememberSaveable { mutableStateOf(false) }
    if (pickingDate) {
        // Material date pickers represent calendar days at midnight UTC.
        val format = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        } }
        val picker = rememberDatePickerState(initialSelectedDateMillis = expiry?.let { format.parse(it)?.time })
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = { TextButton(enabled = picker.selectedDateMillis != null, onClick = {
                picker.selectedDateMillis?.let { expiry = format.format(java.util.Date(it)) }
                pickingDate = false
            }) { Text("Set date") } },
            dismissButton = { TextButton(onClick = { pickingDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = picker) }
    }

    // The Scaffold includes safeDrawing (including IME); do not add imePadding again.
    Column(
        modifier = Modifier.fillMaxSize()
            .padding(padding)
            .consumeWindowInsets(padding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(stringResource(R.string.product_intro), style = MaterialTheme.typography.headlineLarge)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.product_name)) },
            placeholder = { Text(stringResource(R.string.product_name_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.category), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProductCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(stringResource(option.label)) }
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.stock_status), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StockStatus.entries.forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { status = option },
                        label = { Text(stringResource(option.label)) }
                    )
                }
            }
        }
        Column {
            Text("Expiry date (optional)", style = MaterialTheme.typography.titleMedium)
            Row {
                TextButton(onClick = { pickingDate = true }) { Text(expiry ?: "Choose date") }
                if (expiry != null) TextButton(onClick = { expiry = null }) { Text("Clear date") }
            }
        }
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        Button(onClick = { onSave(SampleProduct(product?.id ?: 0L, name.trim(), category, status, expiry)) }, enabled = name.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(if (busy) "Saving…" else stringResource(R.string.save_product))
        }
        if (product != null) {
            TextButton(enabled = !busy, onClick = { confirmDelete = true }) { Text("Delete product") }
        }
    }
}

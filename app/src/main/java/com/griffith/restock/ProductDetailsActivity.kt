package com.griffith.restock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.griffith.restock.data.Product
import com.griffith.restock.data.RestockViewModel
import com.griffith.restock.ui.*
import com.griffith.restock.ui.theme.RestockTheme

class ProductDetailsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val id = intent.getLongExtra("product_id", 0L)
        setContent {
            val model: RestockViewModel = viewModel()
            var loaded by remember { mutableStateOf(id == 0L) }
            var product by remember { mutableStateOf<Product?>(null) }
            LaunchedEffect(id) {
                if (id != 0L) model.product(id).collect { product = it; loaded = true }
            }
            val busy by model.busy.collectAsStateWithLifecycle()
            val error by model.error.collectAsStateWithLifecycle()
            RestockTheme {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = { TopAppBar(
                        title = { Text(if (id == 0L) "Add product" else "Product details") },
                        navigationIcon = { TextButton(onClick = { finish() }) { Text("Back") } }
                    ) }
                ) { padding ->
                    when {
                        !loaded -> Box(Modifier.padding(padding)) { CircularProgressIndicator() }
                        id != 0L && product == null -> Text("Product no longer exists.", Modifier.padding(padding))
                        else -> ProductDetailsScreen(
                            product = product?.let { SampleProduct(it.id, it.name, ProductCategory.valueOf(it.category), StockStatus.valueOf(it.status), it.expiryDate) },
                            padding = padding, busy = busy, error = error,
                            onSave = { model.save(Product(it.id, it.name, it.category.name, it.status.name, it.expiryDate)) { finish() } },
                            onDelete = { model.delete(it) { finish() } }
                        )
                    }
                }
            }
        }
    }
}

package com.griffith.restock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.griffith.restock.data.Product
import com.griffith.restock.data.RestockViewModel
import com.griffith.restock.ui.*
import com.griffith.restock.ui.theme.RestockTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model: RestockViewModel = viewModel()
            val products by model.products.collectAsStateWithLifecycle()
            val busy by model.busy.collectAsStateWithLifecycle()
            val error by model.error.collectAsStateWithLifecycle()
            RestockTheme {
                RestockApp(
                    products = products.map { SampleProduct(it.id, it.name, ProductCategory.valueOf(it.category), StockStatus.valueOf(it.status)) },
                    busy = busy, error = error,
                    onSave = { product, done -> model.save(Product(product.id, product.name, product.category.name, product.status.name), done) },
                    onDelete = { id, done -> model.delete(id, done) }
                )
            }
        }
    }
}

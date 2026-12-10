package com.griffith.restock.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RestockViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = RestockDatabase.get(application).dao()
    val products = dao.products().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val shoppingItems = dao.shoppingItems().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val error = MutableStateFlow<String?>(null)
    val busy = MutableStateFlow(false)

    fun product(id: Long) = dao.product(id)

    fun save(product: Product, onSaved: () -> Unit) {
        if (product.name.isBlank() || busy.value) return
        runAction {
            val trimmed = product.copy(name = product.name.trim())
            if (product.id == 0L) dao.insert(trimmed) else dao.update(trimmed)
            onSaved()
        }
    }

    fun delete(id: Long, onDeleted: () -> Unit) = runAction {
        dao.delete(id)
        onDeleted()
    }

    fun changeStatus(id: Long, status: String) = runAction { dao.setStatus(id, status) }

    fun restock(id: Long) = changeStatus(id, "IN_STOCK")

    fun addShoppingItem(name: String, onAdded: () -> Unit) {
        if (name.isBlank()) return
        runAction { dao.addShoppingItem(ShoppingItem(name = name.trim())); onAdded() }
    }

    fun removeShoppingItem(id: Long) = runAction { dao.removeShoppingItem(id) }

    private fun runAction(action: suspend () -> Unit) {
        if (busy.value) return
        busy.value = true
        error.value = null
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                error.value = "Could not save the change. Please try again."
            } finally {
                busy.value = false
            }
        }
    }
}

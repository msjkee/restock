package com.griffith.restock

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.room.Room
import com.griffith.restock.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventoryDatabaseTest {
    @Test fun productsPersistAndShoppingActionsStaySeparate() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "inventory-test.db"
        context.deleteDatabase(name)
        var db = Room.databaseBuilder(context, RestockDatabase::class.java, name).build()
        try {
            val id = db.dao().insert(Product(name = "Milk", category = "FRIDGE", status = "RUNNING_LOW"))
            db.close()
            db = Room.databaseBuilder(context, RestockDatabase::class.java, name).build()
            val dao = db.dao()
            assertEquals("Milk", dao.product(id).first()?.name)
            dao.update(Product(id, "Oat milk", "FRIDGE", "OUT_OF_STOCK"))
            assertEquals("Oat milk", dao.product(id).first()?.name)
            dao.addShoppingItem(ShoppingItem(name = "Bread"))
            dao.setStatus(id, "IN_STOCK")
            assertEquals("IN_STOCK", dao.product(id).first()?.status)
            assertEquals("Bread", dao.shoppingItems().first().single().name)
            dao.removeShoppingItem(dao.shoppingItems().first().single().id)
            assertTrue(dao.shoppingItems().first().isEmpty())
            assertNotNull(dao.product(id).first())
            dao.delete(id)
            assertTrue(dao.products().first().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }
}

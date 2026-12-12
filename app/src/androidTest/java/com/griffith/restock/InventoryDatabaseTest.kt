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
    @Test fun upgradeKeepsInventoryAndManualItems() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "inventory-upgrade-test.db"
        context.deleteDatabase(name)
        try {
            context.openOrCreateDatabase(name, 0, null).use { old ->
                old.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, status TEXT NOT NULL)")
                old.execSQL("CREATE TABLE shopping_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL)")
                old.execSQL("INSERT INTO products VALUES (7, 'Milk', 'FRIDGE', 'RUNNING_LOW')")
                old.execSQL("INSERT INTO shopping_items VALUES (9, 'Bread')")
                old.version = 1
            }
            val db = Room.databaseBuilder(context, RestockDatabase::class.java, name)
                .addMigrations(RestockDatabase.migration1To2).build()
            try {
                assertEquals(Product(7, "Milk", "FRIDGE", "RUNNING_LOW"), db.dao().product(7).first())
                assertEquals(ShoppingItem(9, "Bread"), db.dao().shoppingItems().first().single())
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test fun remindersIncludeOnlyAvailableBatchesWithinTheWindow() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, RestockDatabase::class.java).build()
        try {
            val dao = db.dao()
            val milk = Product(name = "Milk", category = "FRIDGE", status = "IN_STOCK")
            for (day in listOf(null, "2026-12-30", "2026-12-31", "2027-01-02", "2027-01-03")) {
                dao.insert(milk.copy(expiryDate = day))
            }
            dao.insert(milk.copy(name = "Eggs", status = "OUT_OF_STOCK", expiryDate = "2027-01-01"))
            assertEquals(listOf("Milk", "Milk"), dao.expiringNames("2026-12-31", "2027-01-02"))
        } finally {
            db.close()
        }
    }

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

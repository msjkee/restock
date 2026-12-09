package com.griffith.restock.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val status: String,
    val expiryDate: String? = null
)

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Dao
interface RestockDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    fun products(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun product(id: Long): Flow<Product?>

    @Insert
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE products SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: String)

    @Query("SELECT name FROM products WHERE status != 'OUT_OF_STOCK' AND expiryDate BETWEEN :today AND :cutoff ORDER BY expiryDate, name")
    suspend fun expiringNames(today: String, cutoff: String): List<String>

    @Query("SELECT * FROM shopping_items ORDER BY id")
    fun shoppingItems(): Flow<List<ShoppingItem>>

    @Insert
    suspend fun addShoppingItem(item: ShoppingItem)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun removeShoppingItem(id: Long)
}

@Database(entities = [Product::class, ShoppingItem::class], version = 2)
abstract class RestockDatabase : RoomDatabase() {
    abstract fun dao(): RestockDao

    companion object {
        val migration1To2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN expiryDate TEXT")
            }
        }

        @Volatile private var instance: RestockDatabase? = null

        fun get(context: Context): RestockDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RestockDatabase::class.java,
                    "restock.db"
                ).addMigrations(migration1To2).build().also { instance = it }
            }
        }
    }
}

package com.mayank.dukaanos.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val unit: String, val pricePaise: Long, val costPaise: Long,
    val trackStock: Boolean, val stockMilli: Long, val lowMilli: Long, val active: Boolean,
)

@Entity(tableName = "bills", indices = [Index("epochDay")])
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: Int, val epochDay: Long, val createdAt: Long, val customer: String, val phone: String,
    val discountPaise: Long, val mode: String, val note: String,
)

@Entity(tableName = "bill_items", indices = [Index("billId"), Index("productId")])
data class BillItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long, val productId: Long?, val name: String, val unit: String, val qtyMilli: Long, val pricePaise: Long, val costPaise: Long,
)

@Entity(tableName = "stock_moves", indices = [Index("productId")])
data class MoveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long, val kind: String, val epochDay: Long, val qtyMilli: Long, val costPaise: Long, val note: String,
)

@Entity(tableName = "expenses", indices = [Index("epochDay")])
data class ExpenseEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val kind: String, val epochDay: Long, val amountPaise: Long, val note: String)

@Dao
interface ShopDao {
    @Query("SELECT * FROM products ORDER BY active DESC, name COLLATE NOCASE") fun observeProducts(): Flow<List<ProductEntity>>
    @Query("SELECT * FROM products ORDER BY id") suspend fun products(): List<ProductEntity>
    @Query("SELECT * FROM products WHERE id = :id") suspend fun product(id: Long): ProductEntity?
    @Upsert suspend fun upsertProduct(p: ProductEntity): Long
    @Query("UPDATE products SET stockMilli = stockMilli + :delta WHERE id = :id AND trackStock") suspend fun addStock(id: Long, delta: Long)
    @Query("UPDATE products SET costPaise = :cost WHERE id = :id") suspend fun setCost(id: Long, cost: Long)
    @Query("DELETE FROM products WHERE id = :id") suspend fun deleteProductRow(id: Long)
    @Query("DELETE FROM stock_moves WHERE productId = :id") suspend fun deleteMovesOf(id: Long)
    @Query("UPDATE bill_items SET productId = NULL WHERE productId = :id") suspend fun detachItems(id: Long)

    /** Old bills keep the item (by name); only the product and its stock history go. */
    @Transaction
    suspend fun deleteProduct(id: Long) { detachItems(id); deleteMovesOf(id); deleteProductRow(id) }

    @Query("SELECT * FROM bills ORDER BY createdAt DESC") fun observeBills(): Flow<List<BillEntity>>
    @Query("SELECT * FROM bill_items") fun observeItems(): Flow<List<BillItemEntity>>
    @Query("SELECT * FROM bills ORDER BY id") suspend fun bills(): List<BillEntity>
    @Query("SELECT * FROM bill_items ORDER BY billId, id") suspend fun items(): List<BillItemEntity>
    @Query("SELECT * FROM bill_items WHERE billId = :id") suspend fun itemsOf(id: Long): List<BillItemEntity>
    @Query("SELECT COALESCE(MAX(number), 0) FROM bills") suspend fun lastNumber(): Int
    @Insert suspend fun insertBill(b: BillEntity): Long
    @Insert suspend fun insertItems(l: List<BillItemEntity>)
    @Query("DELETE FROM bills WHERE id = :id") suspend fun deleteBillRow(id: Long)
    @Query("DELETE FROM bill_items WHERE billId = :id") suspend fun deleteItemsOf(id: Long)

    /** Saves a bill and takes its items out of stock. Returns the bill id. */
    @Transaction
    suspend fun saveBill(b: BillEntity, items: List<BillItemEntity>): Long {
        val id = insertBill(b.copy(number = lastNumber() + 1))
        insertItems(items.map { it.copy(billId = id) })
        items.forEach { i -> i.productId?.let { addStock(it, -i.qtyMilli) } }
        return id
    }

    /** Deletes a bill and puts its items back in stock. */
    @Transaction
    suspend fun deleteBill(id: Long) {
        itemsOf(id).forEach { i -> i.productId?.let { addStock(it, i.qtyMilli) } }
        deleteItemsOf(id); deleteBillRow(id)
    }

    @Query("SELECT * FROM stock_moves ORDER BY epochDay DESC, id DESC") fun observeMoves(): Flow<List<MoveEntity>>
    @Query("SELECT * FROM stock_moves ORDER BY id") suspend fun moves(): List<MoveEntity>
    @Insert suspend fun insertMove(m: MoveEntity): Long
    @Query("SELECT * FROM stock_moves WHERE id = :id") suspend fun move(id: Long): MoveEntity?
    @Query("DELETE FROM stock_moves WHERE id = :id") suspend fun deleteMoveRow(id: Long)

    /** Records a purchase or a correction and changes the stock; a purchase with a cost updates the product's cost price. */
    @Transaction
    suspend fun saveMove(m: MoveEntity) {
        insertMove(m); addStock(m.productId, m.qtyMilli)
        if (m.kind == "purchase" && m.costPaise > 0) setCost(m.productId, m.costPaise)
    }

    @Transaction
    suspend fun deleteMove(id: Long) { move(id)?.let { addStock(it.productId, -it.qtyMilli); deleteMoveRow(id) } }

    @Query("SELECT * FROM expenses ORDER BY epochDay DESC, id DESC") fun observeExpenses(): Flow<List<ExpenseEntity>>
    @Query("SELECT * FROM expenses ORDER BY id") suspend fun expenses(): List<ExpenseEntity>
    @Upsert suspend fun upsertExpense(e: ExpenseEntity): Long
    @Query("DELETE FROM expenses WHERE id = :id") suspend fun deleteExpense(id: Long)

    @Query("SELECT (SELECT COUNT(*) FROM products) + (SELECT COUNT(*) FROM bills) + (SELECT COUNT(*) FROM expenses)") fun observeRecordCount(): Flow<Int>

    @Query("DELETE FROM products") suspend fun clearProducts()
    @Query("DELETE FROM bills") suspend fun clearBills()
    @Query("DELETE FROM bill_items") suspend fun clearItems()
    @Query("DELETE FROM stock_moves") suspend fun clearMoves()
    @Query("DELETE FROM expenses") suspend fun clearExpenses()
    @Insert suspend fun insertProducts(l: List<ProductEntity>)
    @Insert suspend fun insertBills(l: List<BillEntity>)
    @Insert suspend fun insertMoves(l: List<MoveEntity>)
    @Insert suspend fun insertExpenses(l: List<ExpenseEntity>)

    /** Restore: stock levels come from the file as they are (moves are history, not re-applied). */
    @Transaction
    suspend fun replaceAll(p: List<ProductEntity>, b: List<BillEntity>, i: List<BillItemEntity>, m: List<MoveEntity>, e: List<ExpenseEntity>) {
        clearItems(); clearBills(); clearMoves(); clearProducts(); clearExpenses()
        insertProducts(p); insertBills(b); insertItems(i); insertMoves(m); insertExpenses(e)
    }
}

@Database(entities = [ProductEntity::class, BillEntity::class, BillItemEntity::class, MoveEntity::class, ExpenseEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ShopDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "dukaanos.db").build()
    }
}

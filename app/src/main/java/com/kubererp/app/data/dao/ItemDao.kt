package com.kubererp.app.data.dao

import androidx.room.*
import com.kubererp.app.data.model.StockItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllItems(): Flow<List<StockItem>>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: String): StockItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: StockItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<StockItem>)

    @Delete
    suspend fun deleteItem(item: StockItem)

    @Query("DELETE FROM items")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM items")
    fun getItemCount(): Flow<Int>
}

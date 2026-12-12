package com.example.rmp_zd7_v8_savitsin

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAO для работы с сущностью Supplier (поставщики)
@Dao
interface SupplierDao {
    // Добавляет нового поставщика и возвращает его ID
    @Insert
    suspend fun insert(supplier: Supplier): Long

    @Update
    suspend fun update(supplier: Supplier)

    @Query("SELECT * FROM suppliers")
    fun getAll(): Flow<List<Supplier>>

    @Delete
    suspend fun delete(supplier: Supplier)
}
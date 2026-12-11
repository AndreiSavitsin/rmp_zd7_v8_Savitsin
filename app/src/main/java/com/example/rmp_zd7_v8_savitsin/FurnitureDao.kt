package com.example.rmp_zd7_v8_savitsin

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


@Dao
interface FurnitureDao {
    @Insert
    suspend fun insert(furniture: Furniture) : Long

    @Update
    suspend fun update(furniture: Furniture)

    suspend fun delete(furniture: Furniture)
}
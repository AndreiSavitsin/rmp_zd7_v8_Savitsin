package com.example.rmp_zd7_v8_savitsin

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAO для работы с сущностью Client (клиенты)
@Dao
interface ClientDao {
    // Добавляет нового клиента
    @Insert
    suspend fun insert(client: Client)

    // Обновляет данные клиента
    @Update
    suspend fun update(client: Client)

    // Возвращает поток всех клиентов
    @Query("SELECT * FROM clients")
    fun getAll(): Flow<List<Client>>

    // Удаляет клиента
    @Delete
    suspend fun delete(client: Client)
}
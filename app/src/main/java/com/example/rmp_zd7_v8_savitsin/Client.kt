package com.example.rmp_zd7_v8_savitsin

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность базы данных, представляющая клиента с персональной скидкой
@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val discount: Int = 0
)
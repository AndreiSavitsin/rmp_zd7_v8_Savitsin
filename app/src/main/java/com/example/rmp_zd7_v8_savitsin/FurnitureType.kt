package com.example.rmp_zd7_v8_savitsin

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность базы данных для хранения типов мебели (справочник)
@Entity(tableName = "furniture_types")
data class FurnitureType(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)
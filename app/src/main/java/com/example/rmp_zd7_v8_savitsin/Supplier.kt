package com.example.rmp_zd7_v8_savitsin

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность поставщика
@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)
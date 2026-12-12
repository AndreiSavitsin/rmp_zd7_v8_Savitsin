package com.example.rmp_zd7_v8_savitsin

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность детали (гайка, болт и т.д.)
@Entity(tableName = "parts")
data class Part(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val specification: String
)
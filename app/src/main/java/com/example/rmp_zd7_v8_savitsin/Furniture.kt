package com.example.rmp_zd7_v8_savitsin

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность предмета мебели
@Entity(tableName = "furniture")
data class Furniture(
    @PrimaryKey(autoGenerate = true)
    val orderNumber: Long = 0,

    @ColumnInfo(name = "typeFurniture")
    var typeFurniture: String,

    @ColumnInfo(name = "itemsFurniture")
    var itemsFurniture: String,

    @ColumnInfo(name = "client")
    var client: String,

    @ColumnInfo(name = "supplier")
    var supplier: String = "",

    @ColumnInfo(name = "imageUrl")
    var imageUrl: String = ""
)
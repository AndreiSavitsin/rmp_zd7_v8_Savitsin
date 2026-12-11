package com.example.rmp_zd7_v8_savitsin

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "furniture")
data class Furniture(
    @PrimaryKey(autoGenerate = true)
    val orderNumber: Long = 0,

    @ColumnInfo(name = "typeFurniture")
    var typeFurniture: String,

    @ColumnInfo(name = "itemsFurniture")
    var itemsFurniture: String,

    @ColumnInfo(name = "partTypes")
    var partTypes: String,

    @ColumnInfo(name = "partSpecifications")
    var partSpecification: String,

    @ColumnInfo(name = "partsSuppliers")
    var partsSuppliers: String,

    @ColumnInfo(name = "client")
    var client: String
)

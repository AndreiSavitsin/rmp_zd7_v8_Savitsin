package com.example.rmp_zd7_v8_savitsin

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Таблица связи между мебелью и деталями (многие-ко-многим)
@Entity(
    tableName = "furniture_part_cross_ref",
    primaryKeys = ["orderNumber", "partId"],
    foreignKeys = [
        ForeignKey(entity = Furniture::class, parentColumns = ["orderNumber"], childColumns = ["orderNumber"]),
        ForeignKey(entity = Part::class, parentColumns = ["id"], childColumns = ["partId"])
    ],
    indices = [Index("partId")]
)
data class FurniturePartCrossRef(
    val orderNumber: Long,
    val partId: Long
)
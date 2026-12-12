package com.example.rmp_zd7_v8_savitsin

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Таблица связи между поставщиками и деталями (многие-ко-многим)
@Entity(
    tableName = "supplier_part_cross_ref",
    primaryKeys = ["supplierId", "partId"],
    foreignKeys = [
        ForeignKey(entity = Supplier::class, parentColumns = ["id"], childColumns = ["supplierId"]),
        ForeignKey(entity = Part::class, parentColumns = ["id"], childColumns = ["partId"])
    ],
    indices = [Index("partId")]
)
data class SupplierPartCrossRef(
    val supplierId: Long,
    val partId: Long
)
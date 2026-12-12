package com.example.rmp_zd7_v8_savitsin

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// Класс для получения мебели вместе с её деталями
data class FurnitureWithDetails(
    @Embedded val furniture: Furniture,
    @Relation(
        parentColumn = "orderNumber",
        entityColumn = "id",
        associateBy = Junction(FurniturePartCrossRef::class, parentColumn = "orderNumber", entityColumn = "partId")
    )
    val parts: List<Part>
)
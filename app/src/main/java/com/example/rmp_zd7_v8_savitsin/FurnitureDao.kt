package com.example.rmp_zd7_v8_savitsin

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// DAO для работы с мебелью, деталями и связями
@Dao
interface FurnitureDao {
    // Добавляет новую мебель и возвращает ее ID
    @Insert
    suspend fun insert(furniture: Furniture) : Long

    // Обновляет данные мебели
    @Update
    suspend fun update(furniture: Furniture)

    // Удаляет мебель
    @Delete
    suspend fun delete(furniture: Furniture)

    // Удаляет всю мебель
    @Query("DELETE FROM furniture")
    suspend fun deleteAll()

    // Возвращает поток всей мебели
    @Query("SELECT * FROM furniture ORDER BY orderNumber DESC")
    fun getAll(): Flow<List<Furniture>>

    // Сортировка по типу мебели (по названию)
    @Query("SELECT * FROM furniture ORDER BY typeFurniture ASC")
    fun getGroupedByType(): Flow<List<Furniture>>

    // Сортировка по типу детали (через JOIN с таблицей parts)
    @Query("""
        SELECT DISTINCT furniture.* FROM furniture 
        INNER JOIN furniture_part_cross_ref ON furniture.orderNumber = furniture_part_cross_ref.orderNumber 
        INNER JOIN parts ON furniture_part_cross_ref.partId = parts.id 
        ORDER BY parts.name ASC
    """)
    fun getGroupedByPartType(): Flow<List<Furniture>>

    // Ищет мебель по имени поставщика через JOIN
    @Query("""
        SELECT DISTINCT furniture.* FROM furniture 
        INNER JOIN furniture_part_cross_ref ON furniture.orderNumber = furniture_part_cross_ref.orderNumber 
        INNER JOIN supplier_part_cross_ref ON furniture_part_cross_ref.partId = supplier_part_cross_ref.partId 
        INNER JOIN suppliers ON supplier_part_cross_ref.supplierId = suppliers.id 
        WHERE suppliers.name LIKE '%' || :supplier || '%'
    """)
    fun searchBySupplier(supplier: String): Flow<List<Furniture>>

    // Возвращает мебель вместе с её деталями
    @Transaction
    @Query("SELECT * FROM furniture")
    fun getFurnitureWithDetails(): Flow<List<FurnitureWithDetails>>

    // Возвращает поставщиков для конкретной мебели (через детали)
    @Query("""
        SELECT DISTINCT suppliers.* FROM suppliers
        INNER JOIN supplier_part_cross_ref ON suppliers.id = supplier_part_cross_ref.supplierId
        INNER JOIN furniture_part_cross_ref ON supplier_part_cross_ref.partId = furniture_part_cross_ref.partId
        WHERE furniture_part_cross_ref.orderNumber = :orderNumber
    """)
    fun getSuppliersForFurnitureFlow(orderNumber: Long): Flow<List<Supplier>>

    // Очищает связи мебели с деталями
    @Query("DELETE FROM furniture_part_cross_ref WHERE orderNumber = :orderNumber")
    suspend fun clearFurnitureParts(orderNumber: Long)

    // Очищает связи деталей с поставщиками для конкретной мебели
    @Query("DELETE FROM supplier_part_cross_ref WHERE partId IN (SELECT partId FROM furniture_part_cross_ref WHERE orderNumber = :orderNumber)")
    suspend fun clearSupplierPartsForFurniture(orderNumber: Long)

    // Добавляет тип мебели
    @Insert
    suspend fun insertType(type: FurnitureType)

    // Возвращает поток всех типов мебели
    @Query("SELECT * FROM furniture_types")
    fun getAllTypes(): Flow<List<FurnitureType>>

    // Обновляет тип мебели
    @Update
    suspend fun updateType(type: FurnitureType)

    // Удаляет тип мебели
    @Delete
    suspend fun deleteType(type: FurnitureType)

    // Добавляет деталь и возвращает ее ID
    @Insert
    suspend fun insertPart(part: Part): Long

    // Возвращает поток всех деталей
    @Query("SELECT * FROM parts")
    fun getAllParts(): Flow<List<Part>>

    // Удаляет деталь
    @Delete
    suspend fun deletePart(part: Part)

    // Добавляет связь между мебелью и деталью
    @Insert
    suspend fun insertFurniturePartCrossRef(crossRef: FurniturePartCrossRef)

    // Добавляет связь между поставщиком и деталью
    @Insert
    suspend fun insertSupplierPartCrossRef(crossRef: SupplierPartCrossRef)
}
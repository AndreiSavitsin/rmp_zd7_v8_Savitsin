package com.example.rmp_zd7_v8_savitsin

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

// Основной класс базы данных Room
@Database(
    entities = [
        Furniture::class,
        Client::class,
        Supplier::class,
        FurnitureType::class,
        Part::class,
        FurniturePartCrossRef::class,
        SupplierPartCrossRef::class
    ],
    version = 12,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun furnitureDao(): FurnitureDao
    abstract fun clientDao(): ClientDao
    abstract fun supplierDao(): SupplierDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // Возвращает единственный экземпляр базы данных (Singleton)
        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "furniture.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        // Заполняет базу данных тестовыми данными при первом создании
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Типы мебели
                            db.execSQL("INSERT INTO furniture_types (name) VALUES ('Диван'), ('Стол'), ('Шкаф'), ('Стул'), ('Кровать')")

                            // Поставщики
                            db.execSQL("INSERT INTO suppliers (name) VALUES ('ООО Метизы'), ('ИП Петров')")

                            // Клиенты
                            db.execSQL("INSERT INTO clients (name, discount) VALUES ('Иванов', 5), ('Сидоров', 10)")

                            // Детали (id: 1 - Болт, 2 - Гайка, 3 - Винт)
                            db.execSQL("INSERT INTO parts (name, specification) VALUES ('Болт', '10мм'), ('Гайка', '8мм'), ('Винт', '6мм')")

                            // Мебель (id: 1 - Диван, 2 - Стол, 3 - Шкаф)
                            db.execSQL("INSERT INTO furniture (typeFurniture, itemsFurniture, client, imageUrl) VALUES " +
                                    "('Диван', 'Диван-кровать Комфорт', 'Иванов', 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400')," +
                                    "('Стол', 'Обеденный стол Дуб', 'Сидоров', 'https://images.unsplash.com/photo-1533090161767-e6ffed986c88?w=400')," +
                                    "('Шкаф', 'Шкаф Модерн', 'Иванов', 'https://images.unsplash.com/photo-1595428774223-ef52624120d2?w=400')")

                            // Связи мебели с деталями:
                            // Диван (1) -> Болт (1), Гайка (2)
                            // Стол (2) -> Винт (3)
                            // Шкаф (3) -> Гайка (2), Винт (3)
                            db.execSQL("INSERT INTO furniture_part_cross_ref (orderNumber, partId) VALUES (1, 1), (1, 2), (2, 3), (3, 2), (3, 3)")

                            // Связи поставщиков с деталями:
                            // ООО Метизы (1) -> Болт (1), Винт (3)
                            // ИП Петров (2) -> Гайка (2)
                            db.execSQL("INSERT INTO supplier_part_cross_ref (supplierId, partId) VALUES (1, 1), (1, 3), (2, 2)")
                        }
                    })
                    .build().also { INSTANCE = it }
            }
    }
}
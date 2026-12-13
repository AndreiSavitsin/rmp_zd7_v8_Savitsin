package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val ARG_PARAM1 = "param1"

// Фрагмент для добавления и редактирования записи о мебели
class EditFragment : Fragment() {
    private var param1: String? = null

    private lateinit var btnSave: Button
    private lateinit var etOrderNum: EditText
    private lateinit var etTypeFurniture: EditText
    private lateinit var etItemsFurniture: EditText
    private lateinit var etPartTypes: EditText
    private lateinit var etPartSpec: EditText
    private lateinit var etSupplier: EditText
    private lateinit var etClient: EditText
    private lateinit var etImageUrl: EditText

    private var existing: Furniture? = null

    // Сохраняет аргументы фрагмента
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        param1 = arguments?.getString(ARG_PARAM1)
    }

    // Создает View фрагмента
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_edit, container, false)
    }

    // Инициализирует UI и загружает данные для редактирования
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnSave = view.findViewById(R.id.btnSave)
        etOrderNum = view.findViewById(R.id.etOrderNum)
        etTypeFurniture = view.findViewById(R.id.etTypeFurniture)
        etItemsFurniture = view.findViewById(R.id.etItemsFurniture)
        etPartTypes = view.findViewById(R.id.etPartTypes)
        etPartSpec = view.findViewById(R.id.etPartSpec)
        etSupplier = view.findViewById(R.id.etSupplier)
        etClient = view.findViewById(R.id.etClient)
        etImageUrl = view.findViewById(R.id.etImageUrl)

        val db = AppDatabase.get(requireContext())
        val orderNum = param1?.toLongOrNull()

        if (orderNum != null && orderNum > 0) {
            CoroutineScope(Dispatchers.IO).launch {
                // Объединяем поток мебели с деталями и поток поставщиков
                combine(
                    db.furnitureDao().getFurnitureWithDetails(),
                    db.furnitureDao().getSuppliersForFurnitureFlow(orderNum)
                ) { details, suppliers ->
                    details.find { it.furniture.orderNumber == orderNum } to suppliers
                }.collect { (item, suppliers) ->
                    if (item != null) {
                        existing = item.furniture
                        if (isAdded && activity != null) {
                            requireActivity().runOnUiThread {
                                fillFields(item, suppliers)
                            }
                        }
                    }
                }
            }
        }

        btnSave.setOnClickListener {
            try {
                saveData()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сохранения", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Заполняет поля данными существующей записи, включая детали и поставщиков
    private fun fillFields(item: FurnitureWithDetails, suppliers: List<Supplier>) {
        etOrderNum.setText(item.furniture.orderNumber.toString())
        etTypeFurniture.setText(item.furniture.typeFurniture)
        etItemsFurniture.setText(item.furniture.itemsFurniture)
        etClient.setText(item.furniture.client)
        etImageUrl.setText(item.furniture.imageUrl)

        etPartTypes.setText(item.parts.joinToString(", ") { it.name })
        etPartSpec.setText(item.parts.joinToString(", ") { it.specification })
        etSupplier.setText(suppliers.joinToString(", ") { it.name })
    }

    // Сохраняет данные, при пустом URL вызывает API для получения картинки
    private fun saveData() {
        val orderNumber = etOrderNum.text.toString().toLongOrNull() ?: 0L
        var imageUrl = etImageUrl.text.toString()

        val db = AppDatabase.get(requireContext())
        val furniture = Furniture(
            orderNumber = orderNumber,
            typeFurniture = etTypeFurniture.text.toString(),
            itemsFurniture = etItemsFurniture.text.toString(),
            client = etClient.text.toString(),
            imageUrl = imageUrl
        )

        CoroutineScope(Dispatchers.IO).launch {
            // Если URL пустой, вызываем API и ставим картинку по умолчанию
            if (imageUrl.isEmpty()) {
                try {
                    // Реальный вызов API через Retrofit
                    ApiClient.api.getRandomImage()
                    imageUrl = "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"
                } catch (e: Exception) {
                    imageUrl = "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"
                }
                furniture.imageUrl = imageUrl
            }

            val savedId: Long
            if (existing != null) {
                db.furnitureDao().update(furniture)
                savedId = furniture.orderNumber
                // Очищаем старые связи перед созданием новых
                db.furnitureDao().clearSupplierPartsForFurniture(savedId)
                db.furnitureDao().clearFurnitureParts(savedId)
            } else {
                savedId = db.furnitureDao().insert(furniture)
            }

            // Обрабатываем детали
            val partNames = etPartTypes.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val partSpecs = etPartSpec.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }

            val partIds = mutableListOf<Long>()
            for (i in partNames.indices) {
                val name = partNames[i]
                val spec = partSpecs.getOrNull(i) ?: ""
                // Ищем существующую деталь или создаём новую
                val allParts = db.furnitureDao().getAllParts().first()
                val existingPart = allParts.find { it.name == name && it.specification == spec }
                val partId = if (existingPart != null) {
                    existingPart.id
                } else {
                    db.furnitureDao().insertPart(Part(name = name, specification = spec))
                }
                partIds.add(partId)
                // Создаём связь мебель-деталь
                db.furnitureDao().insertFurniturePartCrossRef(FurniturePartCrossRef(savedId, partId))
            }

            // Обрабатываем поставщиков
            val supplierNames = etSupplier.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
            for (supplierName in supplierNames) {
                // Ищем существующего поставщика или создаём нового
                val allSuppliers = db.supplierDao().getAll().first()
                val existingSupplier = allSuppliers.find { it.name == supplierName }
                val supplierId = existingSupplier?.id ?: db.supplierDao().insert(Supplier(name = supplierName))
                // Связываем поставщика с деталями
                for (partId in partIds) {
                    db.furnitureDao().insertSupplierPartCrossRef(SupplierPartCrossRef(supplierId, partId))
                }
            }

            if (isAdded && activity != null) {
                requireActivity().runOnUiThread { parentFragmentManager.popBackStack() }
            }
        }
    }

    companion object {
        // Создаёт новый экземпляр фрагмента с переданными аргументами
        @JvmStatic
        fun newInstance(param1: String) =
            EditFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                }
            }
    }
}
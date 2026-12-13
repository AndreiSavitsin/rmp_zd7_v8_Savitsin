package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// Фрагмент для управления справочниками: типами мебели, поставщиками и клиентами
class ManageFragment : Fragment() {
    private lateinit var btnAddSupplier: Button
    private lateinit var btnAddClient: Button
    private lateinit var btnAddType: Button
    private lateinit var containerSuppliers: LinearLayout
    private lateinit var containerClients: LinearLayout
    private lateinit var containerTypes: LinearLayout

    // Создает View фрагмента
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_manage, container, false)
    }

    // Инициализирует UI и загружает данные для всех трех справочников
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnAddSupplier = view.findViewById(R.id.btnAddSupplier)
        btnAddClient = view.findViewById(R.id.btnAddClient)
        btnAddType = view.findViewById(R.id.btnAddType)
        containerSuppliers = view.findViewById(R.id.containerSuppliers)
        containerClients = view.findViewById(R.id.containerClients)
        containerTypes = view.findViewById(R.id.containerTypes)

        val db = AppDatabase.get(requireContext())

        // Загрузка типов мебели
        CoroutineScope(Dispatchers.IO).launch {
            db.furnitureDao().getAllTypes().collectLatest { list ->
                if (isAdded && activity != null) {
                    requireActivity().runOnUiThread {
                        containerTypes.removeAllViews()
                        list.forEach { type ->
                            addRow(
                                container = containerTypes,
                                text = type.name,
                                editValue = type.name,
                                onEdit = { newName ->
                                    CoroutineScope(Dispatchers.IO).launch {
                                        db.furnitureDao().updateType(type.copy(name = newName))
                                    }
                                },
                                onDelete = {
                                    CoroutineScope(Dispatchers.IO).launch { db.furnitureDao().deleteType(type) }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Загрузка поставщиков
        CoroutineScope(Dispatchers.IO).launch {
            db.supplierDao().getAll().collectLatest { list ->
                if (isAdded && activity != null) {
                    requireActivity().runOnUiThread {
                        containerSuppliers.removeAllViews()
                        list.forEach { supplier ->
                            addRow(
                                container = containerSuppliers,
                                text = supplier.name,
                                editValue = supplier.name,
                                onEdit = { newName ->
                                    CoroutineScope(Dispatchers.IO).launch {
                                        db.supplierDao().update(supplier.copy(name = newName))
                                    }
                                },
                                onDelete = {
                                    CoroutineScope(Dispatchers.IO).launch { db.supplierDao().delete(supplier) }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Загрузка клиентов
        CoroutineScope(Dispatchers.IO).launch {
            db.clientDao().getAll().collectLatest { list ->
                if (isAdded && activity != null) {
                    requireActivity().runOnUiThread {
                        containerClients.removeAllViews()
                        list.forEach { client ->
                            addRow(
                                container = containerClients,
                                text = "${client.name} (Скидка: ${client.discount}%)",
                                editValue = "${client.name} ${client.discount}",
                                onEdit = { newValue ->
                                    val parts = newValue.split(" ")
                                    val newName = parts.getOrNull(0) ?: client.name
                                    val newDiscount = parts.getOrNull(1)?.toIntOrNull() ?: client.discount
                                    CoroutineScope(Dispatchers.IO).launch {
                                        db.clientDao().update(client.copy(name = newName, discount = newDiscount))
                                    }
                                },
                                onDelete = {
                                    CoroutineScope(Dispatchers.IO).launch { db.clientDao().delete(client) }
                                }
                            )
                        }
                    }
                }
            }
        }

        btnAddSupplier.setOnClickListener {
            val input = EditText(requireContext())
            AlertDialog.Builder(requireContext()).setTitle("Новый поставщик").setView(input)
                .setPositiveButton("Добавить") { _, _ ->
                    if (input.text.isNotEmpty()) CoroutineScope(Dispatchers.IO).launch { db.supplierDao().insert(Supplier(name = input.text.toString())) }
                }.setNegativeButton("Отмена", null).show()
        }

        btnAddClient.setOnClickListener {
            val input = EditText(requireContext())
            input.hint = "Иван 10"
            AlertDialog.Builder(requireContext()).setTitle("Новый клиент").setView(input)
                .setPositiveButton("Добавить") { _, _ ->
                    val parts = input.text.toString().split(" ")
                    if (parts.isNotEmpty()) {
                        val name = parts[0]
                        val discount = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        CoroutineScope(Dispatchers.IO).launch { db.clientDao().insert(Client(name = name, discount = discount)) }
                    }
                }.setNegativeButton("Отмена", null).show()
        }

        btnAddType.setOnClickListener {
            val input = EditText(requireContext())
            AlertDialog.Builder(requireContext()).setTitle("Новый тип мебели").setView(input)
                .setPositiveButton("Добавить") { _, _ ->
                    if (input.text.isNotEmpty()) CoroutineScope(Dispatchers.IO).launch { db.furnitureDao().insertType(FurnitureType(name = input.text.toString())) }
                }.setNegativeButton("Отмена", null).show()
        }
    }

    // Создает строку списка (текст + кнопки "Изм" и "Удалить" в стиле приложения)
    private fun addRow(
        container: LinearLayout,
        text: String,
        editValue: String,
        onEdit: (String) -> Unit,
        onDelete: () -> Unit
    ) {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            setPadding(0, 8, 0, 8)
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val tv = TextView(requireContext()).apply {
            this.text = text
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnEdit = AppCompatButton(requireContext()).apply {
            this.text = "Изм"
            textSize = 12f
            setTextColor(requireContext().getColor(R.color.white))
            setBackgroundResource(R.drawable.button)
            minHeight = 0
            minimumHeight = 0
            layoutParams = LinearLayout.LayoutParams(150, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener {
                val input = EditText(requireContext())
                input.setText(editValue)
                AlertDialog.Builder(requireContext())
                    .setTitle("Редактировать")
                    .setView(input)
                    .setPositiveButton("Сохранить") { _, _ ->
                        onEdit(input.text.toString())
                    }.setNegativeButton("Отмена", null).show()
            }
        }

        val btnDel = AppCompatButton(requireContext()).apply {
            this.text = "Удалить"
            textSize = 12f
            setTextColor(requireContext().getColor(R.color.white))
            setBackgroundResource(R.drawable.button)
            minHeight = 0
            minimumHeight = 0
            layoutParams = LinearLayout.LayoutParams(250, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Удалить?")
                    .setMessage(text)
                    .setPositiveButton("Да") { _, _ -> onDelete() }
                    .setNegativeButton("Нет", null).show()
            }
        }

        row.addView(tv)
        row.addView(btnEdit)
        row.addView(btnDel)
        container.addView(row)
    }
}
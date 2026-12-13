package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val ARG_PARAM1 = "param1"

// Фрагмент каталога для работника с функциями CRUD
class ListInfoFragment : Fragment() {
    private var param1: String? = null
    private lateinit var btnAdd: Button
    private lateinit var btnEdit: Button
    private lateinit var btnDel: Button
    private lateinit var btnDetails: Button
    private lateinit var etSearch: EditText
    private lateinit var spinnerGroup: Spinner
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FurnitureAdapter
    private var selected: Furniture? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_list_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnAdd = view.findViewById(R.id.btnAdd)
        btnEdit = view.findViewById(R.id.btnEdit)
        btnDel = view.findViewById(R.id.btnDel)
        btnDetails = view.findViewById(R.id.btnDetails)
        etSearch = view.findViewById(R.id.etSearch)
        spinnerGroup = view.findViewById(R.id.spinnerGroup)
        recyclerView = view.findViewById(R.id.recyclerView)

        adapter = FurnitureAdapter { furniture -> selected = furniture }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadData("", 0)

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadData(s.toString(), spinnerGroup.selectedItemPosition)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        spinnerGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadData(etSearch.text.toString(), position)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnAdd.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(EditFragment())
        }

        btnEdit.setOnClickListener {
            val item = selected ?: return@setOnClickListener Toast.makeText(requireContext(), "Выберите элемент", Toast.LENGTH_SHORT).show()
            val fragment = EditFragment().apply { arguments = Bundle().apply { putString(ARG_PARAM1, item.orderNumber.toString()) } }
            (activity as? MainActivity)?.replaceFragment(fragment)
        }

        btnDel.setOnClickListener {
            val item = selected ?: return@setOnClickListener Toast.makeText(requireContext(), "Выберите элемент", Toast.LENGTH_SHORT).show()
            AlertDialog.Builder(requireContext())
                .setTitle("Удалить?")
                .setMessage(item.typeFurniture)
                .setPositiveButton("Да") { _, _ ->
                    CoroutineScope(Dispatchers.IO).launch {
                        AppDatabase.get(requireContext()).furnitureDao().delete(item)
                        if (isAdded) requireActivity().runOnUiThread { adapter.setSelected(-1); selected = null }
                    }
                }.setNegativeButton("Нет", null).show()
        }

        btnDetails.setOnClickListener {
            val item = selected ?: return@setOnClickListener Toast.makeText(requireContext(), "Выберите элемент", Toast.LENGTH_SHORT).show()
            val fragment = DetailFragment().apply { arguments = Bundle().apply { putString(ARG_PARAM1, item.orderNumber.toString()) } }
            (activity as? MainActivity)?.replaceFragment(fragment)
        }
    }

    // Загружает данные из БД с учетом группировки
    private fun loadData(query: String, groupMode: Int) {
        val db = AppDatabase.get(requireContext())
        CoroutineScope(Dispatchers.IO).launch {
            val flow: Flow<List<Furniture>> = if (query.isNotEmpty()) {
                db.furnitureDao().searchBySupplier(query)
            } else {
                when (groupMode) {
                    1 -> db.furnitureDao().getGroupedByType()
                    2 -> db.furnitureDao().getGroupedByPartType()
                    else -> db.furnitureDao().getAll()
                }
            }
            flow.collectLatest { list ->
                if (isAdded && activity != null) requireActivity().runOnUiThread { adapter.submitList(list) }
            }
        }
    }
}
package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// Фрагмент каталога мебели для клиента (только просмотр)
class ClientCatalogFragment : Fragment() {
    private lateinit var adapter: FurnitureAdapter
    private var selected: Furniture? = null
    private var containerId: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_list_info, container, false)
    }

    // Инициализация UI и настройка адаптера с данными из БД
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        containerId = (view.parent as View).id

        view.findViewById<View>(R.id.btnAdd)?.visibility = View.GONE
        view.findViewById<View>(R.id.btnEdit)?.visibility = View.GONE
        view.findViewById<View>(R.id.btnDel)?.visibility = View.GONE
        view.findViewById<View>(R.id.spinnerGroup)?.visibility = View.GONE
        view.findViewById<View>(R.id.etSearch)?.visibility = View.GONE

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        adapter = FurnitureAdapter { furniture ->
            selected = furniture
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Обработчик кнопки "Инфо" для просмотра деталей
        view.findViewById<View>(R.id.btnDetails)?.setOnClickListener {
            val item = selected
            if (item == null) {
                Toast.makeText(requireContext(), "Сначала выберите мебель из списка", Toast.LENGTH_SHORT).show()
            } else {
                val fragment = DetailFragment().apply {
                    arguments = Bundle().apply {
                        putString("param1", item.orderNumber.toString())
                    }
                }
                parentFragmentManager.beginTransaction()
                    .replace(containerId, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }

        val db = AppDatabase.get(requireContext())
        CoroutineScope(Dispatchers.IO).launch {
            db.furnitureDao().getAll().collectLatest { list ->
                if (isAdded && activity != null) {
                    requireActivity().runOnUiThread { adapter.submitList(list) }
                }
            }
        }
    }
}
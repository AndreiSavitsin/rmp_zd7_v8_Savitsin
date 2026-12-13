package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val ARG_PARAM1 = "param1"

class DetailFragment : Fragment() {
    private var param1: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        param1 = arguments?.getString(ARG_PARAM1)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBackDetail)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val db = AppDatabase.get(requireContext())
        val orderNum = param1?.toLongOrNull()
        if (orderNum != null) {
            CoroutineScope(Dispatchers.IO).launch {
                db.furnitureDao().getFurnitureWithDetails().collect { list ->
                    val item = list.find { it.furniture.orderNumber == orderNum }
                    if (item != null && isAdded && activity != null) {
                        requireActivity().runOnUiThread {
                            view.findViewById<TextView>(R.id.tvOrderNum).text = item.furniture.orderNumber.toString()
                            view.findViewById<TextView>(R.id.tvTypeFurniture).text = item.furniture.typeFurniture
                            view.findViewById<TextView>(R.id.tvItemsFurniture).text = item.furniture.itemsFurniture
                            view.findViewById<TextView>(R.id.tvDetailFurniture).text = item.parts.joinToString(", ") { it.name }
                            view.findViewById<TextView>(R.id.tvDetailSpec).text = item.parts.joinToString(", ") { it.specification }
                            view.findViewById<TextView>(R.id.tvSupplier).text = item.furniture.supplier // Берем из поля
                            view.findViewById<TextView>(R.id.tvClient).text = item.furniture.client

                            val imageView = view.findViewById<ImageView>(R.id.ivDetailImage)
                            if (item.furniture.imageUrl.isNotEmpty()) {
                                try {
                                    Picasso.get().load(item.furniture.imageUrl).placeholder(R.drawable.ic_launcher_background).into(imageView)
                                } catch (e: Exception) {
                                    imageView.setImageResource(R.drawable.ic_launcher_background)
                                }
                            } else {
                                imageView.setImageResource(R.drawable.ic_launcher_background)
                            }
                        }
                    }
                }
            }
        }
    }
}
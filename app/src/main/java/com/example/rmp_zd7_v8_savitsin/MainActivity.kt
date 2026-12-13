package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commit
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

// Главная активность с каруселью навигации
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val items = listOf("Вход", "Каталог", "Справочники")

        viewPager.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_carousel, parent, false)
                return object : RecyclerView.ViewHolder(view) {
                    val tv: TextView = view.findViewById(R.id.tvCarousel)
                }
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val tv = holder.itemView.findViewById<TextView>(R.id.tvCarousel)
                tv.text = items[position]
                holder.itemView.setOnClickListener {
                    when (position) {
                        0 -> replaceFragment(LoginFragment())
                        1 -> replaceFragment(ListInfoFragment())
                        2 -> replaceFragment(ManageFragment())
                    }
                }
            }

            override fun getItemCount() = items.size
        }

        if (supportFragmentManager.findFragmentById(R.id.fragment_container_view) == null) {
            replaceFragment(LoginFragment())
        }
    }

    // Заменяет текущий фрагмент на новый
    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.commit {
            replace(R.id.fragment_container_view, fragment)
            addToBackStack(null)
        }
    }
}
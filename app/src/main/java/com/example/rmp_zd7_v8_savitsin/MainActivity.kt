package com.example.rmp_zd7_v8_savitsin

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commit

// Главная активность с навигационной панелью на MotionLayout
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val card1 = findViewById<TextView>(R.id.card1)
        val card2 = findViewById<TextView>(R.id.card2)
        val card3 = findViewById<TextView>(R.id.card3)

        card1.setOnClickListener { replaceFragment(LoginFragment()) }
        card2.setOnClickListener { replaceFragment(ListInfoFragment()) }
        card3.setOnClickListener { replaceFragment(ManageFragment()) }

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
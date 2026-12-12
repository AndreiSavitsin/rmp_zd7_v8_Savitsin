package com.example.rmp_zd7_v8_savitsin

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.commit

// Фрагмент авторизации с выбором роли и сохранением в SharedPreferences
class LoginFragment : Fragment() {
    private lateinit var login: EditText
    private lateinit var pass: EditText
    private lateinit var btnLogin: Button
    private lateinit var spinMode: Spinner
    private lateinit var ed: SharedPreferences.Editor
    private lateinit var sp: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    // Инициализация полей и обработка нажатия кнопки "Войти"
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        login = view.findViewById(R.id.etInputLogin)
        pass = view.findViewById(R.id.etInputPass)
        btnLogin = view.findViewById(R.id.btnLogin)
        spinMode = view.findViewById(R.id.spinMode)

        sp = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)
        ed = sp.edit()

        btnLogin.setOnClickListener {
            if (login.text.toString() == "" || pass.text.toString() == "") {
                showError("Заполните логин и пароль")
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(login.text.toString()).matches()) {
                showError("Введите корректный email")
                return@setOnClickListener
            }

            val savedPass = sp.getString("user_${login.text}", null)
            if (savedPass == null) {
                ed.putString("user_${login.text}", pass.text.toString())
                ed.apply()
                openNext()
            } else if (savedPass == pass.text.toString()) {
                openNext()
            } else {
                showError("Неверный пароль")
            }
        }
    }

    // Показывает диалоговое окно с сообщением об ошибке
    private fun showError(msg: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Ошибка")
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }

    // Открывает нужный фрагмент в зависимости от выбранной роли
    private fun openNext() {
        val role = spinMode.selectedItemPosition
        val sp = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)
        sp.edit().putInt("role", role).apply()

        when(role) {
            0 -> {
                parentFragmentManager.commit {
                    replace(R.id.fragment_container_view, ListInfoFragment())
                    addToBackStack(null)
                }
            }
            1 -> {
                parentFragmentManager.commit {
                    replace(R.id.fragment_container_view, ClientCatalogFragment())
                    addToBackStack(null)
                }
            }
            2 -> {
                parentFragmentManager.commit {
                    replace(R.id.fragment_container_view, ManageFragment())
                    addToBackStack(null)
                }
            }
            else -> Toast.makeText(requireContext(), "Выберите роль", Toast.LENGTH_SHORT).show()
        }
    }
}
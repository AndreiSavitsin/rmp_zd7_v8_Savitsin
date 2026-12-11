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

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [LoginFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class LoginFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var login: EditText
    private lateinit var pass: EditText
    private lateinit var btnLogin: Button
    private lateinit var spinMode: Spinner

    private lateinit var ed: SharedPreferences.Editor
    private lateinit var sp: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        login = view.findViewById(R.id.etInputLogin)
        pass = view.findViewById(R.id.etInputPass)

        btnLogin = view.findViewById(R.id.btnLogin)
        spinMode = view.findViewById(R.id.spinMode)

        sp = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)

        ed = sp.edit()

        btnLogin.setOnClickListener {
            if (login.text.toString() == "" || pass.text.toString() == "")
            {
                AlertDialog.Builder(requireContext())
                    .setTitle("Ошибка")
                    .setMessage("Заполните логин и пароль")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }

            val savedPass = sp.getString("user_${login.text}", null)

            if (savedPass == null)
            {
                ed.putString("user_${login.text}", pass.text.toString())
                ed.apply()
                openNext()
            }
            else if (savedPass == pass.text.toString())
            {
                openNext()
            }
            else
            {
                AlertDialog.Builder(requireContext())
                    .setTitle("Ошибка")
                    .setMessage("Неверный пароль")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    private fun openNext()
    {
        when(spinMode.selectedItemPosition) {
            0 -> {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container_view, ListInfoFragment())
                    .addToBackStack(null)
                    .commit()
            }
            1 -> {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container_view, EditFragment())
                    .addToBackStack(null)
                    .commit()
            }
            2 -> {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container_view, ListInfoFragment())
                    .addToBackStack(null)
                    .commit()
            }
            else -> {
                Toast.makeText(requireContext(), "Выберите режим", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment LoginFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            LoginFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
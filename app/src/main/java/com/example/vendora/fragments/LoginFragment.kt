package com.example.vendora.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.vendora.R
import com.example.vendora.database.AppDatabase
import com.example.vendora.entities.Location
import com.example.vendora.entities.User
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Views
        etEmail = view.findViewById(R.id.etEmail)
        etPassword = view.findViewById(R.id.etPassword)
        btnLogin = view.findViewById(R.id.btnLogin)

        //  Back Press → Exit App
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner
        ) {
            requireActivity().finish()
        }

        // Initialize Database
        db = AppDatabase.getDatabase(requireContext())

        lifecycleScope.launch {

            val users = db.userDao().getAll()

            if (users.isEmpty()) {

                val locations = db.locationDao().getAll()

                val mainLocationId = if (locations.isEmpty()) {
                    db.locationDao().insert(
                        Location(
                            name = "Main Branch",
                            address = "Default Address"
                        )
                    )
                } else {
                    locations.first().id.toLong()
                }

                db.userDao().insert(
                    User(
                        name = "Super Admin",
                        email = "admin@pos.com",
                        password = "1234",
                        role = "Admin",
                        locationId = mainLocationId
                    )
                )
            }
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter credentials", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = db.userDao().login(email, password)
                if (user != null) {

                    val action =
                        LoginFragmentDirections.actionLoginFragmentToDashboardFragment(
                            role = user.role,
                            userId = user.id,
                            locationId = user.locationId.toInt()
                        )

                    findNavController().navigate(action)

                } else {
                    Toast.makeText(requireContext(), "Invalid Credentials", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
package com.example.vendora.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.adapters.UserAdapter
import com.example.vendora.database.AppDatabase
import com.example.vendora.entities.Location
import com.example.vendora.entities.User
import kotlinx.coroutines.launch

class UsersFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: UserAdapter

    private val userList = mutableListOf<User>()
    private val locationList = mutableListOf<Location>()

    private val args: UsersFragmentArgs by navArgs()

    private lateinit var currentRole: String
    private var currentLocationId: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_users, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())

        // Safe Args
        currentRole = args.role
        currentLocationId = args.locationId

        val spLocation = view.findViewById<Spinner>(R.id.spLocation)
        val spRole = view.findViewById<Spinner>(R.id.spRole)
        val btnAdd = view.findViewById<Button>(R.id.btnAddUser)
        val rvUsers = view.findViewById<RecyclerView>(R.id.rvUsers)

        //  Role Restrictions
        if (currentRole != "Admin") {
            btnAdd.visibility = View.GONE
        }

        //  Hide location spinner for non-admin (Cashier / Manager)
        if (currentRole != "Admin") {
            spLocation.visibility = View.GONE
        }

        //  Setup Role Spinner
        val roles = arrayOf("Manager", "Cashier")
        spRole.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            roles
        )

        //  Setup RecyclerView
        adapter = UserAdapter(userList) { user ->
            if (currentRole == "Admin") {
                deleteUser(user)
            }
        }

        rvUsers.layoutManager = LinearLayoutManager(requireContext())
        rvUsers.adapter = adapter

        //  Load locations only for Admin
        if (currentRole == "Admin") {
            loadLocations(spLocation)
        }

        loadUsers()

        //  Add User
        btnAdd.setOnClickListener {

            if (currentRole != "Admin") return@setOnClickListener

            val locationIdToUse = locationList[spLocation.selectedItemPosition].id.toLong()

            val user = User(
                name = view.findViewById<EditText>(R.id.etName).text.toString(),
                email = view.findViewById<EditText>(R.id.etEmail).text.toString(),
                password = view.findViewById<EditText>(R.id.etPassword).text.toString(),
                role = spRole.selectedItem.toString(),
                locationId = locationIdToUse
            )

            lifecycleScope.launch {
                db.userDao().insert(user)
                loadUsers()
            }
        }
    }

    private fun loadLocations(spinner: Spinner) {
        lifecycleScope.launch {
            locationList.clear()
            locationList.addAll(db.locationDao().getAll())

            val names = locationList.map { it.name }

            spinner.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                names
            )
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun loadUsers() {
        lifecycleScope.launch {

            userList.clear()

            if (currentRole == "Admin") {
                userList.addAll(db.userDao().getAll())
            } else {
                userList.addAll(
                    db.userDao().getByLocation(currentLocationId)
                )
            }

            adapter.notifyDataSetChanged()
        }
    }

    private fun deleteUser(user: User) {

        lifecycleScope.launch {

            if (user.role == "Admin") {

                val adminCount = db.userDao().getAdminCount()

                if (adminCount <= 1) {
                    Toast.makeText(
                        requireContext(),
                        "Cannot delete last Admin user",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }
            }

            db.userDao().delete(user)
            loadUsers()
        }
    }
}
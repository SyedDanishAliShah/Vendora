package com.example.vendora.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.adapters.LocationAdapter
import com.example.vendora.database.AppDatabase
import com.example.vendora.entities.Location
import kotlinx.coroutines.launch

class LocationFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var rvLocations: RecyclerView
    private lateinit var adapter: LocationAdapter
    private var list = mutableListOf<Location>()

    private val args: LocationFragmentArgs by navArgs()
    private lateinit var role: String
    private var locationId: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_location, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())

        val etName = view.findViewById<EditText>(R.id.etLocationName)
        val etAddress = view.findViewById<EditText>(R.id.etLocationAddress)
        val btnAdd = view.findViewById<Button>(R.id.btnAddLocation)

        rvLocations = view.findViewById(R.id.rvLocations)
        adapter = LocationAdapter(list)
        rvLocations.layoutManager = LinearLayoutManager(requireContext())
        rvLocations.adapter = adapter
        role = args.role
        locationId = args.locationId.toLong()


        loadLocations()

        btnAdd.setOnClickListener {

            val name = etName.text.toString()
            val address = etAddress.text.toString()

            if (name.isEmpty() || address.isEmpty()) {
                Toast.makeText(requireContext(),"Fill all fields",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                db.locationDao().insert(Location(name = name, address = address))
                etName.text.clear()
                etAddress.text.clear()
                loadLocations()
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun loadLocations() {
        lifecycleScope.launch {
            list.clear()

            if (role == "Admin") {
                list.addAll(db.locationDao().getAll())
            } else {
                list.addAll(db.locationDao().getById(locationId))
            }

            adapter.notifyDataSetChanged()
        }
    }
}
package com.example.vendora.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.adapters.ProductAdapter
import com.example.vendora.database.AppDatabase
import com.example.vendora.database.ProductWithLocation
import com.example.vendora.entities.Location
import com.example.vendora.entities.Product
import com.example.vendora.entities.Supplier
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class ProductsFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: ProductAdapter
    private lateinit var rv: RecyclerView
    private lateinit var btnAdd: Button
    private lateinit var btnManageSuppliers: Button

    private var role: String = ""
    private var locationId: Int = 0

    private val args: ProductsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_products, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        db = AppDatabase.getDatabase(requireContext())

        rv = view.findViewById(R.id.rvProducts)
        btnAdd = view.findViewById(R.id.btnAddProduct)
        btnManageSuppliers = view.findViewById(R.id.btnManageSuppliers)

        rv.layoutManager = LinearLayoutManager(requireContext())

        role = args.role
        locationId = args.locationId

        adapter = ProductAdapter(
            listOf(),
            role,
            onEdit = { showProductDialog(it) },
            onDelete = { deleteProduct(it) }
        )

        rv.adapter = adapter

        if (role == "Cashier") {
            btnAdd.visibility = View.GONE
            btnManageSuppliers.visibility = View.GONE
        }

        btnAdd.setOnClickListener { showProductDialog(null) }
        btnManageSuppliers.setOnClickListener { showSupplierDialog() }

        loadProducts()
    }

    // ================= SUPPLIER DIALOG (RESTORED ORIGINAL) =================

    private fun showSupplierDialog() {

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_supplier, null)

        val etSupplierName = dialogView.findViewById<EditText>(R.id.etSupplierName)
        val etSupplierPhone = dialogView.findViewById<EditText>(R.id.etSupplierPhone)
        val etSupplierAddress = dialogView.findViewById<EditText>(R.id.etSupplierAddress)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btnSaveSupplier)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancelSupplier)

        val dialog = AlertDialog.Builder(requireContext(), R.style.RoundedDialog)
            .setView(dialogView)
            .create()

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {

            val name = etSupplierName.text.toString().trim()
            val phone = etSupplierPhone.text.toString().trim()
            val address = etSupplierAddress.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(requireContext(),
                    "Supplier name required",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val newSupplier = Supplier(
                    name = name,
                    phone = phone,
                    address = address
                )

                db.supplierDao().insert(newSupplier)

                Toast.makeText(requireContext(),
                    "Supplier added successfully",
                    Toast.LENGTH_SHORT).show()

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    // ================= LOAD PRODUCTS =================

    private fun loadProducts() {
        lifecycleScope.launch {

            val products = if (role == "Admin") {
                db.productDao().getAllWithLocation()
            } else {
                db.productDao().getAllByLocationWithName(locationId)
            }

            adapter.updateData(products)
        }
    }

    // ================= PRODUCT DIALOG =================

    private fun showProductDialog(productWithLocation: ProductWithLocation?) {

        val product = productWithLocation?.let {
            Product(
                id = it.id,
                name = it.name,
                buyingPrice = it.buyingPrice,
                sellingPrice = it.sellingPrice,
                quantity = it.quantity,
                supplierId = it.supplierId,
                locationId = it.locationId
            )
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_product, null)

        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etBuyingPrice = dialogView.findViewById<EditText>(R.id.etBuyingPrice)
        val etSellingPrice = dialogView.findViewById<EditText>(R.id.etSellingPrice)
        val etQty = dialogView.findViewById<EditText>(R.id.etQuantity)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btnSave)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

        val tilLocation = dialogView.findViewById<TextInputLayout>(R.id.tilLocation)
        val actLocation = dialogView.findViewById<AutoCompleteTextView>(R.id.actLocation)

        var selectedLocationId = locationId
        var locationList: List<Location>

        if (product != null) {
            etName.setText(product.name)
            etBuyingPrice.setText(product.buyingPrice.toString())
            etSellingPrice.setText(product.sellingPrice.toString())
            etQty.setText(product.quantity.toString())
            selectedLocationId = product.locationId
        }

        val dialog = AlertDialog.Builder(requireContext(), R.style.RoundedDialog)
            .setView(dialogView)
            .create()

        btnCancel.setOnClickListener { dialog.dismiss() }

        lifecycleScope.launch {

            locationList = db.locationDao().getAll()

            if (role == "Admin") {

                val names = locationList.map { it.name }

                val locationAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    names
                )

                actLocation.setAdapter(locationAdapter)
                actLocation.setOnClickListener { actLocation.showDropDown() }

                val selectedLocation =
                    locationList.find { it.id == selectedLocationId }

                actLocation.setText(selectedLocation?.name, false)

                actLocation.setOnItemClickListener { _, _, position, _ ->
                    selectedLocationId = locationList[position].id
                }

            } else {
                tilLocation.visibility = View.GONE
            }
        }

        btnSave.setOnClickListener {

            val name = etName.text.toString().trim()
            val buyingPrice = etBuyingPrice.text.toString().toDoubleOrNull()
            val sellingPrice = etSellingPrice.text.toString().toDoubleOrNull()
            val qty = etQty.text.toString().toDoubleOrNull()

            if (name.isEmpty() || buyingPrice == null || sellingPrice == null || qty == null) {
                Toast.makeText(requireContext(),
                    "Fill all fields correctly",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val suppliers = db.supplierDao().getAll()

                if (suppliers.isEmpty()) {
                    Toast.makeText(requireContext(),
                        "Please add supplier first",
                        Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val supplierNames = suppliers.map { it.name }.toTypedArray()

                AlertDialog.Builder(requireContext())
                    .setTitle("Select Supplier")
                    .setItems(supplierNames) { _, which ->

                        val selectedSupplier = suppliers[which]

                        lifecycleScope.launch {

                            val newProduct = Product(
                                id = product?.id ?: 0,
                                name = name,
                                buyingPrice = buyingPrice,
                                sellingPrice = sellingPrice,
                                quantity = qty,
                                supplierId = selectedSupplier.id,
                                locationId = selectedLocationId
                            )

                            if (product == null)
                                db.productDao().insert(newProduct)
                            else
                                db.productDao().update(newProduct)

                            loadProducts()
                            dialog.dismiss()
                        }
                    }
                    .show()
            }
        }

        dialog.show()
    }

    // ================= DELETE PRODUCT =================

    private fun deleteProduct(productWithLocation: ProductWithLocation) {

        val product = Product(
            id = productWithLocation.id,
            name = productWithLocation.name,
            buyingPrice = productWithLocation.buyingPrice,
            sellingPrice = productWithLocation.sellingPrice,
            quantity = productWithLocation.quantity,
            supplierId = productWithLocation.supplierId,
            locationId = productWithLocation.locationId
        )

        lifecycleScope.launch {

            val usedCount = db.saleItemDao().isProductUsed(product.id)

            if (usedCount > 0) {
                Toast.makeText(requireContext(),
                    "Cannot delete. Product already used in sales.",
                    Toast.LENGTH_LONG).show()
            } else {
                db.productDao().delete(product)
                loadProducts()
            }
        }
    }
}
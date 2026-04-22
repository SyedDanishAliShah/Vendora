package com.example.vendora.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.adapters.CartAdapter
import com.example.vendora.database.AppDatabase
import com.example.vendora.database.CartItem
import com.example.vendora.entities.Product
import com.example.vendora.entities.Sale
import com.example.vendora.entities.SaleItem
import kotlinx.coroutines.launch
import java.util.Calendar

class SalesFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var rv: RecyclerView
    private lateinit var adapter: CartAdapter
    private lateinit var tvTotal: TextView
    private lateinit var btnAddToCart: Button
    private lateinit var btnConfirmSale: Button

    private var cartList = mutableListOf<CartItem>()
    private var locationId = 0
    private var userId = 0
    private var role = ""
    private lateinit var tvTodayTotal: TextView
    private lateinit var tvTodayCount: TextView

    private lateinit var tvTodayProfit: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_sales, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())

        rv = view.findViewById(R.id.rvCart)
        tvTotal = view.findViewById(R.id.tvTotal)
        btnAddToCart = view.findViewById(R.id.btnAddToCart)
        btnConfirmSale = view.findViewById(R.id.btnConfirmSale)

        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = CartAdapter(cartList)
        rv.adapter = adapter

        tvTodayTotal = view.findViewById(R.id.tvTodayTotal)
        tvTodayCount = view.findViewById(R.id.tvTodayCount)
        tvTodayProfit = view.findViewById(R.id.tvTodayProfit)

        loadTodayReport()

        //  Dynamically get logged-in info from Intent
        val intent = requireActivity().intent
        userId = intent.getIntExtra("userId", 0)
        locationId = intent.getIntExtra("locationId", 1)
        role = intent.getStringExtra("role") ?: ""

        loadTodayReport()

        if(role == "Cashier"){
            btnAddToCart.visibility = View.GONE
        }

        btnAddToCart.setOnClickListener {
            showProductSelection()
        }

        btnConfirmSale.setOnClickListener {
            confirmSale()
        }
    }

    private fun showProductSelection() {
        lifecycleScope.launch {

            val products = if (role == "Admin") {

                val all = db.productDao().getAll()
                Log.d("DEBUG_DB", "Total products in DB: ${all.size}")
                all

            } else {

                val all = db.productDao().getAll()
                Log.d("DEBUG_DB", "Total products in DB: ${all.size}")
                all
            }

            if (products.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "No products available",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val names = products.map { it.name }.toTypedArray()

            AlertDialog.Builder(requireContext())
                .setTitle("Select Product")
                .setItems(names) { _, index ->
                    askQuantity(products[index])
                }
                .show()
        }
    }

    private fun askQuantity(product: Product) {
        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_CLASS_NUMBER
        input.hint = "Enter quantity (e.g., 0.5)"

        AlertDialog.Builder(requireContext())
            .setTitle("Stock: ${product.quantity}")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->

                val qty = input.text.toString().toDoubleOrNull() ?: 0.0

                if (qty <= 0.0) {
                    Toast.makeText(requireContext(), "Invalid quantity", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (qty > product.quantity) {
                    Toast.makeText(requireContext(), "Insufficient Stock", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Add to cart or update quantity if already exists
                val existing = cartList.find { it.product.id == product.id }
                if(existing != null){
                    existing.quantity += qty
                } else {
                    cartList.add(CartItem(product, qty))
                }

                adapter.update(cartList)
                updateTotal()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    @SuppressLint("SetTextI18n")
    private fun updateTotal() {
        val total = cartList.sumOf { it.product.sellingPrice  * it.quantity }
        tvTotal.text = "Total: USD $total"
    }

    private fun confirmSale() {
        if (cartList.isEmpty()) {
            Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {

            //  Revenue
            val totalAmount: Double = cartList.sumOf {
                it.product.sellingPrice * it.quantity
            }

            //  Cost
            val totalCost: Double = cartList.sumOf {
                it.product.buyingPrice * it.quantity
            }

            //  Profit
            val totalProfit = totalAmount - totalCost

            // Insert Sale
            val saleId = db.saleDao().insert(
                Sale(
                    date = System.currentTimeMillis(),
                    totalAmount = totalAmount,
                    totalProfit = totalProfit,   //  NEW
                    userId = userId,
                    locationId = locationId.toLong()
                )
            )

            // Insert sale items & update stock
            cartList.forEach { item ->

                db.saleItemDao().insert(
                    SaleItem(
                        saleId = saleId.toInt(),
                        productId = item.product.id,
                        quantity = item.quantity,
                        price = item.product.sellingPrice
                    )
                )

                val updatedQty = item.product.quantity - item.quantity
                db.productDao().updateStock(item.product.id, updatedQty)
            }

            Toast.makeText(
                requireContext(),
                "Sale Completed\nProfit: USD $totalProfit",
                Toast.LENGTH_LONG
            ).show()

            cartList.clear()
            adapter.update(cartList)
            updateTotal()
            loadTodayReport()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun loadTodayReport() {

        lifecycleScope.launch {

            val calendar = Calendar.getInstance()

            // Start of day
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfDay = calendar.timeInMillis

            // End of day
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val endOfDay = calendar.timeInMillis

            val total: Double
            val count: Int
            val profit: Double

            if (role == "Admin") {

                total = db.saleDao()
                    .getTotalSalesBetweenAll(startOfDay, endOfDay) ?: 0.0

                profit = db.saleDao()
                    .getTotalProfitBetweenAll(startOfDay, endOfDay) ?: 0.0

                count = db.saleDao()
                    .getSalesCountBetweenAll(startOfDay, endOfDay)

            } else {

                total = db.saleDao()
                    .getTotalSalesBetween(startOfDay, endOfDay, locationId) ?: 0.0

                profit = db.saleDao()
                    .getTotalProfitBetween(startOfDay, endOfDay, locationId) ?: 0.0

                count = db.saleDao()
                    .getSalesCountBetween(startOfDay, endOfDay, locationId)
            }

            tvTodayTotal.text = "Today's Sales: USD $total"
            tvTodayCount.text = "Today's Orders: $count"
            tvTodayProfit.text = "Today's Profit: USD $profit"
        }
    }
}
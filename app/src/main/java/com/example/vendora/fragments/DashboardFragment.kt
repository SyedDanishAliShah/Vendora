package com.example.vendora.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.vendora.R
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.core.content.edit

class DashboardFragment : Fragment() {

    private lateinit var cardUsers: MaterialCardView
    private lateinit var cardProducts: MaterialCardView
    private lateinit var cardSales: MaterialCardView
    private lateinit var cardLocations: MaterialCardView
    private lateinit var btnLogout: FloatingActionButton

    private lateinit var txtWelcome: TextView
    private lateinit var txtRole: TextView

    private val args: DashboardFragmentArgs by navArgs()

    private lateinit var role: String
    private var userId: Int = 0
    private var locationId: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Views
        cardUsers = view.findViewById(R.id.cardUsers)
        cardProducts = view.findViewById(R.id.cardProducts)
        cardSales = view.findViewById(R.id.cardSales)
        cardLocations = view.findViewById(R.id.cardLocations)
        btnLogout = view.findViewById(R.id.btnLogout)

        txtWelcome = view.findViewById(R.id.txtWelcome)
        txtRole = view.findViewById(R.id.txtRole)

        // Safe Args
        role = args.role
        userId = args.userId
        locationId = args.locationId

        // Header Text
        txtWelcome.text = "Welcome 👋"
        txtRole.text = "$role Dashboard"

        // Role Based UI
        if (role != "Admin") cardUsers.visibility = View.GONE
        if (role == "Cashier") cardProducts.visibility = View.GONE
        if (role == "Cashier") cardLocations.visibility = View.GONE

        // Card Clicks
        setupCardClicks()

        // Logout FAB
        btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun setupCardClicks() {

        animateCardClick(cardUsers) {
            val action = DashboardFragmentDirections
                .actionDashboardToUsersFragment(role, userId.toLong(), locationId)
            findNavController().navigate(action)
        }

        animateCardClick(cardProducts) {
            val action = DashboardFragmentDirections
                .actionDashboardToProductsFragment(role, userId, locationId)
            findNavController().navigate(action)
        }

        animateCardClick(cardSales) {
            val action = DashboardFragmentDirections
                .actionDashboardToSalesFragment(role, userId, locationId)
            findNavController().navigate(action)
        }

        animateCardClick(cardLocations) {
            val action = DashboardFragmentDirections
                .actionDashboardToLocationFragment(role, userId, locationId)
            findNavController().navigate(action)
        }
        if (role == "Cashier") return
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->

                clearSession()

                // Navigation with popUpTo (defined in nav_graph)
                findNavController().navigate(
                    R.id.action_dashboardFragment_to_loginFragment
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearSession() {
        val prefs = requireContext()
            .getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE)
        prefs.edit { clear() }
    }

    private fun animateCardClick(card: MaterialCardView, onClick: () -> Unit) {
        card.setOnClickListener {
            it.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(100)
                .withEndAction {
                    it.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                    onClick()
                }.start()
        }
    }
}
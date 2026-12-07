package com.spendwise.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.spendwise.app.databinding.ActivityMainBinding
import com.spendwise.app.ui.dashboard.DashboardFragment
import com.spendwise.app.ui.budgets.BudgetsFragment
import com.spendwise.app.ui.common.NavigationHost
import com.spendwise.app.ui.profile.ProfileFragment
import com.spendwise.app.ui.savings.SavingsFragment
import com.spendwise.app.ui.transactions.TransactionsFragment

class MainActivity : AppCompatActivity(), NavigationHost {
    private lateinit var binding: ActivityMainBinding
    private var activeMenuItemId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Barres système transparentes avec icônes claires (thème toujours sombre)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.fragmentContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = systemBars.top)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigation) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(bottom = systemBars.bottom)
            insets
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            showDestination(item.itemId)
            true
        }

        val restoredItemId = savedInstanceState
            ?.getInt(STATE_SELECTED_ITEM, R.id.nav_home)
            ?.takeIf { it in destinationTags }
            ?: R.id.nav_home
        showDestination(restoredItemId)
        binding.bottomNavigation.selectedItemId = restoredItemId

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (activeMenuItemId != R.id.nav_home) {
                    navigateTo(R.id.nav_home)
                } else {
                    finish()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_SELECTED_ITEM, activeMenuItemId ?: R.id.nav_home)
        super.onSaveInstanceState(outState)
    }

    override fun navigateTo(menuItemId: Int) {
        require(menuItemId in destinationTags) { "Onglet inconnu : $menuItemId" }
        if (binding.bottomNavigation.selectedItemId == menuItemId) {
            showDestination(menuItemId)
        } else {
            binding.bottomNavigation.selectedItemId = menuItemId
        }
    }

    private fun showDestination(menuItemId: Int) {
        val tag = destinationTags[menuItemId]
            ?: throw IllegalArgumentException("Onglet inconnu : $menuItemId")
        if (activeMenuItemId == menuItemId) return

        val fragmentManager = supportFragmentManager
        val transaction = fragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.fragment_fade_in, R.anim.fragment_fade_out)
        destinationTags.forEach { (itemId, fragmentTag) ->
            fragmentManager.findFragmentByTag(fragmentTag)?.let { fragment ->
                if (itemId == menuItemId) {
                    transaction.show(fragment)
                } else {
                    transaction.hide(fragment)
                }
            }
        }

        val destination = fragmentManager.findFragmentByTag(tag)
            ?: createDestination(menuItemId)
        if (!destination.isAdded) {
            transaction.add(R.id.fragment_container, destination, tag)
        }
        transaction.commit()
        activeMenuItemId = menuItemId
    }

    private fun createDestination(menuItemId: Int): Fragment = when (menuItemId) {
        R.id.nav_home -> DashboardFragment()
        R.id.nav_transactions -> TransactionsFragment()
        R.id.nav_budgets -> BudgetsFragment()
        R.id.nav_savings -> SavingsFragment()
        R.id.nav_profile -> ProfileFragment()
        else -> throw IllegalArgumentException("Onglet inconnu : $menuItemId")
    }

    private companion object {
        const val STATE_SELECTED_ITEM = "selected_menu_item"

        val destinationTags = mapOf(
            R.id.nav_home to "dashboard",
            R.id.nav_transactions to "transactions",
            R.id.nav_budgets to "budgets",
            R.id.nav_savings to "savings",
            R.id.nav_profile to "profile"
        )
    }
}
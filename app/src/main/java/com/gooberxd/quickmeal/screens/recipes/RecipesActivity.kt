package com.gooberxd.quickmeal.screens.recipes

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.screens.dashboard.DashboardActivity
import com.gooberxd.quickmeal.screens.postrecipe.PostRecipeActivity
import com.gooberxd.quickmeal.screens.profile.ProfileActivity
import com.gooberxd.quickmeal.utils.startWithNav
import com.google.android.material.bottomnavigation.BottomNavigationView

class RecipesActivity : AppCompatActivity(), RecipesContract.View {

    private lateinit var presenter: RecipesContract.Presenter
    private lateinit var adapter: RecipesAdapter
    private lateinit var tvRecipeCount: TextView
    private lateinit var tvFilterDinner: TextView
    private lateinit var tvFilterBreakfast: TextView
    private lateinit var tvFilterLunch: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recipes)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recipesMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvRecipeCount = findViewById(R.id.tvRecipeCount)
        val rvRecipes = findViewById<RecyclerView>(R.id.rvRecipes)
        tvFilterDinner = findViewById(R.id.tvFilterDinner)
        tvFilterBreakfast = findViewById(R.id.tvFilterBreakfast)
        tvFilterLunch = findViewById(R.id.tvFilterLunch)

        // 2 col RecyclerView w/ GridLayoutManager
        rvRecipes.layoutManager = GridLayoutManager(this, 2)
        adapter = RecipesAdapter(emptyList())
        rvRecipes.adapter = adapter

        presenter = RecipesPresenter(this, RecipesModel(this))

        setupFilters()
        setupSearch()

        findViewById<TextView>(R.id.btnPostRecipe).setOnClickListener {
            presenter.onPostRecipeClicked()
        }

        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.navigation_recipes
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startWithNav(DashboardActivity::class.java)
                    finish()
                    true
                }
                R.id.navigation_recipes -> true
                R.id.navigation_profile -> {
                    startWithNav(ProfileActivity::class.java)
                    finish()
                    true
                }
                else -> false
            }
        }

        presenter.loadRecipes()
    }

    private fun setupFilters() {
        tvFilterDinner.setOnClickListener {
            presenter.onFilterToggled(getString(R.string.meal_type_dinner))
        }
        tvFilterBreakfast.setOnClickListener {
            presenter.onFilterToggled(getString(R.string.meal_type_breakfast))
        }
        tvFilterLunch.setOnClickListener {
            presenter.onFilterToggled(getString(R.string.meal_type_lunch))
        }
    }

    private fun setupSearch() {
        val etSearch = findViewById<android.widget.EditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                presenter.onSearchTextChanged(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    override fun showRecipes(recipes: List<RecipesContract.Recipe>) {
        adapter.updateRecipes(recipes)
    }

    override fun showRecipeCount(count: Int) {
        tvRecipeCount.text = getString(R.string.recipes_created_count, count)
    }

    override fun navigateToPostRecipe() {
        val intent = Intent(this, PostRecipeActivity::class.java)
        startActivity(intent)
    }

    override fun updateFilterStyles(activeFilters: Set<String>) {
        updateButtonStyle(tvFilterDinner, getString(R.string.meal_type_dinner) in activeFilters, R.drawable.bg_chip_blue)
        updateButtonStyle(tvFilterBreakfast, getString(R.string.meal_type_breakfast) in activeFilters, R.drawable.bg_chip_green)
        updateButtonStyle(tvFilterLunch, getString(R.string.meal_type_lunch) in activeFilters, R.drawable.bg_chip_orange)
    }

    private fun updateButtonStyle(textView: TextView, isActive: Boolean, activeBg: Int) {
        if (isActive) {
            textView.setBackgroundResource(activeBg)
            textView.setTextColor(ContextCompat.getColor(this, R.color.white))
        } else {
            textView.setBackgroundResource(R.drawable.bg_chip_unselected)
            textView.setTextColor(ContextCompat.getColor(this, R.color.black))
        }
    }
}

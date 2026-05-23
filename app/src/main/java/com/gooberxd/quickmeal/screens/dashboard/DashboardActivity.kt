package com.gooberxd.quickmeal.screens.dashboard

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.screens.profile.ProfileActivity
import com.gooberxd.quickmeal.screens.recipepostdetails.RecipePostDetailsActivity
import com.gooberxd.quickmeal.screens.recipes.RecipesActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.core.view.GravityCompat
import com.gooberxd.quickmeal.utils.startWithNav
import com.gooberxd.quickmeal.utils.toast
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DashboardActivity : AppCompatActivity(), DashboardContract.View {

    private lateinit var presenter: DashboardContract.Presenter
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var rvIngredients: RecyclerView
    private lateinit var ingredientsAdapter: IngredientsAdapter
    private lateinit var rvSuggestions: RecyclerView
    private lateinit var suggestionsAdapter: SuggestionsAdapter
    private lateinit var tvFilterDinner: TextView
    private lateinit var tvFilterBreakfast: TextView
    private lateinit var tvFilterLunch: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboardMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvIngredients = findViewById(R.id.rvIngredients)
        rvSuggestions = findViewById(R.id.rvSuggestions)
        drawerLayout = findViewById(R.id.drawerLayout)
        val btnOpenIngredients = findViewById<FloatingActionButton>(R.id.btnOpenIngredients)
        tvFilterDinner = findViewById(R.id.tvFilterDinner)
        tvFilterBreakfast = findViewById(R.id.tvFilterBreakfast)
        tvFilterLunch = findViewById(R.id.tvFilterLunch)
        val etSearch = findViewById<EditText>(R.id.etSearch)

        rvIngredients.layoutManager = LinearLayoutManager(this)
        ingredientsAdapter = IngredientsAdapter(emptyList()) { ingredient ->
            presenter.onDeleteIngredient(ingredient)
        }
        rvIngredients.adapter = ingredientsAdapter

        rvSuggestions.layoutManager = GridLayoutManager(this, 2)
        suggestionsAdapter = SuggestionsAdapter(emptyList()) { recipeId ->
            presenter.onRecipeClicked(recipeId)
        }
        rvSuggestions.adapter = suggestionsAdapter

        presenter = DashboardPresenter(this, DashboardModel(this))

        findViewById<android.view.View>(R.id.btnAddMore).setOnClickListener {
            presenter.onAddMoreClicked()
        }

        btnOpenIngredients.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.END)
        }

        setupFilters()
        setupSearch(etSearch)

        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.navigation_home
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> true
                R.id.navigation_recipes -> {
                    startWithNav(RecipesActivity::class.java)
                    finish()
                    true
                }
                R.id.navigation_profile -> {
                    startWithNav(ProfileActivity::class.java)
                    finish()
                    true
                }
                else -> false
            }
        }

        presenter.loadData()
    }

    private fun setupFilters() {
        tvFilterDinner.setOnClickListener { presenter.onFilterToggled(getString(R.string.meal_type_dinner)) }
        tvFilterBreakfast.setOnClickListener { presenter.onFilterToggled(getString(R.string.meal_type_breakfast)) }
        tvFilterLunch.setOnClickListener { presenter.onFilterToggled(getString(R.string.meal_type_lunch)) }
    }

    private fun setupSearch(etSearch: EditText) {
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                presenter.onSearchTextChanged(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    override fun showIngredients(ingredients: List<DashboardContract.IngredientItem>) {
        ingredientsAdapter.updateData(ingredients)
        val tvEmptyIngredients = findViewById<TextView>(R.id.tvEmptyIngredients)
        if (ingredients.isEmpty()) {
            rvIngredients.visibility = android.view.View.GONE
            tvEmptyIngredients.visibility = android.view.View.VISIBLE
        } else {
            rvIngredients.visibility = android.view.View.VISIBLE
            tvEmptyIngredients.visibility = android.view.View.GONE
        }
    }

    override fun showSuggestions(suggestions: List<DashboardContract.Recipe>) {
        suggestionsAdapter.updateData(suggestions)
        val tvEmptySuggestions = findViewById<TextView>(R.id.tvEmptySuggestions)
        if (suggestions.isEmpty()) {
            rvSuggestions.visibility = android.view.View.GONE
            tvEmptySuggestions.visibility = android.view.View.VISIBLE
        } else {
            rvSuggestions.visibility = android.view.View.VISIBLE
            tvEmptySuggestions.visibility = android.view.View.GONE
        }
    }

    override fun showAddIngredientDialog() {
        val dialogLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        
        val inputIngredient = EditText(this).apply {
            hint = "Ingredient name"
        }
        val inputCount = EditText(this).apply {
            hint = "Count"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText("1")
        }
        
        dialogLayout.addView(inputIngredient)
        dialogLayout.addView(inputCount)

        AlertDialog.Builder(this)
            .setTitle("Add Ingredient")
            .setView(dialogLayout)
            .setPositiveButton("Add") { _, _ ->
                val name = inputIngredient.text.toString()
                val count = inputCount.text.toString().toIntOrNull() ?: 1
                presenter.onAddIngredient(name, count)
            }
            .setNegativeButton("Cancel", null)
            .show()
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

    override fun navigateToRecipeDetails(recipeId: Long) {
        val intent = Intent(this, RecipePostDetailsActivity::class.java)
        intent.putExtra("EXTRA_RECIPE_ID", recipeId)
        startActivity(intent)
    }
}

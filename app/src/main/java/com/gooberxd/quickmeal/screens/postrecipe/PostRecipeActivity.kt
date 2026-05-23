package com.gooberxd.quickmeal.screens.postrecipe

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.utils.toast
import com.google.android.material.chip.ChipGroup
import android.graphics.BitmapFactory
import java.io.File

class PostRecipeActivity : AppCompatActivity(), PostRecipeContract.View {

    private lateinit var presenter: PostRecipeContract.Presenter
    private lateinit var llIngredientsList: LinearLayout
    private lateinit var etRecipeTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etPrepTime: EditText
    private lateinit var etCuisineStyle: EditText
    private lateinit var cgMealType: ChipGroup
    private lateinit var ivRecipePreview: ImageView
    private lateinit var llImagePlaceholder: LinearLayout
    private var selectedImageUri: String? = null
    private var editingRecipeId: Long = -1L

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            uri?.let {
                // Save to internal storage immediately and keep the path
                val path = AppUtils.saveImageToInternalStorage(this, it)
                selectedImageUri = path
                path?.let { p -> displaySelectedImage(p) }
                Toast.makeText(this, "Photo added!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_post_recipe)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.postRecipeMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editingRecipeId = intent.getLongExtra("EXTRA_EDIT_RECIPE_ID", -1L)

        llIngredientsList = findViewById(R.id.llIngredientsList)
        etRecipeTitle = findViewById(R.id.etRecipeTitle)
        etDescription = findViewById(R.id.etDescription)
        etPrepTime = findViewById(R.id.etPrepTime)
        etCuisineStyle = findViewById(R.id.etCuisineStyle)
        cgMealType = findViewById(R.id.cgMealType)
        ivRecipePreview = findViewById(R.id.ivRecipePreview)
        llImagePlaceholder = findViewById(R.id.llImagePlaceholder)

        presenter = PostRecipePresenter(this, PostRecipeModel(this))

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            presenter.onBackClicked()
        }

        findViewById<FrameLayout>(R.id.flImageUpload).setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        val tvPublish = findViewById<TextView>(R.id.tvPublish)
        if (editingRecipeId != -1L) {
            findViewById<TextView>(R.id.tvPostRecipeTitle).text = "Edit Recipe"
            tvPublish.text = "Update"
        }

        tvPublish.setOnClickListener {
            val title = etRecipeTitle.text.toString()
            val description = etDescription.text.toString()
            val prepTime = etPrepTime.text.toString()
            val cuisine = etCuisineStyle.text.toString()
            
            val mealType = when (cgMealType.checkedChipId) {
                R.id.chipBreakfast -> getString(R.string.meal_type_breakfast)
                R.id.chipLunch -> getString(R.string.meal_type_lunch)
                R.id.chipDinner -> getString(R.string.meal_type_dinner)
                else -> ""
            }
            
            val ingredients = mutableListOf<PostRecipeContract.Ingredient>()
            for (i in 0 until llIngredientsList.childCount) {
                val row = llIngredientsList.getChildAt(i)
                val qty = row.findViewById<EditText>(R.id.etQuantity).text.toString()
                val unit = row.findViewById<EditText>(R.id.etUnit).text.toString()
                val name = row.findViewById<EditText>(R.id.etIngredientName).text.toString()
                if (name.isNotBlank()) {
                    ingredients.add(PostRecipeContract.Ingredient(qty, unit, name))
                }
            }
            
            presenter.onPublishClicked(title, description, prepTime, cuisine, mealType, ingredients, selectedImageUri, editingRecipeId)
        }

        findViewById<TextView>(R.id.btnAddIngredient).setOnClickListener {
            presenter.onAddIngredientClicked()
        }

        if (editingRecipeId != -1L) {
            presenter.loadRecipeForEdit(editingRecipeId)
        } else {
            presenter.onAddIngredientClicked()
        }
    }

    override fun addIngredientRow(index: Int, qty: String, unit: String, name: String) {
        val inflater = LayoutInflater.from(this)
        val row = inflater.inflate(R.layout.item_ingredient_input, llIngredientsList, false)
        row.findViewById<TextView>(R.id.tvLineLabel).text = getString(R.string.line_label, index)
        row.findViewById<EditText>(R.id.etQuantity).setText(qty)
        row.findViewById<EditText>(R.id.etUnit).setText(unit)
        row.findViewById<EditText>(R.id.etIngredientName).setText(name)
        llIngredientsList.addView(row)
    }

    override fun showToast(message: String) {
        toast(message)
    }

    override fun finishActivity() {
        finish()
    }

    override fun setRecipeData(title: String, description: String, prepTime: String, cuisine: String?, mealType: String, imageUri: String?) {
        etRecipeTitle.setText(title)
        etDescription.setText(description)
        etPrepTime.setText(prepTime)
        etCuisineStyle.setText(cuisine)
        selectedImageUri = imageUri
        
        imageUri?.let { displaySelectedImage(it) }
        
        when (mealType) {
            getString(R.string.meal_type_breakfast) -> cgMealType.check(R.id.chipBreakfast)
            getString(R.string.meal_type_lunch) -> cgMealType.check(R.id.chipLunch)
            getString(R.string.meal_type_dinner) -> cgMealType.check(R.id.chipDinner)
        }
    }

    private fun displaySelectedImage(path: String) {
        val imgFile = File(path)
        if (imgFile.exists()) {
            val myBitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
            ivRecipePreview.setImageBitmap(myBitmap)
            ivRecipePreview.visibility = View.VISIBLE
            llImagePlaceholder.visibility = View.GONE
        }
    }
}

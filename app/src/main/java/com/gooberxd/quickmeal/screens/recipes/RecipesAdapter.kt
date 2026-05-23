package com.gooberxd.quickmeal.screens.recipes

import android.content.Intent
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.screens.recipepostdetails.RecipePostDetailsActivity
import java.io.File

class RecipesAdapter(private var recipes: List<RecipesContract.Recipe>) :
    RecyclerView.Adapter<RecipesAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivRecipeImage: ImageView = view.findViewById(R.id.ivRecipeImage)
        val tvRecipeTitle: TextView = view.findViewById(R.id.tvRecipeTitle)
        val tvIngredientsUsed: TextView = view.findViewById(R.id.tvIngredientsUsed)
        val tvPrepTime: TextView = view.findViewById(R.id.tvPrepTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.tvRecipeTitle.text = recipe.title
        holder.tvIngredientsUsed.visibility = View.GONE
        holder.tvPrepTime.text = holder.itemView.context.getString(R.string.prep_time_format, recipe.prepTime)
        
        // Loads image from Uri path if available, else use a placeholder
        if (!recipe.imageUri.isNullOrEmpty()) {
            val imgFile = File(recipe.imageUri)
            if (imgFile.exists()) {
                val myBitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                holder.ivRecipeImage.setImageBitmap(myBitmap)
            } else {
                holder.ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
            }
        } else {
            holder.ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, RecipePostDetailsActivity::class.java)

            intent.putExtra("EXTRA_RECIPE_ID", recipe.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = recipes.size

    fun updateRecipes(newRecipes: List<RecipesContract.Recipe>) {
        this.recipes = newRecipes
        notifyDataSetChanged()
    }
}

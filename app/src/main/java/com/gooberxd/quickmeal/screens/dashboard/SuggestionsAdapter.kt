package com.gooberxd.quickmeal.screens.dashboard

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gooberxd.quickmeal.R
import java.io.File

class SuggestionsAdapter(
    private var suggestions: List<DashboardContract.Recipe>,
    private val onItemClick: (Long) -> Unit
) : RecyclerView.Adapter<SuggestionsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivRecipeImage: ImageView = view.findViewById(R.id.ivRecipeImage)
        val tvRecipeTitle: TextView = view.findViewById(R.id.tvRecipeTitle)
        val tvIngredientsUsed: TextView = view.findViewById(R.id.tvIngredientsUsed)
        val tvPrepTime: TextView = view.findViewById(R.id.tvPrepTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = suggestions[position]
        holder.tvRecipeTitle.text = item.title
        holder.tvIngredientsUsed.visibility = View.GONE
        holder.tvPrepTime.text = "Prep Time: ${item.prepTime}"

        if (!item.imageUri.isNullOrEmpty()) {
            val file = File(item.imageUri)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                holder.ivRecipeImage.setImageBitmap(bitmap)
            } else {
                holder.ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
            }
        } else {
            holder.ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
        }

        holder.itemView.setOnClickListener { onItemClick(item.id) }
    }

    override fun getItemCount(): Int = suggestions.size

    fun updateData(newSuggestions: List<DashboardContract.Recipe>) {
        suggestions = newSuggestions
        notifyDataSetChanged()
    }
}

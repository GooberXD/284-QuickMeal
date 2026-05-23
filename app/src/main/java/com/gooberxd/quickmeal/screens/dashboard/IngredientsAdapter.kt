package com.gooberxd.quickmeal.screens.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gooberxd.quickmeal.R

class IngredientsAdapter(
    private var items: List<DashboardContract.IngredientItem>,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<IngredientsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvIngredientName)
        val tvCount: TextView = view.findViewById(R.id.tvIngredientCount)
        val ivDelete: ImageView = view.findViewById(R.id.ivDeleteIngredient)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ingredient, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvCount.text = holder.itemView.context.getString(R.string.quantity_label, item.count)
        holder.ivDelete.setOnClickListener { onDeleteClick(item.name) }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<DashboardContract.IngredientItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}

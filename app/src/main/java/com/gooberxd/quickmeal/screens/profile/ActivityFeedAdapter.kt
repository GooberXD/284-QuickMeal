package com.gooberxd.quickmeal.screens.profile

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.gooberxd.quickmeal.R
import java.io.File

class ActivityFeedAdapter(context: Context, activities: List<ProfileContract.ActivityItem>) :
    ArrayAdapter<ProfileContract.ActivityItem>(context, 0, activities) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_activity_feed, parent, false)
        val item = getItem(position)

        val tvActivityText = view.findViewById<TextView>(R.id.tvActivityText)
        val ivUserAvatar = view.findViewById<ImageView>(R.id.ivUserAvatar)
        val ivRecipeImage = view.findViewById<ImageView>(R.id.ivRecipeImage)

        tvActivityText.text = context.getString(R.string.activity_text_format, item?.userName, item?.action)

        // loads user profile image
        if (!item?.userProfileImageUri.isNullOrEmpty()) {
            ivUserAvatar.setImageURI(Uri.parse(item?.userProfileImageUri))
            ivUserAvatar.imageTintList = null
        } else {
            ivUserAvatar.setImageResource(R.drawable.quickmeal_logo)
        }

        // loads the recipe image
        if (!item?.recipeImageUri.isNullOrEmpty()) {
            val imgFile = File(item?.recipeImageUri!!)
            if (imgFile.exists()) {
                val myBitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                ivRecipeImage.setImageBitmap(myBitmap)
            } else {
                ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
            }
        } else {
            ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
        }

        return view
    }
}

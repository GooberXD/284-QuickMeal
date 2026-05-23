package com.gooberxd.quickmeal.screens.profile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.screens.dashboard.DashboardActivity
import com.gooberxd.quickmeal.screens.login.LoginActivity
import com.gooberxd.quickmeal.screens.recipes.RecipesActivity
import com.gooberxd.quickmeal.utils.start
import com.gooberxd.quickmeal.utils.startWithNav
import com.gooberxd.quickmeal.utils.toast
import com.google.android.material.bottomnavigation.BottomNavigationView

class ProfileActivity : AppCompatActivity(), ProfileContract.View {

    private lateinit var presenter: ProfileContract.Presenter
    private lateinit var tvUserName: TextView
    private lateinit var tvUserBio: TextView
    private lateinit var tvRecipesCreatedCount: TextView
    private lateinit var tvFavoriteCuisine: TextView
    private lateinit var lvActivityFeed: ListView
    private lateinit var ivAvatar: ImageView

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            uri?.let {
                val path = AppUtils.saveImageToInternalStorage(this, it)
                if (path != null) {
                    presenter.onProfileImageSelected(path)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvUserName = findViewById(R.id.tvUserName)
        tvUserBio = findViewById(R.id.tvUserBio)
        tvRecipesCreatedCount = findViewById(R.id.tvRecipesCreatedCount)
        tvFavoriteCuisine = findViewById(R.id.tvFavoriteCuisine)
        lvActivityFeed = findViewById(R.id.lvActivityFeed)
        ivAvatar = findViewById(R.id.ivAvatar)

        presenter = ProfilePresenter(this, ProfileModel(this))

        findViewById<TextView>(R.id.tvLogout).setOnClickListener {
            presenter.onLogoutClicked()
        }

        findViewById<ImageView>(R.id.ivSettings).setOnClickListener {
            presenter.onEditProfileClicked()
        }

        findViewById<android.view.View>(R.id.ivAvatar).parent.let { parent ->
            (parent as android.view.View).setOnClickListener {
                presenter.onProfileImageClicked()
            }
        }

        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.navigation_profile
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startWithNav(DashboardActivity::class.java)
                    finish()
                    true
                }
                R.id.navigation_recipes -> {
                    startWithNav(RecipesActivity::class.java)
                    finish()
                    true
                }
                R.id.navigation_profile -> true
                else -> false
            }
        }

        lvActivityFeed.setOnItemClickListener { _, _, position, _ ->
            val item = lvActivityFeed.adapter.getItem(position) as? ProfileContract.ActivityItem
            item?.let {
                presenter.onActivityItemClicked(it.recipeId)
            }
        }

        presenter.loadProfile()
    }

    override fun showProfileInfo(name: String, bio: String, recipesCreated: Int, favoriteCuisine: String, profileImageUri: String?) {
        tvUserName.text = name
        tvUserBio.text = bio
        tvRecipesCreatedCount.text = recipesCreated.toString()
        tvFavoriteCuisine.text = favoriteCuisine
        
        if (!profileImageUri.isNullOrEmpty()) {
            ivAvatar.setImageURI(Uri.parse(profileImageUri))
            ivAvatar.imageTintList = null
        }
    }

    override fun showActivityFeed(activities: List<ProfileContract.ActivityItem>) {
        val adapter = ActivityFeedAdapter(this, activities)
        lvActivityFeed.adapter = adapter
    }

    override fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        overridePendingTransition(R.anim.nav_enter, R.anim.nav_exit)
        finish()
    }

    override fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    override fun navigateToRecipeDetails(recipeId: Long) {
        val intent = Intent(this, com.gooberxd.quickmeal.screens.recipepostdetails.RecipePostDetailsActivity::class.java)
        intent.putExtra("EXTRA_RECIPE_ID", recipeId)
        startActivity(intent)
        overridePendingTransition(R.anim.nav_enter, R.anim.nav_exit)
    }

    override fun showEditProfileDialog(name: String, bio: String, favoriteCuisine: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<android.widget.EditText>(R.id.etEditName)
        val etBio = dialogView.findViewById<android.widget.EditText>(R.id.etEditBio)
        val etCuisine = dialogView.findViewById<android.widget.EditText>(R.id.etEditCuisine)

        etName.setText(name)
        etBio.setText(bio)
        etCuisine.setText(favoriteCuisine)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                presenter.onSaveProfileClicked(
                    etName.text.toString(),
                    etBio.text.toString(),
                    etCuisine.text.toString()
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun showProfileUpdateSuccess() {
        toast("Profile updated successfully")
    }

    override fun showProfileUpdateError(message: String) {
        toast(message)
    }
}

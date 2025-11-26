package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.CategoryAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.ImageCarouselAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.ProductAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityMainBinding
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Category
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityMainBinding
    private val db = Firebase.firestore
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        setupDrawer()
        setupFab()
        setupRecyclerViews()

        loadCarouselImages()
        loadCategories()
        loadProducts()
    }

    private fun setupRecyclerViews() {
        productAdapter = ProductAdapter(
            mutableListOf(),
            onWishlistClick = { product -> addProductToWishlist(product) },
            onCartClick = { product -> addProductToCart(product) },
            isWishlistMode = false
        )
        binding.productsRecyclerView.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = productAdapter
        }
    }

    private fun loadProducts() {
        db.collection("products").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w("MainActivity", "Listen failed.", e)
                return@addSnapshotListener
            }
            val products = snapshots?.toObjects<Product>() ?: emptyList()
            productAdapter.updateProducts(products)
        }
    }

    private fun setupFab() {
        binding.fabCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun setupDrawer() {
        setSupportActionBar(binding.toolbar)
        toggle = ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        binding.navView.setNavigationItemSelectedListener(this)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> { /* Ya estamos aquí */ }
            R.id.nav_wishlist -> startActivity(Intent(this, WishlistActivity::class.java))
            R.id.nav_login -> startActivity(Intent(this, LoginActivity::class.java))
            R.id.nav_admin_dashboard -> startActivity(Intent(this, AdminDashboardActivity::class.java))
            R.id.nav_admin_products -> startActivity(Intent(this, AdminProductsActivity::class.java))
            R.id.nav_admin_users -> startActivity(Intent(this, AdminUsersActivity::class.java))
            R.id.nav_logout -> {
                auth.signOut()
                updateUI()
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun updateUI() {
        val user = auth.currentUser
        val menu = binding.navView.menu
        val adminGroup = menu.findItem(R.id.group_admin)

        menu.findItem(R.id.nav_login).isVisible = (user == null)
        menu.findItem(R.id.nav_logout).isVisible = (user != null)
        menu.findItem(R.id.nav_profile).isVisible = (user != null)
        menu.findItem(R.id.nav_wishlist).isVisible = (user != null)
        adminGroup.isVisible = false

        if (user != null) {
            binding.fabCart.show()
            db.collection("users").document(user.uid).get().addOnSuccessListener { document ->
                if (document != null && document.getString("role") == "admin") {
                    adminGroup.isVisible = true
                }
            }
        } else {
            binding.fabCart.hide()
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun addProductToWishlist(product: Product) {
        if (auth.currentUser == null) {
            showLoginRequiredDialog()
            return
        }
        val userId = auth.currentUser!!.uid
        val userDocRef = db.collection("users").document(userId)
        userDocRef.update("wishlist", FieldValue.arrayUnion(product.id))
            .addOnSuccessListener { Toast.makeText(this, "\"${product.name}\" añadido a favoritos", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { e ->
                if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    userDocRef.set(mapOf("wishlist" to listOf(product.id)))
                        .addOnSuccessListener { Toast.makeText(this, "\"${product.name}\" añadido a favoritos", Toast.LENGTH_SHORT).show() }
                        .addOnFailureListener { e2 -> Log.e("MainActivity", "Error creating wishlist", e2) }
                } else {
                    Log.e("MainActivity", "Error adding to wishlist", e)
                }
            }
    }

    private fun addProductToCart(product: Product) {
        if (auth.currentUser == null) {
            showLoginRequiredDialog()
            return
        }
        val userId = auth.currentUser!!.uid
        val cartItemRef = db.collection("users").document(userId).collection("cart").document(product.id)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(cartItemRef)
            val newQuantity = if (snapshot.exists()) {
                val currentQuantity = snapshot.getLong("quantity") ?: 0
                currentQuantity + 1
            } else {
                1
            }
            transaction.set(cartItemRef, mapOf("quantity" to newQuantity, "productRef" to db.collection("products").document(product.id)))
            null
        }.addOnSuccessListener { 
            Toast.makeText(this, "\"${product.name}\" añadido al carrito", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { e ->
            Log.e("MainActivity", "Error al añadir al carrito", e)
        }
    }

    private fun showLoginRequiredDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Required")
            .setMessage("Para continuar, se requiere inicio de sesión del usuario")
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Iniciar sesión") { _, _ -> startActivity(Intent(this, LoginActivity::class.java)) }
            .show()
    }

    private fun loadCarouselImages() {
        db.collection("promotional_images").get().addOnSuccessListener { result ->
            val imageUrls = result.map { it.getString("imageUrl") ?: "" }
            binding.imageCarousel.adapter = ImageCarouselAdapter(imageUrls)
        }.addOnFailureListener { Log.e("MainActivity", "Error getting carousel images: ", it) }
    }

    private fun loadCategories() {
        db.collection("categories").get().addOnSuccessListener { result ->
            val categories = result.toObjects<Category>()
            binding.categoriesRecyclerView.adapter = CategoryAdapter(categories)
        }.addOnFailureListener { Log.e("MainActivity", "Error getting categories: ", it) }
    }
}

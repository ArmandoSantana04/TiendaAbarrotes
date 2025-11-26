package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.ProductAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityWishlistBinding
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

class WishlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWishlistBinding
    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        setupRecyclerView()
        loadWishlist()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            mutableListOf(),
            onWishlistClick = { product -> removeProductFromWishlist(product) },
            onCartClick = { /* No se usa en esta pantalla */ },
            isWishlistMode = true
        )
        binding.wishlistRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@WishlistActivity)
            adapter = productAdapter
        }
    }

    private fun loadWishlist() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w("WishlistActivity", "Listen failed.", e)
                return@addSnapshotListener
            }
            val wishlistIds = snapshot?.get("wishlist") as? List<String>
            if (wishlistIds.isNullOrEmpty()) {
                productAdapter.updateProducts(emptyList()) 
                return@addSnapshotListener
            }

            lifecycleScope.launch {
                val products = wishlistIds.mapNotNull { productId ->
                    try {
                        db.collection("products").document(productId).get().await().toObject<Product>()
                    } catch (e: Exception) {
                        null
                    }
                }
                productAdapter.updateProducts(products)
            }
        }
    }

    private fun removeProductFromWishlist(product: Product) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .update("wishlist", FieldValue.arrayRemove(product.id))
            .addOnSuccessListener { Toast.makeText(this, "Producto eliminado de favoritos", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { e -> Toast.makeText(this, "Error al eliminar: ${e.message}", Toast.LENGTH_SHORT).show() }
    }
}

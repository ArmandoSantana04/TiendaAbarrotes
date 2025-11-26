package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.AdminProductAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityAdminProductsBinding
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

class AdminProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminProductsBinding
    private val db = Firebase.firestore
    private lateinit var productAdapter: AdminProductAdapter
    private var productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAdmin)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarAdmin.setNavigationOnClickListener { onBackPressed() }

        setupRecyclerView()
        loadProducts()

        binding.fabAddProduct.setOnClickListener {
            val intent = Intent(this, AddEditProductActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        productAdapter = AdminProductAdapter(productList,
            onEditClick = { product ->
                val intent = Intent(this, AddEditProductActivity::class.java)
                intent.putExtra("PRODUCT_ID", product.id)
                startActivity(intent)
            },
            onDeleteClick = { product ->
                showDeleteConfirmationDialog(product)
            }
        )
        binding.adminProductsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AdminProductsActivity)
            adapter = productAdapter
        }
    }

    private fun loadProducts() {
        db.collection("products").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w("AdminProductsActivity", "Error listening for product changes.", e)
                return@addSnapshotListener
            }

            val products = snapshots?.toObjects<Product>() ?: emptyList()
            productAdapter.updateProducts(products)
        }
    }

    private fun showDeleteConfirmationDialog(product: Product) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar el producto '${product.name}'? Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                deleteProduct(product)
            }
            .show()
    }

    private fun deleteProduct(product: Product) {
        db.collection("products").document(product.id).delete()
            .addOnSuccessListener { Log.d("AdminProductsActivity", "Producto eliminado con éxito") }
            .addOnFailureListener { e -> Log.e("AdminProductsActivity", "Error al eliminar el producto", e) }
    }
}

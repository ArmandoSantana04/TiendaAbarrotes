package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityAdminDashboardBinding

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarDashboard)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarDashboard.setNavigationOnClickListener { onBackPressed() }

        loadTopSellingProducts()
    }

    private fun loadTopSellingProducts() {
        db.collection("sales").get().addOnSuccessListener { salesSnapshot ->
            val productSales = mutableMapOf<String, Int>()

            for (sale in salesSnapshot.documents) {
                val items = sale.get("items") as? List<Map<String, Any>>
                items?.forEach { item ->
                    val productName = item["productName"] as String
                    val quantity = (item["quantity"] as Long).toInt()
                    productSales[productName] = (productSales[productName] ?: 0) + quantity
                }
            }

            val sortedProducts = productSales.entries.sortedByDescending { it.value }

            val topProduct1 = sortedProducts.getOrNull(0)
            val topProduct2 = sortedProducts.getOrNull(1)

            binding.topProduct1.text = topProduct1?.let { "1. ${it.key} (${it.value} unidades)" } ?: "Aún no hay datos"
            binding.topProduct2.text = topProduct2?.let { "2. ${it.key} (${it.value} unidades)" } ?: ""

        }.addOnFailureListener { e ->
            Log.e("AdminDashboard", "Error loading sales data", e)
        }
    }
}

package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.CartAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityCartBinding
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.CartItem
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

data class CartItemInfo(val cartDoc: DocumentSnapshot, val quantity: Int, val productRef: DocumentSnapshot)

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()
    private lateinit var cartAdapter: CartAdapter
    private var cartItems = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        setupRecyclerView()
        loadCartItems()

        binding.checkoutButton.setOnClickListener {
            proceedToCheckout()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(cartItems,
            onQuantityChanged = { cartItem, change -> updateQuantity(cartItem, change) },
            onRemove = { cartItem -> removeItem(cartItem) }
        )
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cartRecyclerView.adapter = cartAdapter
    }

    private fun loadCartItems() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("cart").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w("CartActivity", "Error listening for cart changes.", e)
                return@addSnapshotListener
            }
            lifecycleScope.launch {
                val items = snapshots?.documents?.mapNotNull { doc ->
                    val productRef = doc.getDocumentReference("productRef")
                    val quantity = doc.getLong("quantity")?.toInt() ?: 0
                    productRef?.let { ref ->
                        try {
                            val productDoc = ref.get().await()
                            productDoc.toObject<Product>()?.let { CartItem(it, quantity) }
                        } catch (e: Exception) { null }
                    }
                } ?: emptyList()

                cartAdapter.updateItems(items)
                calculateTotal(items)
            }
        }
    }

    private fun calculateTotal(items: List<CartItem>) {
        val total = items.sumOf { it.product.price * it.quantity }
        binding.totalAmountText.text = "Total: $${String.format("%.2f", total)}"
    }

    private fun updateQuantity(cartItem: CartItem, change: Int) {
        val newQuantity = cartItem.quantity + change
        if (newQuantity <= 0) {
            removeItem(cartItem)
        } else {
            val userId = auth.currentUser?.uid ?: return
            db.collection("users").document(userId).collection("cart").document(cartItem.product.id)
                .update("quantity", newQuantity)
        }
    }

    private fun removeItem(cartItem: CartItem) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("cart").document(cartItem.product.id)
            .delete()
            .addOnSuccessListener { Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show() }
    }

    private fun proceedToCheckout() {
        val userId = auth.currentUser?.uid ?: return
        val cartRef = db.collection("users").document(userId).collection("cart")

        lifecycleScope.launch {
            val cartItemsSnapshot = try { cartRef.get().await() } catch (e: Exception) {
                Toast.makeText(this@CartActivity, "Error al leer el carrito: ${e.message}", Toast.LENGTH_LONG).show()
                return@launch
            }

            if (cartItemsSnapshot.isEmpty) {
                Toast.makeText(this@CartActivity, "El carrito está vacío.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            db.runTransaction { transaction ->
                val productsToUpdate = mutableListOf<CartItemInfo>()
                for (doc in cartItemsSnapshot.documents) {
                    val productRef = doc.getDocumentReference("productRef")!!
                    val productSnapshot = transaction.get(productRef)
                    val quantity = doc.getLong("quantity")!!.toInt()
                    productsToUpdate.add(CartItemInfo(doc, quantity, productSnapshot))
                }

                for (item in productsToUpdate) {
                    val currentStock = item.productRef.getLong("stock")!!.toInt()
                    if (currentStock < item.quantity) {
                        throw Exception("No hay stock para '${item.productRef.getString("name")}'.")
                    }
                }

                var totalAmount = 0.0
                val saleItems = mutableListOf<Map<String, Any>>()

                for (item in productsToUpdate) {
                    val productRef = item.productRef.reference
                    transaction.update(productRef, "stock", item.productRef.getLong("stock")!! - item.quantity)
                    val price = item.productRef.getDouble("price")!!
                    totalAmount += price * item.quantity
                    saleItems.add(mapOf("productName" to item.productRef.getString("name")!!, "quantity" to item.quantity, "price" to price))
                }

                val saleRef = db.collection("sales").document()
                transaction.set(saleRef, mapOf(
                    "userId" to userId,
                    "timestamp" to FieldValue.serverTimestamp(),
                    "totalAmount" to totalAmount,
                    "items" to saleItems
                ))

                for (item in productsToUpdate) {
                    transaction.delete(item.cartDoc.reference)
                }
                saleRef.id
            }.addOnSuccessListener { saleId ->
                val intent = Intent(this@CartActivity, PurchaseConfirmationActivity::class.java)
                intent.putExtra("PURCHASE_ID", saleId)
                startActivity(intent)
                finish()
            }.addOnFailureListener { e ->
                Toast.makeText(this@CartActivity, "Error en la compra: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("CartActivity", "Checkout failed", e)
            }
        }
    }
}

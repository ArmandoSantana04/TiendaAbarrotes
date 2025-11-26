package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityAddEditProductBinding
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditProductBinding
    private val db = Firebase.firestore
    private var productId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productId = intent.getStringExtra("PRODUCT_ID")

        setupToolbar()
        setupSaveButton()

        if (productId != null) {
            loadProductData()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarAddEdit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarAddEdit.setNavigationOnClickListener { onBackPressed() }
        binding.toolbarAddEdit.title = if (productId == null) "Añadir Producto" else "Editar Producto"
    }

    private fun loadProductData() {
        productId?.let {
            db.collection("products").document(it).get().addOnSuccessListener { doc ->
                val product = doc.toObject(Product::class.java)
                if (product != null) {
                    binding.nameEditText.setText(product.name)
                    binding.priceEditText.setText(product.price.toString())
                    binding.stockEditText.setText(product.stock.toString())
                    binding.imageUrlEditText.setText(product.imageUrl)
                }
            }
        }
    }

    private fun setupSaveButton() {
        binding.saveProductButton.setOnClickListener {
            val name = binding.nameEditText.text.toString()
            val price = binding.priceEditText.text.toString().toDoubleOrNull()
            val stock = binding.stockEditText.text.toString().toIntOrNull()
            val imageUrl = binding.imageUrlEditText.text.toString()

            if (name.isBlank() || price == null || stock == null || imageUrl.isBlank()) {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val product = Product(id = productId ?: "", name, price, imageUrl, stock)
            saveProduct(product)
        }
    }

    private fun saveProduct(product: Product) {
        val collection = db.collection("products")
        val task = if (productId == null) {
            // Añadir nuevo producto
            collection.add(product)
        } else {
            // Editar producto existente
            collection.document(productId!!).set(product)
        }

        task.addOnSuccessListener {
            Toast.makeText(this, "Producto guardado con éxito", Toast.LENGTH_SHORT).show()
            finish() // Cerrar la actividad y volver a la lista
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Error al guardar el producto: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

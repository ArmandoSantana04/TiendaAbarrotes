package mx.tecnm.cdhidalgo.tiendaabarrotes.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import mx.tecnm.cdhidalgo.tiendaabarrotes.R
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

class ProductAdapter(
    private var products: MutableList<Product>,
    private val onWishlistClick: (Product) -> Unit,
    private val onCartClick: (Product) -> Unit,
    private val isWishlistMode: Boolean = false
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.product_item, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product, onWishlistClick, onCartClick, isWishlistMode)
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        notifyDataSetChanged()
    }

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productName: TextView = itemView.findViewById(R.id.product_name)
        private val productPrice: TextView = itemView.findViewById(R.id.product_price)
        private val productImage: ImageView = itemView.findViewById(R.id.product_image)
        private val wishlistButton: ImageButton = itemView.findViewById(R.id.add_to_wishlist_button)
        private val cartButton: ImageButton = itemView.findViewById(R.id.add_to_cart_button)

        fun bind(product: Product, onWishlistClick: (Product) -> Unit, onCartClick: (Product) -> Unit, isWishlistMode: Boolean) {
            productName.text = product.name
            productPrice.text = "$${String.format("%.2f", product.price)}"
            Glide.with(itemView.context).load(product.imageUrl).into(productImage)

            // Ocultar botón de añadir al carrito si estamos en la lista de deseos
            cartButton.visibility = if (isWishlistMode) View.GONE else View.VISIBLE

            if (isWishlistMode) {
                wishlistButton.setColorFilter(Color.YELLOW)
            } else {
                wishlistButton.clearColorFilter()
            }

            wishlistButton.setOnClickListener { onWishlistClick(product) }
            cartButton.setOnClickListener { onCartClick(product) }
        }
    }
}

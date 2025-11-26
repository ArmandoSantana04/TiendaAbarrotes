package mx.tecnm.cdhidalgo.tiendaabarrotes.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import mx.tecnm.cdhidalgo.tiendaabarrotes.R
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.CartItem

class CartAdapter(
    private var cartItems: MutableList<CartItem>,
    private val onQuantityChanged: (CartItem, Int) -> Unit,
    private val onRemove: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cart_item, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartItems[position]
        holder.bind(cartItem, onQuantityChanged, onRemove)
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateItems(newItems: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newItems)
        notifyDataSetChanged()
    }

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productName: TextView = itemView.findViewById(R.id.product_name_cart)
        private val productPrice: TextView = itemView.findViewById(R.id.product_price_cart)
        private val productImage: ImageView = itemView.findViewById(R.id.product_image_cart)
        private val quantityText: TextView = itemView.findViewById(R.id.quantity_text)
        private val addButton: ImageButton = itemView.findViewById(R.id.add_button)
        private val removeButton: ImageButton = itemView.findViewById(R.id.remove_button)

        fun bind(cartItem: CartItem, onQuantityChanged: (CartItem, Int) -> Unit, onRemove: (CartItem) -> Unit) {
            productName.text = cartItem.product.name
            productPrice.text = "$${String.format("%.2f", cartItem.product.price * cartItem.quantity)}"
            quantityText.text = cartItem.quantity.toString()
            Glide.with(itemView.context).load(cartItem.product.imageUrl).into(productImage)

            addButton.setOnClickListener { onQuantityChanged(cartItem, 1) }
            removeButton.setOnClickListener { onQuantityChanged(cartItem, -1) }
            removeButton.setOnLongClickListener {
                onRemove(cartItem)
                true
            }
        }
    }
}

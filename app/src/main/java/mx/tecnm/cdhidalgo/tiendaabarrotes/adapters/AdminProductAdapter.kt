package mx.tecnm.cdhidalgo.tiendaabarrotes.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import mx.tecnm.cdhidalgo.tiendaabarrotes.R
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.Product

class AdminProductAdapter(
    private var products: MutableList<Product>,
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.admin_product_item, parent, false)
        return AdminProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product, onEditClick, onDeleteClick)
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        notifyDataSetChanged()
    }

    class AdminProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productName: TextView = itemView.findViewById(R.id.product_name_admin)
        private val productStock: TextView = itemView.findViewById(R.id.product_stock_admin)
        private val productImage: ImageView = itemView.findViewById(R.id.product_image_admin)
        private val editButton: Button = itemView.findViewById(R.id.edit_button_admin)
        private val deleteButton: Button = itemView.findViewById(R.id.delete_button_admin)

        fun bind(product: Product, onEditClick: (Product) -> Unit, onDeleteClick: (Product) -> Unit) {
            productName.text = product.name
            productStock.text = "Stock: ${product.stock}"
            Glide.with(itemView.context).load(product.imageUrl).into(productImage)

            editButton.setOnClickListener { onEditClick(product) }
            deleteButton.setOnClickListener { onDeleteClick(product) }
        }
    }
}

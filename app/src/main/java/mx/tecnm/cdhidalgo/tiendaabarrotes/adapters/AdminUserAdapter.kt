package mx.tecnm.cdhidalgo.tiendaabarrotes.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import mx.tecnm.cdhidalgo.tiendaabarrotes.R
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.User

class AdminUserAdapter(
    private var users: MutableList<User>,
    private val onBlockClick: (User) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.AdminUserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminUserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.admin_user_item, parent, false)
        return AdminUserViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminUserViewHolder, position: Int) {
        val user = users[position]
        holder.bind(user, onBlockClick)
    }

    override fun getItemCount(): Int = users.size

    fun updateUsers(newUsers: List<User>) {
        users.clear()
        users.addAll(newUsers)
        notifyDataSetChanged()
    }

    class AdminUserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val userEmail: TextView = itemView.findViewById(R.id.user_email_admin)
        private val userRole: TextView = itemView.findViewById(R.id.user_role_admin)
        private val blockButton: Button = itemView.findViewById(R.id.block_user_button)

        fun bind(user: User, onBlockClick: (User) -> Unit) {
            userEmail.text = user.email
            userRole.text = "Rol: ${user.role}"
            // Aquí se podría cambiar el texto del botón a "Desbloquear" si el usuario ya está bloqueado
            blockButton.setOnClickListener { onBlockClick(user) }
        }
    }
}

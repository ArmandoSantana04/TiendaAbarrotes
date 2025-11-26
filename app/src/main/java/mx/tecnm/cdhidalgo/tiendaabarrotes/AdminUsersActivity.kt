package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import mx.tecnm.cdhidalgo.tiendaabarrotes.adapters.AdminUserAdapter
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityAdminUsersBinding
import mx.tecnm.cdhidalgo.tiendaabarrotes.models.User

class AdminUsersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminUsersBinding
    private val db = Firebase.firestore
    private lateinit var userAdapter: AdminUserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAdminUsers)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarAdminUsers.setNavigationOnClickListener { onBackPressed() }

        setupRecyclerView()
        loadUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = AdminUserAdapter(mutableListOf()) { user ->
            // Por ahora, solo mostraremos un Toast.
            // La lógica de bloqueo real requiere Cloud Functions.
            Toast.makeText(this, "La función de bloqueo se implementará con Cloud Functions", Toast.LENGTH_LONG).show()
        }
        binding.adminUsersRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AdminUsersActivity)
            adapter = userAdapter
        }
    }

    private fun loadUsers() {
        db.collection("users").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w("AdminUsersActivity", "Error listening for user changes.", e)
                return@addSnapshotListener
            }

            val users = snapshots?.toObjects<User>() ?: emptyList()
            // Como no podemos obtener el email fácilmente, lo dejaremos en blanco por ahora.
            userAdapter.updateUsers(users)
        }
    }
}

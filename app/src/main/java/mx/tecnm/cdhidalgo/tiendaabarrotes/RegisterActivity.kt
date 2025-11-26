package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val emailInput = findViewById<EditText>(R.id.email_input_register)
        val passwordInput = findViewById<EditText>(R.id.password_input_register)
        val registerButton = findViewById<Button>(R.id.register_button)

        registerButton.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            // Si la cuenta se crea con éxito, crear el documento en Firestore
                            val userId = task.result?.user?.uid
                            if (userId != null) {
                                val newUser = hashMapOf(
                                    "role" to "customer"
                                )
                                db.collection("users").document(userId).set(newUser)
                                    .addOnSuccessListener {
                                        Log.d("RegisterActivity", "User document created in Firestore")
                                        val intent = Intent(this, MainActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }
                                    .addOnFailureListener { e ->
                                        Log.w("RegisterActivity", "Error creating user document", e)
                                        Toast.makeText(baseContext, "Error al guardar datos de usuario.", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        } else {
                            Toast.makeText(baseContext, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(baseContext, "Please fill all fields.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

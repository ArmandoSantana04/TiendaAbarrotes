package mx.tecnm.cdhidalgo.tiendaabarrotes.models

import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId val uid: String = "",
    val email: String = "",
    val role: String = "customer"
)

package edu.bluejack24_2.actionknight.utils

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object ActivityRepository {

    fun createActivityToFirestore(uid : String, username : String, email : String){
        val db = Firebase.firestore

        val newUser = hashMapOf(
            "userId" to uid,
            "username" to username,
            "email" to email,
        )

        db.collection("users").document(uid)
            .set(newUser)
            .addOnSuccessListener {
                Log.d("Firestore", "User successfully added!")
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error adding user", e)
            }
    }
}

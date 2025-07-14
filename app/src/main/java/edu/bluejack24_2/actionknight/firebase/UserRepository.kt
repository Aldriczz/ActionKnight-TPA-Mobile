package edu.bluejack24_2.actionknight.utils

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object UserRepository {

    fun createUserToFirestore(uid : String, username : String, email : String, photo_picture : String){
        val db = Firebase.firestore

        val newUser = hashMapOf(
            "userId" to uid,
            "username" to username,
            "email" to email,
            "profile_picture" to photo_picture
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

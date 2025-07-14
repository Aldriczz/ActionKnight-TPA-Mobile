package edu.bluejack24_2.actionknight.utils

import android.app.Activity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

object AuthUtils {

    fun getCurrentUser(): FirebaseUser? {
        return FirebaseAuth.getInstance().currentUser
    }

    fun logout(activity: Activity) {
        FirebaseAuth.getInstance().signOut()
    }

}

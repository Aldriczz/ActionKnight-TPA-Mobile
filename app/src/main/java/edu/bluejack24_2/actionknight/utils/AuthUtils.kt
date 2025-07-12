package edu.bluejack24_2.actionknight.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.activities.LoginActivity
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.activities.MainActivity

object AuthUtils {

    fun navigateToLoginActivity(activity: Activity) {
        val intent = Intent(activity, LoginActivity::class.java)
        activity.startActivity(intent)
        activity.finish()
    }

    fun navigateToMainActivity(activity: Activity){
        val intent = Intent(activity, MainActivity::class.java)
        activity.startActivity(intent)
        activity.finish()
    }

    fun getCurrentUser(): FirebaseUser? {
        return FirebaseAuth.getInstance().currentUser
    }

    fun logoutAndNavigateToLogin(activity: Activity) {
        FirebaseAuth.getInstance().signOut()
        navigateToLoginActivity(activity)
    }

}

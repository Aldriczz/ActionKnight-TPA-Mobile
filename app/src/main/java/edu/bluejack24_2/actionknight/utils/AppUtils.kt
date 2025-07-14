package edu.bluejack24_2.actionknight.utils

import android.app.Activity
import android.content.Intent
import edu.bluejack24_2.actionknight.activities.LoginActivity
import edu.bluejack24_2.actionknight.activities.MainActivity

object AppUtils {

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
}

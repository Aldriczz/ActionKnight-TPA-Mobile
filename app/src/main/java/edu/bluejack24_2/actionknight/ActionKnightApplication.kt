package edu.bluejack24_2.actionknight

import android.app.Application
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ActionKnightApplication : Application()
{
    override fun onCreate() {
        super.onCreate()

        val config = HashMap<String, String>()
        config["cloud_name"] = "dq1eyseqs"
        config["api_key"] = "787864633492294"
        config["api_secret"] = "jqJ9gLe26GUSXruzPRTosBHLVyE"

        MediaManager.init(this, config)
    }
}

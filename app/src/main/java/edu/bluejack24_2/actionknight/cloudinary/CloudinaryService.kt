package edu.bluejack24_2.actionknight.cloudinary

import android.app.Application
import android.net.Uri
import com.cloudinary.android.MediaManager

class CloudinaryService : Application() {

    override fun onCreate() {
        super.onCreate()

        val config = HashMap<String, String>()
        config["cloud_name"] = "dq1eyseqs"
        config["api_key"] = "787864633492294"
        config["api_secret"] = "jqJ9gLe26GUSXruzPRTosBHLVyE"

        MediaManager.init(this, config)
    }

    fun uploadImageToCloudinary(uri : Uri){

    }

}
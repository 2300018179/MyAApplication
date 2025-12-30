package com.pmob.myapplication

import android.app.Application
import com.cloudinary.android.MediaManager

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val config = HashMap<String, Any>()
        config["cloud_name"] = "dqovoulxs"
        config["api_key"] = "393516678453973"
        config["api_secret"] = "-7owbxkohe2atOLn6GI17M8CtK4"
        MediaManager.init(this, config)
    }
}

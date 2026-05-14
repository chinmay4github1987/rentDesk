package com.rentdesk.app

import android.app.Application
import com.rentdesk.app.network.AppwriteClient
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RentDeskApplication : Application(){
    override fun onCreate() {
        super.onCreate()
        AppwriteClient.init(this)
    }
}
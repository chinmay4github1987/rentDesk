package com.rentdesk.app.network

import android.content.Context
import com.rentdesk.app.utils.Constants
import io.appwrite.Client
import io.appwrite.services.Account
import io.appwrite.services.Databases
import io.appwrite.services.Functions
import io.appwrite.services.Realtime

object AppwriteClient {

    private lateinit var client: Client

    fun init(context: Context) {
        client = Client(context)
            .setEndpoint(Constants.ENDPOINT)
            .setProject(Constants.PROJECT_ID)
            .setSelfSigned(false)
    }

    fun getClient(): Client    = client
    fun getAccount(): Account  = Account(client)
    fun getDatabases(): Databases = Databases(client)
    fun getFunctions(): Functions = Functions(client)
    fun getRealtime(): Realtime   = Realtime(client)
}
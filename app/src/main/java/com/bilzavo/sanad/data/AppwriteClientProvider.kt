package com.bilzavo.sanad.data

import android.content.Context
import io.appwrite.Client

/**
 * Shared public Appwrite client configuration for the SANAD Android app.
 * No API key or server credential is stored in the mobile application.
 */
object AppwriteClientProvider {
    const val ENDPOINT = "https://fra.cloud.appwrite.io/v1"
    const val PROJECT_ID = "6b2965640034b68015de"
    const val DATABASE_ID = "sanad_main"

    @Volatile
    private var instance: Client? = null

    fun get(context: Context): Client =
        instance ?: synchronized(this) {
            instance ?: Client(context.applicationContext)
                .setEndpoint(ENDPOINT)
                .setProject(PROJECT_ID)
                .also { instance = it }
        }
}

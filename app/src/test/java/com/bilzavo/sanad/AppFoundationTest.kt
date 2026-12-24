package com.bilzavo.sanad

import com.bilzavo.sanad.data.AppwriteConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFoundationTest {
    @Test
    fun appwriteUsesTheDedicatedSanadCloudProject() {
        assertTrue(AppwriteConfig.ENDPOINT.startsWith("https://fra.cloud.appwrite.io/v1"))
        assertEquals("6b2965640034b68015de", AppwriteConfig.PROJECT_ID)
        assertEquals("sanad_main", AppwriteConfig.DATABASE_ID)
    }
}

package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppConstants
import com.example.core.FirebaseConfigStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appBrandingAndSupportMetadataMatch() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Trade With Sudarshan", context.getString(R.string.app_name))
        assertEquals("https://wa.me/918955123624", context.getString(R.string.support_whatsapp_url))
        assertEquals("+91 8955123624", AppConstants.SUPPORT_WHATSAPP_NUMBER)
        assertFalse(AppConstants.REAL_MONEY_TRADING_ENABLED)
    }

    @Test
    fun firebaseConfigStatusHonestyCheckWhenUnconfigured() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val status = FirebaseConfigStatus.inspect(context)
        assertFalse(status.isConfigured)
        assertTrue(status.statusTitle.contains("Local Mode", ignoreCase = true))
        assertEquals("com.aistudio.tradesudarshan.kqvrmx", status.expectedPackageId)
    }
}

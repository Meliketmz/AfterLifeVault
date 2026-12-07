package com.afterlifevault.app.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.BuildConfig
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class BackendAccountDeviceTest {
    @Test
    fun checksLiveLoginOrNetworkFailureUsingAndroidHttps() = runBlocking {
        val scenario = InstrumentationRegistry.getArguments().getString("authSmoke")
        assumeTrue(scenario == "online" || scenario == "offline")
        assumeTrue(BuildConfig.API_BASE_URL.isNotBlank())
        val client = BackendAccountClient(BuildConfig.API_BASE_URL)

        // Var olmayan sentetik hesapla salt okunur giriş denemesi.
        val failure = runCatching {
            client.login(UUID.randomUUID().toString() + "@example.invalid", "synthetic-login-probe")
        }.exceptionOrNull()

        if (scenario == "online") {
            assertTrue(failure is AccountHttpException)
            assertEquals(401, (failure as AccountHttpException).statusCode)
        } else {
            assertTrue(failure is IOException)
        }
    }
}

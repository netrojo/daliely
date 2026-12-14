package com.daliely.touristguide.data

import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.data.remote.geoapify.GeoapifyNetworkModule
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.util.concurrent.TimeUnit

/**
 * Verifies that API requests to Geoapify hosts carry the same runtime key that
 * [GeoapifyApiConfig.hasApiKey] validates. No real key is printed.
 */
class GeoapifyInterceptorTest {

    @Test
    fun `geoapify requests receive the configured runtime key`() {
        val request = Request.Builder()
            .url("https://api.geoapify.com/v1/geocode/search?text=Cairo")
            .build()
        val response = GeoapifyNetworkModule.provideApiKeyInterceptor().intercept(FakeChain(request))
        val resultUrl = response.request.url
        assertEquals("api.geoapify.com", resultUrl.host)
        assertEquals("Cairo", resultUrl.queryParameter("text"))
        assertNotNull(resultUrl.queryParameter("apiKey"))
        assertEquals(GeoapifyApiConfig.normalizedApiKey(), resultUrl.queryParameter("apiKey"))
    }

    @Test
    fun `non geoapify requests are left unchanged`() {
        val request = Request.Builder().url("https://example.com/search?text=Cairo").build()
        val response = GeoapifyNetworkModule.provideApiKeyInterceptor().intercept(FakeChain(request))
        assertEquals(null, response.request.url.queryParameter("apiKey"))
    }

    private class FakeChain(private val request: Request) : Interceptor.Chain {
        override fun request(): Request = request
        override fun proceed(request: Request): Response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("{}".toResponseBody())
            .build()
        override fun connection(): Connection? = null
        override fun connectTimeoutMillis(): Int = 0
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun readTimeoutMillis(): Int = 0
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = 0
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun call(): Call = throw UnsupportedOperationException()
    }
}

package com.example.lab1.network

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class NetworkTestSettings @Inject constructor() {
    var isTestMode by mutableStateOf(false)
    var simulateNoNetwork by mutableStateOf(false)
    var simulateServerError by mutableStateOf(false)
    var simulateSlowResponse by mutableStateOf(false)
    var simulateDelayMs: Long = 0L


    fun resetAll() {
        isTestMode = false
        simulateNoNetwork = false
        simulateServerError = false
        simulateSlowResponse = false
        simulateDelayMs = 0L
    }
}

@Singleton
class TestModeInterceptor @Inject constructor(
    private val settings: NetworkTestSettings
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!settings.isTestMode) return chain.proceed(chain.request())

        if (settings.simulateNoNetwork) {
            throw java.io.IOException("Simulated No Network")
        }

        if (settings.simulateDelayMs > 0) {
            Thread.sleep(settings.simulateDelayMs)
        }

        if (settings.simulateServerError) {
            return Response.Builder()
                .request(chain.request())
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .code(500)
                .message("Simulated Server Error")
                .body(okhttp3.ResponseBody.create(null, "Error"))
                .build()
        }

        return chain.proceed(chain.request())
    }
}
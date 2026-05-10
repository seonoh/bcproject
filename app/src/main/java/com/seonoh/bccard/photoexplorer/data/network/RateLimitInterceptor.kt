package com.seonoh.bccard.photoexplorer.data.network

import android.util.Log
import com.seonoh.bccard.photoexplorer.core.network.RateLimitManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RateLimitInterceptor @Inject constructor(
    private val rateLimitManager: RateLimitManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val remaining = response.header(HEADER_RATE_LIMIT_REMAINING)?.toIntOrNull()
        val limit = response.header(HEADER_RATE_LIMIT_LIMIT)?.toIntOrNull()
        Log.d(TAG, "[RESPONSE] code=${response.code}, url=${request.url.encodedPath}, limit=$limit, remaining=$remaining, isRateLimited=${rateLimitManager.isRateLimited.value}")

        if (remaining != null) {
            rateLimitManager.updateFromResponse(remaining)
        }

        if (response.code == 403 || response.code == 429) {
            Log.w(TAG, "[RATE_LIMITED] ${response.code} 응답 수신 - rate limit 마킹")
            rateLimitManager.markRateLimited()
        }

        return response
    }

    companion object {
        private const val TAG = "UNSPLASH_DEBUG"
        private const val HEADER_RATE_LIMIT_REMAINING = "X-Ratelimit-Remaining"
        private const val HEADER_RATE_LIMIT_LIMIT = "X-Ratelimit-Limit"
    }
}

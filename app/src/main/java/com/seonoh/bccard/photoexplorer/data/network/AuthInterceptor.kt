package com.seonoh.bccard.photoexplorer.data.network

import com.seonoh.bccard.photoexplorer.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Client-ID ${BuildConfig.UNSPLASH_ACCESS_KEY}")
            .addHeader("Accept-Version", "v1")
            .build()
        return chain.proceed(request)
    }
}

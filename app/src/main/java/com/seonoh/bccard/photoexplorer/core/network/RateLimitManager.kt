package com.seonoh.bccard.photoexplorer.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RateLimitManager @Inject constructor() {

    private val remaining = AtomicInteger(UNKNOWN)

    private val _isRateLimited = MutableStateFlow(false)
    val isRateLimited: StateFlow<Boolean> = _isRateLimited.asStateFlow()

    fun updateFromResponse(remainingCount: Int) {
        remaining.set(remainingCount)
        _isRateLimited.value = remainingCount <= 0
    }

    fun markRateLimited() {
        remaining.set(0)
        _isRateLimited.value = true
    }

    fun isExhausted(): Boolean = remaining.get() == 0

    companion object {
        private const val UNKNOWN = -1
    }
}

class RateLimitExceededException : Exception("Unsplash API rate limit exceeded")

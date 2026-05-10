package com.seonoh.bccard.photoexplorer.core.network

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ApiErrorMapper {

    const val DEFAULT_MESSAGE = "알 수 없는 오류가 발생했습니다"

    fun toUserMessage(throwable: Throwable?): String = when (throwable) {
        null -> DEFAULT_MESSAGE
        is RateLimitExceededException -> "Unsplash API 사용량을 모두 사용했습니다.\n캐싱된 이미지 및 좋아요 목록 이미지는 확인할 수 있습니다.\n매 정시 API 사용량이 초기화됩니다."
        is UnknownHostException -> "네트워크 연결을 확인해주세요"
        is SocketTimeoutException -> "응답 시간이 초과되었습니다. 다시 시도해주세요"
        is IOException -> "네트워크 오류가 발생했습니다. 잠시 후 다시 시도해주세요"
        is HttpException -> when (throwable.code()) {
            401, 403 -> "Unsplash API 사용량을 모두 사용했습니다.\n캐싱된 이미지 및 좋아요 목록 이미지는 확인할 수 있습니다.\n매 정시 API 사용량이 초기화됩니다."
            404 -> "요청한 정보를 찾을 수 없습니다"
            429 -> "요청이 너무 많습니다. 잠시 후 다시 시도해주세요"
            in 500..599 -> "서버 오류입니다. 잠시 후 다시 시도해주세요"
            else -> "요청 처리에 실패했습니다 (${throwable.code()})"
        }
        else -> throwable.message ?: DEFAULT_MESSAGE
    }
}

package com.seonoh.bccard.photoexplorer.core.network

import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ApiErrorMapperTest {

    // null 입력 시 기본 에러 메시지를 반환하는지 검증
    @Test
    fun `toUserMessage returns default message when throwable is null`() {
        val result = ApiErrorMapper.toUserMessage(null)
        assertEquals(ApiErrorMapper.DEFAULT_MESSAGE, result)
    }

    // DNS 확인 실패(UnknownHostException) 시 네트워크 연결 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns network connection message for UnknownHostException`() {
        val exception = UnknownHostException()
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("네트워크 연결을 확인해주세요", result)
    }

    // 응답 시간 초과(SocketTimeoutException) 시 타임아웃 메시지 반환 검증
    @Test
    fun `toUserMessage returns timeout message for SocketTimeoutException`() {
        val exception = SocketTimeoutException()
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("응답 시간이 초과되었습니다. 다시 시도해주세요", result)
    }

    // 일반 네트워크 오류(IOException) 시 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns network error message for IOException`() {
        val exception = IOException()
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("네트워크 오류가 발생했습니다. 잠시 후 다시 시도해주세요", result)
    }

    // HTTP 401 인증 실패 시 권한 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns unauthorized message for HTTP 401`() {
        val exception = createHttpException(401)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("접근 권한이 없습니다", result)
    }

    // HTTP 403 접근 거부 시 권한 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns unauthorized message for HTTP 403`() {
        val exception = createHttpException(403)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("접근 권한이 없습니다", result)
    }

    // HTTP 404 리소스 미존재 시 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns not found message for HTTP 404`() {
        val exception = createHttpException(404)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("요청한 정보를 찾을 수 없습니다", result)
    }

    // HTTP 429 요청 제한 초과 시 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns too many requests message for HTTP 429`() {
        val exception = createHttpException(429)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("요청이 너무 많습니다. 잠시 후 다시 시도해주세요", result)
    }

    // HTTP 500 서버 내부 오류 시 안내 메시지 반환 검증
    @Test
    fun `toUserMessage returns server error message for HTTP 500`() {
        val exception = createHttpException(500)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("서버 오류입니다. 잠시 후 다시 시도해주세요", result)
    }

    // HTTP 503 서비스 불가 시 서버 오류 메시지 반환 검증
    @Test
    fun `toUserMessage returns server error message for HTTP 503`() {
        val exception = createHttpException(503)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("서버 오류입니다. 잠시 후 다시 시도해주세요", result)
    }

    // 매핑되지 않은 HTTP 상태코드(400) 시 코드 포함 메시지 반환 검증
    @Test
    fun `toUserMessage returns generic error message for HTTP 400`() {
        val exception = createHttpException(400)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("요청 처리에 실패했습니다 (400)", result)
    }

    // 알 수 없는 예외에 메시지가 있을 경우 해당 메시지를 그대로 반환하는지 검증
    @Test
    fun `toUserMessage returns exception message for unknown exception with message`() {
        val exception = RuntimeException("Custom error message")
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals("Custom error message", result)
    }

    // 알 수 없는 예외에 메시지가 없을 경우 기본 메시지를 반환하는지 검증
    @Test
    fun `toUserMessage returns default message for unknown exception without message`() {
        val exception = RuntimeException(null as String?)
        val result = ApiErrorMapper.toUserMessage(exception)
        assertEquals(ApiErrorMapper.DEFAULT_MESSAGE, result)
    }

    private fun createHttpException(code: Int): HttpException {
        val response = Response.error<Any>(code, "".toResponseBody())
        return HttpException(response)
    }
}

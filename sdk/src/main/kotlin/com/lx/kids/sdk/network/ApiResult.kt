package com.lx.kids.sdk.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * 通用网络请求结果封装
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val code: Int = -1,
        val message: String,
        val throwable: Throwable? = null
    ) : ApiResult<Nothing>()
}

/**
 * 安全执行网络请求的扩展函数
 * 统一处理异常，避免每个调用处重复 try-catch
 *
 * 用法：
 *   val result = safeApiCall { apiService.getXxx() }
 *   when (result) {
 *       is ApiResult.Success -> { result.data }
 *       is ApiResult.Error   -> { result.message }
 *   }
 */
suspend fun <T> safeApiCall(
    call: suspend () -> Response<T>
): ApiResult<T> = withContext(Dispatchers.IO) {
    try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error(response.code(), "响应体为空")
            }
        } else {
            ApiResult.Error(
                code = response.code(),
                message = "请求失败：${response.code()} ${response.message()}"
            )
        }
    } catch (e: java.net.UnknownHostException) {
        ApiResult.Error(message = "网络连接失败，请检查网络", throwable = e)
    } catch (e: java.net.SocketTimeoutException) {
        ApiResult.Error(message = "请求超时，请稍后重试", throwable = e)
    } catch (e: Exception) {
        ApiResult.Error(message = e.message ?: "未知错误", throwable = e)
    }
}


package com.lx.kids.sdk.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * OkHttpClient 单例提供者
 * 所有 App 通过此类获取 HTTP 客户端，避免重复创建
 *
 * 用法：
 *   val client = HttpClientProvider.client
 *   val retrofit = HttpClientProvider.createRetrofit("https://api.example.com/")
 */
object HttpClientProvider {

    private const val CONNECT_TIMEOUT = 15L
    private const val READ_TIMEOUT = 30L
    private const val WRITE_TIMEOUT = 30L

    // Token 获取函数，由各 App 在初始化时注入
    private var tokenProvider: (() -> String?)? = null

    /**
     * 初始化，在 Application.onCreate() 中调用
     * @param getToken 获取当前 Token 的函数
     */
    fun init(getToken: () -> String?) {
        tokenProvider = getToken
    }

    /**
     * 全局单例 OkHttpClient
     */
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor(HeaderInterceptor { tokenProvider?.invoke() })
            .addInterceptor(buildLoggingInterceptor())
            .build()
    }

    /**
     * 创建 Retrofit 实例
     * @param baseUrl API 根地址
     */
    fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * 日志拦截器（仅 Debug 模式输出详情）
     */
    private fun buildLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor { message ->
            android.util.Log.d("KidsHttp", message)
        }.apply {
            level = if (isDebugBuild()) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    private fun isDebugBuild(): Boolean {
        return try {
            val clazz = Class.forName("com.lx.kids.BuildConfig")
            clazz.getField("DEBUG").getBoolean(null)
        } catch (e: Exception) {
            true // 找不到时默认开启日志
        }
    }
}

/**
 * Header 拦截器
 * 统一添加 Token、Content-Type、设备信息等请求头
 */
class HeaderInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val originalRequest = chain.request()
        val token = tokenProvider()

        val newRequest = originalRequest.newBuilder().apply {
            header("Content-Type", "application/json")
            header("Accept", "application/json")
            header("X-Platform", "Android")
            header("X-App-Version", getAppVersion())
            // Token 不为空时添加授权头
            if (!token.isNullOrEmpty()) {
                header("Authorization", "Bearer $token")
            }
        }.build()

        val response = chain.proceed(newRequest)

        // 记录请求日志
        android.util.Log.d(
            "KidsHttp",
            "[${response.code}] ${originalRequest.method} ${originalRequest.url}"
        )

        return response
    }

    private fun getAppVersion(): String {
        return try {
            val clazz = Class.forName("com.lx.kids.BuildConfig")
            clazz.getField("VERSION_NAME").get(null)?.toString() ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }
}


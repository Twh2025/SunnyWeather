package com.sunnyweather.android.logic.network

import com.sunnyweather.android.logic.model.PlaceResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.RuntimeException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/*
定义一个统一的网络数据源访问入口，对所有网络请求的API进行封装
 */
object SunnyWeatherNetwork {
    // 1. 创建PlaceService接口的 Retrofit 代理对象
    private val placeService = ServiceCreator.create(PlaceService::class.java)

    // 2. 对外暴露的搜索地点API（挂起函数，支持协程调用）
    suspend fun searchPlaces(query: String): PlaceResponse { // 返回具体数据模型类（需替换为你的实际模型）
        return placeService.searchPlaces(query).await() // 调用Call<T>的扩展函数await()
    }

    // 3. 扩展函数：将Retrofit的Call<T>转换为协程挂起函数（核心）
    private suspend fun <T> Call<T>.await(): T {
        return suspendCoroutine { continuation ->
            // 异步执行网络请求（Retrofit的enqueue方法）
            enqueue(object : Callback<T> {
                override fun onResponse(call: Call<T>, response: Response<T>) {
                    // 请求成功：获取响应体，非空则返回数据，否则抛异常
                    val body = response.body()
                    if (body != null) {
                        continuation.resume(body) // 恢复协程，返回数据
                    } else {
                        continuation.resumeWithException(
                            RuntimeException("Response body is null ")
                        )
                    }
                }

                override fun onFailure(call: Call<T>, t: Throwable) {
                    // 请求失败：恢复协程并抛出异常（如网络错误、超时等）
                    continuation.resumeWithException(t)
                }
            })
        }
    }
}











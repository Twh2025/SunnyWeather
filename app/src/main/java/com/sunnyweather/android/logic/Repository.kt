package com.sunnyweather.android.logic


import androidx.lifecycle.liveData
import com.sunnyweather.android.logic.model.Place
import com.sunnyweather.android.logic.model.PlaceResponse
import com.sunnyweather.android.logic.network.SunnyWeatherNetwork
import kotlinx.coroutines.Dispatchers

object Repository {
    // 显式声明 liveData 泛型为 Result<List<Place>>
    fun searchPlaces(query: String) = liveData(Dispatchers.IO) {
        val result = try {
            // 假设 searchPlaces 是挂起函数，直接调用获取 PlaceResponse
            val placeResponse = SunnyWeatherNetwork.searchPlaces(query)
            if (placeResponse.status == "ok") {
                Result.success(placeResponse.places)  // places 应为 PlaceResponse 的成员变量
            } else {
                Result.failure(RuntimeException("response status is ${placeResponse.status}"))
            }
        } catch (e: Exception) {
            Result.failure<List<Place>>(e)  // 捕获网络异常、解析异常等
        }
        emit(result)  // 发射结果给观察者
    }
}
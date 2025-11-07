package com.sunnyweather.android
/*
用于给SunnyWeather项目提供一种全局获取Context的方式。
 */

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context

class SunnyWeatherApplication : Application() {
    @SuppressLint("StaticFieldLeak")
    companion object {
        const val TOKEN = "dJhqyGf00F4sXIEh"
        lateinit var context: Context
    }

    override fun onCreate() {
        super.onCreate()
        context = applicationContext
    }
}
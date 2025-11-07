package com.sunnyweather.android.logic.model

//用于定义一下数据模型

import com.google.gson.annotations.SerializedName

data class PlaceResponse (val status: String, val places: List<Place>)

data class Place(val name: String, val location: Location,
                 @SerializedName("formatted_address") val address: String)

data class Location(val lng: String, val lat: String)


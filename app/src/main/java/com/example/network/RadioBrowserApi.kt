package com.example.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

@JsonClass(generateAdapter = true)
data class RadioBrowserStationDto(
    @Json(name = "stationuuid") val stationUuid: String?,
    @Json(name = "name") val name: String?,
    @Json(name = "url") val url: String?,
    @Json(name = "url_resolved") val urlResolved: String?,
    @Json(name = "country") val country: String?,
    @Json(name = "countrycode") val countryCode: String?,
    @Json(name = "state") val state: String?,
    @Json(name = "tags") val tags: String?,
    @Json(name = "favicon") val favicon: String?,
    @Json(name = "codec") val codec: String?,
    @Json(name = "bitrate") val bitrate: Int?
)

interface RadioBrowserApi {
    @GET("json/stations/search")
    suspend fun searchStations(
        @Query("name") name: String? = null,
        @Query("country") country: String? = null,
        @Query("tag") tag: String? = null,
        @Query("limit") limit: Int = 40,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true
    ): List<RadioBrowserStationDto>

    @GET("json/stations/bycountry/Colombia")
    suspend fun getColombiaStations(
        @Query("limit") limit: Int = 40,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true
    ): List<RadioBrowserStationDto>

    companion object {
        private const val BASE_URL = "https://de1.api.radio-browser.info/"

        fun create(): RadioBrowserApi {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()

            return retrofit.create(RadioBrowserApi::class.java)
        }
    }
}

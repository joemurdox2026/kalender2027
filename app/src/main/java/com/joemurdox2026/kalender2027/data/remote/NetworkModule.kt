package com.joemurdox2026.kalender2027.data.remote

import com.joemurdox2026.kalender2027.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.io.IOException
import java.util.concurrent.TimeUnit

interface HolidayApiService {
    @GET("joemurdox2026/kalender2027/main/data/holidays_2027.json")
    suspend fun fetchHolidays2027(): HolidayDatasetDto
}

interface ExchangeRateApiService {
    @GET("https://api.frankfurter.app/latest?from=USD&to=IDR")
    suspend fun fetchFromFrankfurter(): FrankfurterResponseDto

    @GET
    suspend fun fetchTimeSeries(@Url url: String): FrankfurterTimeSeriesResponseDto

    @GET
    suspend fun fetchFromOpenEr(@Url url: String): OpenErApiResponseDto
}

object NetworkModule {

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val request = chain.request()
                if (!request.url.isHttps) {
                    throw IOException("Blocked non-HTTPS request: ${request.url.scheme}")
                }
                val updated = request.newBuilder()
                    .header("User-Agent", "kalender2027-android/1.0")
                    .build()
                chain.proceed(updated)
            }

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            builder.addInterceptor(logging)
        }

        builder.build()
    }

    val holidayApi: HolidayApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://raw.githubusercontent.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(HolidayApiService::class.java)
    }

    val exchangeRateApi: ExchangeRateApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.frankfurter.app/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ExchangeRateApiService::class.java)
    }
}

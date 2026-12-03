package com.maletych.expensetracker.data.remote

import com.google.gson.annotations.SerializedName
import com.maletych.expensetracker.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

/**
 * Один елемент відповіді НБУ:
 * {"r030":840,"txt":"Долар США","rate":45.2138,"cc":"USD","exchangedate":"03.12.2026"}
 * Поля nullable — сервер не гарантує їх наявність, перевіряємо в мапері.
 */
data class NbuRateDto(
    @SerializedName("r030") val numericCode: Int?,
    @SerializedName("txt") val name: String?,
    @SerializedName("rate") val rate: Double?,
    @SerializedName("cc") val code: String?,
    @SerializedName("exchangedate") val exchangeDate: String?
)

/** Публічне API Національного банку України (без ключа, HTTPS). */
interface NbuApiService {
    @GET("NBUStatService/v1/statdirectory/exchange?json")
    suspend fun getRates(): List<NbuRateDto>
}

object NetworkClient {
    private const val BASE_URL = "https://bank.gov.ua/"

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                else HttpLoggingInterceptor.Level.NONE
            })
            .build()
    }

    val api: NbuApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NbuApiService::class.java)
    }
}

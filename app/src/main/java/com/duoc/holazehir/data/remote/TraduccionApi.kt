package com.duoc.holazehir.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Respuesta de MyMemory (solo los campos que usamos)
// Ej: {"responseData":{"translatedText":"Kitap"},"responseStatus":200,"quotaFinished":false}
data class TraduccionResponse(
    val responseData: ResponseData?,
    val responseStatus: String?,
    val quotaFinished: Boolean?
)

data class ResponseData(
    val translatedText: String?
)

interface TraduccionApi {
    // https://api.mymemory.translated.net/get?q=Libro&langpair=es|tr
    @GET("get")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("langpair") idiomas: String
    ): TraduccionResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://api.mymemory.translated.net/"

    val traduccionApi: TraduccionApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TraduccionApi::class.java)
    }
}

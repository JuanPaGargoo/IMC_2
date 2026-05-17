package com.example.imc_2.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

interface MealDbApi {
    @GET("filter.php")
    suspend fun byCategory(@Query("c") category: String): MealsResponse

    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: String): MealsResponse

    @GET("categories.php")
    suspend fun categories(): CategoriesResponse
}

interface UsdaApi {
    @GET("foods/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("api_key") apiKey: String = "DEMO_KEY",
        @Query("pageSize") pageSize: Int = 20,
        @Query("dataType") dataType: String = "Foundation,SR Legacy,Survey (FNDDS)",
    ): USDASearchResponse
}

interface ZenQuotesApi {
    @GET("today")
    suspend fun today(): List<Quote>

    @GET("random/5")
    suspend fun random(): List<Quote>
}

interface FreeExerciseApi {
    @GET
    suspend fun all(@Url url: String): List<FreeExercise>
}

object ApiClient {
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun retrofit(base: String): Retrofit = Retrofit.Builder()
        .baseUrl(base)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val meals: MealDbApi by lazy {
        retrofit("https://www.themealdb.com/api/json/v1/1/").create(MealDbApi::class.java)
    }
    val usda: UsdaApi by lazy {
        retrofit("https://api.nal.usda.gov/fdc/v1/").create(UsdaApi::class.java)
    }
    val quotes: ZenQuotesApi by lazy {
        retrofit("https://zenquotes.io/api/").create(ZenQuotesApi::class.java)
    }
    val exercises: FreeExerciseApi by lazy {
        retrofit("https://raw.githubusercontent.com/").create(FreeExerciseApi::class.java)
    }
}

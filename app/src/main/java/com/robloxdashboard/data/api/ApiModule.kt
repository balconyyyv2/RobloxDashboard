package com.robloxdashboard.data.api

import android.content.Context
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object ApiModule {
    private const val CONNECT_TIMEOUT = 30L
    private const val READ_TIMEOUT = 30L
    private const val WRITE_TIMEOUT = 30L

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        allowStructuredMapKeys = true
        coerceInputValues = true
        useArrayPolymorphism = true
    }

    fun provideOkHttpClient(context: Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // Enable body logging for debug builds
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
                .header("User-Agent", "RobloxDashboard/1.0 (Android)")
                .header("Accept", "application/json")
                .method(original.method, original.body)

            val request = requestBuilder.build()
            chain.proceed(request)
        }

        return OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun provideRetrofit(okHttpClient: OkHttpClient, baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(asConverterFactory(json))
            .build()
    }

    fun provideRobloxApiService(retrofit: Retrofit): RobloxApiService {
        return retrofit.create(RobloxApiService::class.java)
    }

    // Specific service providers for different endpoints
    fun provideUsersApiService(context: Context): RobloxApiService {
        return provideRobloxApiService(provideRetrofit(provideOkHttpClient(context), RobloxApiEndpoints.USERS_URL))
    }

    fun provideEconomyApiService(context: Context): RobloxApiService {
        return provideRobloxApiService(provideRetrofit(provideOkHttpClient(context), RobloxApiEndpoints.ECONOMY_URL))
    }

    fun provideAvatarApiService(context: Context): RobloxApiService {
        return provideRobloxApiService(provideRetrofit(provideOkHttpClient(context), RobloxApiEndpoints.AVATAR_URL))
    }

    fun provideFriendsApiService(context: Context): RobloxApiService {
        return provideRobloxApiService(provideRetrofit(provideOkHttpClient(context), RobloxApiEndpoints.FRIENDS_URL))
    }

    fun provideGroupsApiService(context: Context): RobloxApiService {
        return provideRobloxApiService(provideRetrofit(provideOkHttpClient(context), RobloxApiEndpoints.GROUPS_URL))
    }

    fun provideInventoryApiService(context: Context): RobloxApiService {
        return provideRobloxApiService(provideRetrofit(provideOkHttpClient(context), RobloxApiEndpoints.INVENTORY_URL))
    }
}
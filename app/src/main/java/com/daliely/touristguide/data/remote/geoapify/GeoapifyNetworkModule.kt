package com.daliely.touristguide.data.remote.geoapify

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GeoapifyNetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        coerceInputValues = true
    }

    @Provides
    @Singleton
    @Named("GeoapifyApiKeyInterceptor")
    fun provideApiKeyInterceptor(): Interceptor = Interceptor { chain ->
        val original = chain.request()
        val originalUrl = original.url
        // Only add key for Geoapify hosts
        val url = if (originalUrl.host.contains("geoapify.com")) {
            originalUrl.newBuilder()
                .addQueryParameter("apiKey", GeoapifyApiConfig.normalizedApiKey())
                .build()
        } else originalUrl
        chain.proceed(original.newBuilder().url(url).build())
    }

    @Provides
    @Singleton
    @Named("GeoapifyLoggingInterceptor")
    fun provideLoggingInterceptor(): Interceptor {
        val logger = HttpLoggingInterceptor.Logger { message ->
            // Redact apiKey if it ever appears.
            val redacted = GeoapifyApiConfig.sanitizeUrl(message)
            // Use println only in debug; but this interceptor is added only for debug builds below.
            println("GeoapifyHttp: $redacted")
        }
        return HttpLoggingInterceptor(logger).apply {
            // BASIC does not log bodies with full URLs in the same way; still sanitize.
            level = if (com.daliely.touristguide.BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
        }
    }

    @Provides
    @Singleton
    @Named("GeoapifyOkHttp")
    fun provideOkHttpClient(
        @Named("GeoapifyApiKeyInterceptor") apiKeyInterceptor: Interceptor,
        @Named("GeoapifyLoggingInterceptor") loggingInterceptor: Interceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    @Named("GeoapifyRetrofit")
    fun provideRetrofit(
        @Named("GeoapifyOkHttp") okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(GeoapifyApiConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideGeoapifyApiService(
        @Named("GeoapifyRetrofit") retrofit: Retrofit
    ): GeoapifyApiService = retrofit.create(GeoapifyApiService::class.java)
}

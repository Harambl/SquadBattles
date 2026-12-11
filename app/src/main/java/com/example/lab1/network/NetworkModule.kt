package com.example.lab1.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.http.GET
import javax.inject.Singleton

interface ChallengesApiService {
    @GET("Harambl/5c686822c6f73104339b1c5e082924ea/raw/6cd7cf277ad1dbe9855d1b41080a09741e2ac7e0/challenges.json")
    suspend fun getChallenges(): ChallengesResponse
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(testModeInterceptor: TestModeInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(testModeInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl("https://gist.githubusercontent.com/") // Твой URL
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ChallengesApiService {
        return retrofit.create(ChallengesApiService::class.java)
    }
}
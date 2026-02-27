package com.repairo.user.data.remote

import android.util.Log
import com.repairo.user.data.local.UserPreferences
import com.repairo.user.data.model.RefreshRequest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.repairo.user.data.remote.api.AuthApi

class AuthInterceptor(
    private val userPreferences: UserPreferences
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { userPreferences.jwtToken.firstOrNull() }

        val request = chain.request().newBuilder().apply {
            token?.let { addHeader("Authorization", "Bearer $it") }
        }.build()

        val response = chain.proceed(request)

        // 401 ya 403 dono pe refresh try karo
        if (response.code == 401 || response.code == 403) {
            Log.d("AuthInterceptor", "Got ${response.code}, attempting token refresh...")
            response.close()

            val refreshToken = runBlocking {
                userPreferences.refreshToken.firstOrNull()
            }

            if (refreshToken.isNullOrBlank()) {
                Log.e("AuthInterceptor", "No refresh token available")
                return chain.proceed(request)
            }

            // Refresh token se naya JWT lo
            val newTokens = runBlocking {
                try {
                    val refreshClient = OkHttpClient.Builder().build()
                    val refreshRetrofit = Retrofit.Builder()
                        .baseUrl("http://10.0.2.2:8080/")
                        .client(refreshClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                    val authApi = refreshRetrofit.create(AuthApi::class.java)
                    val refreshResponse = authApi.refresh(RefreshRequest(refreshToken))
                    Log.d("AuthInterceptor", "Refresh response: ${refreshResponse.code()}")
                    if (refreshResponse.isSuccessful) refreshResponse.body() else null
                } catch (e: Exception) {
                    Log.e("AuthInterceptor", "Refresh failed: ${e.message}")
                    null
                }
            }

            if (newTokens != null) {
                Log.d("AuthInterceptor", "Token refreshed successfully!")
                runBlocking {
                    userPreferences.saveTokens(
                        newTokens.accessToken,
                        newTokens.refreshToken
                    )
                    newTokens.user?.let {
                        userPreferences.saveUserInfo(
                            it.id, it.userType, it.email, it.status)
                    }
                }

                // Naye token ke saath original request retry karo
                val newRequest = chain.request().newBuilder()
                    .header("Authorization", "Bearer ${newTokens.accessToken}")
                    .build()
                return chain.proceed(newRequest)
            } else {
                Log.e("AuthInterceptor", "Refresh failed — clearing session")
                runBlocking { userPreferences.clearAll() }
                return chain.proceed(request)
            }
        }

        return response
    }
}
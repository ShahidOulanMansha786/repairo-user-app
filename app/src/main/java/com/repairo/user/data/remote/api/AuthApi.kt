package com.repairo.user.data.remote.api

import com.repairo.user.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/v1/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<MessageResponse>

    @POST("api/v1/auth/register/owner")
    suspend fun registerOwner(@Body request: RegisterOwnerRequest): Response<RegistrationResponse>

    @POST("api/v1/auth/register/shop")
    suspend fun registerShop(@Body request: RegisterShopRequest): Response<RegistrationResponse>

    @POST("api/v1/auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<AuthResponse>

    @POST("api/v1/auth/resend-otp")
    suspend fun resendOtp(@Body request: ResendOtpRequest): Response<Unit>
}
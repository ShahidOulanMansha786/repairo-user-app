package com.repairo.user.data.remote.api

import com.repairo.user.data.model.*
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface UserApi {

    @GET("api/v1/users/me")
    suspend fun getProfile(): Response<Any>

    @PUT("api/v1/users/me")
    suspend fun updateProfile(@Body request: Map<String, Any>): Response<Any>

    @PUT("api/v1/users/me/password")
    suspend fun changePassword(@Body request: Map<String, String>): Response<MessageResponse>

    @POST("api/v1/users/me/documents/upload-urls")
    suspend fun getDocumentUploadUrls(
        @Body request: DocumentUploadUrlRequest
    ): Response<UploadUrlResponse>

    @POST("api/v1/users/me/documents/confirm")
    suspend fun confirmDocumentUpload(
        @Body request: DocumentConfirmRequest
    ): Response<MessageResponse>
}
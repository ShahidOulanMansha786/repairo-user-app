package com.repairo.user.data.model

import com.google.gson.annotations.SerializedName

data class DocumentUploadUrlRequest(
    @SerializedName("documents") val documents: List<DocumentItem>
) {
    data class DocumentItem(
        @SerializedName("docType") val docType: String,
        @SerializedName("fileName") val fileName: String,
        @SerializedName("contentType") val contentType: String
    )
}

data class UploadUrlResponse(
    @SerializedName("uploads") val uploads: List<DocumentUploadItem>
) {
    data class DocumentUploadItem(
        @SerializedName("docType") val docType: String,
        @SerializedName("s3Key") val s3Key: String,
        @SerializedName("uploadUrl") val uploadUrl: String,
        @SerializedName("expiresAt") val expiresAt: String
    )
}

data class DocumentConfirmRequest(
    @SerializedName("documents") val documents: List<ConfirmedDocument>
) {
    data class ConfirmedDocument(
        @SerializedName("s3Key") val s3Key: String,
        @SerializedName("docType") val docType: String
    )
}

data class DocumentState(
    val docType: String,
    val displayName: String,
    val isUploading: Boolean = false,
    val isUploaded: Boolean = false,
    val s3Key: String? = null,
    val error: String? = null
)
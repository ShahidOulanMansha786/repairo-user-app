package com.repairo.user.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairo.user.data.model.*
import com.repairo.user.data.remote.api.UserApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

sealed class DocumentUploadScreenState {
    object Idle : DocumentUploadScreenState()
    object Submitting : DocumentUploadScreenState()
    object Success : DocumentUploadScreenState()
    data class Error(val message: String) : DocumentUploadScreenState()
}

@HiltViewModel
class DocumentUploadViewModel @Inject constructor(
    private val userApi: UserApi
) : ViewModel() {

    private val _documents = MutableStateFlow(
        listOf(
            DocumentState("BUSINESS_LICENSE", "Business License"),
            DocumentState("GST", "GST Certificate"),
            DocumentState("SHOP_PHOTO", "Shop Photo"),
            DocumentState("OWNER_ID", "Owner ID"),
            DocumentState("CERTIFICATION", "Certification")
        )
    )
    val documents: StateFlow<List<DocumentState>> = _documents

    private val _screenState = MutableStateFlow<DocumentUploadScreenState>(
        DocumentUploadScreenState.Idle)
    val screenState: StateFlow<DocumentUploadScreenState> = _screenState

    fun uploadDocument(context: Context, docType: String, uri: Uri) {
        viewModelScope.launch {
            // Mark as uploading
            updateDoc(docType) { it.copy(isUploading = true, error = null) }

            try {
                val fileName = getFileName(context, uri)
                val contentType = context.contentResolver.getType(uri) ?: "application/octet-stream"

                // Step 1 — Get presigned URL from backend
                val urlResponse = userApi.getDocumentUploadUrls(
                    DocumentUploadUrlRequest(
                        listOf(DocumentUploadUrlRequest.DocumentItem(
                            docType, fileName, contentType))
                    )
                )

                if (!urlResponse.isSuccessful) {
                    updateDoc(docType) { it.copy(isUploading = false,
                        error = "Failed to get upload URL") }
                    return@launch
                }

                val uploadItem = urlResponse.body()!!.uploads.first()

                // Step 2 — Upload directly to S3
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.readBytes()
                } ?: throw Exception("Could not read file")

                val s3Response = withContext(Dispatchers.IO) {
                    val client = OkHttpClient()
                    val requestBody = bytes.toRequestBody(contentType.toMediaType())
                    val request = Request.Builder()
                        .url(uploadItem.uploadUrl)
                        .put(requestBody)
                        .build()
                    client.newCall(request).execute()
                }

                if (s3Response.isSuccessful) {
                    updateDoc(docType) { it.copy(
                        isUploading = false,
                        isUploaded = true,
                        s3Key = uploadItem.s3Key
                    )}
                    Log.d("DocumentUpload", "$docType uploaded successfully")
                } else {
                    updateDoc(docType) { it.copy(
                        isUploading = false,
                        error = "S3 upload failed: ${s3Response.code}"
                    )}
                }

            } catch (e: Exception) {
                Log.e("DocumentUpload", "Error uploading $docType: ${e.message}")
                updateDoc(docType) { it.copy(
                    isUploading = false,
                    error = "Upload failed. Tap to retry"
                )}
            }
        }
    }

    fun submitDocuments() {
        viewModelScope.launch {
            val uploaded = _documents.value.filter { it.isUploaded && it.s3Key != null }

            if (uploaded.size < _documents.value.size) {
                _screenState.value = DocumentUploadScreenState.Error(
                    "Please upload all required documents")
                return@launch
            }

            _screenState.value = DocumentUploadScreenState.Submitting

            try {
                val confirmedDocs = uploaded.map {
                    DocumentConfirmRequest.ConfirmedDocument(it.s3Key!!, it.docType)
                }
                val response = userApi.confirmDocumentUpload(
                    DocumentConfirmRequest(confirmedDocs))

                if (response.isSuccessful) {
                    _screenState.value = DocumentUploadScreenState.Success
                } else {
                    _screenState.value = DocumentUploadScreenState.Error(
                        "Submission failed. Try again.")
                }
            } catch (e: Exception) {
                _screenState.value = DocumentUploadScreenState.Error("Network error")
            }
        }
    }

    private fun updateDoc(docType: String, update: (DocumentState) -> DocumentState) {
        _documents.value = _documents.value.map {
            if (it.docType == docType) update(it) else it
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "document_${System.currentTimeMillis()}"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(
                android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }
}
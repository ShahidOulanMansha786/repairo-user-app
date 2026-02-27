package com.repairo.user.ui.screens.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.repairo.user.data.model.DocumentState
import com.repairo.user.ui.viewmodel.DocumentUploadScreenState
import com.repairo.user.ui.viewmodel.DocumentUploadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopDocumentUploadScreen(
    onAllUploaded: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: DocumentUploadViewModel = hiltViewModel()
) {
    val documents by viewModel.documents.collectAsState()
    val screenState by viewModel.screenState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDocType by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.uploadDocument(context, currentDocType, it)
        }
    }

    LaunchedEffect(screenState) {
        when (val s = screenState) {
            is DocumentUploadScreenState.Success -> onAllUploaded()
            is DocumentUploadScreenState.Error ->
                snackbarHostState.showSnackbar(s.message)
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Upload Documents") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) { Text("Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Upload all required documents to complete your shop registration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress indicator
            val uploadedCount = documents.count { it.isUploaded }
            LinearProgressIndicator(
                progress = { uploadedCount.toFloat() / documents.size },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "$uploadedCount / ${documents.size} documents uploaded",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Document cards
            documents.forEach { doc ->
                DocumentCard(
                    doc = doc,
                    onPickFile = {
                        currentDocType = doc.docType
                        filePicker.launch("*/*")
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Submit button
            Button(
                onClick = { viewModel.submitDocuments() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = documents.all { it.isUploaded } &&
                        screenState !is DocumentUploadScreenState.Submitting
            ) {
                if (screenState is DocumentUploadScreenState.Submitting)
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                else Text("Submit Documents")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DocumentCard(doc: DocumentState, onPickFile: () -> Unit) {
    val borderColor = when {
        doc.isUploaded -> MaterialTheme.colorScheme.primary
        doc.error != null -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        onClick = { if (!doc.isUploading) onPickFile() },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                doc.isUploaded -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(doc.displayName, style = MaterialTheme.typography.titleSmall)
                when {
                    doc.isUploading -> Text(
                        "Uploading...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    doc.isUploaded -> Text(
                        "Uploaded ✓",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    doc.error != null -> Text(
                        doc.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    else -> Text(
                        "Tap to upload",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            when {
                doc.isUploading -> CircularProgressIndicator(
                    modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                doc.isUploaded -> Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                doc.error != null -> Icon(
                    Icons.Filled.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
package com.repairo.user.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.repairo.user.ui.viewmodel.OtpState
import com.repairo.user.ui.viewmodel.SignupViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpVerificationScreen(
    email: String,
    onVerifySuccess: (role: String, status: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SignupViewModel = hiltViewModel()
) {
    val otpState by viewModel.otpState.collectAsState()
    var otp by remember { mutableStateOf("") }
    var resendCooldown by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(resendCooldown) {
        if (resendCooldown > 0) {
            delay(1000)
            resendCooldown--
        }
    }

    LaunchedEffect(otpState) {
        when (val s = otpState) {
            is OtpState.Success -> {
                // ViewModel se real role + status lo
                onVerifySuccess(s.role, s.status)
            }
            is OtpState.ResendSuccess -> {
                resendCooldown = 60
                snackbarHostState.showSnackbar("OTP resent successfully")
            }
            is OtpState.Error -> snackbarHostState.showSnackbar(
                (otpState as OtpState.Error).message)
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Verify OTP") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Check your email", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "We sent a 6-digit code to\n$email",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = otp,
                onValueChange = { if (it.length <= 6) otp = it },
                label = { Text("6-digit OTP") },
                isError = otpState is OtpState.InvalidOtp ||
                        otpState is OtpState.OtpExpired ||
                        otpState is OtpState.TooManyAttempts,
                supportingText = {
                    when (otpState) {
                        is OtpState.InvalidOtp -> Text("Invalid OTP code")
                        is OtpState.OtpExpired -> Text("OTP expired. Request a new one")
                        is OtpState.TooManyAttempts -> Text("Too many attempts. Request new OTP")
                        else -> {}
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.verifyOtp(email, otp) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = otp.length == 6 && otpState !is OtpState.Loading
            ) {
                if (otpState is OtpState.Loading)
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                else Text("Verify")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    viewModel.resendOtp(email)
                    resendCooldown = 60
                },
                enabled = resendCooldown == 0
            ) {
                Text(if (resendCooldown > 0) "Resend in ${resendCooldown}s" else "Resend OTP")
            }
        }
    }
}
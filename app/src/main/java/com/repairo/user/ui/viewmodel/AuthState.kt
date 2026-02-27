package com.repairo.user.ui.viewmodel

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val role: String, val status: String) : AuthState()
    object InvalidCredentials : AuthState()
    object AccountSuspended : AuthState()
    object AccountPending : AuthState()
    object NetworkError : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class OtpState {
    object Idle : OtpState()
    object Loading : OtpState()
    data class Success(val role: String, val status: String) : OtpState()
    object InvalidOtp : OtpState()
    object OtpExpired : OtpState()
    object TooManyAttempts : OtpState()
    object ResendSuccess : OtpState()
    data class Error(val message: String) : OtpState()
}
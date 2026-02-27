package com.repairo.user.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairo.user.data.local.UserPreferences
import com.repairo.user.data.model.*
import com.repairo.user.data.remote.api.AuthApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _signupState = MutableStateFlow<AuthState>(AuthState.Idle)
    val signupState: StateFlow<AuthState> = _signupState

    private val _otpState = MutableStateFlow<OtpState>(OtpState.Idle)
    val otpState: StateFlow<OtpState> = _otpState

    private var _pendingEmail = ""
    val pendingEmail get() = _pendingEmail

    fun registerOwner(name: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            _signupState.value = AuthState.Loading
            try {
                Log.d("SignupViewModel", "Registering owner: $email")
                val response = authApi.registerOwner(
                    RegisterOwnerRequest(name, email, phone, password))
                if (response.isSuccessful) {
                    _pendingEmail = email
                    _signupState.value = AuthState.Success("OWNER", "PENDING")
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SignupViewModel", "Error ${response.code()}: $errorBody")
                    _signupState.value = if (response.code() == 409)
                        AuthState.Error("Email already registered")
                    else
                        AuthState.Error("Registration failed: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("SignupViewModel", "Exception: ${e.message}")
                _signupState.value = AuthState.NetworkError
            }
        }
    }

    fun registerShop(
        shopName: String, ownerName: String, email: String,
        phone: String, password: String, address: String,
        latitude: Double, longitude: Double, specializations: List<String>
    ) {
        viewModelScope.launch {
            _signupState.value = AuthState.Loading
            try {
                val response = authApi.registerShop(
                    RegisterShopRequest(shopName, ownerName, email,
                        phone, password, address, latitude, longitude, specializations))
                if (response.isSuccessful) {
                    _pendingEmail = email
                    _signupState.value = AuthState.Success("SHOP", "PENDING")
                } else {
                    Log.e("SignupViewModel", "Shop error ${response.code()}: ${response.errorBody()?.string()}")
                    _signupState.value = if (response.code() == 409)
                        AuthState.Error("Email already registered")
                    else
                        AuthState.Error("Registration failed")
                }
            } catch (e: Exception) {
                Log.e("SignupViewModel", "Exception: ${e.message}")
                _signupState.value = AuthState.NetworkError
            }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _otpState.value = OtpState.Loading
            try {
                val response = authApi.verifyOtp(VerifyOtpRequest(email, otp))
                if (response.isSuccessful) {
                    val body = response.body()!!

                    userPreferences.saveTokens(body.accessToken, body.refreshToken)
                    body.user?.let {
                        userPreferences.saveUserInfo(
                            it.id, it.userType, it.email, it.status)
                    }

                    val role = body.user?.userType ?: "OWNER"
                    val status = body.user?.status ?: "ACTIVE"
                    Log.d("SignupViewModel", "OTP verified — role: $role, status: $status")
                    _otpState.value = OtpState.Success(role, status)
                } else {
                    val errorBody = response.errorBody()?.string() ?: ""
                    Log.e("SignupViewModel", "OTP error ${response.code()}: $errorBody")
                    _otpState.value = when {
                        errorBody.contains("expired") -> OtpState.OtpExpired
                        errorBody.contains("attempts") -> OtpState.TooManyAttempts
                        else -> OtpState.InvalidOtp
                    }
                }
            } catch (e: Exception) {
                Log.e("SignupViewModel", "OTP Exception: ${e.message}")
                _otpState.value = OtpState.Error("Network error")
            }
        }
    }

    fun resendOtp(email: String) {
        viewModelScope.launch {
            try {
                authApi.resendOtp(ResendOtpRequest(email))
                _otpState.value = OtpState.ResendSuccess
            } catch (e: Exception) {
                Log.e("SignupViewModel", "Resend Exception: ${e.message}")
                _otpState.value = OtpState.Error("Failed to resend OTP")
            }
        }
    }

    fun resetSignupState() { _signupState.value = AuthState.Idle }
    fun resetOtpState() { _otpState.value = OtpState.Idle }
}
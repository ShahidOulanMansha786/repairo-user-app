package com.repairo.user.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairo.user.data.local.UserPreferences
import com.repairo.user.data.remote.api.AuthApi
import com.repairo.user.data.remote.api.UserApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    object Success : ProfileState()
    data class Error(val message: String) : ProfileState()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _logoutState = MutableStateFlow(false)
    val logoutState: StateFlow<Boolean> = _logoutState

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val profileState: StateFlow<ProfileState> = _profileState

    private val _passwordState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val passwordState: StateFlow<ProfileState> = _passwordState

    val userEmail = userPreferences.userEmail
    val userRole = userPreferences.userRole

    fun logout() {
        viewModelScope.launch {
            try { authApi.logout() } catch (e: Exception) { }
            finally {
                userPreferences.clearAll()
                _logoutState.value = true
            }
        }
    }

    fun updateProfile(name: String, phone: String) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                val request = mapOf("name" to name, "phone" to phone)
                val response = userApi.updateProfile(request)
                if (response.isSuccessful) {
                    _profileState.value = ProfileState.Success
                } else {
                    val error = response.errorBody()?.string() ?: ""
                    Log.e("ProfileViewModel", "Update error: $error")
                    _profileState.value = ProfileState.Error("Update failed")
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Exception: ${e.message}")
                _profileState.value = ProfileState.Error("Network error")
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _passwordState.value = ProfileState.Loading
            try {
                val request = mapOf(
                    "currentPassword" to currentPassword,
                    "newPassword" to newPassword
                )
                val response = userApi.changePassword(request)
                if (response.isSuccessful) {
                    _passwordState.value = ProfileState.Success
                } else {
                    val errorBody = response.errorBody()?.string() ?: ""
                    Log.e("ProfileViewModel", "Password error: $errorBody")
                    _passwordState.value = when (response.code()) {
                        400 -> ProfileState.Error("Current password is incorrect")
                        else -> ProfileState.Error("Password change failed")
                    }
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Exception: ${e.message}")
                _passwordState.value = ProfileState.Error("Network error")
            }
        }
    }

    fun resetProfileState() { _profileState.value = ProfileState.Idle }
    fun resetPasswordState() { _passwordState.value = ProfileState.Idle }
}
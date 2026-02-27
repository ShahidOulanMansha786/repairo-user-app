package com.repairo.user.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairo.user.data.local.UserPreferences
import com.repairo.user.data.model.LoginRequest
import com.repairo.user.data.remote.api.AuthApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = authApi.login(LoginRequest(email, password))
                if (response.isSuccessful) {
                    val body = response.body()!!
                    userPreferences.saveTokens(body.accessToken, body.refreshToken)
                    body.user?.let {
                        userPreferences.saveUserInfo(it.id, it.userType, it.email, it.status)
                    }
                    _state.value = AuthState.Success(
                        role = body.user?.userType ?: "",
                        status = body.user?.status ?: ""
                    )
                } else {
                    when (response.code()) {
                        401 -> _state.value = AuthState.InvalidCredentials
                        403 -> {
                            val errorBody = response.errorBody()?.string() ?: ""
                            _state.value = if (errorBody.contains("suspended"))
                                AuthState.AccountSuspended
                            else
                                AuthState.AccountPending
                        }
                        else -> _state.value = AuthState.Error("Something went wrong")
                    }
                }
            } catch (e: Exception) {
                _state.value = AuthState.NetworkError
            }
        }
    }

    fun resetState() { _state.value = AuthState.Idle }
}